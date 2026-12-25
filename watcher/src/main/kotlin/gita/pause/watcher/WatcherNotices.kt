package gita.pause.watcher

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context

/** The watcher's two notices: the lasting "Protection is on", and "Protection stopped". Both open the app. */
class WatcherNotices(private val context: Context) {

    private val manager = context.getSystemService(NotificationManager::class.java)

    fun protectionOn(): Notification {
        val channel = channel(ON_CHANNEL, R.string.watcher_channel_on, NotificationManager.IMPORTANCE_LOW)
        return notice(channel, R.string.watcher_on_title, R.string.watcher_on_text)
            .setOngoing(true)
            .build()
    }

    fun showProtectionStopped() {
        val channel = channel(STOPPED_CHANNEL, R.string.watcher_channel_stopped, NotificationManager.IMPORTANCE_DEFAULT)
        val notice = notice(channel, R.string.watcher_stopped_title, R.string.watcher_stopped_text)
            .setAutoCancel(true)
            .build()
        manager.notify(STOPPED_ID, notice)
    }

    fun clearProtectionStopped() = manager.cancel(STOPPED_ID)

    /** Creating a channel that already exists only refreshes its name, for example after a change of language. */
    private fun channel(id: String, name: Int, importance: Int): String {
        manager.createNotificationChannel(NotificationChannel(id, context.getString(name), importance))
        return id
    }

    private fun notice(channel: String, title: Int, text: Int) = Notification.Builder(context, channel)
        .setSmallIcon(android.R.drawable.ic_media_pause)
        .setContentTitle(context.getString(title))
        .setContentText(context.getString(text))
        .setContentIntent(openApp())

    private fun openApp(): PendingIntent = PendingIntent.getActivity(
        context,
        0,
        context.packageManager.getLaunchIntentForPackage(context.packageName),
        PendingIntent.FLAG_IMMUTABLE,
    )

    companion object {
        const val ON_ID = 1
        private const val STOPPED_ID = 2
        private const val ON_CHANNEL = "protection_on"
        private const val STOPPED_CHANNEL = "protection_stopped"
    }
}
