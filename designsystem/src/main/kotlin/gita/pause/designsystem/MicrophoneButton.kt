package gita.pause.designsystem

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** What the microphone shows. The states are those of "Microphone" in the Figma file. */
sealed interface MicrophoneLook {
    data object Ready : MicrophoneLook

    /** The yellow circle grows to its full size while a voice is heard. */
    data class Listening(val voiceNow: Boolean) : MicrophoneLook

    data object Off : MicrophoneLook

    /** [partLeft] goes from 1 down to 0. */
    data class Counting(val seconds: Int, val partLeft: Float) : MicrophoneLook

    data object Done : MicrophoneLook
}

/** [action] tells TalkBack what a tap does. Only the first two looks can be tapped. */
@Composable
fun MicrophoneButton(look: MicrophoneLook, action: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colours = GitaTheme.colours
    Box(modifier.size(FULL_SIZE), Alignment.Center) {
        when (look) {
            MicrophoneLook.Ready -> TapCircle(R.drawable.mic, colours.blue, colours.surface, action, onClick)
            is MicrophoneLook.Listening -> {
                val level by animateDpAsState(if (look.voiceNow) FULL_SIZE else QUIET_SIZE)
                Box(Modifier.size(level).background(colours.heard, Corners.pill))
                TapCircle(R.drawable.graphic_eq, colours.heard, colours.onHeard, action, onClick)
            }
            MicrophoneLook.Off -> StillCircle(R.drawable.mic_off, colours.inset, colours.inkMuted, iconSize = 36.dp)
            is MicrophoneLook.Counting -> CountingRing(look)
            MicrophoneLook.Done -> StillCircle(R.drawable.check, colours.doneSoft, colours.done, iconSize = 40.dp)
        }
    }
}

@Composable
private fun TapCircle(@DrawableRes icon: Int, ground: Color, ink: Color, action: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(BUTTON_SIZE).semantics {
            role = Role.Button
            contentDescription = action
        },
        shape = Corners.pill,
        color = ground,
        contentColor = ink,
    ) {
        Box(contentAlignment = Alignment.Center) { Icon(painterResource(icon), contentDescription = null) }
    }
}

/** The line of text above says the same, so TalkBack passes over this. */
@Composable
private fun StillCircle(@DrawableRes icon: Int, ground: Color, ink: Color, iconSize: Dp) {
    Box(Modifier.size(BUTTON_SIZE).background(ground, Corners.pill), Alignment.Center) {
        Icon(painterResource(icon), contentDescription = null, Modifier.size(iconSize), tint = ink)
    }
}

@Composable
private fun CountingRing(look: MicrophoneLook.Counting) {
    val colours = GitaTheme.colours
    val ring = Modifier.size(RING_SIZE).drawBehind {
        val stroke = Stroke(RING_WIDTH.toPx())
        val corner = Offset(stroke.width / 2, stroke.width / 2)
        val inside = Size(size.width - stroke.width, size.height - stroke.width)
        drawArc(colours.blueSoft, 0f, 360f, useCenter = false, corner, inside, style = stroke)
        drawArc(colours.blue, -90f, 360 * look.partLeft, useCenter = false, corner, inside, style = stroke)
    }
    Box(ring, Alignment.Center) {
        // Very large text would grow out of the ring.
        val number = with(LocalDensity.current) {
            val size = minOf(TextStyles.headline.fontSize.toDp(), 40.dp)
            TextStyles.headline.copy(fontSize = size.toSp(), lineHeight = (size * 1.25f).toSp())
        }
        Text("${look.seconds}", color = colours.ink, style = number)
    }
}

private val FULL_SIZE = 104.dp
private val QUIET_SIZE = 92.dp
private val BUTTON_SIZE = 84.dp
private val RING_SIZE = 88.dp
private val RING_WIDTH = 7.dp
