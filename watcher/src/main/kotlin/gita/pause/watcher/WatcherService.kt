package gita.pause.watcher

import android.app.Service
import android.app.usage.UsageStatsManager
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Keeps the watcher alive while protection is on, with a lasting notice that says so. */
class WatcherService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val host get() = application as WatcherHost
    private lateinit var notices: WatcherNotices
    private lateinit var phone: AndroidPhoneState
    private var watching: Job? = null
    private var ending: Job? = null

    override fun onCreate() {
        super.onCreate()
        notices = WatcherNotices(this)
        phone = AndroidPhoneState(this).also { it.start() }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!enterForeground()) {
            scope.launch {
                WatcherStarter(this@WatcherService, host).reportStopped()
                stopSelf()
            }
            return START_NOT_STICKY
        }
        notices.clearProtectionStopped()
        watching = watching ?: scope.launch { watch() }
        ending?.cancel()
        ending = scope.launch { endWithProtection(startId) }
        return START_STICKY
    }

    override fun onDestroy() {
        isRunning.value = false
        phone.stop()
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    /** False when Android refuses, which it does when it brings a stopped watcher back while the app is closed. */
    private fun enterForeground(): Boolean =
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    WatcherNotices.ON_ID,
                    notices.protectionOn(),
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
                )
            } else {
                startForeground(WatcherNotices.ON_ID, notices.protectionOn())
            }
            isRunning.value = true
            true
        } catch (_: IllegalStateException) {
            false
        }

    private suspend fun watch() {
        val reader = UsageEventReader(getSystemService(UsageStatsManager::class.java))
        WatcherLoop(source = reader, phone = phone, host = host, ownApp = packageName).run()
    }

    private suspend fun endWithProtection(startId: Int) {
        host.memory.record.first { !it.protectionOn }
        host.pauseControl.hide()
        // Naming the start keeps the service alive if protection was switched back on in the meantime.
        stopSelf(startId)
    }

    companion object {
        private val isRunning = MutableStateFlow(false)

        /** True while the watcher is at work in this run of the app. */
        val running: StateFlow<Boolean> = isRunning.asStateFlow()
    }
}
