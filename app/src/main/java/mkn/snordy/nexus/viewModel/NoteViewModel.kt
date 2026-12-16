package mkn.snordy.nexus.viewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import mkn.snordy.nexus.data.notes.NoteEntity
import mkn.snordy.nexus.data.notes.NoteRepository
import mkn.snordy.nexus.data.remote.NoteRemoteRepository
import mkn.snordy.nexus.data.remote.SupabaseClientProvider
import io.github.jan.supabase.auth.auth

class NoteViewModel(
    private val repository: NoteRepository
) : ViewModel() {

    private val supabase = SupabaseClientProvider.client
    private val remoteRepository = NoteRemoteRepository(supabase)

    val notes: StateFlow<List<NoteEntity>> =
        repository.getAllNotes()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    fun addNote(title: String, content: String) {
        viewModelScope.launch {
            repository.addNote(title, content)
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            try {
                repository.deleteNote(note)
                syncAndNotify()
            } catch (e: Exception) {
                Log.e("NexusSync", "Ошибка удаления или синхронизации заметки", e)
            }
        }
    }

    fun deleteNoteById(noteId: Int) {
        viewModelScope.launch {
            try {
                repository.deleteNoteById(noteId)
                syncAndNotify()
            } catch (e: Exception) {
                Log.e("NexusSync", "Ошибка удаления или синхронизации заметки", e)
            }
        }
    }

    private suspend fun syncAndNotify() {
        val userId = supabase.auth.currentSessionOrNull()
            ?.user
            ?.id

        if (userId == null) {
            Log.d("NexusSync", "Пользователь не авторизован. Синхронизация отложена.")
            return
        }

        repository.syncLocalNotes(userId, remoteRepository)

        remoteRepository.notifyNotesChanged()

        Log.d("NexusSync", "Заметки синхронизированы, событие отправлено")
    }
}
