package mkn.snordy.nexus.notifications

enum class NexusEventType(
    val channelId: String
) {
    SYNC_COMPLETED(NotificationChannels.GENERAL),
    SYNC_FAILED(NotificationChannels.SYSTEM),
    TASK_COMPLETED(NotificationChannels.GENERAL),
    NEW_DEVICE(NotificationChannels.SYSTEM),
    FEATURE_UPDATE(NotificationChannels.GENERAL),
    GENERAL(NotificationChannels.GENERAL);

    companion object {
        fun from(value: String?): NexusEventType {
            return entries.firstOrNull {
                it.name == value
            } ?: GENERAL
        }
    }
}
data class NexusEvent(
    val id: String,
    val type: NexusEventType,
    val title: String,
    val body: String,
    val target: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
