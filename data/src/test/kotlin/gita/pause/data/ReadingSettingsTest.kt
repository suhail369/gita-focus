package gita.pause.data

import gita.pause.domain.ReadingChoices
import gita.pause.domain.VerseLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ReadingSettingsTest {

    @get:Rule
    val folder = TemporaryFolder()
    private val file by lazy { folder.root.resolve("reading.preferences_pb") }

    @Test
    fun `nothing is chosen at first`() = runTest {
        assertEquals(ReadingChoices(language = null, microphoneRefused = false), settings().choices.first())
    }

    @Test
    fun `everything saved is still there after the app was stopped`() = runTest {
        val firstRun = Job()
        with(settings(firstRun)) {
            setLanguage(VerseLanguage.Hindi)
            setMicrophoneRefused(true)
        }
        firstRun.cancelAndJoin()

        assertEquals(ReadingChoices(VerseLanguage.Hindi, microphoneRefused = true), settings().choices.first())
    }

    @Test
    fun `a damaged file does not stop the app`() = runTest {
        file.writeText("not a settings file")

        assertEquals(ReadingChoices(), settings().choices.first())
    }

    /** One run of the app. Two runs must not hold the same file open, so the first one's job has to end first. */
    private fun TestScope.settings(run: Job = Job(backgroundScope.coroutineContext[Job])) =
        ReadingSettings.on(CoroutineScope(backgroundScope.coroutineContext + run)) { file }
}
