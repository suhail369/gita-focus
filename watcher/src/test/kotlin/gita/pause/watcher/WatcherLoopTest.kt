package gita.pause.watcher

import gita.pause.domain.Passes
import gita.pause.watcher.PretendPhone.Companion.CHOSEN
import gita.pause.watcher.PretendPhone.Companion.OURS
import gita.pause.watcher.PretendPhone.Companion.PAYMENT
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WatcherLoopTest {

    @Test
    fun `rests while the phone is not in use`() = runTest {
        val phone = PretendPhone(testScheduler).apply { inUse.value = false }
        watch(phone)

        pass(10_000)

        assertEquals(0, phone.reads)
    }

    @Test
    fun `rests while protection is off`() = runTest {
        val phone = PretendPhone(testScheduler).apply { setProtection(false) }
        watch(phone)

        pass(10_000)

        assertEquals(0, phone.reads)
    }

    @Test
    fun `turning protection off ends an open pause`() = runTest {
        val phone = PretendPhone(testScheduler)
        watch(phone)
        phone.resume(CHOSEN)
        pass(2_000)
        assertEquals(CHOSEN, phone.showingFor)

        phone.setProtection(false)
        pass(500)

        assertNull(phone.showingFor)
        assertEquals(1, phone.hiddenAt.size)
    }

    @Test
    fun `a pause on its way is called off when a payment app comes up`() = runTest {
        val phone = PretendPhone(testScheduler).apply { letsPauseOpen = false }
        watch(phone)
        phone.resume(CHOSEN)
        pass(500)
        assertEquals(CHOSEN, phone.onItsWay)

        phone.resume(PAYMENT)
        pass(500)

        assertNull(phone.onItsWay)
    }

    @Test
    fun `a pause on its way is not called off by its own screen coming up`() = runTest {
        val phone = PretendPhone(testScheduler).apply { letsPauseOpen = false }
        watch(phone)
        phone.resume(CHOSEN)
        pass(500)

        phone.resume(OURS)
        pass(500)

        assertEquals(CHOSEN, phone.onItsWay)
    }

    @Test
    fun `one tick is enough`() = runTest {
        val phone = PretendPhone(testScheduler)
        watch(phone)
        pass(1_000)
        phone.resume(CHOSEN)

        pass(500)

        assertEquals(listOf(PretendPhone.Shown(CHOSEN, dueSinceMillis = 1_000, atMillis = 1_500)), phone.shown)
    }

    @Test
    fun `an open pause is not asked for again`() = runTest {
        val phone = PretendPhone(testScheduler)
        watch(phone)
        phone.resume(CHOSEN)

        pass(10_000)

        assertEquals(1, phone.shown.size)
        assertEquals(emptyList<Long>(), phone.hiddenAt)
    }

    @Test
    fun `no news is not a crash`() = runTest {
        val phone = PretendPhone(testScheduler)
        val watching = watch(phone)

        pass(10_000)

        assertTrue(watching.isActive)
        assertEquals(21, phone.reads)
        assertEquals(emptyList<PretendPhone.Shown>(), phone.shown)
    }

    @Test
    fun `survives the clock moving back`() = runTest {
        val phone = PretendPhone(testScheduler)
        watch(phone)
        phone.resume(PAYMENT)
        pass(10_000)

        phone.moveClock(byMillis = -6_000)
        assertEquals(4_000, phone.wallMillis())
        pass(200)
        phone.resume(CHOSEN)
        pass(500)

        assertEquals(CHOSEN, phone.showingFor)
    }

    @Test
    fun `changing the clock does not stretch a pass`() = runTest {
        val phone = PretendPhone(testScheduler)
        phone.passes.value = Passes().grant(CHOSEN, nowMillis = 0, lengthMillis = 60_000)
        watch(phone)
        phone.resume(CHOSEN)
        pass(30_000)

        phone.moveClock(byMillis = -3_600_000)
        pass(29_500)
        assertNull(phone.showingFor)
        pass(500)

        assertEquals(CHOSEN, phone.showingFor)
    }

    @Test
    fun `a pause after a pass is timed from the last moment the app was allowed`() = runTest {
        val phone = PretendPhone(testScheduler)
        phone.passes.value = Passes().grant(CHOSEN, nowMillis = 0, lengthMillis = 60_000)
        watch(phone)
        phone.resume(CHOSEN)

        pass(60_000)

        assertEquals(listOf(PretendPhone.Shown(CHOSEN, dueSinceMillis = 59_500, atMillis = 60_000)), phone.shown)
    }

    @Test
    fun `a call holds the pause back until it ends`() = runTest {
        val phone = PretendPhone(testScheduler).apply { inCall = true }
        watch(phone)
        phone.resume(CHOSEN)
        pass(5_000)
        assertNull(phone.showingFor)

        phone.inCall = false
        pass(500)

        assertEquals(CHOSEN, phone.showingFor)
    }

    @Test
    fun `notices a phone that blocks the pause`() = runTest {
        val phone = PretendPhone(testScheduler).apply { letsPauseOpen = false }
        watch(phone)
        phone.resume(CHOSEN)

        pass(5_000)

        assertEquals(listOf(4), phone.blockedAfterShows)
        assertTrue(phone.record.value.openBlocked)
    }

    @Test
    fun `a pause that opens clears the blocked mark`() = runTest {
        val phone = PretendPhone(testScheduler).apply { letsPauseOpen = false }
        watch(phone)
        phone.resume(CHOSEN)
        pass(5_000)

        phone.letsPauseOpen = true
        pass(1_000)

        assertEquals(CHOSEN, phone.showingFor)
        assertFalse(phone.record.value.openBlocked)
    }

    @Test
    fun `leaves a sign of life`() = runTest {
        val phone = PretendPhone(testScheduler)
        watch(phone)

        pass(180_000)

        assertEquals(listOf(0L, 60_000L, 120_000L, 180_000L), phone.aliveAt)
    }

    private fun TestScope.watch(phone: PretendPhone): Job {
        val loop = WatcherLoop(source = phone, phone = phone, host = phone, ownApp = OURS)
        return backgroundScope.launch { loop.run() }.also { runCurrent() }
    }

    /** Lets this much time go by, including whatever happens in its last millisecond. */
    private fun TestScope.pass(millis: Long) {
        advanceTimeBy(millis)
        runCurrent()
    }
}
