package mkn.snordy.nexus.data.remote

import android.os.Build
import com.google.firebase.messaging.FirebaseMessaging
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
private data class UserDevice(
    @SerialName("user_id")
    val userId: String,

    @SerialName("fcm_token")
    val fcmToken: String,

    @SerialName("device_name")
    val deviceName: String,

    @SerialName("updated_at")
    val updatedAt: String
)

class DeviceRegistration(
    private val supabase: SupabaseClient
) {
    suspend fun register(userId: String) {
        val token = FirebaseMessaging.getInstance().token.await()
        register(userId, token)
    }

    suspend fun register(userId: String, token: String) {
        val deviceName = "${Build.MANUFACTURER} ${Build.MODEL}"

        val device = UserDevice(
            userId = userId,
            fcmToken = token,
            deviceName = deviceName,
            updatedAt = Instant.now().toString()
        )

        supabase.from("user_devices").upsert(device) {
            onConflict = "fcm_token"
        }
    }

    suspend fun unregister(userId: String) {
        val token = FirebaseMessaging.getInstance().token.await()

        supabase.from("user_devices").delete {
            filter {
                eq("user_id", userId)
                eq("fcm_token", token)
            }
        }
    }
}