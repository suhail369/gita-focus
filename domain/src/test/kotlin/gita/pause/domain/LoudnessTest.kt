package gita.pause.domain

import kotlin.math.PI
import kotlin.math.sin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoudnessTest {

    @Test
    fun `silence has the lowest level`() = assertEquals(-90f, Loudness.levelDb(ShortArray(320)), 0f)

    @Test
    fun `an empty frame is silence`() = assertEquals(-90f, Loudness.levelDb(ShortArray(0)), 0f)

    @Test
    fun `a clear tone`() = assertEquals(-17.5f, Loudness.levelDb(tone(hertz = 1_000)), 0.5f)

    @Test
    fun `a low hum counts far less than a tone of the same strength`() {
        val hum = Loudness.levelDb(tone(hertz = 100))
        val tone = Loudness.levelDb(tone(hertz = 1_000))

        assertTrue("hum $hum, tone $tone", hum <= tone - 15)
    }

    /** 20 ms at 16,000 samples a second. */
    private fun tone(hertz: Int): ShortArray =
        ShortArray(320) { (16_000 * sin(2 * PI * hertz * it / 16_000)).toInt().toShort() }
}
