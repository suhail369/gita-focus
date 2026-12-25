package gita.pause.watcher

import gita.pause.domain.FrontAppState
import gita.pause.domain.PauseDecision
import gita.pause.domain.PauseSituation
import gita.pause.domain.WatcherRecord
import gita.pause.domain.decidePause
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn

/** Looks twice a second which app is in front, and asks for a pause when one is due. */
class WatcherLoop(
    private val source: AppEventSource,
    private val phone: PhoneState,
    private val host: WatcherHost,
    private val ownApp: String,
) {
    private var seen = firstLook()
    private var allowedAtMillis = 0L
    private var signOfLifeAtMillis: Long? = null
    private var unansweredShows = 0

    /** Goes on until it is cancelled. While the screen is off or locked it waits without ticking. */
    suspend fun run() = coroutineScope {
        val record = host.memory.record.stateIn(this)
        while (true) {
            phone.inUse.first { it }
            tick(record.value)
            delay(TICK_MILLIS)
        }
    }

    private suspend fun tick(record: WatcherRecord) {
        if (record.protectionOn) {
            leaveSignOfLife()
            look()
        }
        val situation = situation(record)
        if (record.openBlocked && situation.showingFor != null) host.memory.setOpenBlocked(false)
        when (val decision = decidePause(situation)) {
            is PauseDecision.Show -> show(decision.app)
            PauseDecision.Hide -> host.pauseControl.hide()
            PauseDecision.LeaveAlone -> leaveAlone(situation)
        }
    }

    private suspend fun leaveSignOfLife() {
        val now = host.clock.sinceStartMillis()
        val last = signOfLifeAtMillis
        if (last != null && now - last < SIGN_OF_LIFE_MILLIS) return
        signOfLifeAtMillis = now
        host.memory.markAlive(host.clock.wallMillis())
    }

    private fun look() {
        val now = host.clock.wallMillis()
        if (seen.clockWentBack(now)) {
            seen = firstLook()
            allowedAtMillis = 0
        }
        seen = seen.after(source.read(seen.readFromMillis, now), now, ownApp)
    }

    private fun firstLook(): FrontAppState {
        val now = host.clock.wallMillis()
        return FrontAppState.startingAt(now, phoneStartedAtMillis = now - host.clock.sinceStartMillis())
    }

    private suspend fun show(app: String) {
        val pause = host.pauseControl
        unansweredShows = if (pause.showingFor == null) unansweredShows + 1 else 0
        pause.show(app, dueSinceMillis = maxOf(seen.current.sinceMillis, allowedAtMillis))
        if (unansweredShows == SHOWS_UNTIL_BLOCKED) host.memory.setOpenBlocked(true)
    }

    private fun leaveAlone(situation: PauseSituation) {
        unansweredShows = 0
        val app = situation.front.app ?: return
        // A pass or a call can end long after the app was opened. The pause is only due from then on.
        if (app in situation.chosenApps) allowedAtMillis = host.clock.wallMillis()
        // A pause may still be on its way. It must not open over the app that is in front now.
        if (app != ownApp) host.pauseControl.hide()
    }

    private fun situation(record: WatcherRecord) = PauseSituation(
        front = seen.current,
        showingFor = host.pauseControl.showingFor,
        ownApp = ownApp,
        chosenApps = setOfNotNull(record.chosenApp),
        passes = host.passes.value,
        protectionOn = record.protectionOn,
        callActive = phone.callActive(),
        nowMillis = host.clock.sinceStartMillis(),
    )

    private companion object {
        const val TICK_MILLIS = 500L
        const val SIGN_OF_LIFE_MILLIS = 60_000L

        /** Two seconds of asking in vain. A slow phone needs less than that to open a screen. */
        const val SHOWS_UNTIL_BLOCKED = 4
    }
}
