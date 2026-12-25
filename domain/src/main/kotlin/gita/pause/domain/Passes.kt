package gita.pause.domain

/**
 * Which chosen apps are open for now, and until when.
 *
 * Every time here counts from the moment the phone started, so changing the phone's clock cannot stretch a pass.
 */
data class Passes(private val endsAtMillis: Map<String, Long> = emptyMap()) {

    fun grant(app: String, nowMillis: Long, lengthMillis: Long): Passes =
        Passes(endsAtMillis + (app to nowMillis + lengthMillis))

    fun covers(app: String, nowMillis: Long): Boolean {
        val endsAt = endsAtMillis[app] ?: return false
        return nowMillis < endsAt
    }
}
