package gita.pause.designsystem

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/** Every type style of the app, named as in the Figma file: `verse/meaning` is [verseMeaning]. */
object TextStyles {
    val number = anek(FontWeight.Bold, size = 72.sp, line = 80.sp, spacing = (-1).sp)
    val headline = anek(FontWeight.Bold, size = 30.sp, line = 38.sp, spacing = (-0.4).sp)
    val title = anek(FontWeight.Bold, size = 20.sp, line = 28.sp, spacing = (-0.1).sp)
    val body = anek(FontWeight.Normal, size = 17.sp, line = 26.sp)
    val bodyStrong = anek(FontWeight.SemiBold, size = 17.sp, line = 26.sp)
    val label = anek(FontWeight.SemiBold, size = 15.sp, line = 22.sp)
    val caption = anek(FontWeight.Medium, size = 14.sp, line = 20.sp)
    val button = anek(FontWeight.SemiBold, size = 18.sp, line = 26.sp)
    val verseMeaning = anek(FontWeight.SemiBold, size = 26.sp, line = 38.sp)
    val verseSanskrit = TextStyle(
        fontFamily = tiro,
        fontSize = 20.sp,
        lineHeight = 34.sp,
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    )

    private fun anek(weight: FontWeight, size: TextUnit, line: TextUnit, spacing: TextUnit = 0.sp) = TextStyle(
        fontFamily = anekDevanagari,
        fontWeight = weight,
        fontSize = size,
        lineHeight = line,
        letterSpacing = spacing,
        // Anek Devanagari asks for more room than any line in Figma has, and Android would give it to the first and
        // the last line. This keeps every line as high as in Figma. Marks that reach out of it are still drawn.
        lineHeightStyle = LineHeightStyle(
            LineHeightStyle.Alignment.Center,
            LineHeightStyle.Trim.Both,
            LineHeightStyle.Mode.Tight,
        ),
    )
}

/** One file holds every weight. Both typefaces have an open licence, which is in `assets/licences`. */
private val anekDevanagari = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map(::anekFont),
)

@OptIn(ExperimentalTextApi::class)
private fun anekFont(weight: FontWeight) = Font(
    resId = R.font.anek_devanagari,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight), FontVariation.width(100f)),
)

private val tiro = FontFamily(Font(R.font.tiro_devanagari_sanskrit))
