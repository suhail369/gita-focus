package gita.pause.domain

import gita.pause.domain.VerseLanguage.English
import gita.pause.domain.VerseLanguage.Hindi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class VerseWordsTest {

    @Test
    fun `Hindi letters with and without the dot below`() = assertSame(
        Hindi,
        "ज़रूर" to "जरूर",
        "पढ़ना" to "पढना",
        // The same letter, once as one sign and once as letter and dot.
        "पढ\u093Cना" to "प\u095Dना",
    )

    @Test
    fun `Hindi nasal sounds`() =
        assertSame(Hindi, "हिन्दी" to "हिंदी", "सम्बन्ध" to "संबंध", "चाँद" to "चांद", "पञ्च" to "पंच", "अङ्ग" to "अंग")

    @Test
    fun `Hindi visarga`() = assertSame(Hindi, "दुःख" to "दुख")

    @Test
    fun `Hindi endings`() =
        assertSame(Hindi, "गये" to "गए", "नयी" to "नई", "चाहिये" to "चाहिए", "गयीं" to "गईं", "आयें" to "आएँ")

    @Test
    fun `Hindi punctuation, digits and invisible joiners`() =
        assertSame(Hindi, "सुख-दुःख।" to "सुख दुख", "१०" to "10", "क\u094D\u200Dया" to "क्या", "रुको॥ २ ॥" to "रुको 2")

    @Test
    fun `Hindi words that must stay different`() =
        assertDifferent(Hindi, "कल" to "काल", "दिन" to "दीन", "प्यास" to "पास", "ये" to "ए")

    @Test
    fun `English spelling on both sides of the ocean`() = assertSame(
        English,
        "realise" to "realize",
        "organisation" to "organization",
        "analyse" to "analyze",
        "colour" to "color",
        "favourite" to "favorite",
        "odour" to "odor",
        "centre" to "center",
        "centred" to "centered",
        "travelling" to "traveling",
        "fulfil" to "fulfill",
        "skilful" to "skillful",
        "defence" to "defense",
        "practise" to "practice",
        "judgement" to "judgment",
        "grey" to "gray",
    )

    @Test
    fun `English punctuation, capitals and accents`() = assertSame(
        English,
        "Don't" to "dont",
        "Don’t" to "dont",
        "\"COLOUR,\"" to "color",
        "well-known" to "well known",
        "wait—what?" to "wait what",
        "Café" to "cafe",
    )

    @Test
    fun `English words that must stay different`() = assertDifferent(
        English,
        "four" to "for",
        "fourth" to "forth",
        "hour" to "or",
        "our" to "or",
        "there" to "three",
        "filled" to "filed",
        "prize" to "price",
    )

    @Test
    fun `words come out one by one, in order`() {
        assertEquals(listOf("the", "tea", "is", "hot"), wordsOf("  The tea,\nis hot. ", English))
        assertEquals(listOf("चाय", "गरम", "है"), wordsOf("चाय गरम है।", Hindi))
    }

    @Test
    fun `no words in nothing`() {
        assertEquals(emptyList<String>(), wordsOf("", English))
        assertEquals(emptyList<String>(), wordsOf(" ... ।", Hindi))
    }

    @Test
    fun `every word knows its place in the text`() {
        assertPlaces(English, "“Don't,” she said: it's twenty-six.", "Don't", "she", "said", "it's", "twenty", "six")
        assertPlaces(Hindi, "दुःख से, क\u094D\u200Dया? सुख-दुःख।", "दुःख", "से", "क\u094D\u200Dया", "सुख", "दुःख")
        assertPlaces(English, " ’ ... ")
    }

    private fun assertPlaces(language: VerseLanguage, text: String, vararg words: String) {
        val inText = wordPlaces(text, language).map { text.substring(it) }

        assertEquals(words.toList(), inText)
        // The places and the words must go together one by one, or the wrong word lights up.
        assertEquals(wordsOf(text, language), inText.flatMap { wordsOf(it, language) })
    }

    private fun assertSame(language: VerseLanguage, vararg pairs: Pair<String, String>) = pairs.forEach { (one, other) ->
        assertEquals("$one = $other", wordsOf(other, language), wordsOf(one, language))
    }

    private fun assertDifferent(language: VerseLanguage, vararg pairs: Pair<String, String>) =
        pairs.forEach { (one, other) -> assertNotEquals("$one, $other", wordsOf(other, language), wordsOf(one, language)) }
}
