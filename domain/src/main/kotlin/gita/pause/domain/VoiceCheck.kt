package gita.pause.domain

/**
 * Tells a voice from the noise of the room, for phones that cannot recognise words. A voice is whatever stands
 * clearly above the room, which is measured all the time, so a reader may start at once.
 */
data class VoiceCheck(
    val noiseDb: Float = Loudness.SILENCE_DB,
    private val recentLevels: List<Float> = emptyList(),
    private val voicedLevels: Int = 0,
    private val loudInARow: Int = 0,
    private val levelsSinceVoice: Int = PAUSE_FOR_BREATH,
    private val quietLevels: Int = 0,
) {

    val voicedMillis: Long get() = voicedLevels * MILLIS_PER_LEVEL

    /** Time since the last voice, or since the start when there was none yet. */
    val quietMillis: Long get() = quietLevels * MILLIS_PER_LEVEL

    /** Takes the level of the next 20 ms of sound. */
    fun after(levelDb: Float): VoiceCheck {
        val recent = (recentLevels + levelDb).takeLast(ROOM_LEVELS)
        val noise = recent.sorted()[(recent.size - 1) / 10]
        val heard = copy(noiseDb = noise, recentLevels = recent, quietLevels = quietLevels + 1)
        return if (levelDb >= noise + ABOVE_ROOM_DB) heard.afterLoud() else heard.afterQuiet()
    }

    private fun afterLoud(): VoiceCheck {
        val loud = loudInARow + 1
        return when {
            loud < LOUD_TO_START -> copy(loudInARow = loud)
            loud == LOUD_TO_START -> copy(
                loudInARow = loud,
                voicedLevels = voicedLevels + LOUD_TO_START + breathBeforeVoice(),
                levelsSinceVoice = 0,
                quietLevels = 0,
            )
            else -> copy(loudInARow = loud, voicedLevels = voicedLevels + 1, quietLevels = 0)
        }
    }

    private fun afterQuiet(): VoiceCheck {
        // A click too short to be a voice belongs to the gap it falls in.
        val click = if (loudInARow < LOUD_TO_START) loudInARow else 0
        return copy(loudInARow = 0, levelsSinceVoice = levelsSinceVoice + click + 1)
    }

    /** People breathe and pause between words, so a short gap belongs to the reading. */
    private fun breathBeforeVoice(): Int = if (levelsSinceVoice < PAUSE_FOR_BREATH) levelsSinceVoice else 0

    private companion object {
        const val MILLIS_PER_LEVEL = 20L

        // Three seconds. Long enough to hold a gap between words, short enough to notice a fan being switched on.
        const val ROOM_LEVELS = 150

        // A starting value. The listening test with real readers may change it.
        const val ABOVE_ROOM_DB = 9f
        const val LOUD_TO_START = 3
        const val PAUSE_FOR_BREATH = 15
    }
}
