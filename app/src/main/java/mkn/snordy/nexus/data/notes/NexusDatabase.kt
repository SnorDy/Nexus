package mkn.snordy.nexus.data.notes

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [NoteEntity::class],
    version = 3,
    exportSchema = false
)
abstract class NexusDatabase : RoomDatabase() {

    abstract fun noteDao(): NoteDao
}