package gita.pause.designsystem

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The meaning of a verse, with a marker behind the parts that were heard. When the text is longer than the screen,
 * the last marked part and the line after it are kept in view.
 */
@Composable
fun LitText(text: AnnotatedString, lit: List<TextRange>, modifier: Modifier = Modifier) {
    val colours = GitaTheme.colours
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val view = remember { BringIntoViewRequester() }
    val lastLit = lit.lastOrNull()?.end
    LaunchedEffect(lastLit) {
        val drawn = layout ?: return@LaunchedEffect
        if (lastLit == null) return@LaunchedEffect
        val line = drawn.getLineForOffset(lastLit)
        val next = minOf(line + 1, drawn.lineCount - 1)
        view.bringIntoView(Rect(0f, drawn.getLineTop(line), drawn.size.width.toFloat(), drawn.getLineBottom(next)))
    }
    Text(
        text = remember(text, lit, colours) {
            AnnotatedString.Builder(text).apply {
                lit.forEach { addStyle(SpanStyle(color = colours.onHeard), it.start, it.end) }
            }.toAnnotatedString()
        },
        modifier = modifier
            .bringIntoViewRequester(view)
            .padding(horizontal = MARKER_OVERHANG)
            .drawBehind {
                val drawn = layout ?: return@drawBehind
                // A new text can be drawn once before it is measured.
                lit.filter { it.end <= drawn.layoutInput.text.length }.forEach { drawMarker(drawn, it, colours.heard) }
            },
        color = colours.onVerse,
        // Figma puts 4 between the lines, so that the markers of two lines do not touch.
        style = TextStyles.verseMeaning.copy(lineHeight = 42.sp),
        onTextLayout = { layout = it },
    )
}

/** The marker is round where a marked part begins and ends, and straight where it goes on in the next line. */
private fun DrawScope.drawMarker(layout: TextLayoutResult, part: TextRange, colour: Color) {
    val round = CornerRadius(8.dp.toPx())
    val gap = 2.sp.toPx()
    val first = layout.getLineForOffset(part.start)
    val last = layout.getLineForOffset(part.end - 1)
    for (line in first..last) {
        val begins = line == first
        val ends = line == last
        val left = if (begins) layout.getHorizontalPosition(part.start, usePrimaryDirection = true) else 0f
        // After a long dash the line can break right behind the part, and its end then belongs to the next line.
        val endsInside = ends && layout.getLineForOffset(part.end) == line
        val right = if (endsInside) layout.getHorizontalPosition(part.end, usePrimaryDirection = true) else layout.getLineRight(line)
        val start = if (begins) round else CornerRadius.Zero
        val end = if (ends) round else CornerRadius.Zero
        val box = RoundRect(
            left = left - MARKER_OVERHANG.toPx(),
            top = layout.getLineTop(line) + gap,
            right = right + MARKER_OVERHANG.toPx(),
            bottom = layout.getLineBottom(line) - gap,
            topLeftCornerRadius = start,
            topRightCornerRadius = end,
            bottomRightCornerRadius = end,
            bottomLeftCornerRadius = start,
        )
        drawPath(Path().apply { addRoundRect(box) }, colour)
    }
}

private val MARKER_OVERHANG = 4.dp
