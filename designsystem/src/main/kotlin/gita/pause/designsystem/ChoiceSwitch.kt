package gita.pause.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** "Verse language" in the Figma file: a few short answers side by side. [label] tells TalkBack what they are about. */
@Composable
fun ChoiceSwitch(
    label: String,
    options: List<AnnotatedString>,
    chosen: Int,
    onChoose: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .background(GitaTheme.colours.inset, Corners.pill)
            .heightIn(min = Sizes.touch)
            .height(IntrinsicSize.Min)
            .semantics { contentDescription = label }
            .selectableGroup(),
    ) {
        options.forEachIndexed { place, option -> Option(option, place == chosen) { onChoose(place) } }
    }
}

@Composable
private fun Option(text: AnnotatedString, chosen: Boolean, onClick: () -> Unit) {
    val colours = GitaTheme.colours
    // The whole height of the track can be tapped, not only the part that is drawn.
    Row(
        Modifier
            .selectable(chosen, role = Role.RadioButton, onClick = onClick)
            .padding(Space.s4)
            .fillMaxHeight()
            .clip(Corners.pill)
            .background(if (chosen) colours.surface else colours.inset)
            .padding(start = if (chosen) Space.s8 else Space.s12, end = Space.s12),
        Arrangement.spacedBy(2.dp),
        Alignment.CenterVertically,
    ) {
        if (chosen) {
            val size = with(LocalDensity.current) { 18.sp.toDp() }
            Icon(painterResource(R.drawable.check), contentDescription = null, Modifier.size(size), tint = colours.blue)
        }
        Text(text, color = if (chosen) colours.ink else colours.inkMuted, style = TextStyles.label)
    }
}
