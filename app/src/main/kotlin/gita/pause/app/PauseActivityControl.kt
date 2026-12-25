package gita.pause.app

import gita.pause.domain.OpeningTimes
import gita.pause.domain.Passes
import gita.pause.domain.PauseControl
import gita.pause.domain.PhoneClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * A pause that was asked for. Not a data class, because every request is a pause of its own, even one for the same
 * app. Android can report that a screen was left when the next pause is already on its way.
 */
class AskedPause(val app: String, val dueSinceMillis: Long)

/** Owns the pause, the passes and the stopwatch. `PauseActivity` only draws what is asked for here. */
class PauseActivityControl(
    private val clock: PhoneClock,
    private val openScreen: () -> Unit,
) : PauseControl {

    private val currentPause = MutableStateFlow<AskedPause?>(null)
    val asked: StateFlow<AskedPause?> = currentPause.asStateFlow()

    private val currentPasses = MutableStateFlow(Passes())
    val passes: StateFlow<Passes> = currentPasses.asStateFlow()

    private val times = MutableStateFlow(OpeningTimes())
    val openingTimes: StateFlow<OpeningTimes> = times.asStateFlow()

    @Volatile
    private var lastDrawn: AskedPause? = null
    private var lastTimedDueSinceMillis: Long? = null

    override val showingFor: String?
        get() = currentPause.value?.takeIf { it === lastDrawn }?.app

    override fun show(app: String, dueSinceMillis: Long) {
        currentPause.value = AskedPause(app, dueSinceMillis)
        openScreen()
    }

    override fun hide() {
        currentPause.value = null
    }

    /**
     * The pause is on the screen. One visit to an app gives one sample, even when the phone is turned or the app
     * jumps back over the pause.
     */
    fun drawn(pause: AskedPause) {
        if (pause !== currentPause.value) return
        lastDrawn = pause
        if (pause.dueSinceMillis == lastTimedDueSinceMillis) return
        lastTimedDueSinceMillis = pause.dueSinceMillis
        times.update { it.plus(clock.wallMillis() - pause.dueSinceMillis) }
    }

    /** The screen that drew this pause was left. A pause asked for since then goes on. */
    fun left(pause: AskedPause) {
        currentPause.compareAndSet(pause, null)
    }

    fun open() {
        val pause = currentPause.value ?: return
        // The pass comes first, so the watcher never sees the app without a pause and without a pass.
        currentPasses.update { it.grant(pause.app, clock.sinceStartMillis(), PASS_MILLIS) }
        hide()
    }

    fun startTimingAgain() {
        times.value = OpeningTimes()
    }

    private companion object {
        const val PASS_MILLIS = 15 * 60_000L
    }
}
