package gita.pause.domain

import kotlin.math.roundToLong

private const val WORDS_ALOUD_PER_SECOND = 2.3
private const val WORDS_SILENT_PER_SECOND = 3.0

/** How long this many words take to read aloud (brief, section 6). */
fun readingAloudMillis(words: Int): Long = (words / WORDS_ALOUD_PER_SECOND * 1_000).roundToLong()

/** The voice that is enough on a phone that cannot tell words: 60% of the time it takes to read them aloud. */
fun voiceNeededMillis(words: Int): Long = (words * 0.6 / WORDS_ALOUD_PER_SECOND * 1_000).roundToLong()

/** How long this many words take to read silently, never under 5 seconds or over 15. */
fun silentReadingMillis(words: Int): Long =
    (words / WORDS_SILENT_PER_SECOND * 1_000).roundToLong().coerceIn(5_000, 15_000)
