package gita.pause.domain

/** Where the reader is with the verse on the pause. */
sealed interface ReadingStep {

    /** The microphone is off and one tap starts it. */
    data class ToRead(val hint: Hint) : ReadingStep

    /** [matched] holds the places of the words that light up, and [newWordAtMillis] tells when the last one did. */
    data class Listening(
        val matched: Set<Int> = emptySet(),
        val heard: HeardSoFar = NOTHING_YET,
        val newWordAtMillis: Long = 0,
    ) : ReadingStep {

        val voiceHeard: Boolean get() = heard.voicedMillis > 0

        val voiceNow: Boolean get() = voiceHeard && heard.quietMillis < GAP_BETWEEN_WORDS_MILLIS
    }

    /** Open waits for the time it takes to read the verse. */
    data class Silent(val because: Because, val millisLeft: Long, val millisInAll: Long) : ReadingStep {

        enum class Because { CannotSpeak, NoMicrophone }
    }

    /** The verse counts as read, and Open works. */
    data class Done(val matched: Set<Int>) : ReadingStep

    /** What to tell the reader before the next tap. It never says that they read it wrong. */
    enum class Hint { Start, NothingHeard, TooNoisy, OnceMore }

    private companion object {
        val NOTHING_YET = HeardSoFar(null, voicedMillis = 0, quietMillis = 0, Loudness.SILENCE_DB, lastedMillis = 0)
        const val GAP_BETWEEN_WORDS_MILLIS = 300L
    }
}
