package gita.pause.domain

import java.text.Normalizer

/**
 * The words of a text, spelled in one plain way, so that a verse and what the phone heard can be compared.
 *
 * Both sides go through the same rules. A rule may therefore turn a word into something no dictionary holds, as long
 * as it never makes two different words look the same. Only for comparing: this text is never shown.
 */
fun wordsOf(text: String, language: VerseLanguage): List<String> {
    // Splits every letter from its marks, so a mark can be taken away or changed wherever it stands.
    val apart = Normalizer.normalize(text, Normalizer.Form.NFD).lowercase()
    val plain = when (language) {
        VerseLanguage.Hindi -> hindiSigns.fold(apart) { word, rule -> rule.applyTo(word) }
        VerseLanguage.English -> englishSigns.fold(apart) { word, rule -> rule.applyTo(word) }
    }
    val spelling = when (language) {
        VerseLanguage.Hindi -> hindiSpelling
        VerseLanguage.English -> englishSpelling
    }
    return plain.split(notInAWord)
        .filter { it.isNotEmpty() }
        .map { word -> spelling.fold(word) { spelled, rule -> rule.applyTo(spelled) } }
}

/**
 * Where each word of [wordsOf] stands in the text, one place for one word, so that a heard word can light up in the
 * text as it was written.
 */
fun wordPlaces(text: String, language: VerseLanguage): List<IntRange> {
    val inAWord = when (language) {
        VerseLanguage.Hindi -> hindiWord
        VerseLanguage.English -> englishWord
    }
    return inAWord.findAll(text).map { it.range }
        .filter { wordsOf(text.substring(it), language).isNotEmpty() }
        .toList()
}

private class SpellingRule(pattern: String, private val replacement: String) {
    private val regex = Regex(pattern)

    fun applyTo(text: String): String = regex.replace(text, replacement)
}

private val notInAWord = Regex("[^\\p{L}\\p{M}\\p{N}]+")

// The signs that the rules below take out of the middle of a word are part of it here.
private val hindiWord = Regex("[\\p{L}\\p{M}\\p{N}\u200C\u200D]+")
private val englishWord = Regex("[\\p{L}\\p{M}\\p{N}'’‘ʼ]+")

private val hindiSigns = listOf(
    // The dot below, the visarga and the invisible joiners.
    SpellingRule("[\u093C\u0903\u200C\u200D]", ""),
    SpellingRule("\u0901", "\u0902"),
    // A nasal letter in front of a letter of its own family is the same sound as the dot above.
    SpellingRule("ङ्(?=[क-घ])|ञ्(?=[च-झ])|ण्(?=[ट-ढ])|न्(?=[त-ध])|म्(?=[प-भ])", "\u0902"),
) + ('०'..'९').map { SpellingRule("$it", "${it - '०'}") }

private val hindiSpelling = listOf(
    // गये and गए, नयी and नई. Not after a half letter, where the य belongs to the word.
    SpellingRule("(?<=[^\u094D])ये(?=\u0902?$)", "ए"),
    SpellingRule("(?<=[^\u094D])यी(?=\u0902?$)", "ई"),
)

private val englishSigns = listOf(
    SpellingRule("[\\p{M}'’‘ʼ]", ""),
)

// The number of letters asked for in front keeps short words apart, such as four and for, or filled and filed.
private val englishSpelling = listOf(
    SpellingRule("(?<=[a-z]{3})([iy])z(?=[aei])", "$1s"),
    SpellingRule("(?<=[a-z]{3}|^od)our", "or"),
    SpellingRule("(?<=[a-z]{2}[bt])red$", "ered"),
    SpellingRule("(?<=[a-z]{2}[bt])re(?=s?$)", "er"),
    SpellingRule("(?<=[a-z]{4})ll|ll(?=ful)", "l"),
    SpellingRule("ence", "ense"),
    SpellingRule("^practis", "practic"),
    SpellingRule("^judgement", "judgment"),
    SpellingRule("^grey", "gray"),
)
