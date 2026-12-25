package gita.pause.data

import gita.pause.domain.WatcherRecord
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class WatcherSettingsTest {

    @get:Rule
    val folder = TemporaryFolder()
    private val file by lazy { folder.root.resolve("watcher.preferences_pb") }

    @Test
    fun `protection starts off and no app is chosen`() = runTest {
        assertEquals(WatcherRecord(), settings().record.first())
    }

    @Test
    fun `everything saved is still there after the app was stopped`() = runTest {
        val firstRun = Job()
        with(settings(firstRun)) {
            setChosenApp("chosen.app")
            setProtection(true)
            markStopped()
            markStopped()
            setOpenBlocked(true)
            markAlive(1_234)
        }
        firstRun.cancelAndJoin()

        assertEquals(
            WatcherRecord(
                protectionOn = true,
                chosenApp = "chosen.app",
                lastAliveAtMillis = 1_234,
                timesStopped = 2,
                openBlocked = true,
            ),
            settings().record.first(),
        )
    }

    @Test
    fun `one stop is counted once`() = runTest {
        val settings = settings()
        settings.setProtection(true)
        settings.markAlive(1_234)
        assertTrue(settings.record.first().wasStoppedByPhone(phoneStartedAtMillis = 1_000, watcherRunning = false))

        settings.markStopped()

        assertFalse(settings.record.first().wasStoppedByPhone(phoneStartedAtMillis = 1_000, watcherRunning = false))
    }

    @Test
    fun `a damaged file does not stop the app`() = runTest {
        file.writeText("not a settings file")

        assertEquals(WatcherRecord(), settings().record.first())
    }

    /** One run of the app. Two runs must not hold the same file open, so the first one's job has to end first. */
    private fun TestScope.settings(run: Job = Job(backgroundScope.coroutineContext[Job])) =
        WatcherSettings.on(CoroutineScope(backgroundScope.coroutineContext + run)) { file }
}
