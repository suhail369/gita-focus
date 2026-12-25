package gita.pause.domain

sealed interface PauseDecision {
    data class Show(val app: String) : PauseDecision
    data object Hide : PauseDecision
    data object LeaveAlone : PauseDecision
}

/**
 * The one rule of the app: pause whenever a chosen app is in front, it has no valid pass, protection is on and
 * no call is active. It is asked on every tick, so ended passes, ended calls and restarts need no special care.
 */
fun decidePause(situation: PauseSituation): PauseDecision = with(situation) {
    val pauseIsOpen = showingFor != null
    val app = front.app
    when {
        !protectionOn || callActive -> if (pauseIsOpen) PauseDecision.Hide else PauseDecision.LeaveAlone
        app != null && app in chosenApps && !passes.covers(app, nowMillis) -> PauseDecision.Show(app)
        // Another app, perhaps a payment app, came up under the open pause. It must not stay covered.
        app == ownApp && pauseIsOpen && front.behind != showingFor -> PauseDecision.Hide
        else -> PauseDecision.LeaveAlone
    }
}
