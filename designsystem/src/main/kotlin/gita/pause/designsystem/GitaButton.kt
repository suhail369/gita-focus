package gita.pause.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

/** "Button" in the Figma file. */
@Composable
fun GitaButton(
    text: String,
    style: ButtonStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    ready: Boolean = true,
) {
    val colours = GitaTheme.colours
    val (ground, ink) = when {
        !ready -> colours.disabled to colours.onDisabled
        style == ButtonStyle.Main -> colours.ink to colours.onInk
        else -> colours.surface to colours.ink
    }
    Surface(
        onClick = onClick,
        enabled = ready,
        modifier = (if (style == ButtonStyle.Soft) modifier.dropShadow(Corners.card, cardShadow) else modifier)
            .heightIn(min = 56.dp)
            .semantics { role = Role.Button },
        shape = Corners.card,
        color = ground,
        contentColor = ink,
    ) {
        // The letters of Anek Devanagari sit high in their line, so there is more room above than below.
        Box(Modifier.padding(start = 12.dp, top = 17.dp, end = 12.dp, bottom = 13.dp), Alignment.Center) {
            Text(text, style = TextStyles.button, textAlign = TextAlign.Center)
        }
    }
}

enum class ButtonStyle { Main, Soft }

/** The effect style "card". */
private val cardShadow = Shadow(
    radius = 20.dp,
    color = Color(red = 0.07f, green = 0.12f, blue = 0.3f, alpha = 0.07f),
    offset = DpOffset(0.dp, 6.dp),
)
