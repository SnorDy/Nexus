package mkn.snordy.nexus.data.notes

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    @Volatile
    private var INSTANCE: NexusDatabase? = null

    fun getDatabase(context: Context): NexusDatabase {
        return INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                NexusDatabase::class.java,
                "nexus_database"
            ).build().also {
                INSTANCE = it
            }
        }
    }
}