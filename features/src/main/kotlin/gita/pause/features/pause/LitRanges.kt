package gita.pause.features.pause

import androidx.compose.ui.text.TextRange
import gita.pause.domain.VerseLanguage
import gita.pause.domain.wordPlaces

/** The parts of the text that light up. Matched words that follow each other share one marker, with their punctuation. */
internal fun litRanges(text: String, language: VerseLanguage, matched: Set<Int>): List<TextRange> {
    val places = wordPlaces(text, language)
    val runs = mutableListOf<IntRange>()
    matched.sorted().filter { it in places.indices }.forEach { word ->
        val last = runs.lastOrNull()
        if (last != null && last.last == word - 1) runs[runs.lastIndex] = last.first..word else runs += word..word
    }
    return runs.map { run ->
        val from = if (run.first == 0) 0 else places[run.first - 1].last + 1
        val until = if (run.last == places.lastIndex) text.length else places[run.last + 1].first
        val start = text.lastSpaceBefore(places[run.first].first, notBefore = from)
        val end = text.firstSpaceAfter(places[run.last].last + 1, notAfter = until)
        TextRange(start, end)
    }
}

private fun String.lastSpaceBefore(place: Int, notBefore: Int): Int {
    var start = place
    while (start > notBefore && !this[start - 1].isWhitespace()) start--
    // What stands between two joined words belongs to the first of them.
    return if (start == notBefore && start > 0) place else start
}

private fun String.firstSpaceAfter(place: Int, notAfter: Int): Int {
    var end = place
    while (end < notAfter && !this[end].isWhitespace()) end++
    return end
}
