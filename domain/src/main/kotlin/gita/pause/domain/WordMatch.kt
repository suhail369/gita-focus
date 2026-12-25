package gita.pause.domain

/**
 * How much of a verse was heard: the places of its words that matched, and whether that is enough. The places are
 * also the words that light up.
 */
data class WordMatch(val matched: Set<Int>, val enough: Boolean)

/**
 * Finds the most words that stand in the same order in both lists, skipping whatever does not fit. Half of the verse
 * is enough (brief, section 6). Both lists come from [wordsOf].
 */
fun matchWords(verse: List<String>, heard: List<String>): WordMatch {
    val best = mostMatches(verse, heard)
    val matched = mutableSetOf<Int>()
    var v = 0
    var h = 0
    while (v < verse.size && h < heard.size) {
        val fit = fitsAt(verse, heard, v, h)
            .firstOrNull { best[v][h] == it.verseWords + best[v + it.verseWords][h + it.heardWords] }
        when {
            fit != null -> {
                matched += v until v + fit.verseWords
                v += fit.verseWords
                h += fit.heardWords
            }
            // Passing over a heard word first keeps the match as early in the verse as it can be.
            best[v][h] == best[v][h + 1] -> h++
            else -> v++
        }
    }
    return WordMatch(matched, enough = matched.size * 2 >= verse.size)
}

/** How many words of the verse, and how many heard words, make up one match. */
private enum class Fit(val verseWords: Int, val heardWords: Int) {
    Same(1, 1),
    SplitByThePhone(1, 2),
    JoinedByThePhone(2, 1),
}

/** For every place in both lists, the most verse words that can still match from there to the end. */
private fun mostMatches(verse: List<String>, heard: List<String>): Array<IntArray> {
    val best = Array(verse.size + 1) { IntArray(heard.size + 1) }
    for (v in verse.indices.reversed()) {
        for (h in heard.indices.reversed()) {
            val withFit = fitsAt(verse, heard, v, h)
                .maxOfOrNull { it.verseWords + best[v + it.verseWords][h + it.heardWords] }
            best[v][h] = maxOf(best[v + 1][h], best[v][h + 1], withFit ?: 0)
        }
    }
    return best
}

private fun fitsAt(verse: List<String>, heard: List<String>, v: Int, h: Int): List<Fit> = Fit.entries.filter { fit ->
    when (fit) {
        Fit.Same -> verse[v] == heard[h]
        Fit.SplitByThePhone -> h + 1 < heard.size && verse[v] == heard[h] + heard[h + 1]
        Fit.JoinedByThePhone -> v + 1 < verse.size && verse[v] + verse[v + 1] == heard[h]
    }
}
