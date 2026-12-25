package gita.pause.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** A way out that does not ask for attention, such as "I can't speak now". */
@Composable
fun QuietButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    align: TextAlign = TextAlign.Center,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = Sizes.touch).semantics { role = Role.Button },
        shape = Corners.pill,
        color = Color.Transparent,
        contentColor = GitaTheme.colours.blue,
    ) {
        Box(Modifier.padding(horizontal = Space.s16), Alignment.Center) {
            Text(text, Modifier.padding(top = 2.dp), style = TextStyles.bodyStrong, textAlign = align)
        }
    }
}
