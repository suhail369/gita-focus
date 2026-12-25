package gita.pause.domain

import gita.pause.domain.ReadingEffect.StartListening
import gita.pause.domain.ReadingEffect.StopListening
import gita.pause.domain.ReadingEvent.CannotSpeakTapped
import gita.pause.domain.ReadingEvent.Heard
import gita.pause.domain.ReadingEvent.LanguageChosen
import gita.pause.domain.ReadingEvent.MicrophoneMissing
import gita.pause.domain.ReadingEvent.MicrophoneTapped
import gita.pause.domain.ReadingEvent.TimeSeen
import gita.pause.domain.ReadingStep.Done
import gita.pause.domain.ReadingStep.Hint
import gita.pause.domain.ReadingStep.Listening
import gita.pause.domain.ReadingStep.Silent
import gita.pause.domain.ReadingStep.ToRead
import gita.pause.domain.VerseLanguage.English
import gita.pause.domain.VerseLanguage.Hindi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The English text has 24 words, so half is 12, the voice check needs 6.3 seconds and silent reading takes 8. */
class ReadingMachineTest {

    @Test
    fun `a pause starts ready to listen`() {
        assertEquals(ToRead(Hint.Start), start.step)
        assertFalse(start.isDone)
    }

    @Test
    fun `a tap starts to listen in the verse language`() {
        val change = start.after(MicrophoneTapped)

        assertTrue(change.reading.step is Listening)
        assertEquals(listOf(StartListening(English)), change.effects)
    }

    @Test
    fun `words light up while they are heard`() {
        val step = listening.after(heard(text = "please put the kettle", voiced = 2_000)).reading.step as Listening

        assertEquals(setOf(0, 1, 2, 3), step.matched)
        assertTrue(step.voiceHeard)
        assertTrue(step.voiceNow)
    }

    @Test
    fun `half of the words switches Open on and lets go of the microphone`() {
        val almost = listening.after(heard(text = first(11), voiced = 5_000))
        assertFalse(almost.reading.isDone)
        assertEquals(emptyList<ReadingEffect>(), almost.effects)

        val enough = almost.reading.after(heard(text = first(12), voiced = 5_500))
        assertEquals(Done(matched = (0..11).toSet()), enough.reading.step)
        assertEquals(listOf(StopListening), enough.effects)
    }

    @Test
    fun `where the phone knows the words, a voice alone is not enough`() =
        assertFalse(listening.after(heard(text = "something else", voiced = 6_300)).reading.isDone)

    @Test
    fun `where it does not, a voice of 60 percent of the reading time is`() {
        assertFalse(listening.after(heard(text = null, voiced = 6_240)).reading.isDone)

        val enough = listening.after(heard(text = null, voiced = 6_280))
        assertTrue(enough.reading.isDone)
        assertEquals(listOf(StopListening), enough.effects)
    }

    @Test
    fun `words stay lit when the phone stops telling words halfway`() {
        val step = listening
            .after(heard(text = first(4), voiced = 2_000)).reading
            .after(heard(text = null, voiced = 2_500)).reading.step as Listening

        assertEquals(setOf(0, 1, 2, 3), step.matched)
    }

    @Test
    fun `six seconds without a voice`() {
        assertTrue(listening.after(silence(quiet = 5_900)).reading.step is Listening)

        val over = listening.after(silence(quiet = 6_000))
        assertEquals(ToRead(Hint.NothingHeard), over.reading.step)
        assertEquals(listOf(StopListening), over.effects)
    }

    @Test
    fun `nothing heard in a loud room`() =
        assertEquals(ToRead(Hint.TooNoisy), listening.after(silence(quiet = 6_000, noise = -38f)).reading.step)

    @Test
    fun `four seconds of quiet end a try that was too short`() {
        val short = listening
            .after(heard(text = first(5), voiced = 2_000)).reading
            .after(heard(text = first(5), voiced = 2_000, quiet = 3_900)).reading
        assertTrue(short.step is Listening)

        val over = short.after(heard(text = first(5), voiced = 2_000, quiet = 4_100))
        assertEquals(ToRead(Hint.OnceMore), over.reading.step)
        assertEquals(listOf(StopListening), over.effects)
    }

    @Test
    fun `new words keep a try open when the voice is too soft for the voice check`() {
        val reading = listening
            .after(tooSoft(first(5), lasted = 5_900)).reading
            .after(tooSoft(first(6), lasted = 8_000)).reading
        assertTrue(reading.step is Listening)

        assertTrue(reading.after(tooSoft(first(6), lasted = 13_900)).reading.step is Listening)
        assertEquals(ToRead(Hint.OnceMore), reading.after(tooSoft(first(6), lasted = 14_000)).reading.step)
    }

    @Test
    fun `words from somewhere else do not keep a try open`() {
        val reading = listening.after(tooSoft("tonight on the", lasted = 3_000)).reading

        val over = reading.after(tooSoft("tonight on the news we hear", lasted = 9_100)).reading
        assertTrue(over.step is ToRead)
    }

    @Test
    fun `two honest tries count as read`() {
        val once = listening.after(misheard).reading
        assertEquals(ToRead(Hint.OnceMore), once.step)

        assertTrue(once.after(MicrophoneTapped).reading.after(misheard).reading.isDone)
    }

    @Test
    fun `a short try is not an honest one`() {
        val short = heard(text = "something else", voiced = 2_000, quiet = 4_000)
        val twice = listening.after(short).reading.after(MicrophoneTapped).reading.after(short).reading

        assertEquals(ToRead(Hint.OnceMore), twice.step)
        assertFalse(twice.after(MicrophoneTapped).reading.after(misheard).reading.isDone)
    }

    @Test
    fun `a second tap ends the try`() {
        val honest = listening.after(misheard.copy(HeardSoFar("something else", 6_300, 100, -60f, lastedMillis = 6_400))).reading
        val stopped = honest.after(MicrophoneTapped)

        assertEquals(ToRead(Hint.OnceMore), stopped.reading.step)
        assertEquals(listOf(StopListening), stopped.effects)
        assertTrue(stopped.reading.after(MicrophoneTapped).reading.after(misheard).reading.isDone)
    }

    @Test
    fun `a crowd that never goes quiet cannot keep a try open`() {
        assertTrue(listening.after(heard(text = "", voiced = 20_800)).reading.step is Listening)
        assertEquals(ToRead(Hint.OnceMore), listening.after(heard(text = "", voiced = 20_900)).reading.step)
    }

    @Test
    fun `who cannot speak now waits twice the silent reading time`() {
        val silent = start.after(CannotSpeakTapped).reading
        assertEquals(Silent(Silent.Because.CannotSpeak, millisLeft = 16_000, millisInAll = 16_000), silent.step)

        val almost = silent.after(TimeSeen(15_900)).reading
        assertEquals(Silent(Silent.Because.CannotSpeak, millisLeft = 100, millisInAll = 16_000), almost.step)
        assertEquals(Done(matched = emptySet()), almost.after(TimeSeen(100)).reading.step)
    }

    @Test
    fun `without a microphone it is the silent reading time once`() {
        val silent = listening.after(MicrophoneMissing)

        assertEquals(
            Silent(Silent.Because.NoMicrophone, millisLeft = 8_000, millisInAll = 8_000),
            silent.reading.step,
        )
        assertEquals(listOf(StopListening), silent.effects)
        assertTrue(silent.reading.after(TimeSeen(8_000)).reading.isDone)
    }

    @Test
    fun `a pause can start without a microphone`() =
        assertEquals(
            Silent(Silent.Because.NoMicrophone, millisLeft = 8_000, millisInAll = 8_000),
            Reading.start(verse, English, microphoneRefused = true).step,
        )

    @Test
    fun `I can't speak now stops the listening`() =
        assertEquals(listOf(StopListening), listening.after(CannotSpeakTapped).effects)

    @Test
    fun `time that was read silently is not lost by trying aloud`() {
        val back = start.after(CannotSpeakTapped).reading
            .after(TimeSeen(10_000)).reading
            .after(MicrophoneTapped).reading
            .after(TimeSeen(3_000)).reading
            .after(CannotSpeakTapped).reading

        assertEquals(Silent(Silent.Because.CannotSpeak, millisLeft = 6_000, millisInAll = 16_000), back.step)
    }

    @Test
    fun `time counts for silent reading only`() {
        assertEquals(start, start.after(TimeSeen(60_000)).reading)
        assertEquals(listening, listening.after(TimeSeen(60_000)).reading)
    }

    @Test
    fun `another language starts the reading again`() {
        val change = listening.after(heard(text = first(5), voiced = 2_000)).reading.after(LanguageChosen(Hindi))

        assertEquals(ToRead(Hint.Start), change.reading.step)
        assertEquals(Hindi, change.reading.language)
        assertEquals(listOf(StopListening), change.effects)
    }

    @Test
    fun `another language starts the silent time again, for its own words`() {
        val silent = start.after(CannotSpeakTapped).reading.after(TimeSeen(10_000)).reading

        assertEquals(
            Silent(Silent.Because.CannotSpeak, millisLeft = 10_000, millisInAll = 10_000),
            silent.after(LanguageChosen(Hindi)).reading.step,
        )
    }

    @Test
    fun `the same language again changes nothing`() {
        val silent = start.after(CannotSpeakTapped).reading.after(TimeSeen(10_000)).reading

        assertEquals(ReadingChange(silent), silent.after(LanguageChosen(English)))
    }

    @Test
    fun `a verse that was read stays read`() {
        val done = listening.after(heard(text = first(12), voiced = 5_500)).reading

        val events = listOf(MicrophoneTapped, CannotSpeakTapped, MicrophoneMissing, TimeSeen(1_000), misheard)
        events.forEach { assertEquals("$it", ReadingChange(done), done.after(it)) }
        // The lit places belong to the other text.
        assertEquals(Done(matched = emptySet()), done.after(LanguageChosen(Hindi)).reading.step)
    }

    @Test
    fun `sound that arrives after listening ended is ignored`() =
        assertEquals(ReadingChange(start), start.after(heard(text = first(24), voiced = 9_000)))

    private val verse = Verse(
        chapter = 2,
        number = 47,
        sanskrit = "",
        meaningHi = "चाय गरम है।",
        meaningEn = "Please put the kettle on, and tell the children that their supper is ready. " +
            "They can play in the garden again much later on.",
    )
    private val start = Reading.start(verse, English, microphoneRefused = false)
    private val listening = start.after(MicrophoneTapped).reading

    /** Read aloud for long enough, but the phone understood something else. */
    private val misheard = heard(text = "something else", voiced = 6_300, quiet = 4_000)

    private fun first(count: Int): String = wordsOf(verse.meaningEn, English).take(count).joinToString(" ")

    private fun heard(text: String?, voiced: Long, quiet: Long = 100) =
        Heard(HeardSoFar(text, voiced, quiet, -60f, lastedMillis = voiced + quiet))

    private fun tooSoft(text: String, lasted: Long) =
        Heard(HeardSoFar(text, voicedMillis = 0, quietMillis = lasted, noiseDb = -60f, lastedMillis = lasted))

    private fun silence(quiet: Long, noise: Float = -60f) = Heard(HeardSoFar("", 0, quiet, noise, lastedMillis = quiet))
}
