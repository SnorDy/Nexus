package mkn.snordy.nexus.notifications

import android.Manifest
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import mkn.snordy.nexus.data.notes.NoteSyncWorker
import mkn.snordy.nexus.data.remote.DeviceRegistration
import mkn.snordy.nexus.data.remote.SupabaseClientProvider

class NexusMessagingService : FirebaseMessagingService() {

    private val serviceScope =
        CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)

        Log.d("NexusFCM", "New token: $token")

        serviceScope.launch {
            try {
                val supabase = SupabaseClientProvider.client

                val userId = supabase.auth.currentSessionOrNull()
                    ?.user
                    ?.id

                if (userId != null) {
                    DeviceRegistration(supabase).register(
                        userId = userId,
                        token = token
                    )

                    Log.d("NexusFCM", "Device token updated in Supabase")
                } else {
                    Log.d(
                        "NexusFCM",
                        "No authenticated user, token will be registered later"
                    )
                }

            } catch (e: Exception) {
                Log.e("NexusFCM", "Failed to update device token", e)
            }
        }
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

        if (event.type == NexusEventType.NOTES_CHANGED) {
            startNoteSync()
            return
        }

        NexusNotificationManager.show(
            context = this,
            event = event
        )
    }

    private fun startNoteSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncRequest = OneTimeWorkRequestBuilder<NoteSyncWorker>()
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(applicationContext)
            .enqueueUniqueWork(
                "notes_sync",
                ExistingWorkPolicy.KEEP,
                syncRequest
            )

        Log.d("NexusFCM", "Note synchronization scheduled")
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}
