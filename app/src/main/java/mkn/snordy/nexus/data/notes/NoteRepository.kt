package mkn.snordy.nexus.data.notes

import kotlinx.coroutines.flow.Flow
import mkn.snordy.nexus.data.remote.NoteRemoteRepository
import mkn.snordy.nexus.data.remote.RemoteNote

class NoteRepository(
    private val noteDao: NoteDao
) {

    fun getAllNotes(): Flow<List<NoteEntity>> {
        return noteDao.getAllNotes()
    }

    suspend fun addNote(title: String, content: String) {
        if (title.isBlank() && content.isBlank()) return

        val now = System.currentTimeMillis()

        val note = NoteEntity(
            title = title.trim(),
            content = content.trim(),
            createdAt = now,
            updatedAt = now,
            isSynced = false
        )

        noteDao.insertNote(note)
    }

    suspend fun deleteNote(note: NoteEntity) {
        noteDao.softDeleteNote(
            noteId = note.id,
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun deleteNoteById(noteId: Int) {
        noteDao.softDeleteNote(
            noteId = noteId,
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun deleteAllNotes() {
        noteDao.deleteAllNotes()
    }

    suspend fun getUnsyncedNotes(): List<NoteEntity> {
        return noteDao.getUnsyncedNotes()
    }

    suspend fun getUnsyncedDeletedNotes(): List<NoteEntity> {
        return noteDao.getUnsyncedDeletedNotes()
    }

    suspend fun saveCloudNotes(notes: List<NoteEntity>) {
        noteDao.insertNotes(notes)
    }

    suspend fun markAsSynced(syncId: String) {
        noteDao.markAsSynced(syncId)
    }

    suspend fun assignUser(syncId: String, userId: String) {
        noteDao.assignUser(syncId, userId)
    }


    suspend fun syncLocalNotes(
        userId: String,
        remoteRepository: NoteRemoteRepository
    ) {
        val unsyncedNotes = getUnsyncedNotes()

        for (note in unsyncedNotes) {
            val remoteNote = RemoteNote(
                syncId = note.syncId,
                userId = userId,
                title = note.title,
                content = note.content,
                createdAt = note.createdAt,
                updatedAt = note.updatedAt,
                isDeleted = note.isDeleted
            )

            remoteRepository.uploadNote(remoteNote)
            assignUser(note.syncId, userId)
            markAsSynced(note.syncId)
        }
        downloadCloudNotes(userId, remoteRepository)
    }


    suspend fun downloadCloudNotes(
        userId: String,
        remoteRepository: NoteRemoteRepository
    ) {
        val cloudNotes = remoteRepository.getNotes(userId)

        for (cloudNote in cloudNotes) {

            val localNote = noteDao.getNoteBySyncId(cloudNote.syncId)

            if (localNote == null) {
                noteDao.insertNote(
                    NoteEntity(
                        syncId = cloudNote.syncId,
                        title = cloudNote.title,
                        content = cloudNote.content,
                        createdAt = cloudNote.createdAt,
                        updatedAt = cloudNote.updatedAt,
                        userId = userId,
                        isSynced = true,
                        isDeleted = cloudNote.isDeleted
                    )
                )
            } else if (cloudNote.updatedAt > localNote.updatedAt) {
                noteDao.insertNote(
                    localNote.copy(
                        title = cloudNote.title,
                        content = cloudNote.content,
                        updatedAt = cloudNote.updatedAt,
                        userId = userId,
                        isSynced = true,
                        isDeleted = cloudNote.isDeleted
                    )
                )
            }
        }
    }


}
