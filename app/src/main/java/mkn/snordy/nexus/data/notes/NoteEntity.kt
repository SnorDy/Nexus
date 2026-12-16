package mkn.snordy.nexus.data.notes

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(defaultValue = "''")
    val syncId: String = UUID.randomUUID().toString(),

    val title: String,

    val content: String,

    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(defaultValue = "0")
    val updatedAt: Long = System.currentTimeMillis(),

    val userId: String? = null,

    @ColumnInfo(defaultValue = "0")
    val isSynced: Boolean = false,

    @ColumnInfo(defaultValue = "0")
    val isDeleted: Boolean = false
)
