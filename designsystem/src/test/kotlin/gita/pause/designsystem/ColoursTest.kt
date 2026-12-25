package gita.pause.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

/** Text needs a contrast of 4.5 to 1 with what it stands on (brief, section 13). */
class ColoursTest {

    @Test
    fun `every text can be read in the light theme`() = assertReadable(LightColours)

    @Test
    fun `every text can be read in the dark theme`() = assertReadable(DarkColours)

    private fun assertReadable(colours: Colours) = with(colours) {
        val textOnGround = mapOf(
            "ink on page" to (ink to page),
            "ink on surface" to (ink to surface),
            "ink on inset" to (ink to inset),
            "inkMuted on page" to (inkMuted to page),
            "inkMuted on surface" to (inkMuted to surface),
            "inkMuted on inset" to (inkMuted to inset),
            "onInk on ink" to (onInk to ink),
            "blue on page" to (blue to page),
            "blue on surface" to (blue to surface),
            "surface on blue" to (surface to blue),
            "onBlueSoft on blueSoft" to (onBlueSoft to blueSoft),
            "onVerse on verseTop" to (onVerse to verseTop),
            "onVerse on verseBottom" to (onVerse to verseBottom),
            "onVerse on skyTop" to (onVerse to skyTop),
            "onVerse on skyMid" to (onVerse to skyMid),
            "onHeard on heard" to (onHeard to heard),
            "onDisabled on disabled" to (onDisabled to disabled),
            "done on doneSoft" to (done to doneSoft),
            "warn on warnSoft" to (warn to warnSoft),
        )
        textOnGround.forEach { (name, pair) ->
            val contrast = contrast(pair.first, pair.second)
            assertTrue("$name is $contrast to 1", contrast >= 4.5f)
        }
    }

    private fun contrast(one: Color, other: Color): Float {
        val lights = listOf(one.luminance(), other.luminance()).sorted()
        return (lights[1] + 0.05f) / (lights[0] + 0.05f)
    }
}
