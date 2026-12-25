package gita.pause.speech

import android.os.Build
import androidx.annotation.RequiresApi
import com.google.mlkit.genai.common.GenAiException
import com.google.mlkit.genai.common.audio.AudioSource
import com.google.mlkit.genai.speechrecognition.SpeechRecognition
import com.google.mlkit.genai.speechrecognition.SpeechRecognizer
import com.google.mlkit.genai.speechrecognition.SpeechRecognizerOptions
import com.google.mlkit.genai.speechrecognition.speechRecognizerOptions
import com.google.mlkit.genai.speechrecognition.speechRecognizerRequest
import gita.pause.domain.DownloadProgress
import gita.pause.domain.HeardText
import gita.pause.domain.ListenerReadiness
import gita.pause.domain.VerseLanguage
import gita.pause.domain.WordListener
import gita.pause.domain.WordListenerFailed
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Google's on-device speech recognition, in the mode that needs no special chip. It exists from Android 12 on. */
class GoogleWordListener : WordListener {

    override suspend fun readiness(language: VerseLanguage): ListenerReadiness {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return ListenerReadiness.NotOnThisPhone
        return try {
            recognizerFor(language).use { readinessOf(it.checkStatus()) }
        } catch (_: GenAiException) {
            ListenerReadiness.NotOnThisPhone
        }
    }

    override fun download(language: VerseLanguage): Flow<DownloadProgress> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return flowOf(DownloadProgress.Failed)
        return flow { recognizerFor(language).use { emitAll(it.download().asDownloadProgress()) } }
            .catch { problem -> if (problem is GenAiException) emit(DownloadProgress.Failed) else throw problem }
    }

    override fun listen(language: VerseLanguage, sound: Flow<ShortArray>): Flow<HeardText> = channelFlow {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            throw WordListenerFailed(GenAiException.ErrorCode.NOT_SUPPORTED)
        }
        recognizerFor(language).use { recognizer ->
            SoundPipe().use { pipe ->
                val feeding = launch(Dispatchers.IO) {
                    pipe.carry(sound)
                    recognizer.stopRecognition()
                }
                try {
                    recognizer.startRecognition(requestFor(pipe)).asHeardText().collect { send(it) }
                } finally {
                    // The microphone has to be let go before anyone is told that listening is over.
                    withContext(NonCancellable) { feeding.cancelAndJoin() }
                }
            }
        }
    }.catch { problem -> throw if (problem is GenAiException) WordListenerFailed(problem.errorCode) else problem }

    @RequiresApi(Build.VERSION_CODES.S)
    private fun requestFor(pipe: SoundPipe) = speechRecognizerRequest {
        audioSource = AudioSource.fromPfd(pipe.readEnd, AudioSource.Mode.STREAMING)
    }

    private fun recognizerFor(language: VerseLanguage): SpeechRecognizer = SpeechRecognition.getClient(
        speechRecognizerOptions {
            preferredMode = SpeechRecognizerOptions.Mode.MODE_BASIC
            locale = when (language) {
                VerseLanguage.Hindi -> Locale.forLanguageTag("hi-IN")
                // The only English that this mode lists.
                VerseLanguage.English -> Locale.US
            }
        },
    )
}
