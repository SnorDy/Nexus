package mkn.snordy.nexus.notifications

import android.Manifest
import android.util.Log
import androidx.annotation.RequiresPermission
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class NexusMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("NexusFCM", "New FCM token: $token")

        // Позже здесь будем отправлять токен на backend,
        // чтобы привязать устройство к аккаунту пользователя.
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        Log.d("NexusFCM", "Message received: ${message.data}")
        val data = message.data
        val event = NexusEvent(
            id = data["id"] ?: System.currentTimeMillis().toString(),
            type = NexusEventType.from(data["type"]),
            title = data["title"] ?: "Nexus",
            body = data["body"] ?: "Новое событие",
            target = data["target"],
            createdAt = data["createdAt"]?.toLongOrNull()
                ?: System.currentTimeMillis()
        )

        NexusNotificationManager.show(
            context = this,
            event = event,
        )
    }
}