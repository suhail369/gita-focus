package gita.pause.domain

/** Everything the pause rule needs to know at one moment. */
data class PauseSituation(
    val front: Front,
    /** The app an open pause belongs to, or null when no pause is on screen. */
    val showingFor: String?,
    val ownApp: String,
    val chosenApps: Set<String>,
    val passes: Passes,
    val protectionOn: Boolean,
    val callActive: Boolean,
    /** Time since the phone started, the same clock the passes use. */
    val nowMillis: Long,
)
