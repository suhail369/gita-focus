package gita.pause.app

import gita.pause.domain.DownloadProgress
import gita.pause.domain.HeardText
import gita.pause.domain.ListenerReadiness
import gita.pause.domain.VerseLanguage
import gita.pause.domain.VerseLanguage.English
import gita.pause.domain.VerseLanguage.Hindi
import gita.pause.domain.WordListener
import gita.pause.features.testscreen.LanguageOnPhone
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LanguageDownloadsTest {

    private val phone = PretendPhone()

    @Test
    fun `each language shows whether the phone knows it`() = runTest {
        val downloads = LanguageDownloads(phone, backgroundScope)
        downloads.lookAgain()
        runCurrent()

        val expected = mapOf(
            Hindi to LanguageOnPhone.Known(ListenerReadiness.NeedsDownload),
            English to LanguageOnPhone.Known(ListenerReadiness.Ready),
        )
        assertEquals(expected, downloads.languages.value)
    }

    @Test
    fun `a download shows its progress and ends with what the phone says`() = runTest {
        val downloads = LanguageDownloads(phone, backgroundScope)
        downloads.start(Hindi)
        downloads.start(Hindi)
        runCurrent()
        assertEquals(LanguageOnPhone.Coming(percent = null), downloads.languages.value[Hindi])
        assertEquals("one tap too many starts nothing new", 1, phone.timesAsked)

        phone.progress.send(DownloadProgress.Percent(40))
        runCurrent()
        assertEquals(LanguageOnPhone.Coming(percent = 40), downloads.languages.value[Hindi])

        downloads.lookAgain()
        runCurrent()
        assertEquals(LanguageOnPhone.Coming(percent = 40), downloads.languages.value[Hindi])

        phone.readiness[Hindi] = ListenerReadiness.Ready
        phone.progress.send(DownloadProgress.Done)
        phone.progress.close()
        runCurrent()
        assertEquals(LanguageOnPhone.Known(ListenerReadiness.Ready), downloads.languages.value[Hindi])
    }

    @Test
    fun `a failed download says so and can be tried again`() = runTest {
        val downloads = LanguageDownloads(phone, backgroundScope)
        downloads.start(Hindi)
        phone.progress.send(DownloadProgress.Failed)
        phone.progress.close()
        runCurrent()
        assertEquals(LanguageOnPhone.Failed, downloads.languages.value[Hindi])

        downloads.start(Hindi)
        runCurrent()
        assertEquals(2, phone.timesAsked)
    }

    private class PretendPhone : WordListener {
        val readiness = mutableMapOf(Hindi to ListenerReadiness.NeedsDownload, English to ListenerReadiness.Ready)
        var progress = Channel<DownloadProgress>(Channel.UNLIMITED)
        var timesAsked = 0

        override suspend fun readiness(language: VerseLanguage) = readiness.getValue(language)

        override fun download(language: VerseLanguage): Flow<DownloadProgress> {
            timesAsked++
            return progress.receiveAsFlow()
        }

        override fun listen(language: VerseLanguage, sound: Flow<ShortArray>): Flow<HeardText> = emptyFlow()
    }
}
