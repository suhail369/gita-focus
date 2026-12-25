package gita.pause.features.pause

import gita.pause.domain.HeardSoFar
import gita.pause.domain.Reading
import gita.pause.domain.ReadingEvent
import gita.pause.domain.ReadingEvent.CannotSpeakTapped
import gita.pause.domain.ReadingEvent.Heard
import gita.pause.domain.ReadingEvent.MicrophoneTapped
import gita.pause.domain.ReadingEvent.TimeSeen
import gita.pause.domain.Verse
import gita.pause.domain.VerseLanguage
import gita.pause.domain.after
import gita.pause.domain.wordsOf

/** The eight states of the pause, reached the way a reader reaches them, with the sample sentences from Figma. */
internal class SampleReadings(private val language: VerseLanguage, verse: Verse = sample) {

    private val start = Reading.start(verse, language, microphoneRefused = false)
    private val words = wordsOf(verse.meaning(language), language)

    val ready = start
    val listening = start.then(MicrophoneTapped)
    val lit = listening.then(heard(readUntil = 12))
    val nothingHeard = listening.then(Heard(HeardSoFar("", 0, 6_000, -60f, 6_000)))
    val tooNoisy = listening.then(Heard(HeardSoFar("", 0, 6_000, -30f, 6_000)))
    val counting = start.then(CannotSpeakTapped, TimeSeen(7_000))
    val noMicrophone = Reading.start(verse, language, microphoneRefused = true).then(TimeSeen(3_000))
    val done = listening.then(heard(readUntil = 18))

    val all = listOf(
        "1-ready" to ready,
        "2-listening" to listening,
        "3-words-lit" to lit,
        "4-nothing-heard" to nothingHeard,
        "5-too-noisy" to tooNoisy,
        "6-silent" to counting,
        "7-no-microphone" to noMicrophone,
        "8-open" to done,
    )

    /** One word is not understood, as in Figma. */
    private fun heard(readUntil: Int): Heard {
        val missed = if (language == VerseLanguage.Hindi) 8 else 5
        val text = words.take(readUntil).filterIndexed { place, _ -> place != missed }.joinToString(" ")
        return Heard(HeardSoFar(text, 4_000, 0, -60f, 4_000))
    }

    private fun Reading.then(vararg events: ReadingEvent) = events.fold(this) { reading, event ->
        reading.after(event).reading
    }

    companion object {
        /** The Sanskrit is the example from the brief. The meanings only say that they are sample text. */
        val sample = Verse(
            chapter = 2,
            number = 47,
            sanskrit = "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन ।\nमा कर्मफलहेतुर्भूर्मा ते सङ्गोऽस्त्वकर्मणि ॥",
            meaningHi = "यह नमूना है। श्लोक 2.47 का असली अर्थ यहाँ आएगा, जब आप उसे भेजेंगे। " +
                "इसमें छब्बीस शब्द हैं, जितने एक श्लोक के अर्थ में होते हैं।",
            meaningEn = "This is sample text. The real meaning of verse 2.47 goes here once you send it. " +
                "It has twenty-six words, the usual length for a verse.",
        )

        /** As long as the longest verses. */
        val longSample = sample.copy(
            meaningHi = List(3) { sample.meaningHi }.joinToString(" "),
            meaningEn = List(3) { sample.meaningEn }.joinToString(" "),
        )
    }
}
