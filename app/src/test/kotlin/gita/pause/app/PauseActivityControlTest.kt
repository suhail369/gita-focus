package gita.pause.app

import gita.pause.domain.OpeningTimes
import gita.pause.domain.PhoneClock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class PauseActivityControlTest {

    private val clock = SetClock()
    private var timesOpened = 0
    private val control = PauseActivityControl(clock) { timesOpened++ }

    @Test
    fun `a pause counts as showing only once it is drawn`() {
        val pause = ask(dueSinceMillis = 1_000)
        assertEquals(1, timesOpened)
        assertNull(control.showingFor)

        control.drawn(pause)
        assertEquals(CHOSEN, control.showingFor)
    }

    @Test
    fun `a pause hidden before it was drawn never counts as showing`() {
        val pause = ask(dueSinceMillis = 1_000)
        control.hide()
        control.drawn(pause)

        assertNull(control.showingFor)
        assertEquals(OpeningTimes(), control.openingTimes.value)
    }

    @Test
    fun `leaving the screen ends the pause without a pass`() {
        val pause = ask(dueSinceMillis = 1_000)
        control.drawn(pause)
        control.left(pause)

        assertNull(control.asked.value)
        assertNull(control.showingFor)
        assertFalse(control.passes.value.covers(CHOSEN, nowMillis = 0))
    }

    @Test
    fun `a late message about the last pause does not end the next one`() {
        val last = ask(dueSinceMillis = 1_000)
        control.drawn(last)
        val next = ask(dueSinceMillis = 1_000)
        control.left(last)
        assertSame(next, control.asked.value)

        control.drawn(next)
        control.left(last)
        assertEquals(CHOSEN, control.showingFor)
    }

    @Test
    fun `one visit gives one sample, however often the pause is asked for or drawn`() {
        val pause = ask(dueSinceMillis = 1_000)
        clock.wall = 1_400
        control.drawn(pause)
        clock.wall = 1_900
        control.drawn(pause)
        control.drawn(ask(dueSinceMillis = 1_000))
        control.hide()
        control.drawn(ask(dueSinceMillis = 1_000))

        assertEquals(CHOSEN, control.showingFor)
        assertEquals(OpeningTimes().plus(400), control.openingTimes.value)
    }

    @Test
    fun `the next visit is timed again`() {
        clock.wall = 1_400
        control.drawn(ask(dueSinceMillis = 1_000))
        clock.wall = 9_700
        control.drawn(ask(dueSinceMillis = 9_000))

        assertEquals(OpeningTimes().plus(400).plus(700), control.openingTimes.value)
    }

    @Test
    fun `starting again clears the stopwatch`() {
        control.drawn(ask(dueSinceMillis = 1_000))
        control.startTimingAgain()

        assertEquals(OpeningTimes(), control.openingTimes.value)
    }

    @Test
    fun `open ends the pause and gives that app alone 15 minutes`() {
        clock.sinceStart = 5_000
        control.drawn(ask(dueSinceMillis = 1_000))
        control.open()

        assertNull(control.asked.value)
        assertNull(control.showingFor)
        val passes = control.passes.value
        assertTrue(passes.covers(CHOSEN, nowMillis = 5_000 + 15 * 60_000 - 1))
        assertFalse(passes.covers(CHOSEN, nowMillis = 5_000 + 15 * 60_000))
        assertFalse(passes.covers(OTHER, nowMillis = 5_000))
    }

    @Test
    fun `a tap on open that comes too late gives no pass`() {
        control.drawn(ask(dueSinceMillis = 1_000))
        control.hide()
        control.open()

        assertFalse(control.passes.value.covers(CHOSEN, nowMillis = 0))
    }

    private fun ask(dueSinceMillis: Long): AskedPause {
        control.show(CHOSEN, dueSinceMillis)
        return checkNotNull(control.asked.value)
    }

    private class SetClock : PhoneClock {
        var wall = 0L
        var sinceStart = 0L
        override fun wallMillis() = wall
        override fun sinceStartMillis() = sinceStart
    }

    private companion object {
        const val CHOSEN = "chosen.app"
        const val OTHER = "other.app"
    }
}
