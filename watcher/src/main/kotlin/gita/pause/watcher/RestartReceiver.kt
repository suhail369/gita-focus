package gita.pause.watcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Brings the watcher back after a phone restart and after an app update, two moments when Android allows it. */
class RestartReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val host = context.applicationContext as WatcherHost
        val work = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                if (host.memory.record.first().protectionOn) WatcherStarter(context, host).start()
            } finally {
                work.finish()
            }
        }
    }
}
