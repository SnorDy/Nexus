package mkn.snordy.nexus

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import com.github.csukuangfj.piper.phonemize.piperPhonemizeInitialize
import com.github.csukuangfj.piper.phonemize.piperPhonemizeText
import com.k2fsa.sherpa.onnx.GenerationConfig
import com.k2fsa.sherpa.onnx.OfflineTts
import com.k2fsa.sherpa.onnx.OfflineTtsConfig
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsVitsModelConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class NexusSpeechOutput(context: Context) {

    init {
        piperPhonemizeInitialize(context)
    }

    private val tts = OfflineTts(
        assetManager = context.assets,
        config = OfflineTtsConfig(
            model = OfflineTtsModelConfig(
                vits = OfflineTtsVitsModelConfig(
                    model = "tts/vits-piper-ru_RU-ruslan-medium/ru_RU-ruslan-medium.onnx",
                    tokens = "tts/vits-piper-ru_RU-ruslan-medium/tokens.txt",
                    dataDir = "tts/vits-piper-ru_RU-ruslan-medium/espeak-ng-data"
                ),
                numThreads = 2,
                debug = true,
                provider = "cpu"
            ),
            maxNumSentences = 1
        )
    )
    
    private val voice: String = tts.lang().ifEmpty { "ru" }
    private val ttsLock = Any()

    private val speakMutex = Mutex()

    @Volatile
    private var released = false

    suspend fun speak(text: String) {
        if (text.isBlank() || released) return

        speakMutex.withLock {
            withContext(Dispatchers.IO) {
                fun shouldStop() = released || !isActive

                if (shouldStop()) return@withContext

                val phonemeResult = piperPhonemizeText(text, voice)
                    ?: throw IllegalStateException("Не удалось преобразовать текст в фонемы")

                val phonemeCodepoints = try {
                    Array(phonemeResult.numSentences) { i -> phonemeResult.getPhonemes(i) }
                } finally {
                    phonemeResult.close()
                }

                val generationConfig = GenerationConfig(phonemeCodepoints = phonemeCodepoints)

                val audio = synchronized(ttsLock) {
                    if (released) return@withContext
                    tts.generateWithConfig(text = "", config = generationConfig)
                }

                if (shouldStop()) return@withContext

                if (audio.samples.isEmpty() || audio.sampleRate <= 0) {
                    throw IllegalStateException("TTS вернул пустое аудио")
                }
                Log.d(
                    "Nexus Speech",
                    "sampleRate=${audio.sampleRate}, samples=${audio.samples.size}"
                )

                val pcm = ShortArray(audio.samples.size) { i ->
                    (audio.samples[i].coerceIn(-1f, 1f) * 32767).toInt().toShort()
                }

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(audio.sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(
                        maxOf(
                            4096,
                            pcm.size * 2,
                            AudioTrack.getMinBufferSize(
                                audio.sampleRate,
                                AudioFormat.CHANNEL_OUT_MONO,
                                AudioFormat.ENCODING_PCM_16BIT
                            ).coerceAtLeast(4096)
                        )
                    )
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                try {
                    track.play()

                    var offset = 0
                    while (offset < pcm.size && !shouldStop()) {
                        val toWrite = minOf(WRITE_CHUNK, pcm.size - offset)
                        val written = track.write(pcm, offset, toWrite, AudioTrack.WRITE_BLOCKING)
                        if (written < 0) {
                            throw IllegalStateException("AudioTrack write error: $written")
                        }
                        offset += written
                    }

                    val expectedMs = pcm.size * 1000L / audio.sampleRate
                    val deadline = System.currentTimeMillis() + expectedMs + 1500
                    while (!shouldStop() &&
                        track.playbackHeadPosition < pcm.size &&
                        System.currentTimeMillis() < deadline
                    ) {
                        Thread.sleep(10)
                    }
                } finally {
                    runCatching { track.stop() }
                    track.release()
                }
            }
        }
    }

    fun release() {
        if (released) return
        released = true
        synchronized(ttsLock) { tts.release() }
    }

    private companion object {
        const val WRITE_CHUNK = 4096
    }
}