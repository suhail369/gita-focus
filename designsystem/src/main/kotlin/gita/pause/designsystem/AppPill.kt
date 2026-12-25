package gita.pause.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** An app with its tile, which holds the first letter of its name. TalkBack says [description] instead. */
@Composable
fun AppPill(name: String, description: String, modifier: Modifier = Modifier) {
    val colours = GitaTheme.colours
    Row(
        modifier
            .background(colours.surface, Corners.pill)
            .clearAndSetSemantics { contentDescription = description }
            .padding(start = 6.dp, top = 6.dp, end = 16.dp, bottom = 6.dp),
        Arrangement.spacedBy(10.dp),
        Alignment.CenterVertically,
    ) {
        Box(Modifier.size(32.dp).background(colours.blueSoft, Corners.pill), Alignment.Center) {
            // A picture made of a letter. It keeps the size of its tile when text gets larger.
            val letter = with(LocalDensity.current) {
                TextStyles.title.copy(fontSize = 20.dp.toSp(), lineHeight = 28.dp.toSp())
            }
            Text(name.take(1), color = colours.onBlueSoft, style = letter)
        }
        Text(name, color = colours.ink, style = TextStyles.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
