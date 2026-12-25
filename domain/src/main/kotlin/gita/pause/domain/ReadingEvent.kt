package gita.pause.domain

/** Everything that can happen while a verse is on the pause. */
sealed interface ReadingEvent {

    /** The phone gives the microphone, and the reader wants to start or stop. */
    data object MicrophoneTapped : ReadingEvent

    data class Heard(val soFar: HeardSoFar) : ReadingEvent

    /** Refused, in use by another app, or broken. */
    data object MicrophoneMissing : ReadingEvent

    data object CannotSpeakTapped : ReadingEvent

    /** The pause was on the screen for this much longer. */
    data class TimeSeen(val millis: Long) : ReadingEvent

    data class LanguageChosen(val language: VerseLanguage) : ReadingEvent
}
