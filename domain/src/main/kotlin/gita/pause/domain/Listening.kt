package gita.pause.domain

import kotlinx.coroutines.flow.Flow

/** Listens to one try. The microphone is open for exactly as long as somebody collects. */
interface Listening {

    /** Goes on until it is stopped. Fails with [MicrophoneUnavailable] if the phone does not give the microphone. */
    fun listen(language: VerseLanguage): Flow<HeardSoFar>
}

/** The microphone was refused, is in use by a call, or is broken. The verse can then be read silently. */
class MicrophoneUnavailable : Exception("The phone did not give the microphone")
