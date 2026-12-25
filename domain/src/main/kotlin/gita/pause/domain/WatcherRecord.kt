package gita.pause.domain

/** What the app still knows about the watcher after Android has stopped it. */
data class WatcherRecord(
    val protectionOn: Boolean = false,
    val chosenApp: String? = null,
    val lastAliveAtMillis: Long = 0,
    val timesStopped: Int = 0,
    val timesOpenBlocked: Int = 0,
) {
    /** The watcher ran since the phone started and is gone now, so the phone must have stopped it. */
    fun wasStoppedByPhone(phoneStartedAtMillis: Long, watcherRunning: Boolean): Boolean =
        protectionOn && !watcherRunning && lastAliveAtMillis > phoneStartedAtMillis
}
