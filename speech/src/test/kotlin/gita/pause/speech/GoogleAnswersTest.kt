package gita.pause.speech

import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.common.GenAiException
import com.google.mlkit.genai.speechrecognition.SpeechRecognizerResponse
import gita.pause.domain.DownloadProgress
import gita.pause.domain.HeardText
import gita.pause.domain.ListenerReadiness
import gita.pause.domain.WordListenerFailed
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test

class GoogleAnswersTest {

    @Test
    fun `a download counts up to done`() = runTest {
        val steps = flowOf(
            DownloadStatus.DownloadStarted(bytesToDownload = 200),
            DownloadStatus.DownloadProgress(totalBytesDownloaded = 50),
            DownloadStatus.DownloadProgress(totalBytesDownloaded = 200),
            DownloadStatus.DownloadCompleted,
        )

        assertEquals(
            listOf(percent(0), percent(25), percent(100), DownloadProgress.Done),
            steps.asDownloadProgress().toList(),
        )
    }

    @Test
    fun `a download of unknown size shows no number`() = runTest {
        val steps = flowOf(
            DownloadStatus.DownloadProgress(totalBytesDownloaded = 50),
            DownloadStatus.DownloadStarted(bytesToDownload = 0),
            DownloadStatus.DownloadProgress(totalBytesDownloaded = 50),
        )

        assertEquals(List(3) { percent(null) }, steps.asDownloadProgress().toList())
    }

    @Test
    fun `a download larger than announced stays at 100`() = runTest {
        val steps = flowOf(
            DownloadStatus.DownloadStarted(bytesToDownload = 200),
            DownloadStatus.DownloadProgress(totalBytesDownloaded = 300),
        )

        assertEquals(listOf(percent(0), percent(100)), steps.asDownloadProgress().toList())
    }

    @Test
    fun `a download that fails says so`() = runTest {
        val steps = flowOf(DownloadStatus.DownloadFailed(problem()))

        assertEquals(listOf(DownloadProgress.Failed), steps.asDownloadProgress().toList())
    }

    @Test
    fun `heard text comes through, first loose and then final`() = runTest {
        val answers = flowOf(
            SpeechRecognizerResponse.PartialTextResponse("the tea"),
            SpeechRecognizerResponse.FinalTextResponse("The tea is hot.", emptyList()),
            SpeechRecognizerResponse.CompletedResponse,
        )

        assertEquals(
            listOf(HeardText("the tea", isFinal = false), HeardText("The tea is hot.", isFinal = true)),
            answers.asHeardText().toList(),
        )
    }

    @Test
    fun `an error carries its number and nothing that was said`() {
        val answers = flowOf(SpeechRecognizerResponse.ErrorResponse(problem()))

        val failure = assertThrows(WordListenerFailed::class.java) { runTest { answers.asHeardText().toList() } }

        assertEquals(GenAiException.ErrorCode.BUSY, failure.code)
        assertFalse(failure.message!!.contains("secret"))
    }

    @Test
    fun `every status has a meaning, and an unknown one means the voice check`() {
        assertEquals(ListenerReadiness.Ready, readinessOf(FeatureStatus.AVAILABLE))
        assertEquals(ListenerReadiness.NeedsDownload, readinessOf(FeatureStatus.DOWNLOADABLE))
        assertEquals(ListenerReadiness.Downloading, readinessOf(FeatureStatus.DOWNLOADING))
        assertEquals(ListenerReadiness.NotOnThisPhone, readinessOf(FeatureStatus.UNAVAILABLE))
        assertEquals(ListenerReadiness.NotOnThisPhone, readinessOf(99))
    }

    private fun percent(value: Int?) = DownloadProgress.Percent(value)

    private fun problem() = GenAiException("secret words", null, GenAiException.ErrorCode.BUSY)
}
