package gita.pause.app

/** The sound of other apps, such as a video that plays on behind the pause. */
interface OtherSound {

    val isPlaying: Boolean

    /** Asks other apps to stop for now. */
    fun quiet()

    /** Lets the apps that stopped for the pause go on. */
    fun goOn()

    /** Ends the quiet, but tells other apps not to start again by themselves. */
    fun stayStopped()
}
