package gita.pause.data

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SampleVerseTest {

    /** Nobody may write scripture here, so the text is held against Suhail's own file, letter by letter. */
    @Test
    fun `the sample verse is the one from the brief, letter by letter`() {
        val brief = File("../docs/BRIEF.md").readText()
        fun quoted(text: String) = "\"" + text.replace("\n", "\\n") + "\""

        assertTrue(brief.contains("\"sanskrit\": " + quoted(sampleVerse.sanskrit)))
        assertTrue(brief.contains("\"meaningHi\": " + quoted(sampleVerse.meaningHi)))
        assertTrue(brief.contains("\"meaningEn\": " + quoted(sampleVerse.meaningEn)))
        assertEquals(94, sampleVerse.placeInBook)
    }
}
