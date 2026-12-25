package gita.pause.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** The Sanskrit above, the meaning below, with the words that were heard lit up. */
@Composable
fun VerseCard(sanskrit: AnnotatedString, meaning: AnnotatedString, lit: List<TextRange>, modifier: Modifier = Modifier) {
    val colours = GitaTheme.colours
    Column(
        modifier
            .background(Brush.verticalGradient(listOf(colours.verseTop, colours.verseBottom)), Corners.verse)
            .padding(horizontal = 20.dp, vertical = 26.dp),
        Arrangement.spacedBy(18.dp),
    ) {
        Text(
            sanskrit,
            Modifier.fillMaxWidth(),
            color = colours.onVerse,
            style = TextStyles.verseSanskrit,
            textAlign = TextAlign.Center,
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(colours.onVerse))
        LitText(meaning, lit, Modifier.fillMaxWidth())
    }
}
