package gita.pause.app

import gita.pause.domain.OpeningTimes
import gita.pause.domain.Passes
import gita.pause.domain.PauseControl
import gita.pause.domain.PhoneClock
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update

/**
 * A pause that was asked for. Not a data class, because every request is a pause of its own, even one for the same
 * app. Android can report that a screen was left when the next pause is already on its way.
 */
class AskedPause(val app: String, val dueSinceMillis: Long, val reading: ReadingRun) {

    /** The question covers the pause for a moment. That is not leaving the pause. */
    @Volatile
    var openQuestion: OpenQuestion? = null
}

/** Owns the pause, its quiet, the passes and the stopwatch. `PauseActivity` only draws what is asked for here. */
class PauseActivityControl(
    private val clock: PhoneClock,
    private val otherSound: OtherSound,
    private val newReading: suspend () -> ReadingRun,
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

    /** The watcher and the screen can end a pause at the same moment. The lock keeps the quiet from outliving it. */
    private val quietLock = Any()
    private var isQuiet = false

    override val showingFor: String?
        get() = currentPause.value?.takeIf { it === lastDrawn }?.app

    override suspend fun show(app: String, dueSinceMillis: Long) {
        val pause = AskedPause(app, dueSinceMillis, newReading())
        currentPause.getAndUpdate { pause }?.reading?.end()
        val wasPlaying = otherSound.isPlaying
        // A video that still plays when it is covered goes on in a small window over the pause.
        if (startQuiet(pause) && wasPlaying) delay(TIME_TO_STOP_MILLIS)
        if (currentPause.value === pause) openScreen()
    }

    override fun hide() {
        currentPause.getAndUpdate { null }?.let(::end)
    }

    /**
     * The pause is on the screen. One visit to an app gives one sample, even when the phone is turned or the app
     * jumps back over the pause.
     */
    fun drawn(pause: AskedPause) {
        if (pause !== currentPause.value) return
        lastDrawn = pause
        pause.reading.seen()
        if (pause.dueSinceMillis == lastTimedDueSinceMillis) return
        lastTimedDueSinceMillis = pause.dueSinceMillis
        times.update { it.plus(clock.wallMillis() - pause.dueSinceMillis) }
    }

    /** The screen of this pause was left. One that never came to the front cannot be left, and a newer pause goes on. */
    fun left(pause: AskedPause) {
        if (pause === lastDrawn && currentPause.compareAndSet(pause, null)) end(pause)
    }

    private fun end(pause: AskedPause) {
        pause.reading.end()
        // What was heard goes with it.
        lastDrawn = null
        endQuiet(pause)
    }

    /** The user turns away from the chosen app. Its video must not start again behind them. Call this before the end. */
    fun walkingAway() {
        synchronized(quietLock) {
            if (showingFor == null) return
            isQuiet = false
            otherSound.stayStopped()
        }
    }

    /** The way out to the chosen app, once the verse is read. */
    fun open() {
        val pause = currentPause.value ?: return
        if (!pause.reading.now.value.isDone) return
        // The pass comes first, so the watcher never sees the app without a pause and without a pass.
        currentPasses.update { it.grant(pause.app, clock.sinceStartMillis(), PASS_MILLIS) }
        hide()
    }

    fun startTimingAgain() {
        times.value = OpeningTimes()
    }

    /** Asks once for each pause. When the phone blocks our screen, the user can still press play and go on. */
    private fun startQuiet(pause: AskedPause): Boolean {
        synchronized(quietLock) {
            if (isQuiet || pause !== currentPause.value) return false
            isQuiet = true
            otherSound.quiet()
            return true
        }
    }

    private fun endQuiet(pause: AskedPause) {
        synchronized(quietLock) {
            if (!isQuiet) return
            isQuiet = false
            // Who leaves during the microphone question walks away, and Android gives no other sign of it.
            if (pause.openQuestion != null) otherSound.stayStopped() else otherSound.goOn()
        }
    }

    companion object {
        const val PASS_MINUTES = 15
        private const val PASS_MILLIS = PASS_MINUTES * 60_000L

        /** YouTube stopped 17 ms after it was asked on a Galaxy M32. The rest is room for slower phones and apps. */
        private const val TIME_TO_STOP_MILLIS = 150L
    }
}
