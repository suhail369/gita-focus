package gita.pause.watcher

import gita.pause.domain.AppEvent

interface AppEventSource {

    /** Every screen change from `fromMillis` up to `toMillis`. An empty list means no news, never an error. */
    fun read(fromMillis: Long, toMillis: Long): List<AppEvent>
}
