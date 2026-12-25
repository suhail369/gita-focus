package gita.pause.features.pause

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import gita.pause.designsystem.TextStyles
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class LineHeightTest {

    @get:Rule
    val compose = createComposeRule()

    /** Devanagari typefaces ask for much room, and Android gives it to them unless it is told not to. */
    @Test
    fun everyLineIsAsHighAsInFigma() {
        val styles = with(TextStyles) {
            listOf(number, headline, title, body, bodyStrong, label, caption, button, verseMeaning, verseSanskrit)
        }
        val layouts = mutableMapOf<Int, TextLayoutResult>()
        compose.setContent {
            Column {
                styles.forEachIndexed { place, style -> Text("क\nक", style = style, onTextLayout = { layouts[place] = it }) }
            }
        }
        compose.waitForIdle()

        styles.forEachIndexed { place, style ->
            val twoLines = with(compose.density) { style.lineHeight.toPx() } * 2
            assertEquals("$style", twoLines, layouts.getValue(place).size.height.toFloat(), 2.5f)
        }
    }
}
