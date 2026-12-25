package gita.pause.domain

/** What the user has in front of them. `app` is null for the moment between two apps. */
data class Front(
    val app: String?,
    val screen: String?,
    val sinceMillis: Long,
    /** The last app in front that is not ours. While our pause is open, this is the app it covers. */
    val behind: String?,
)
