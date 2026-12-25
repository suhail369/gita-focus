package gita.pause.designsystem

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** How round things are, named as in the "Size" variables in the Figma file: `corner/card` is [card]. */
object Corners {
    val row = RoundedCornerShape(16.dp)
    val card = RoundedCornerShape(28.dp)
    val verse = RoundedCornerShape(36.dp)
    val pill = CircleShape
}
