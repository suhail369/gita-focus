package gita.pause.domain

/** What one try has given so far. It lives in memory while the pause is open and is never stored, logged or sent. */
data class HeardSoFar(
    /** The words, or null when this phone cannot tell words. The voice then decides alone. */
    val text: String?,
    /** How long a voice was heard in all. */
    val voicedMillis: Long,
    /** How long ago the last voice was, or how long the try has lasted if there was none. */
    val quietMillis: Long,
    /** The noise of the room. */
    val noiseDb: Float,
    /** How long the try has lasted. */
    val lastedMillis: Long,
)
