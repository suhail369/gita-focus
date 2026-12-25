package gita.pause.app

import gita.pause.domain.HeardSoFar
import gita.pause.domain.Listening
import gita.pause.domain.MicrophoneUnavailable
import gita.pause.domain.PhoneClock
import gita.pause.domain.Reading
import gita.pause.domain.ReadingEvent.CannotSpeakTapped
import gita.pause.domain.ReadingEvent.LanguageChosen
import gita.pause.domain.ReadingEvent.MicrophoneTapped
import gita.pause.domain.ReadingStep
import gita.pause.domain.ReadingStep.Silent.Because
import gita.pause.domain.Verse
import gita.pause.domain.VerseLanguage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ReadingRunTest {

    private val microphone = PretendMicrophone()

    @Test
    fun `the microphone is on from the tap until the verse is read`() = runTest {
        val run = run()
        assertEquals(emptyList<VerseLanguage>(), microphone.openFor)

        run.act(MicrophoneTapped)
        runCurrent()
        assertEquals(listOf(VerseLanguage.English), microphone.openFor)

        microphone.hears("one two three")
        runCurrent()
        assertTrue(run.now.value.isDone)
        assertEquals(emptyList<VerseLanguage>(), microphone.openFor)
    }

    @Test
    fun `another language closes the microphone, and the next tap listens for that one`() = runTest {
        val run = run()
        run.act(MicrophoneTapped)
        runCurrent()
        run.act(LanguageChosen(VerseLanguage.Hindi))
        runCurrent()
        assertEquals(emptyList<VerseLanguage>(), microphone.openFor)

        run.act(MicrophoneTapped)
        runCurrent()
        assertEquals(listOf(VerseLanguage.Hindi), microphone.openFor)
    }

    @Test
    fun `a pause that ends closes the microphone, and a late tap does not open it again`() = runTest {
        val run = run()
        run.act(MicrophoneTapped)
        runCurrent()
        run.end()
        runCurrent()
        assertEquals(emptyList<VerseLanguage>(), microphone.openFor)

        run.act(CannotSpeakTapped)
        run.act(MicrophoneTapped)
        runCurrent()
        assertEquals(emptyList<VerseLanguage>(), microphone.openFor)
    }

    @Test
    fun `without a microphone the verse can be read silently`() = runTest {
        microphone.isBroken = true
        val run = run()
        run.act(MicrophoneTapped)
        runCurrent()

        assertEquals(Because.NoMicrophone, (run.now.value.step as ReadingStep.Silent).because)
    }

    @Test
    fun `silent time runs only once the pause is on the screen`() = runTest {
        val run = run()
        run.act(CannotSpeakTapped)
        advanceTimeBy(60_000)
        assertFalse(run.now.value.isDone)

        // Four words take 5 seconds, and twice that for who cannot speak now.
        run.seen()
        advanceTimeBy(9_900)
        assertFalse(run.now.value.isDone)
        advanceTimeBy(200)
        assertTrue(run.now.value.isDone)
    }

    @Test
    fun `a screen that is built again does not count the time twice`() = runTest {
        val run = run()
        run.act(CannotSpeakTapped)
        run.seen()
        run.seen()
        advanceTimeBy(9_900)

        assertFalse(run.now.value.isDone)
    }

    @Test
    fun `time stops while the reader tries aloud, and goes on after it`() = runTest {
        val run = run()
        run.seen()
        run.act(CannotSpeakTapped)
        advanceTimeBy(6_050)
        run.act(MicrophoneTapped)
        advanceTimeBy(60_000)
        assertFalse(run.now.value.isDone)

        run.act(CannotSpeakTapped)
        advanceTimeBy(3_900)
        assertFalse(run.now.value.isDone)
        advanceTimeBy(300)
        assertTrue(run.now.value.isDone)
    }

    @Test
    fun `time stops when the pause ends`() = runTest {
        val run = run()
        run.seen()
        run.act(CannotSpeakTapped)
        run.end()
        advanceTimeBy(60_000)

        assertFalse(run.now.value.isDone)
    }

    private fun TestScope.run() = ReadingRun(
        Reading.start(VERSE, VerseLanguage.English, microphoneRefused = false),
        microphone,
        TestClock(this),
        backgroundScope,
    )

    private class TestClock(private val test: TestScope) : PhoneClock {
        override fun wallMillis() = test.currentTime
        override fun sinceStartMillis() = test.currentTime
    }

    private class PretendMicrophone : Listening {
        val openFor = mutableListOf<VerseLanguage>()
        var isBroken = false
        private val sound = Channel<HeardSoFar>(Channel.UNLIMITED)

        fun hears(text: String) {
            sound.trySend(HeardSoFar(text, voicedMillis = 1_000, quietMillis = 0, noiseDb = -60f, lastedMillis = 1_000))
        }

        override fun listen(language: VerseLanguage): Flow<HeardSoFar> = flow {
            if (isBroken) throw MicrophoneUnavailable()
            openFor += language
            try {
                for (heard in sound) emit(heard)
                awaitCancellation()
            } finally {
                openFor -= language
            }
        }
    }

    private companion object {
        val VERSE = Verse(2, 47, sanskrit = "क", meaningHi = "एक दो तीन चार", meaningEn = "one two three four")
    }
}
