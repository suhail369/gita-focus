package gita.pause.domain

/** Opens and closes the pause. The watcher uses it without knowing what a pause looks like. */
interface PauseControl {

    /** The app the open pause belongs to. Stays null until the pause is really on screen, so a blocked one gets noticed. */
    val showingFor: String?

    /** `dueSinceMillis` is the wall-clock moment from which the app should have been covered. */
    suspend fun show(app: String, dueSinceMillis: Long)

    fun hide()
}
