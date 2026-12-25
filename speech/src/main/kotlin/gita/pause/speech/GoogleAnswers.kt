package gita.pause.speech

import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.speechrecognition.SpeechRecognizerResponse
import gita.pause.domain.DownloadProgress
import gita.pause.domain.HeardText
import gita.pause.domain.ListenerReadiness
import gita.pause.domain.WordListenerFailed
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.transform

/** An answer we do not know means that this phone gets the voice check, which always works. */
internal fun readinessOf(@FeatureStatus status: Int): ListenerReadiness = when (status) {
    FeatureStatus.AVAILABLE -> ListenerReadiness.Ready
    FeatureStatus.DOWNLOADABLE -> ListenerReadiness.NeedsDownload
    FeatureStatus.DOWNLOADING -> ListenerReadiness.Downloading
    else -> ListenerReadiness.NotOnThisPhone
}

internal fun Flow<DownloadStatus>.asDownloadProgress(): Flow<DownloadProgress> = flow {
    var bytesInAll = 0L
    collect { status ->
        when (status) {
            is DownloadStatus.DownloadStarted -> {
                bytesInAll = status.bytesToDownload
                emit(percentOf(0, bytesInAll))
            }
            is DownloadStatus.DownloadProgress -> emit(percentOf(status.totalBytesDownloaded, bytesInAll))
            is DownloadStatus.DownloadCompleted -> emit(DownloadProgress.Done)
            is DownloadStatus.DownloadFailed -> emit(DownloadProgress.Failed)
        }
    }
}

private fun percentOf(bytes: Long, bytesInAll: Long): DownloadProgress.Percent {
    if (bytesInAll <= 0) return DownloadProgress.Percent(null)
    return DownloadProgress.Percent((bytes * 100 / bytesInAll).toInt().coerceIn(0, 100))
}

internal fun Flow<SpeechRecognizerResponse>.asHeardText(): Flow<HeardText> = transform { answer ->
    when (answer) {
        is SpeechRecognizerResponse.PartialTextResponse -> emit(HeardText(answer.text, isFinal = false))
        is SpeechRecognizerResponse.FinalTextResponse -> emit(HeardText(answer.text, isFinal = true))
        is SpeechRecognizerResponse.ErrorResponse -> throw WordListenerFailed(answer.e.errorCode)
        // Our own voice check measures the loudness, and the end of the flow says that listening is over.
        is SpeechRecognizerResponse.AudioLevelResponse, is SpeechRecognizerResponse.CompletedResponse -> Unit
    }
}
