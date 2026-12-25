package gita.pause.features.pause

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** The bars of the phone the test runs on would take away some of the size a test asks for. */
@Composable
internal fun WithoutBars(content: @Composable () -> Unit) {
    Box(Modifier.consumeWindowInsets(WindowInsets.safeDrawing)) { content() }
}
