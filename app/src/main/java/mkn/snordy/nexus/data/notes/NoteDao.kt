package mkn.snordy.nexus.data.notes

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    @Query("SELECT * FROM notes WHERE isDeleted = 0 ORDER BY createdAt DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotes(notes: List<NoteEntity>)

    @Delete
    suspend fun deleteNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :noteId")
    suspend fun deleteNoteById(noteId: Int)

    @Query("DELETE FROM notes")
    suspend fun deleteAllNotes()

    @Query("SELECT * FROM notes WHERE isSynced = 0")
    suspend fun getUnsyncedNotes(): List<NoteEntity>

    @Query("SELECT * FROM notes WHERE syncId = :syncId LIMIT 1")
    suspend fun getNoteBySyncId(syncId: String): NoteEntity?

    @Query("UPDATE notes SET isSynced = 1 WHERE syncId = :syncId")
    suspend fun markAsSynced(syncId: String)

    @Query("UPDATE notes SET userId = :userId WHERE syncId = :syncId")
    suspend fun assignUser(syncId: String, userId: String)

    @Query("UPDATE notes SET isDeleted = 1, isSynced = 0, updatedAt = :updatedAt WHERE id = :noteId")
    suspend fun softDeleteNote(noteId: Int, updatedAt: Long)

    @Query("SELECT * FROM notes WHERE isDeleted = 1 AND isSynced = 0")
    suspend fun getUnsyncedDeletedNotes(): List<NoteEntity>
}
