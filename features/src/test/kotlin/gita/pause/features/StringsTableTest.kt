package gita.pause.features

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Test
import org.w3c.dom.Element

class StringsTableTest {

    /** Suhail checks the wording in `docs/STRINGS.md`, so it has to show exactly what the app says. */
    @Test
    fun `the table for checking the wording equals the texts in the app`() {
        val english = texts("values")
        val hindi = texts("values-hi")
        val rows = english.map { (name, text) -> "| `$name` | $text | ${hindi[name]} |" }
        val table = File("../docs/STRINGS.md").readLines().filter { it.startsWith("| `") }

        assertEquals(rows.joinToString("\n"), table.joinToString("\n"))
    }

    private fun texts(folder: String): Map<String, String> {
        val file = File("src/main/res/$folder/strings.xml")
        val root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).documentElement
        val entries = (0 until root.childNodes.length).mapNotNull { root.childNodes.item(it) as? Element }
        return entries.associate { entry ->
            val items = entry.getElementsByTagName("item")
            val forms = (0 until items.length).map { items.item(it).textContent }
            entry.getAttribute("name") to forms.ifEmpty { listOf(entry.textContent) }.joinToString(" / ")
        }
    }
}
