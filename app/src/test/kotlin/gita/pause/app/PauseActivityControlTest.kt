package gita.pause.app

import gita.pause.domain.HeardSoFar
import gita.pause.domain.Listening
import gita.pause.domain.OpeningTimes
import gita.pause.domain.PhoneClock
import gita.pause.domain.Reading
import gita.pause.domain.ReadingStep
import gita.pause.domain.ReadingStep.Hint
import gita.pause.domain.Verse
import gita.pause.domain.VerseLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PauseActivityControlTest {

    private val clock = SetClock()
    private val otherSound = PretendOtherSound()
    private var timesOpened = 0
    private var step: ReadingStep = ReadingStep.ToRead(Hint.Start)
    private val control = control { timesOpened++ }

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
        step = READ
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
    fun `open does nothing before the verse is read`() {
        val pause = ask(dueSinceMillis = 1_000)
        control.drawn(pause)
        control.open()

        assertSame(pause, control.asked.value)
        assertFalse(control.passes.value.covers(CHOSEN, nowMillis = 0))
    }

    @Test
    fun `reading ends with the pause, however it ends`() {
        val hidden = ask(dueSinceMillis = 1_000)
        control.hide()
        val left = ask(dueSinceMillis = 1_000)
        control.left(left)
        val replaced = ask(dueSinceMillis = 1_000)
        val open = ask(dueSinceMillis = 1_000)

        assertEquals(listOf(true, true, true, false), listOf(hidden, left, replaced, open).map { it.reading.hasEnded })
    }

    @Test
    fun `a tap on open that comes too late gives no pass`() {
        step = READ
        control.drawn(ask(dueSinceMillis = 1_000))
        control.hide()
        control.open()

        assertFalse(control.passes.value.covers(CHOSEN, nowMillis = 0))
    }

    @Test
    fun `other sound goes quiet before the pause opens`() = runTest {
        val control = control { otherSound.asked += "pause opens" }
        control.show(CHOSEN, dueSinceMillis = 1_000)

        assertEquals(listOf("quiet", "pause opens"), otherSound.asked)
    }

    @Test
    fun `a playing video gets a moment to stop before the pause opens`() = runTest {
        otherSound.isPlaying = true
        val asking = launch { control.show(CHOSEN, dueSinceMillis = 1_000) }
        advanceTimeBy(149)
        assertEquals(0, timesOpened)

        asking.join()
        assertEquals(1, timesOpened)
        assertEquals(150, currentTime)
    }

    @Test
    fun `without other sound the pause opens at once`() = runTest {
        control.show(CHOSEN, dueSinceMillis = 1_000)

        assertEquals(1, timesOpened)
        assertEquals(0, currentTime)
    }

    @Test
    fun `asking for the same pause again does not stop a video that was started again`() = runTest {
        otherSound.isPlaying = true
        control.show(CHOSEN, dueSinceMillis = 1_000)
        control.show(CHOSEN, dueSinceMillis = 1_000)

        assertEquals(listOf("quiet"), otherSound.asked)
        assertEquals(2, timesOpened)
        assertEquals(150, currentTime)
    }

    @Test
    fun `a pause that ended in that moment does not open`() = runTest {
        otherSound.isPlaying = true
        val asking = launch { control.show(CHOSEN, dueSinceMillis = 1_000) }
        advanceTimeBy(100)
        control.hide()
        asking.join()

        assertEquals(0, timesOpened)
    }

    @Test
    fun `a pause that ends before it was drawn lets other sound go on`() {
        ask(dueSinceMillis = 1_000)
        control.hide()

        assertEquals(listOf("quiet", "go on"), otherSound.asked)
    }

    @Test
    fun `open lets other sound go on`() {
        step = READ
        control.drawn(ask(dueSinceMillis = 1_000))
        control.open()

        assertEquals("go on", otherSound.asked.last())
        assertFalse("stay stopped" in otherSound.asked)
    }

    @Test
    fun `walking away keeps other sound stopped, before the pause ends`() {
        val pause = ask(dueSinceMillis = 1_000)
        control.drawn(pause)
        control.walkingAway()

        assertEquals(listOf("quiet", "stay stopped"), otherSound.asked)
        assertSame(pause, control.asked.value)
    }

    @Test
    fun `sound that stays stopped does not go on when the pause ends`() {
        val pause = ask(dueSinceMillis = 1_000)
        control.drawn(pause)
        control.walkingAway()
        control.hide()
        control.left(pause)

        assertEquals(listOf("quiet", "stay stopped"), otherSound.asked)
    }

    @Test
    fun `walking away without a pause on the screen leaves other sound alone`() {
        control.walkingAway()
        ask(dueSinceMillis = 1_000)
        control.walkingAway()

        assertFalse("stay stopped" in otherSound.asked)
    }

    @Test
    fun `who leaves while Android asks about the microphone does not start other sound again`() {
        // The watcher and the screen both notice it, in either order.
        listOf<(AskedPause) -> Unit>({ control.hide() }, { control.left(it) }).forEach { leave ->
            otherSound.asked.clear()
            val pause = ask(dueSinceMillis = 1_000)
            control.drawn(pause)
            pause.openQuestion = OpenQuestion(couldAskAgain = false)
            leave(pause)

            assertEquals(listOf("quiet", "stay stopped"), otherSound.asked)
        }
    }

    @Test
    fun `an answered question about the microphone changes nothing for other sound`() {
        val pause = ask(dueSinceMillis = 1_000)
        control.drawn(pause)
        pause.openQuestion = OpenQuestion(couldAskAgain = false)
        pause.openQuestion = null
        control.hide()

        assertEquals(listOf("quiet", "go on"), otherSound.asked)
    }

    @Test
    fun `a screen that never came to the front does not end its pause`() {
        val pause = ask(dueSinceMillis = 1_000)
        control.left(pause)

        assertSame(pause, control.asked.value)
    }

    @Test
    fun `a call that ends the pause does not stop other sound for good`() {
        control.drawn(ask(dueSinceMillis = 1_000))
        control.hide()

        assertEquals(listOf("quiet", "go on"), otherSound.asked)
    }

    @Test
    fun `another screen over the pause does not stop other sound for good`() {
        val pause = ask(dueSinceMillis = 1_000)
        control.drawn(pause)
        control.left(pause)

        assertEquals(listOf("quiet", "go on"), otherSound.asked)
    }

    @Test
    fun `a late message about the last pause does not end the quiet of the next one`() {
        val last = ask(dueSinceMillis = 1_000)
        control.drawn(last)
        control.drawn(ask(dueSinceMillis = 1_000))
        control.left(last)

        assertEquals("quiet", otherSound.asked.last())
    }

    private fun control(openScreen: () -> Unit) = PauseActivityControl(clock, otherSound, ::newReading, openScreen)

    private suspend fun newReading() =
        ReadingRun(Reading(VERSE, VerseLanguage.English, step), NoSound, clock, CoroutineScope(Job()))

    private fun ask(dueSinceMillis: Long): AskedPause {
        runBlocking { control.show(CHOSEN, dueSinceMillis) }
        return checkNotNull(control.asked.value)
    }

    private object NoSound : Listening {
        override fun listen(language: VerseLanguage): Flow<HeardSoFar> = emptyFlow()
    }

    private class PretendOtherSound : OtherSound {
        val asked = mutableListOf<String>()
        override var isPlaying = false
        override fun quiet() { asked += "quiet" }
        override fun goOn() { asked += "go on" }
        override fun stayStopped() { asked += "stay stopped" }
    }

    private class SetClock : PhoneClock {
        var wall = 0L
        var sinceStart = 0L
        override fun wallMillis() = wall
        override fun sinceStartMillis() = sinceStart
    }

    private companion object {
        val VERSE = Verse(2, 47, sanskrit = "क", meaningHi = "एक दो", meaningEn = "one two")
        val READ = ReadingStep.Done(matched = emptySet())
        const val CHOSEN = "chosen.app"
        const val OTHER = "other.app"
    }
}
