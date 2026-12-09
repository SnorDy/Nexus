
package mkn.snordy.nexus.notifications

import android.content.Intent
import mkn.snordy.nexus.navigation.Screen

object NotificationRouter {

    const val EXTRA_TARGET = "nexus_notification_target"
    const val EXTRA_EVENT_TYPE = "nexus_notification_event_type"

    fun routeFromIntent(intent: Intent?): String? {
        val target = intent?.getStringExtra(EXTRA_TARGET)
        val type = intent?.getStringExtra(EXTRA_EVENT_TYPE)

        return when (target) {
            "notes" -> Screen.Note.route
            "auth" -> Screen.Auth.route
            "main" -> Screen.Main.route

            else -> when (NexusEventType.from(type)) {
                NexusEventType.SYNC_COMPLETED,
                NexusEventType.SYNC_FAILED,
                NexusEventType.TASK_COMPLETED,
                NexusEventType.NEW_DEVICE,
                NexusEventType.FEATURE_UPDATE,
                NexusEventType.GENERAL -> Screen.Main.route
            }
        }
    }
}
