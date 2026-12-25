package gita.pause.features.pause

import gita.pause.domain.VerseLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

class LitRangesTest {

    @Test
    fun `words side by side share one marker`() = assertLit(setOf(0, 1, 3), "The tea", "hot.")

    @Test
    fun `a marker takes the punctuation of its words along`() {
        assertLit(setOf(3), "hot.")
        assertLit(setOf(4, 5), "“Drink it,”")
    }

    @Test
    fun `half of a joined word stops at the other half`() {
        assertLit(setOf(8), "twenty-")
        assertLit(setOf(9), "six")
        assertLit(setOf(8, 9), "twenty-six")
    }

    @Test
    fun `nothing heard, nothing lit`() = assertLit(emptySet())

    @Test
    fun `Hindi marks stay with their letters`() {
        val text = "चाय गरम है। पी लो।"

        assertEquals(listOf("चाय", "है। पी"), litRanges(text, VerseLanguage.Hindi, setOf(0, 2, 3)).map { it.of(text) })
    }

    private fun assertLit(matched: Set<Int>, vararg parts: String) =
        assertEquals(parts.toList(), litRanges(TEXT, VerseLanguage.English, matched).map { it.of(TEXT) })

    private fun androidx.compose.ui.text.TextRange.of(text: String) = text.substring(start, end)

    private companion object {
        const val TEXT = "The tea is hot. “Drink it,” she said, twenty-six times"
    }
}
