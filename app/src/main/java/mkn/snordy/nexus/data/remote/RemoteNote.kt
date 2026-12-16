package mkn.snordy.nexus.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteNote(
    @SerialName("sync_id")
    val syncId: String,

    @SerialName("user_id")
    val userId: String,

    val title: String,

    val content: String,

    @SerialName("created_at")
    val createdAt: Long,

    @SerialName("updated_at")
    val updatedAt: Long,

    @SerialName("is_deleted")
    val isDeleted: Boolean = false
)
