package gita.pause.domain

import kotlin.math.log10

/** How loud a short piece of sound is, in decibels below the loudest sound the microphone can give. */
object Loudness {

    const val SILENCE_DB = -90f

    // Taking away most of the sample before it quiets the low rumble of fans and traffic, and hardly touches a voice.
    private const val RUMBLE_REMOVED = 0.97
    private const val FULL_SCALE = 32_768.0

    fun levelDb(frame: ShortArray): Float {
        if (frame.size < 2) return SILENCE_DB
        val power = (1 until frame.size).sumOf { i ->
            val sample = (frame[i] - RUMBLE_REMOVED * frame[i - 1]) / FULL_SCALE
            sample * sample
        } / (frame.size - 1)
        if (power == 0.0) return SILENCE_DB
        return (10 * log10(power)).toFloat().coerceAtLeast(SILENCE_DB)
    }
}
