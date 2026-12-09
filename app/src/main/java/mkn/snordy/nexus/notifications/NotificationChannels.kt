package mkn.snordy.nexus.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

object NotificationChannels {

    const val GENERAL = "general_channel"
    const val SYSTEM = "system_channel"

    fun create(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val generalChannel = NotificationChannel(
            GENERAL,
            "События Nexus",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Уведомления о событиях и работе Nexus"
        }

        val systemChannel = NotificationChannel(
            SYSTEM,
            "Системные сообщения",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Ошибки, изменения настроек и системные события"
        }

        val manager = context.getSystemService(
            NotificationManager::class.java
        )

        manager.createNotificationChannels(
            listOf(generalChannel, systemChannel)
        )
    }
}