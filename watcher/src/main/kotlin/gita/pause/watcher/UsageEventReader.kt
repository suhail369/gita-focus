package gita.pause.watcher

import android.annotation.SuppressLint
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import gita.pause.domain.AppEvent

/** Reads Android's own list of screen changes. Without usage access the list is simply empty. */
class UsageEventReader(private val usage: UsageStatsManager) : AppEventSource {

    override fun read(fromMillis: Long, toMillis: Long): List<AppEvent> {
        // Android answers with nothing at all while the phone is locked.
        val events: UsageEvents = usage.queryEvents(fromMillis, toMillis) ?: return emptyList()
        val event = UsageEvents.Event()
        return buildList {
            while (events.getNextEvent(event)) {
                val kind = kindOf(event) ?: continue
                add(AppEvent(event.packageName, event.className, kind, event.timeStamp))
            }
        }
    }

    // Before Android 10 the same two numbers had other names, so they are safe on every version.
    @SuppressLint("InlinedApi")
    private fun kindOf(event: UsageEvents.Event): AppEvent.Kind? = when (event.eventType) {
        UsageEvents.Event.ACTIVITY_RESUMED -> AppEvent.Kind.Resumed
        UsageEvents.Event.ACTIVITY_PAUSED -> AppEvent.Kind.Paused
        else -> null
    }
}
