package mkn.snordy.nexus.viewModel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class NoteViewModel : ViewModel() {

    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    val notes = _notes.asStateFlow()

    fun addNote(title: String, content: String) {
        if (title.isBlank() && content.isBlank()) return
        val newNote = Note(title, content)
        _notes.value += newNote
    }
}