package gita.pause.domain

import gita.pause.domain.AppEvent.Kind.Paused
import gita.pause.domain.AppEvent.Kind.Resumed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FrontAppStateTest {

    @Test
    fun `newest resumed app is in front`() {
        val front = frontAfter(resumed(CHOSEN, 100), resumed(PAYMENT, 200))

        assertEquals(PAYMENT, front.app)
    }

    @Test
    fun `a paused app is not in front`() {
        val front = frontAfter(resumed(CHOSEN, 100), paused(CHOSEN, 200))

        assertNull(front.app)
        assertEquals(CHOSEN, front.behind)
    }

    @Test
    fun `changing screens keeps the app in front`() {
        val front = frontAfter(
            resumed(CHOSEN, 100, screen = "one"),
            paused(CHOSEN, 200, screen = "one"),
            resumed(CHOSEN, 210, screen = "two"),
        )

        assertEquals(CHOSEN, front.app)
        assertEquals(100, front.sinceMillis)
    }

    @Test
    fun `coming back later is a new visit`() {
        val front = frontAfter(resumed(CHOSEN, 100), paused(CHOSEN, 200), resumed(CHOSEN, 5_000), readAt = 5_400)

        assertEquals(CHOSEN, front.app)
        assertEquals(5_000, front.sinceMillis)
    }

    @Test
    fun `a gap of one second between screens is still the same visit`() {
        val sameVisit = frontAfter(resumed(CHOSEN, 100), paused(CHOSEN, 200), resumed(CHOSEN, 1_200), readAt = 1_500)
        val newVisit = frontAfter(resumed(CHOSEN, 100), paused(CHOSEN, 200), resumed(CHOSEN, 1_201), readAt = 1_500)

        assertEquals(100, sameVisit.sinceMillis)
        assertEquals(1_201, newVisit.sinceMillis)
    }

    @Test
    fun `events are sorted by time`() {
        val front = frontAfter(resumed(PAYMENT, 250), resumed(CHOSEN, 100))

        assertEquals(PAYMENT, front.app)
    }

    @Test
    fun `a late pause does not clear the new app`() {
        val front = frontAfter(resumed(CHOSEN, 100), resumed(PAYMENT, 250), paused(CHOSEN, 200))

        assertEquals(PAYMENT, front.app)
    }

    @Test
    fun `an app that pauses after the next one resumed does not clear it`() {
        val front = frontAfter(resumed(CHOSEN, 100), resumed(PAYMENT, 250), paused(CHOSEN, 260))

        assertEquals(PAYMENT, front.app)
    }

    @Test
    fun `our pause remembers the app behind it`() {
        val front = frontAfter(resumed(CHOSEN, 100), paused(CHOSEN, 200), resumed(OURS, 210))

        assertEquals(OURS, front.app)
        assertEquals(CHOSEN, front.behind)
    }

    @Test
    fun `Android's question about a permission is not another app`() {
        val question = "com.android.permissioncontroller.permission.ui.GrantPermissionsActivity"
        val asked = listOf(resumed(CHOSEN, 100), resumed(OURS, 210), paused(OURS, 300), resumed(ANDROID, 310, question))
        val answered = asked + paused(ANDROID, 900, question) + resumed(OURS, 910)

        assertEquals(CHOSEN, frontAfter(*asked.toTypedArray()).behind)
        assertNull(frontAfter(*asked.toTypedArray()).app)
        assertEquals(OURS, frontAfter(*answered.toTypedArray(), readAt = 1_000).app)
        assertEquals(CHOSEN, frontAfter(*answered.toTypedArray(), readAt = 1_000).behind)
    }

    @Test
    fun `Android's question about the microphone switch of the whole phone is not another app`() {
        val question = "com.android.systemui.sensorprivacy.SensorUseStartedActivity"
        val state = frontAfter(resumed(CHOSEN, 100), resumed(OURS, 210), paused(OURS, 300), resumed(ANDROID, 310, question))

        assertNull(state.app)
        assertEquals(CHOSEN, state.behind)
    }

    @Test
    fun `a late event takes its right place`() {
        val state = start
            .after(listOf(resumed(CHOSEN, 100), resumed(OURS, 500)), nowMillis = 600, ownApp = OURS)
            .after(
                listOf(resumed(CHOSEN, 100), resumed(OURS, 500), resumed(PAYMENT, 450)),
                nowMillis = 1_100,
                ownApp = OURS,
            )

        assertEquals(OURS, state.current.app)
        assertEquals(PAYMENT, state.current.behind)
    }

    @Test
    fun `reading the same events twice changes nothing`() {
        val events = listOf(resumed(CHOSEN, 100), paused(CHOSEN, 200), resumed(PAYMENT, 250))
        val once = start.after(events, nowMillis = 600, ownApp = OURS)
        val twice = once.after(events, nowMillis = 1_100, ownApp = OURS)

        assertEquals(once.current, twice.current)
    }

    @Test
    fun `the picture survives a quiet spell`() {
        val state = start
            .after(listOf(resumed(CHOSEN, 100)), nowMillis = 600, ownApp = OURS)
            .after(listOf(resumed(CHOSEN, 100)), nowMillis = 3_600, ownApp = OURS)
            .after(emptyList(), nowMillis = 4_200, ownApp = OURS)

        assertEquals(CHOSEN, state.current.app)
        assertEquals(100, state.current.sinceMillis)
        assertEquals(1_200, state.readFromMillis)
    }

    @Test
    fun `the first read looks back to the phone's start`() {
        val state = FrontAppState.startingAt(nowMillis = 100_000_000, phoneStartedAtMillis = 40_000_000)

        assertEquals(40_000_000, state.readFromMillis)
    }

    @Test
    fun `the first read looks back a day at most`() {
        val state = FrontAppState.startingAt(nowMillis = 200_000_000, phoneStartedAtMillis = 40_000_000)

        assertEquals(113_600_000, state.readFromMillis)
    }

    @Test
    fun `the clock moved back`() {
        val state = start.after(emptyList(), nowMillis = 10_000, ownApp = OURS)

        assertEquals(7_000, state.readFromMillis)
        assertTrue(state.clockWentBack(nowMillis = 4_000))
        assertFalse(state.clockWentBack(nowMillis = 10_500))
    }

    private val start = FrontAppState.startingAt(nowMillis = 0, phoneStartedAtMillis = 0)

    private fun frontAfter(vararg events: AppEvent, readAt: Long = 600): Front =
        start.after(events.toList(), nowMillis = readAt, ownApp = OURS).current

    private fun resumed(app: String, atMillis: Long, screen: String = "one") = AppEvent(app, screen, Resumed, atMillis)

    private fun paused(app: String, atMillis: Long, screen: String = "one") = AppEvent(app, screen, Paused, atMillis)

    private companion object {
        const val CHOSEN = "chosen.app"
        const val PAYMENT = "payment.app"
        const val OURS = "our.app"
        const val ANDROID = "permission.app"
    }
}
