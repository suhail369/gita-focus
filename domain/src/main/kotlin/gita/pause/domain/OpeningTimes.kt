package gita.pause.domain

/** The stopwatch behind the brief's first budget: a pause appears in under one second, 19 times out of 20. */
data class OpeningTimes(private val millis: List<Long> = emptyList()) {

    fun plus(millis: Long): OpeningTimes = OpeningTimes(this.millis + millis)

    fun summary(): OpeningSummary {
        val underOneSecond = millis.count { it < ONE_SECOND }
        return OpeningSummary(
            count = millis.size,
            underOneSecond = underOneSecond,
            slowestMillis = millis.maxOrNull() ?: 0,
            passes = millis.size >= OPENS_NEEDED && underOneSecond * 20 >= millis.size * 19,
        )
    }

    private companion object {
        const val ONE_SECOND = 1_000L
        const val OPENS_NEEDED = 50
    }
}

data class OpeningSummary(
    val count: Int,
    val underOneSecond: Int,
    val slowestMillis: Long,
    val passes: Boolean,
)
