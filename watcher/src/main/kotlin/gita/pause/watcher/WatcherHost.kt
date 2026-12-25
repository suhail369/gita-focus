package gita.pause.watcher

import gita.pause.domain.Passes
import gita.pause.domain.PauseControl
import gita.pause.domain.PhoneClock
import gita.pause.domain.WatcherMemory
import kotlinx.coroutines.flow.StateFlow

/** What the watcher needs from the app around it. The app's `Application` provides it. */
interface WatcherHost {
    val memory: WatcherMemory
    val pauseControl: PauseControl
    val passes: StateFlow<Passes>
    val clock: PhoneClock
}
