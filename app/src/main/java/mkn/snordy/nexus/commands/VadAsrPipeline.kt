package mkn.snordy.nexus

import android.content.Context
import android.os.SystemClock
import android.util.Log
import com.k2fsa.sherpa.onnx.FeatureConfig
import com.k2fsa.sherpa.onnx.OfflineModelConfig
import com.k2fsa.sherpa.onnx.OfflineRecognizer
import com.k2fsa.sherpa.onnx.OfflineRecognizerConfig
import com.k2fsa.sherpa.onnx.OfflineTransducerModelConfig
import com.k2fsa.sherpa.onnx.SileroVadModelConfig
import com.k2fsa.sherpa.onnx.Vad
import com.k2fsa.sherpa.onnx.VadModelConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException


interface NexusListener {
    fun onWakeOnly()                    // слово сказано, команды в этой же фразе нет
    fun onCommand(text: String)         // готовая команда

    fun isConversationActive(): Boolean // проверяем, ожидает ли Nexus продолжение диалога.

    fun onConversationSpeech(text: String)// передаём распознанную фразу в активный диалог.
}

class VadAsrPipeline(
    context: Context,
    scope: CoroutineScope,
    private val listener: NexusListener,
) : AutoCloseable {

    companion object {
        const val FRAME = 512                 // 32 мс при 16 кГц
        private const val SR = 16000
        private const val COMMAND_WINDOW_MS = 5000L

        private const val MAX_DECODE_SAMPLES = 10 * SR
        private const val MIN_DECODE_SAMPLES = (0.3f * SR).toInt()
    }

    private val vad = Vad(
        assetManager = context.assets,
        config = VadModelConfig(
            sileroVadModelConfig = SileroVadModelConfig(
                model = "silero_vad.onnx",
                threshold = 0.5f,
                minSilenceDuration = 0.4f,   // пауза, после которой фраза закрыта
                minSpeechDuration = 0.3f,
                windowSize = 512,
                maxSpeechDuration = 6.0f,    // длинный монолог режется принудительно
            ),
            sampleRate = SR, numThreads = 1, provider = "cpu",
        )
    )

    private val asr = OfflineRecognizer(
        assetManager = context.assets,
        config = OfflineRecognizerConfig(
            featConfig = FeatureConfig(sampleRate = SR, featureDim = 80),
            modelConfig = OfflineModelConfig(
                transducer = OfflineTransducerModelConfig(
                    encoder = "asr/encoder.int8.onnx",
                    decoder = "asr/decoder.onnx",
                    joiner = "asr/joiner.int8.onnx",
                ),
                tokens = "asr/tokens.txt",
                numThreads = 2,
                provider = "cpu",
                modelType = "transducer",
            ),
        )
    )

    /**
     * Защита от главной причины краша: asr.release() во время asr.decode().
     * Распознавание и освобождение модели берут один и тот же замок, поэтому
     * release() дожидается окончания текущего decode(), а после close() decode уже не стартует.
     */
    private val asrLock = Any()

    @Volatile
    private var closed = false

    private val segments =
        Channel<FloatArray>(capacity = 4, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    private var commandWindowUntil = 0L

    private val worker = scope.launch(Dispatchers.Default) {
        for (seg in segments) {
            try {
                handle(seg)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                Log.e("Nexus ASR", "Ошибка обработки аудиофрагмента", e)
            }
        }
    }

    fun feed(pcm: ShortArray) {
        if (closed) return
        val f = FloatArray(pcm.size) { pcm[it] / 32768f }
        vad.acceptWaveform(f)
        while (!vad.empty()) {
            val seg = vad.front()
            vad.pop()
            segments.trySend(seg.samples)
        }
    }

    private fun handle(samples: FloatArray) {
        if (samples.size < SR * 0.4) return

        Log.d("Nexus", "segment: %.1f s".format(samples.size / SR.toFloat()))

        val text = transcribe(samples).trim()
        if (text.isEmpty()) return

        Log.d("Nexus", "ASR: $text")

        // если активен многошаговый диалог, передаём ему любую распознанную фразу.
        if (listener.isConversationActive()) {
            listener.onConversationSpeech(text)
            return
        }

        val now = SystemClock.elapsedRealtime()

        if (now < commandWindowUntil) {
            commandWindowUntil = 0
            listener.onCommand(text)
            return
        }

        val rest = WakeWordMatcher.match(text) ?: return

        if (rest.isBlank()) {
            commandWindowUntil = now + COMMAND_WINDOW_MS
            listener.onWakeOnly()
        } else {
            listener.onCommand(rest)
        }
    }

    private fun transcribe(samples: FloatArray): String {
        val parts = ArrayList<String>()
        var start = 0
        while (start < samples.size && !closed) {
            val end = minOf(start + MAX_DECODE_SAMPLES, samples.size)
            if (end - start < MIN_DECODE_SAMPLES) break      // слишком короткий хвост
            val chunk = if (start == 0 && end == samples.size) samples
            else samples.copyOfRange(start, end)
            val t = decodeChunk(chunk).trim()
            if (t.isNotEmpty()) parts += t
            start = end
        }
        return parts.joinToString(" ")
    }

    private fun decodeChunk(chunk: FloatArray): String =
        synchronized(asrLock) {
            if (closed) {
                ""
            } else {
                val s = asr.createStream()
                try {
                    s.acceptWaveform(chunk, SR)
                    asr.decode(s)
                    asr.getResult(s).text
                } finally {
                    s.release()
                }
            }
        }

    override fun close() {
        closed = true
        worker.cancel()
        segments.close()
        synchronized(asrLock) { asr.release() }
        vad.release()
    }
}