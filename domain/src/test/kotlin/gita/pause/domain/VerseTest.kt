package gita.pause.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class VerseTest {

    @Test
    fun `a verse knows its place in the whole book`() {
        assertEquals(1, place(chapter = 1, number = 1))
        assertEquals(47, place(chapter = 1, number = 47))
        assertEquals(48, place(chapter = 2, number = 1))
        assertEquals(94, place(chapter = 2, number = 47))
        assertEquals(700, place(chapter = 18, number = 78))
        assertEquals(700, VERSES_IN_BOOK)
    }

    @Test
    fun `silent reading takes a third of a second for a word, from 5 to 15 seconds`() {
        assertEquals(5_000, silentReadingMillis(words = 0))
        assertEquals(5_000, silentReadingMillis(words = 15))
        assertEquals(8_667, silentReadingMillis(words = 26))
        assertEquals(15_000, silentReadingMillis(words = 45))
        assertEquals(15_000, silentReadingMillis(words = 70))
    }

    private fun place(chapter: Int, number: Int) = Verse(chapter, number, "", "", "").placeInBook
}
