package mkn.snordy.nexus.notes

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import mkn.snordy.nexus.data.notes.NoteRepository

enum class NoteCreationState {
    IDLE,
    WAITING_FOR_TITLE,
    WAITING_FOR_CONTENT,
    SAVING
}

class NoteCreationSession(
    private val repository: NoteRepository,
    private val scope: CoroutineScope,
    private val speak: (String) -> Unit,
    private val onActiveChanged: (Boolean) -> Unit,
    private val onFinished: (String) -> Unit
) {
    @Volatile
    var state: NoteCreationState = NoteCreationState.IDLE
        private set

    private var title: String = ""

    fun start() {
        synchronized(this) {
            if (state != NoteCreationState.IDLE) return

            state = NoteCreationState.WAITING_FOR_TITLE
            title = ""
        }

        onActiveChanged(true)
        speak("Хорошо. Продиктуйте заголовок заметки.")
    }

    fun acceptSpeech(text: String) {
        val phrase = text.trim()
        if (phrase.isBlank()) return

        val normalized = phrase.lowercase()
            .replace('ё', 'е')
            .trim()
            .removeSuffix(".")

        if (normalized in setOf("отмена", "отмени", "не надо", "закончить")) {
            cancel()
            return
        }

        val action = synchronized(this) {
            when (state) {
                NoteCreationState.WAITING_FOR_TITLE -> {
                    title = phrase
                    state = NoteCreationState.WAITING_FOR_CONTENT
                    "ask_content"
                }

                NoteCreationState.WAITING_FOR_CONTENT -> {
                    state = NoteCreationState.SAVING
                    "save"
                }

                else -> return
            }
        }

        when (action) {
            "ask_content" -> {
                speak("Теперь продиктуйте содержание заметки.")
            }

            "save" -> {
                saveNote(phrase)
            }
        }
    }

    private fun saveNote(content: String) {
        scope.launch {
            try {
                repository.addNote(
                    title = title,
                    content = content
                )

                finish("Заметка сохранена.")

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                finish("Не удалось сохранить заметку.")
            }
        }
    }

    fun cancel() {
        synchronized(this) {
            if (state == NoteCreationState.IDLE ||
                state == NoteCreationState.SAVING
            ) return

            state = NoteCreationState.IDLE
            title = ""
        }

        onActiveChanged(false)
        onFinished("Создание заметки отменено.")
    }

    private fun finish(message: String) {
        synchronized(this) {
            state = NoteCreationState.IDLE
            title = ""
        }

        onActiveChanged(false)
        onFinished(message)
    }
}