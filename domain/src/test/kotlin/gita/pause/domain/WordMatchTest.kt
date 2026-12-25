package gita.pause.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WordMatchTest {

    @Test
    fun `half of the words is enough`() = assertMatch("a b c d", "a b", setOf(0, 1), enough = true)

    @Test
    fun `less than half is not`() {
        assertMatch("a b c d", "a", setOf(0), enough = false)
        assertMatch("a b c d e", "a b", setOf(0, 1), enough = false)
        assertMatch("a b c d e", "a b c", setOf(0, 1, 2), enough = true)
    }

    @Test
    fun `the order matters`() {
        val match = matchWords(words("a b c d"), words("b a"))

        assertEquals(1, match.matched.size)
        assertFalse(match.enough)
    }

    @Test
    fun `extra words are ignored`() = assertMatch("a b c d", "x a y c z", setOf(0, 2), enough = true)

    @Test
    fun `nothing heard, nothing matched`() = assertMatch("a b c d", "", emptySet(), enough = false)

    @Test
    fun `a word the phone split still counts`() = assertMatch("ab c", "a b c", setOf(0, 1), enough = true)

    @Test
    fun `words the phone joined still count`() = assertMatch("a b c", "ab c", setOf(0, 1, 2), enough = true)

    @Test
    fun `the earliest place lights up`() {
        assertMatch("a a b", "a b", setOf(0, 2), enough = true)
        assertMatch("a b a b", "a", setOf(0), enough = false)
    }

    @Test
    fun `a sentence started over still counts`() =
        assertMatch("a b c d", "a b a b c d", setOf(0, 1, 2, 3), enough = true)

    @Test
    fun `an empty verse locks nobody out`() = assertTrue(matchWords(emptyList(), words("a")).enough)

    private fun assertMatch(verse: String, heard: String, matched: Set<Int>, enough: Boolean) =
        assertEquals(WordMatch(matched, enough), matchWords(words(verse), words(heard)))

    private fun words(text: String): List<String> = text.split(' ').filter { it.isNotEmpty() }
}
