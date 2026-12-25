package gita.pause.watcher

import kotlinx.coroutines.flow.StateFlow

interface PhoneState {

    /** True while the screen is on and unlocked. */
    val inUse: StateFlow<Boolean>

    /** True while a call rings or is going on. */
    fun callActive(): Boolean
}
