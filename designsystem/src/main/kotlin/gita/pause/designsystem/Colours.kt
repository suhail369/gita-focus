package gita.pause.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** Every colour of the app. The names and values are those of the "Colour" variables in the Figma file. */
@Immutable
data class Colours(
    /** Behind everything. */
    val page: Color,
    /** Cards. */
    val surface: Color,
    /** Rows and quiet areas inside a card. */
    val inset: Color,
    /** Thin lines. Never the only sign of something. */
    val outline: Color,
    /** Main text, and the main button. */
    val ink: Color,
    /** Second line of text. */
    val inkMuted: Color,
    /** Text on the main button. */
    val onInk: Color,
    /** Links, switches, chosen items. */
    val blue: Color,
    /** Behind notes and chosen items. */
    val blueSoft: Color,
    /** Text on blueSoft. */
    val onBlueSoft: Color,
    /** Top of the verse card. */
    val verseTop: Color,
    /** Bottom of the verse card. */
    val verseBottom: Color,
    /** Text on the verse card and the sky. */
    val onVerse: Color,
    /** Marker behind words the phone has heard, and reading progress. */
    val heard: Color,
    /** Text on the marker. */
    val onHeard: Color,
    /** Top of the sky. */
    val skyTop: Color,
    /** Sky behind text. */
    val skyMid: Color,
    /** Lower sky, before the first light. No text on it. */
    val skyLow: Color,
    /** First light at the horizon. No text on it. */
    val skyGlow: Color,
    /** Finished or on. */
    val done: Color,
    /** Behind done. */
    val doneSoft: Color,
    /** Needs attention. */
    val warn: Color,
    /** Behind warn. */
    val warnSoft: Color,
    /** Button that is not ready. */
    val disabled: Color,
    /** Text on disabled. */
    val onDisabled: Color,
    /** Edge of empty switches, circles and boxes. */
    val control: Color,
)

val LightColours = Colours(
    page = Color(0xFFF3F5FB),
    surface = Color(0xFFFFFFFF),
    inset = Color(0xFFEDF1FA),
    outline = Color(0xFFD9E0EE),
    ink = Color(0xFF12141A),
    inkMuted = Color(0xFF565F73),
    onInk = Color(0xFFFFFFFF),
    blue = Color(0xFF2A5BE0),
    blueSoft = Color(0xFFE2EAFF),
    onBlueSoft = Color(0xFF1D45B8),
    verseTop = Color(0xFF2F62E8),
    verseBottom = Color(0xFF2349C4),
    onVerse = Color(0xFFFFFFFF),
    heard = Color(0xFFFFD071),
    onHeard = Color(0xFF1C1604),
    skyTop = Color(0xFF2458E6),
    skyMid = Color(0xFF3264E6),
    skyLow = Color(0xFF9EBAFF),
    skyGlow = Color(0xFFFFD9B8),
    done = Color(0xFF1C7443),
    doneSoft = Color(0xFFDCF3E4),
    warn = Color(0xFF9A3A10),
    warnSoft = Color(0xFFFFE8DB),
    disabled = Color(0xFFD5DAE6),
    onDisabled = Color(0xFF555D70),
    control = Color(0xFF7A8398),
)

val DarkColours = Colours(
    page = Color(0xFF0B0D14),
    surface = Color(0xFF171B26),
    inset = Color(0xFF212736),
    outline = Color(0xFF2E3547),
    ink = Color(0xFFF1F3F9),
    inkMuted = Color(0xFFA7B0C4),
    onInk = Color(0xFF12141A),
    blue = Color(0xFF8FAEFF),
    blueSoft = Color(0xFF1E2C57),
    onBlueSoft = Color(0xFFC4D4FF),
    verseTop = Color(0xFF2A4FC0),
    verseBottom = Color(0xFF1B338A),
    onVerse = Color(0xFFFFFFFF),
    heard = Color(0xFFFFD071),
    onHeard = Color(0xFF1C1604),
    skyTop = Color(0xFF0A1A52),
    skyMid = Color(0xFF13296F),
    skyLow = Color(0xFF212E6B),
    skyGlow = Color(0xFF4B3350),
    done = Color(0xFF7FD6A2),
    doneSoft = Color(0xFF143524),
    warn = Color(0xFFFFB694),
    warnSoft = Color(0xFF43210F),
    disabled = Color(0xFF2B3142),
    onDisabled = Color(0xFF98A1B5),
    control = Color(0xFF8791A8),
)
