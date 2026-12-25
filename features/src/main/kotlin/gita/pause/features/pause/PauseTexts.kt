package gita.pause.features.pause

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import gita.pause.domain.Reading
import gita.pause.domain.ReadingStep
import gita.pause.domain.ReadingStep.Hint
import gita.pause.domain.ReadingStep.Silent.Because
import gita.pause.domain.VerseLanguage
import gita.pause.features.R

/** Under the verse number: what to do with this verse. */
@Composable
internal fun headingText(step: ReadingStep): String = stringResource(
    when (step) {
        is ReadingStep.ToRead, is ReadingStep.Listening -> R.string.pause_read_aloud
        is ReadingStep.Silent -> R.string.pause_read_silently
        is ReadingStep.Done -> R.string.pause_verse_read
    },
)

/** Above the microphone: what is happening now. */
@Composable
internal fun statusText(reading: Reading, appName: String, passMinutes: Int): String =
    when (val step = reading.step) {
        is ReadingStep.ToRead -> stringResource(hintText(step.hint, reading.language))
        is ReadingStep.Listening ->
            stringResource(if (step.voiceHeard) R.string.pause_hearing_you else R.string.pause_listening)
        is ReadingStep.Silent -> when (step.because) {
            Because.CannotSpeak -> stringResource(R.string.pause_seconds_left)
            Because.NoMicrophone ->
                pluralStringResource(R.plurals.pause_microphone_off, step.secondsLeft, step.secondsLeft)
        }
        is ReadingStep.Done -> stringResource(R.string.pause_open_or_leave, appName, passMinutes)
    }

@StringRes
private fun hintText(hint: Hint, language: VerseLanguage): Int = when (hint) {
    Hint.Start -> when (language) {
        VerseLanguage.Hindi -> R.string.pause_tap_and_read_hindi
        VerseLanguage.English -> R.string.pause_tap_and_read_english
    }
    Hint.NothingHeard -> R.string.pause_nothing_heard
    Hint.TooNoisy -> R.string.pause_too_noisy
    Hint.OnceMore -> R.string.pause_once_more
}

/** The way out under the microphone, or null when none is needed. */
internal data class OtherWay(@param:StringRes val text: Int, val event: PauseEvent)

internal fun otherWay(step: ReadingStep): OtherWay? = when (step) {
    is ReadingStep.ToRead -> OtherWay(
        if (step.hint == Hint.TooNoisy) R.string.pause_silently else R.string.pause_cannot_speak,
        PauseEvent.ReadSilently,
    )
    is ReadingStep.Listening -> OtherWay(R.string.pause_cannot_speak, PauseEvent.ReadSilently)
    is ReadingStep.Silent -> OtherWay(
        when (step.because) {
            Because.CannotSpeak -> R.string.pause_aloud_instead
            Because.NoMicrophone -> R.string.pause_turn_microphone_on
        },
        PauseEvent.TapMicrophone,
    )
    is ReadingStep.Done -> null
}

/** A started second still counts, so the last thing shown is 1 and never 0. */
internal val ReadingStep.Silent.secondsLeft: Int get() = ((millisLeft + 999) / 1_000).toInt()
