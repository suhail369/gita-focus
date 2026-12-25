package gita.pause.domain

/** One screen of an app coming to the front or leaving it, as Android reported it. */
data class AppEvent(
    val app: String,
    val screen: String?,
    val kind: Kind,
    val atMillis: Long,
) {
    enum class Kind { Resumed, Paused }
}
