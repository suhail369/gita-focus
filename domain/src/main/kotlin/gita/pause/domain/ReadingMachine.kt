package gita.pause.domain

import gita.pause.domain.ReadingEffect.StartListening
import gita.pause.domain.ReadingEffect.StopListening
import gita.pause.domain.ReadingStep.Done
import gita.pause.domain.ReadingStep.Hint
import gita.pause.domain.ReadingStep.Listening
import gita.pause.domain.ReadingStep.Silent
import gita.pause.domain.ReadingStep.Silent.Because
import gita.pause.domain.ReadingStep.ToRead

// Starting values, except the two tries. The listening test with real readers may change them (note 0005).
private const val NOTHING_HEARD_MILLIS = 6_000L
private const val TRY_IS_OVER_MILLIS = 4_000L
private const val LOUD_ROOM_DB = -40f
private const val LONGEST_TRY_IN_READINGS = 2
private const val HONEST_TRIES_ENOUGH = 2

/** The rules for reading a verse (brief, section 6). A verse that was read stays read. */
fun Reading.after(event: ReadingEvent): ReadingChange = when (event) {
    ReadingEvent.MicrophoneTapped -> microphoneTapped()
    is ReadingEvent.Heard -> heard(event.soFar)
    ReadingEvent.MicrophoneMissing -> readSilently(Because.NoMicrophone)
    ReadingEvent.CannotSpeakTapped -> readSilently(Because.CannotSpeak)
    is ReadingEvent.TimeSeen -> timeSeen(event.millis)
    is ReadingEvent.LanguageChosen -> languageChosen(event.language)
}

private fun Reading.microphoneTapped(): ReadingChange = when (step) {
    is ToRead, is Silent -> ReadingChange(copy(step = Listening()), listOf(StartListening(language)))
    is Listening -> endTry(step)
    is Done -> ReadingChange(this)
}

private fun Reading.heard(soFar: HeardSoFar): ReadingChange {
    if (step !is Listening) return ReadingChange(this)
    val words = wordsOf(verse.meaning(language), language)
    val match = soFar.text?.let { matchWords(words, wordsOf(it, language)) }
    val matched = match?.matched ?: step.matched
    val newWordAt = if (matched.size > step.matched.size) soFar.lastedMillis else step.newWordAtMillis
    val now = Listening(matched, soFar, newWordAt)
    return when {
        match?.enough ?: soFar.isLongEnoughFor(words) -> ReadingChange(copy(step = Done(now.matched)), listOf(StopListening))
        now.isOverFor(words) -> endTry(now)
        else -> ReadingChange(copy(step = now))
    }
}

private fun HeardSoFar.isLongEnoughFor(words: List<String>) = voicedMillis >= voiceNeededMillis(words.size)

private fun Listening.isOverFor(words: List<String>): Boolean {
    // The phone can understand someone who reads too softly for the voice check, so a new word breaks the quiet too.
    val quiet = minOf(heard.quietMillis, heard.lastedMillis - newWordAtMillis)
    return when {
        heard.voicedMillis == 0L -> quiet >= NOTHING_HEARD_MILLIS
        quiet >= TRY_IS_OVER_MILLIS -> true
        // A crowd in the background never goes quiet.
        else -> heard.voicedMillis >= readingAloudMillis(words.size) * LONGEST_TRY_IN_READINGS
    }
}

private fun Reading.endTry(listening: Listening): ReadingChange {
    val heard = listening.heard
    val honest = heard.isLongEnoughFor(wordsOf(verse.meaning(language), language))
    val tries = if (honest) honestTries + 1 else honestTries
    val next = when {
        tries >= HONEST_TRIES_ENOUGH -> Done(listening.matched)
        heard.noiseDb >= LOUD_ROOM_DB -> ToRead(Hint.TooNoisy)
        listening.voiceHeard || listening.matched.isNotEmpty() -> ToRead(Hint.OnceMore)
        else -> ToRead(Hint.NothingHeard)
    }
    return ReadingChange(copy(step = next, honestTries = tries), listOf(StopListening))
}

private fun Reading.readSilently(because: Because): ReadingChange = when (step) {
    is Done -> ReadingChange(this)
    is Listening -> ReadingChange(silent(because), listOf(StopListening))
    is ToRead, is Silent -> ReadingChange(silent(because))
}

private fun Reading.timeSeen(millis: Long): ReadingChange {
    if (step !is Silent) return ReadingChange(this)
    return ReadingChange(copy(silentMillis = silentMillis + millis).silent(step.because))
}

/** Who cannot speak just now waits twice as long, so that reading aloud stays the quicker way (section 6). */
internal fun Reading.silent(because: Because): Reading {
    val once = silentReadingMillis(wordsOf(verse.meaning(language), language).size)
    val inAll = when (because) {
        Because.CannotSpeak -> once * 2
        Because.NoMicrophone -> once
    }
    val left = inAll - silentMillis
    return copy(step = if (left > 0) Silent(because, left, inAll) else Done(matched = emptySet()))
}

private fun Reading.languageChosen(chosen: VerseLanguage): ReadingChange {
    if (chosen == language) return ReadingChange(this)
    val afresh = Reading(verse, chosen)
    return when (step) {
        is ToRead -> ReadingChange(afresh)
        is Listening -> ReadingChange(afresh, listOf(StopListening))
        is Silent -> ReadingChange(afresh.silent(step.because))
        is Done -> ReadingChange(afresh.copy(step = Done(matched = emptySet())))
    }
}
