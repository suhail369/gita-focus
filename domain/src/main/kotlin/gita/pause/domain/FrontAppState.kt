package gita.pause.domain

/**
 * Works out which app is in front from Android's list of screen changes.
 *
 * Android can report a change late, so the last few seconds are read again every time. The state keeps the
 * picture from just before those seconds and replays them on top of it. Reading a change twice is then
 * harmless, and a late one still lands in its right place.
 */
class FrontAppState private constructor(
    val readFromMillis: Long,
    private val settled: Picture,
    private val latest: Picture,
) {
    val current: Front get() = latest.front

    /** `events` holds everything Android knows from `readFromMillis` up to now, in any order. */
    fun after(events: List<AppEvent>, nowMillis: Long, ownApp: String): FrontAppState {
        val inOrder = events.filterNot { it.isAndroidsQuestion }.sortedBy { it.atMillis }
        val nextReadFrom = maxOf(readFromMillis, nowMillis - READ_AGAIN_MILLIS)
        return FrontAppState(
            readFromMillis = nextReadFrom,
            settled = settled.after(inOrder.filter { it.atMillis < nextReadFrom }, ownApp),
            latest = settled.after(inOrder, ownApp),
        )
    }

    /**
     * Android's own question about the microphone stands on top of the app that asked. Taken for an app of its own, it
     * would end the pause that needs the answer. The second one comes when the microphone is off for the whole phone.
     */
    private val AppEvent.isAndroidsQuestion: Boolean
        get() = screen != null && ANDROIDS_QUESTIONS.any(screen::endsWith)

    /** True when the phone's clock was set back so far that new changes would fall before the reading window. */
    fun clockWentBack(nowMillis: Long): Boolean = nowMillis < readFromMillis

    private data class Picture(val front: Front, val visit: Visit?) {

        fun after(events: List<AppEvent>, ownApp: String): Picture =
            events.fold(this) { picture, event ->
                when (event.kind) {
                    AppEvent.Kind.Resumed -> picture.resumed(event, ownApp)
                    AppEvent.Kind.Paused -> picture.paused(event)
                }
            }

        private fun resumed(event: AppEvent, ownApp: String): Picture {
            val visit = visit?.takeIf { it.goesOnWith(event) } ?: Visit(event.app, sinceMillis = event.atMillis)
            return Picture(
                front = Front(
                    app = event.app,
                    screen = event.screen,
                    sinceMillis = visit.sinceMillis,
                    behind = if (event.app == ownApp) front.behind else event.app,
                ),
                visit = visit.copy(leftAtMillis = null),
            )
        }

        /** Only the screen in front can leave it. The pause of an older screen often arrives after the next one opened. */
        private fun paused(event: AppEvent): Picture {
            if (event.app != front.app || event.screen != front.screen) return this
            return Picture(
                front = Front(app = null, screen = null, sinceMillis = event.atMillis, behind = front.behind),
                visit = visit?.copy(leftAtMillis = event.atMillis),
            )
        }
    }

    /** One stay in an app. Moving between two screens of the same app leaves a short gap that is still one stay. */
    private data class Visit(val app: String, val sinceMillis: Long, val leftAtMillis: Long? = null) {

        fun goesOnWith(event: AppEvent): Boolean =
            event.app == app && (leftAtMillis == null || event.atMillis - leftAtMillis <= SCREEN_CHANGE_MILLIS)
    }

    companion object {
        private val ANDROIDS_QUESTIONS =
            listOf(".permission.ui.GrantPermissionsActivity", ".sensorprivacy.SensorUseStartedActivity")
        private const val READ_AGAIN_MILLIS = 3_000L
        private const val SCREEN_CHANGE_MILLIS = 1_000L
        private const val LOOK_BACK_MILLIS = 24 * 60 * 60 * 1_000L

        /** Starts with an empty picture and looks far enough back to find the app that is already open. */
        fun startingAt(nowMillis: Long, phoneStartedAtMillis: Long): FrontAppState {
            val nothing = Picture(Front(app = null, screen = null, sinceMillis = 0, behind = null), visit = null)
            return FrontAppState(
                readFromMillis = maxOf(phoneStartedAtMillis, nowMillis - LOOK_BACK_MILLIS),
                settled = nothing,
                latest = nothing,
            )
        }
    }
}
