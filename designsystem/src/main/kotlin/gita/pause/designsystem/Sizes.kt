package gita.pause.designsystem

import androidx.compose.ui.unit.dp

/** Sizes that decide about a layout. */
object Sizes {
    /** The smallest thing a finger hits safely. */
    val touch = 48.dp

    /** In a lower window the verse does not fit above the controls. */
    val lowWindow = 480.dp

    /** On tablets and open foldables, lines longer than this are hard to follow. */
    val widestLine = 600.dp
}
