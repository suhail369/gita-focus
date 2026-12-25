package gita.pause.features.pause

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalDensity
import gita.pause.designsystem.GitaTheme
import gita.pause.designsystem.Sizes
import gita.pause.domain.Reading
import gita.pause.domain.ReadingStep

/** The verse in front of a chosen app. It only draws [reading]; every tap goes to [onEvent]. */
@Composable
fun PauseScreen(reading: Reading, appName: String, passMinutes: Int, onEvent: (PauseEvent) -> Unit) {
    // Nobody touches the phone while they read, so it would go dark halfway through a long verse.
    val stayOn = reading.step is ReadingStep.Listening || reading.step is ReadingStep.Silent
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .then(if (stayOn) Modifier.keepScreenOn() else Modifier)
            .background(GitaTheme.colours.page)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        Alignment.TopCenter,
    ) {
        val mostForControls = maxHeight * MOST_FOR_CONTROLS
        val largeText = LocalDensity.current.fontScale >= LARGE_TEXT
        val verse = @Composable { modifier: Modifier ->
            VersePart(reading, appName, stacked = largeText, onEvent, modifier)
        }
        val controls = @Composable { modifier: Modifier, sideBySide: Boolean ->
            PauseControls(reading, appName, passMinutes, sideBySide, onEvent, modifier)
        }
        // A phone on its side is too low for the verse above the controls, so they stand next to each other.
        if (maxHeight < Sizes.lowWindow && maxWidth > maxHeight) {
            Row(Modifier.fillMaxSize(), Arrangement.Center, Alignment.Bottom) {
                verse(Modifier.weight(1f))
                controls(Modifier.weight(1f), true)
            }
        } else {
            Column(Modifier.widthIn(max = Sizes.widestLine).fillMaxSize()) {
                verse(Modifier.weight(1f))
                controls(Modifier.fillMaxWidth().heightIn(max = mostForControls), largeText)
            }
        }
    }
}

private const val LARGE_TEXT = 1.5f

/** Large text in half of a split screen would otherwise leave no room for the verse. */
private const val MOST_FOR_CONTROLS = 0.7f
