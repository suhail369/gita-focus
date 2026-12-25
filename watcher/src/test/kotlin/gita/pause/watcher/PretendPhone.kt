package gita.pause.watcher

import gita.pause.domain.AppEvent
import gita.pause.domain.Passes
import gita.pause.domain.PauseControl
import gita.pause.domain.PhoneClock
import gita.pause.domain.WatcherMemory
import gita.pause.domain.WatcherRecord
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.TestCoroutineScheduler

/** A phone that runs on pretend time. It writes down everything the watcher asks of it. */
@OptIn(ExperimentalCoroutinesApi::class)
internal class PretendPhone(private val time: TestCoroutineScheduler) :
    AppEventSource, PhoneState, WatcherHost, WatcherMemory, PauseControl, PhoneClock {

    data class Shown(val app: String, val dueSinceMillis: Long, val atMillis: Long)

    var reads = 0
    val shown = mutableListOf<Shown>()
    val hiddenAt = mutableListOf<Long>()
    val aliveAt = mutableListOf<Long>()
    val blockedAfterShows = mutableListOf<Int>()

    /** False imitates a phone that refuses to open the pause, or is still busy opening it. */
    var letsPauseOpen = true

    /** The app of a pause that was asked for and has not opened. */
    var onItsWay: String? = null
        private set

    private var events = listOf<AppEvent>()
    private var clockMovedBy = 0L

    fun resume(app: String) {
        events += AppEvent(app, "screen", AppEvent.Kind.Resumed, wallMillis())
    }

    /** Android moves its past events along with the clock, so the pretend phone does too. */
    fun moveClock(byMillis: Long) {
        clockMovedBy += byMillis
        events = events.map { it.copy(atMillis = it.atMillis + byMillis) }
    }

    override fun read(fromMillis: Long, toMillis: Long): List<AppEvent> {
        reads++
        return events.filter { it.atMillis in fromMillis until toMillis }
    }

    override val inUse = MutableStateFlow(true)
    var inCall = false
    override fun callActive() = inCall

    override val memory = this
    override val pauseControl = this
    override val clock = this
    override val passes = MutableStateFlow(Passes())

    override fun wallMillis() = time.currentTime + clockMovedBy
    override fun sinceStartMillis() = time.currentTime

    override var showingFor: String? = null
        private set

    override suspend fun show(app: String, dueSinceMillis: Long) {
        shown += Shown(app, dueSinceMillis, wallMillis())
        if (letsPauseOpen) {
            showingFor = app
            resume(OURS)
        } else {
            onItsWay = app
        }
    }

    override fun hide() {
        hiddenAt += wallMillis()
        showingFor = null
        onItsWay = null
    }

    override val record = MutableStateFlow(WatcherRecord(protectionOn = true, chosenApp = CHOSEN))

    override suspend fun setProtection(on: Boolean) = record.update { it.copy(protectionOn = on) }
    override suspend fun setChosenApp(app: String) = record.update { it.copy(chosenApp = app) }
    override suspend fun markStopped() = record.update { it.copy(timesStopped = it.timesStopped + 1) }

    override suspend fun markAlive(atMillis: Long) {
        aliveAt += atMillis
    }

    override suspend fun setOpenBlocked(blocked: Boolean) {
        if (blocked) blockedAfterShows += shown.size
        record.update { it.copy(openBlocked = blocked) }
    }

    companion object {
        const val CHOSEN = "chosen.app"
        const val PAYMENT = "payment.app"
        const val OURS = "our.app"
    }
}
