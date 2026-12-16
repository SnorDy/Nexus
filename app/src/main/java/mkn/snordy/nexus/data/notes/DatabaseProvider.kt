package mkn.snordy.nexus.data.notes

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseProvider {

    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {

            db.execSQL(
                "ALTER TABLE notes ADD COLUMN syncId TEXT NOT NULL DEFAULT ''"
            )

            db.execSQL(
                """
                UPDATE notes
                SET syncId =
                    lower(hex(randomblob(4))) || '-' ||
                    lower(hex(randomblob(2))) || '-' ||
                    lower(hex(randomblob(2))) || '-' ||
                    lower(hex(randomblob(2))) || '-' ||
                    lower(hex(randomblob(6)))
                """.trimIndent()
            )

            db.execSQL(
                "ALTER TABLE notes ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0"
            )

            db.execSQL(
                "UPDATE notes SET updatedAt = createdAt"
            )

            db.execSQL(
                "ALTER TABLE notes ADD COLUMN userId TEXT DEFAULT NULL"
            )

            db.execSQL(
                "ALTER TABLE notes ADD COLUMN isSynced INTEGER NOT NULL DEFAULT 0"
            )
        }
    }

    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE notes ADD COLUMN isDeleted INTEGER NOT NULL DEFAULT 0"
            )
        }
    }

    @Volatile
    private var INSTANCE: NexusDatabase? = null

    fun getDatabase(context: Context): NexusDatabase {
        return INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                NexusDatabase::class.java,
                "nexus_database"
            ).addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .build()
                .also {
                    INSTANCE = it
                }
        }
    }
}