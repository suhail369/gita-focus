package gita.pause.domain

data class ReadingChoices(
    /** Empty until the user picks one. The verse then follows the language of the phone. */
    val language: VerseLanguage? = null,
    /** The user was asked and said no. Without this, a pause could not tell that from never having asked. */
    val microphoneRefused: Boolean = false,
)
