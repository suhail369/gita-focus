package gita.pause.features.pause

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import gita.pause.designsystem.GitaTheme
import gita.pause.designsystem.LitText
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MarkerTest {

    @get:Rule
    val compose = createComposeRule()

    /** The line breaks after the long dash, so the marked part ends where the next line begins. */
    @Test
    fun theMarkerStaysOnItsWordWhenTheLineBreaksAfterIt() {
        var heard = Color.Unspecified
        compose.setContent {
            GitaTheme(dark = false) {
                heard = GitaTheme.colours.heard
                LitText(
                    AnnotatedString("It was mind—seventeenth"),
                    lit = listOf(TextRange(7, 12)),
                    Modifier.testTag("text").width(200.dp).background(Color.Black),
                )
            }
        }
        val pixels = compose.onNodeWithTag("text").captureToImage().toPixelMap()
        val marked = (0 until pixels.width).filter { x -> (0 until pixels.height / 2).any { y -> pixels[x, y] == heard } }
        val dp = compose.density.density

        assertTrue("starts at ${marked.first() / dp}", marked.first() / dp > 50)
        assertTrue("ends at ${marked.last() / dp}", marked.last() / dp > 120)
    }
}
