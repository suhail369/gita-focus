package gita.pause.domain

/** What the phone has to do after a step. */
sealed interface ReadingEffect {

    data class StartListening(val language: VerseLanguage) : ReadingEffect

    data object StopListening : ReadingEffect
}
