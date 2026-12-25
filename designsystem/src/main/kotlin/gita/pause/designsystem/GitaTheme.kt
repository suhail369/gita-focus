package gita.pause.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalColours = staticCompositionLocalOf { LightColours }

/** Gives every screen inside it Suhail's colours, light or dark. */
@Composable
fun GitaTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colours = if (dark) DarkColours else LightColours
    val material = if (dark) darkColorScheme() else lightColorScheme()
    CompositionLocalProvider(LocalColours provides colours) {
        MaterialTheme(
            colorScheme = material.copy(
                primary = colours.ink,
                onPrimary = colours.onInk,
                background = colours.page,
                onBackground = colours.ink,
                surface = colours.surface,
                onSurface = colours.ink,
            ),
            content = content,
        )
    }
}

object GitaTheme {
    val colours: Colours
        @Composable @ReadOnlyComposable get() = LocalColours.current
}
