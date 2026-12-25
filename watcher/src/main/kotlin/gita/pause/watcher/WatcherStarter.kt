package gita.pause.watcher

import android.content.Context
import android.content.Intent
import kotlinx.coroutines.flow.first

/** Starts the watcher. When Android refuses, the user gets a notice instead of a crash. */
class WatcherStarter(private val context: Context, private val host: WatcherHost) {

    private val notices = WatcherNotices(context)

    suspend fun start() {
        try {
            context.startForegroundService(Intent(context, WatcherService::class.java))
        } catch (_: IllegalStateException) {
            // Android 12 and later refuse this while the app is closed.
            reportStopped()
        }
    }

    /** For the moment the user opens the app, which is when a watcher that the phone stopped is found out. */
    suspend fun startFromScreen() {
        val phoneStartedAt = host.clock.wallMillis() - host.clock.sinceStartMillis()
        val record = host.memory.record.first()
        if (record.wasStoppedByPhone(phoneStartedAt, watcherRunning = WatcherService.running.value)) {
            host.memory.markStopped()
        }
        start()
    }

    suspend fun reportStopped() {
        host.memory.markStopped()
        notices.showProtectionStopped()
    }
}
