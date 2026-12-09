package mkn.snordy.nexus

import android.app.Application
import mkn.snordy.nexus.notifications.NotificationChannels

class NexusApp : Application() {

    override fun onCreate() {
        super.onCreate()
        NotificationChannels.create(this)
    }
}