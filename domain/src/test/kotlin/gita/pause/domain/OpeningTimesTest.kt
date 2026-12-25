package gita.pause.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OpeningTimesTest {

    @Test
    fun `19 in 20 is enough`() {
        val summary = times(fast = 48, slow = 2).summary()

        assertEquals(50, summary.count)
        assertEquals(48, summary.underOneSecond)
        assertTrue(summary.passes)
    }

    @Test
    fun `below 19 in 20 fails`() = assertFalse(times(fast = 47, slow = 3).summary().passes)

    @Test
    fun `too few opens prove nothing`() = assertFalse(times(fast = 49, slow = 0).summary().passes)

    @Test
    fun `exactly one second is not under`() {
        val summary = OpeningTimes().plus(1_000).summary()

        assertEquals(1, summary.count)
        assertEquals(0, summary.underOneSecond)
    }

    @Test
    fun `the slowest open is kept`() {
        val summary = OpeningTimes().plus(400).plus(1_200).plus(300).summary()

        assertEquals(1_200, summary.slowestMillis)
    }

    @Test
    fun `no opens yet`() {
        val summary = OpeningTimes().summary()

        assertEquals(0, summary.count)
        assertEquals(0, summary.slowestMillis)
        assertFalse(summary.passes)
    }

    private fun times(fast: Int, slow: Int): OpeningTimes {
        val samples = List(fast) { 600L } + List(slow) { 1_400L }
        return samples.fold(OpeningTimes(), OpeningTimes::plus)
    }
}
