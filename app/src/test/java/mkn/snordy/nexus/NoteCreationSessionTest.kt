package mkn.snordy.nexus

import NoteCreationSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import mkn.snordy.nexus.data.notes.NoteDao
import mkn.snordy.nexus.data.notes.NoteEntity
import mkn.snordy.nexus.data.notes.NoteRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteCreationSessionTest {

    private class FakeNoteDao : NoteDao {
        val notes = mutableListOf<NoteEntity>()
        var shouldFail = false

        override fun getAllNotes(): Flow<List<NoteEntity>> {
            return flowOf(notes)
        }

        override suspend fun insertNote(note: NoteEntity) {
            if (shouldFail) {
                throw IllegalStateException("Database error")
            }
            notes.add(note)
        }

        override suspend fun insertNotes(notes: List<NoteEntity>) {
            this.notes.addAll(notes)
        }

        override suspend fun deleteNote(note: NoteEntity) {
            notes.remove(note)
        }

        override suspend fun deleteNoteById(noteId: Int) {
            notes.removeAll { it.id == noteId }
        }

        override suspend fun deleteAllNotes() {
            notes.clear()
        }

        override suspend fun getUnsyncedNotes(): List<NoteEntity> {
            return notes.filter { !it.isSynced }
        }

        override suspend fun getNoteBySyncId(syncId: String): NoteEntity? {
            return notes.find { it.syncId == syncId }
        }

        override suspend fun markAsSynced(syncId: String) {}

        override suspend fun assignUser(syncId: String, userId: String) {}

        override suspend fun softDeleteNote(noteId: Int, updatedAt: Long) {}

        override suspend fun getUnsyncedDeletedNotes(): List<NoteEntity> {
            return emptyList()
        }
    }

    @Test
    fun startsNoteCreation() = runBlocking {
        val dao = FakeNoteDao()
        val spoken = mutableListOf<String>()
        val activeChanges = mutableListOf<Boolean>()

        val session = NoteCreationSession(
            repository = NoteRepository(dao),
            scope = CoroutineScope(Dispatchers.Unconfined),
            speak = { spoken.add(it) },
            onActiveChanged = { activeChanges.add(it) },
            onFinished = {}
        )

        session.start()

        assertEquals(NoteCreationState.WAITING_FOR_TITLE, session.state)
        assertEquals(
            listOf("Хорошо. Продиктуйте заголовок заметки."),
            spoken
        )
        assertEquals(listOf(true), activeChanges)
    }

    @Test
    fun acceptsTitleAndAsksForContent() = runBlocking {
        val dao = FakeNoteDao()
        val spoken = mutableListOf<String>()

        val session = NoteCreationSession(
            repository = NoteRepository(dao),
            scope = CoroutineScope(Dispatchers.Unconfined),
            speak = { spoken.add(it) },
            onActiveChanged = {},
            onFinished = {}
        )

        session.start()
        session.acceptSpeech("Моя заметка")

        assertEquals(NoteCreationState.WAITING_FOR_CONTENT, session.state)
        assertEquals(
            "Теперь продиктуйте содержание заметки.",
            spoken.last()
        )
        assertTrue(dao.notes.isEmpty())
    }

    @Test
    fun savesNoteAfterReceivingContent() = runBlocking {
        val dao = FakeNoteDao()
        val activeChanges = mutableListOf<Boolean>()
        val finishedMessages = mutableListOf<String>()

        val session = NoteCreationSession(
            repository = NoteRepository(dao),
            scope = CoroutineScope(Dispatchers.Unconfined),
            speak = {},
            onActiveChanged = { activeChanges.add(it) },
            onFinished = { finishedMessages.add(it) }
        )

        session.start()
        session.acceptSpeech("Покупки")
        session.acceptSpeech("Купить молоко и хлеб")

        yield()

        assertEquals(1, dao.notes.size)
        assertEquals("Покупки", dao.notes[0].title)
        assertEquals("Купить молоко и хлеб", dao.notes[0].content)

        assertEquals(NoteCreationState.IDLE, session.state)
        assertEquals(listOf(true, false), activeChanges)
        assertEquals("Заметка сохранена.", finishedMessages.last())
    }

    @Test
    fun cancelsNoteCreation() = runBlocking {
        val dao = FakeNoteDao()
        val activeChanges = mutableListOf<Boolean>()
        val finishedMessages = mutableListOf<String>()

        val session = NoteCreationSession(
            repository = NoteRepository(dao),
            scope = CoroutineScope(Dispatchers.Unconfined),
            speak = {},
            onActiveChanged = { activeChanges.add(it) },
            onFinished = { finishedMessages.add(it) }
        )

        session.start()
        session.acceptSpeech("Покупки")
        session.acceptSpeech("Отмена")

        assertEquals(NoteCreationState.IDLE, session.state)
        assertTrue(dao.notes.isEmpty())
        assertEquals(listOf(true, false), activeChanges)
        assertEquals(
            "Создание заметки отменено.",
            finishedMessages.last()
        )
    }

    @Test
    fun handlesSavingError() = runBlocking {
        val dao = FakeNoteDao()
        dao.shouldFail = true

        val finishedMessages = mutableListOf<String>()

        val session = NoteCreationSession(
            repository = NoteRepository(dao),
            scope = CoroutineScope(Dispatchers.Unconfined),
            speak = {},
            onActiveChanged = {},
            onFinished = { finishedMessages.add(it) }
        )

        session.start()
        session.acceptSpeech("Покупки")
        session.acceptSpeech("Купить хлеб")

        yield()

        assertTrue(dao.notes.isEmpty())
        assertEquals(NoteCreationState.IDLE, session.state)
        assertEquals(
            "Не удалось сохранить заметку.",
            finishedMessages.last()
        )
    }

    @Test
    fun ignoresEmptySpeech() = runBlocking {
        val session = NoteCreationSession(
            repository = NoteRepository(FakeNoteDao()),
            scope = CoroutineScope(Dispatchers.Unconfined),
            speak = {},
            onActiveChanged = {},
            onFinished = {}
        )

        session.start()
        session.acceptSpeech("   ")

        assertEquals(NoteCreationState.WAITING_FOR_TITLE, session.state)
    }

    @Test
    fun ignoresRepeatedStart() = runBlocking {
        val spoken = mutableListOf<String>()

        val session = NoteCreationSession(
            repository = NoteRepository(FakeNoteDao()),
            scope = CoroutineScope(Dispatchers.Unconfined),
            speak = { spoken.add(it) },
            onActiveChanged = {},
            onFinished = {}
        )

        session.start()
        session.start()

        assertEquals(NoteCreationState.WAITING_FOR_TITLE, session.state)
        assertEquals(1, spoken.size)
    }
}
