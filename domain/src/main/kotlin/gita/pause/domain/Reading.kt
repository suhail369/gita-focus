package gita.pause.domain

import gita.pause.domain.ReadingStep.Hint
import gita.pause.domain.ReadingStep.Silent.Because
import gita.pause.domain.ReadingStep.ToRead

/** One verse being read on one pause. [after] takes it from step to step. */
data class Reading(
    val verse: Verse,
    val language: VerseLanguage,
    val step: ReadingStep = ToRead(Hint.Start),
    /** Tries in which a voice was heard for long enough, although the words did not match. */
    val honestTries: Int = 0,
    /** Kept while the reader tries aloud in between, so that nobody waits twice. */
    val silentMillis: Long = 0,
) {
    val isDone: Boolean get() = step is ReadingStep.Done

    companion object {
        fun start(verse: Verse, language: VerseLanguage, microphoneRefused: Boolean): Reading {
            val reading = Reading(verse, language)
            return if (microphoneRefused) reading.silent(Because.NoMicrophone) else reading
        }
    }
}

data class ReadingChange(val reading: Reading, val effects: List<ReadingEffect> = emptyList())
