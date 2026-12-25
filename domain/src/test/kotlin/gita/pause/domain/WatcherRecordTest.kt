package gita.pause.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WatcherRecordTest {

    private val aliveAtNoon = WatcherRecord(protectionOn = true, lastAliveAtMillis = NOON)

    @Test
    fun `silent since the phone started means the phone stopped it`() =
        assertTrue(aliveAtNoon.wasStoppedByPhone(phoneStartedAtMillis = NOON - 1, watcherRunning = false))

    @Test
    fun `a restarted phone did not stop it`() =
        assertFalse(aliveAtNoon.wasStoppedByPhone(phoneStartedAtMillis = NOON + 1, watcherRunning = false))

    @Test
    fun `a running watcher was not stopped`() =
        assertFalse(aliveAtNoon.wasStoppedByPhone(phoneStartedAtMillis = NOON - 1, watcherRunning = true))

    @Test
    fun `with protection off nothing was stopped`() =
        assertFalse(
            aliveAtNoon.copy(protectionOn = false)
                .wasStoppedByPhone(phoneStartedAtMillis = NOON - 1, watcherRunning = false),
        )

    private companion object {
        const val NOON = 43_200_000L
    }
}
