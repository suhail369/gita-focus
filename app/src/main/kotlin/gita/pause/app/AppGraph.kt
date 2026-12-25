package gita.pause.app

import android.content.Context
import android.os.SystemClock
import gita.pause.data.WatcherSettings
import gita.pause.domain.PhoneClock
import gita.pause.domain.WatcherMemory
import gita.pause.watcher.WatcherHost
import gita.pause.watcher.WatcherStarter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Builds each part of the app once and connects them. Only this file knows every module. */
class AppGraph(context: Context, host: WatcherHost) {

    /** For work that must be finished even when the screen that started it is gone. */
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val clock: PhoneClock = AndroidClock
    val memory: WatcherMemory = WatcherSettings.on(context)
    val pauseControl = PauseActivityControl(clock, PhoneOtherSound(context)) {
        context.startActivity(PauseActivity.intent(context))
    }
    val watcher = WatcherStarter(context, host)

    private object AndroidClock : PhoneClock {
        override fun wallMillis(): Long = System.currentTimeMillis()
        override fun sinceStartMillis(): Long = SystemClock.elapsedRealtime()
    }
}
