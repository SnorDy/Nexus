package mkn.snordy.nexus

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.google.firebase.messaging.FirebaseMessaging
import mkn.snordy.nexus.navigation.AppNavigation
import mkn.snordy.nexus.notifications.NotificationRouter
import mkn.snordy.nexus.ui.theme.NexusTheme

data class NexusUiState(
    val isStopped: Boolean = false,
    val isLoading: Boolean = false,
    val isListening: Boolean = false,
    val isExecuting: Boolean = false,
    val error: String? = null
)

class MainActivity : ComponentActivity() {
    private var notificationRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        notificationRoute =
            NotificationRouter.routeFromIntent(intent)
        setContent {
            NexusTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(
                        modifier = Modifier.padding(innerPadding),
                        notificationRoute =
                            notificationRoute,
                        onNotificationRouteHandled = {
                            notificationRoute = null
                        })

                    FirebaseMessaging.getInstance().token
                        .addOnCompleteListener { task ->
                            if (!task.isSuccessful) {
                                Log.e("NexusFCM", "Token retrieval failed", task.exception)
                                return@addOnCompleteListener
                            }

                            val token = task.result
                            Log.d("NexusFCM", "FCM Token: $token")
                        }

                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        notificationRoute =
            NotificationRouter.routeFromIntent(intent)
    }
}
