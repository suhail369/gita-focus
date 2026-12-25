package gita.pause.speech

import gita.pause.domain.HeardSoFar
import gita.pause.domain.ListenerReadiness
import gita.pause.domain.Listening
import gita.pause.domain.Loudness
import gita.pause.domain.VerseLanguage
import gita.pause.domain.VoiceCheck
import gita.pause.domain.WordListener
import gita.pause.domain.WordListenerFailed
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * Opens the microphone once and lets two judges hear the same sound: the voice check always, and Google's word
 * listener where it knows the language. If the words stop coming, the voice goes on alone (note 0005).
 */
class ListeningSession(
    private val sound: Flow<ShortArray>,
    private val wordListener: WordListener,
    private val workOn: CoroutineContext = EmptyCoroutineContext,
) : Listening {

    override fun listen(language: VerseLanguage): Flow<HeardSoFar> = channelFlow {
        // Holds what is said while the phone still looks up whether it knows the language.
        val forWords = Channel<ShortArray>(TEN_SECONDS_OF_FRAMES, BufferOverflow.DROP_OLDEST)
        val words = MutableStateFlow<Words>(Words.LookingUp)
        launch { followWords(language, forWords, words) }
        var voice = VoiceCheck()
        var frames = 0
        sound.collect { frame ->
            forWords.trySend(frame)
            voice = voice.after(Loudness.levelDb(frame))
            frames++
            val lasted = frames * MILLIS_PER_FRAME
            val now = words.value
            // A phone that does not answer must not keep the reader waiting. The voice then decides alone.
            val waits = now == Words.LookingUp && lasted < LONGEST_LOOK_UP_MILLIS
            if (!waits && frames % FRAMES_PER_UPDATE == 0) {
                val text = (now as? Words.Told)?.text
                send(HeardSoFar(text, voice.voicedMillis, voice.quietMillis, voice.noiseDb, lasted))
            }
        }
    }.flowOn(workOn)

    private suspend fun followWords(
        language: VerseLanguage,
        sound: Channel<ShortArray>,
        words: MutableStateFlow<Words>,
    ) {
        if (wordListener.readiness(language) != ListenerReadiness.Ready) {
            words.value = Words.None
            return
        }
        words.value = Words.Told("")
        var finished = ""
        var toldSomething = true
        // The phone may take a long silence for the end. The reader decides when it is over, so it starts again.
        while (toldSomething) {
            toldSomething = false
            var inProgress = ""
            try {
                wordListener.listen(language, sound.receiveAsFlow()).collect { heard ->
                    toldSomething = true
                    if (heard.isFinal) finished = "$finished ${heard.text}".trim()
                    inProgress = if (heard.isFinal) "" else heard.text
                    words.value = Words.Told("$finished $inProgress".trim())
                }
            } catch (_: WordListenerFailed) {
                toldSomething = false
            }
            finished = "$finished $inProgress".trim()
        }
        words.value = Words.None
    }

    private sealed interface Words {
        data object LookingUp : Words
        data class Told(val text: String) : Words
        data object None : Words
    }

    private companion object {
        const val TEN_SECONDS_OF_FRAMES = 500
        const val MILLIS_PER_FRAME = 20L
        const val LONGEST_LOOK_UP_MILLIS = 3_000L

        /** Ten updates a second look instant and leave the phone in peace. */
        const val FRAMES_PER_UPDATE = 5
    }
}
