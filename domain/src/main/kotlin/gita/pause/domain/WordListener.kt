package gita.pause.domain

import kotlinx.coroutines.flow.Flow

/** Turns speech into words on the phone itself. What it hears is shown and forgotten: never stored, logged or sent. */
interface WordListener {

    suspend fun readiness(language: VerseLanguage): ListenerReadiness

    /** Lets the phone fetch the language once. Ends with [DownloadProgress.Done] or [DownloadProgress.Failed]. */
    fun download(language: VerseLanguage): Flow<DownloadProgress>

    /**
     * Listens to [sound] until it ends, and fails with [WordListenerFailed] if the phone gives up. The sound comes
     * from outside, so that the voice check can judge the same reading.
     */
    fun listen(language: VerseLanguage, sound: Flow<ShortArray>): Flow<HeardText>
}

enum class ListenerReadiness { Ready, NeedsDownload, Downloading, NotOnThisPhone }

sealed interface DownloadProgress {

    /** The value is empty while the phone does not say how large the download is. */
    data class Percent(val value: Int?) : DownloadProgress

    data object Done : DownloadProgress

    data object Failed : DownloadProgress
}

/** One stretch of speech. The text may still change until it is final. Then the next stretch begins. */
data class HeardText(val text: String, val isFinal: Boolean)

/** Holds a number only, so that nothing a person said can end up in an error report. */
class WordListenerFailed(val code: Int) : Exception("The word listener stopped with code $code")
