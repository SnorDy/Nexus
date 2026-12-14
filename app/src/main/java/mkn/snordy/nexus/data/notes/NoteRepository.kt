package mkn.snordy.nexus.data.notes

import kotlinx.coroutines.flow.Flow

class NoteRepository(
    private val noteDao: NoteDao
) {

    fun getAllNotes(): Flow<List<NoteEntity>> {
        return noteDao.getAllNotes()
    }

    suspend fun addNote(title: String, content: String) {
        if (title.isBlank() && content.isBlank()) return

        val note = NoteEntity(
            title = title.trim(),
            content = content.trim()
        )

        noteDao.insertNote(note)
    }

    suspend fun deleteNote(note: NoteEntity) {
        noteDao.deleteNote(note)
    }

    suspend fun deleteNoteById(noteId: Int) {
        noteDao.deleteNoteById(noteId)
    }

    suspend fun deleteAllNotes() {
        noteDao.deleteAllNotes()
    }
}