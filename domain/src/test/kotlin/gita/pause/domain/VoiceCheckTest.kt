package gita.pause.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Every level stands for 20 ms of sound. */
class VoiceCheckTest {

    @Test
    fun `silence is not a voice`() = assertVoiced(0, levels(500, -70f))

    @Test
    fun `a steady fan is not a voice`() = assertVoiced(0, List(500) { -37f + it % 5 })

    @Test
    fun `reading in a quiet room`() = assertVoiced(10_100, levels(25, -65f) + reading(voice = -30f, room = -65f))

    @Test
    fun `speaking the instant the microphone opens`() = assertVoiced(9_800, reading(voice = -30f, room = -65f))

    @Test
    fun `reading over a fan`() = assertVoiced(10_100, levels(25, -45f) + reading(voice = -30f, room = -45f))

    @Test
    fun `a soft voice counts`() = assertVoiced(10_100, levels(25, -60f) + reading(voice = -48f, room = -60f))

    @Test
    fun `a door slam is not a voice`() = assertVoiced(0, levels(50, -70f) + levels(2, -10f) + levels(50, -70f))

    @Test
    fun `a fan switched on halfway is soon taken for the room`() {
        val voiced = checkOf(levels(250, -70f) + levels(250, -45f)).voicedMillis

        assertTrue("$voiced ms", voiced <= 3_000)
    }

    @Test
    fun `long silences do not count`() {
        val rounds = (1..5).flatMap { levels(50, -30f) + levels(50, -65f) }

        assertVoiced(5_000, levels(25, -65f) + rounds)
    }

    @Test
    fun `a short gap counts only once the voice returns`() {
        val untilTheGap = levels(25, -65f) + levels(10, -30f) + levels(14, -65f)

        assertVoiced(200, untilTheGap)
        assertVoiced(200, untilTheGap + levels(2, -30f))
        assertVoiced(540, untilTheGap + levels(3, -30f))
    }

    @Test
    fun `a click inside a gap does not shorten it`() {
        val gapWithClick = levels(7, -65f) + levels(1, -30f) + levels(7, -65f)

        assertVoiced(400, levels(25, -65f) + levels(10, -30f) + gapWithClick + levels(10, -30f))
    }

    @Test
    fun `the quiet is counted from the start, and again after every voice`() {
        assertEquals(500, checkOf(levels(25, -65f)).quietMillis)
        assertEquals(0, checkOf(levels(25, -65f) + levels(10, -30f)).quietMillis)
        assertEquals(400, checkOf(levels(25, -65f) + levels(10, -30f) + levels(20, -65f)).quietMillis)
        // A click is not a voice.
        assertEquals(220, checkOf(levels(25, -65f) + levels(10, -30f) + levels(10, -65f) + levels(1, -30f)).quietMillis)
    }

    @Test
    fun `the noise of the room is known`() =
        assertEquals(-45f, checkOf(levels(25, -45f) + reading(voice = -30f, room = -45f)).noiseDb, 0f)

    @Test
    fun `the voice needed is 60 percent of the reading time`() {
        assertEquals(1_304, voiceNeededMillis(words = 5))
        assertEquals(6_783, voiceNeededMillis(words = 26))
        assertEquals(18_261, voiceNeededMillis(words = 70))
    }

    private fun assertVoiced(millis: Long, levels: List<Float>) = assertEquals(millis, checkOf(levels).voicedMillis)

    private fun checkOf(levels: List<Float>): VoiceCheck = levels.fold(VoiceCheck()) { check, level -> check.after(level) }

    private fun levels(count: Int, db: Float): List<Float> = List(count) { db }

    private fun reading(voice: Float, room: Float): List<Float> =
        (1..34).flatMap { levels(10, voice) + levels(5, room) }
}
