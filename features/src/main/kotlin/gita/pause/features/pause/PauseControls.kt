package gita.pause.features.pause

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.preferKeepClear
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import gita.pause.designsystem.ButtonStyle
import gita.pause.designsystem.GitaButton
import gita.pause.designsystem.GitaTheme
import gita.pause.designsystem.MicrophoneButton
import gita.pause.designsystem.MicrophoneLook
import gita.pause.designsystem.QuietButton
import gita.pause.designsystem.Sizes
import gita.pause.designsystem.Space
import gita.pause.designsystem.TextStyles
import gita.pause.domain.Reading
import gita.pause.domain.ReadingStep
import gita.pause.features.R

/** What stays in reach however long the verse is. [sideBySide] saves height by putting the other way next to the microphone. */
@Composable
internal fun PauseControls(
    reading: Reading,
    appName: String,
    passMinutes: Int,
    sideBySide: Boolean,
    onEvent: (PauseEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val space = if (sideBySide) Space.s8 else Space.s4
    Column(
        modifier.padding(start = Space.s16, top = Space.s16, end = Space.s16, bottom = Space.s8),
        Arrangement.spacedBy(space),
        Alignment.CenterHorizontally,
    ) {
        // In a very low window this part scrolls, so that nothing can push Close and Open away. It starts at its end,
        // where the microphone is.
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState(), reverseScrolling = true),
            Arrangement.spacedBy(space),
            Alignment.CenterHorizontally,
        ) {
            Status(reading, appName, passMinutes)
            if (sideBySide) {
                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(Space.s12), Alignment.CenterVertically) {
                    Microphone(reading.step, onEvent)
                    Box(Modifier.weight(1f)) { OtherWayButton(reading.step, TextAlign.Start, onEvent) }
                }
            } else {
                Microphone(reading.step, onEvent)
                // Keeps its height when it is empty, so that nothing jumps when the verse is read.
                Box(Modifier.height(Sizes.touch), Alignment.Center) { OtherWayButton(reading.step, TextAlign.Center, onEvent) }
            }
        }
        Buttons(ready = reading.isDone, onEvent)
    }
}

@Composable
private fun Status(reading: Reading, appName: String, passMinutes: Int) {
    val step = reading.step
    // TalkBack says the end of a try and that Open works. It keeps quiet while the microphone is on, or the phone
    // would hear itself, and it does not count the seconds aloud.
    val tell = step is ReadingStep.Done || (step is ReadingStep.ToRead && step.hint != ReadingStep.Hint.Start)
    Text(
        statusText(reading, appName, passMinutes),
        Modifier.fillMaxWidth().semantics { if (tell) liveRegion = LiveRegionMode.Polite },
        color = GitaTheme.colours.ink,
        style = TextStyles.body,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun Microphone(step: ReadingStep, onEvent: (PauseEvent) -> Unit) {
    val look = when (step) {
        is ReadingStep.ToRead -> MicrophoneLook.Ready
        is ReadingStep.Listening -> MicrophoneLook.Listening(step.voiceNow)
        is ReadingStep.Silent -> when (step.because) {
            ReadingStep.Silent.Because.CannotSpeak ->
                MicrophoneLook.Counting(step.secondsLeft, step.millisLeft / step.millisInAll.toFloat())
            ReadingStep.Silent.Because.NoMicrophone -> MicrophoneLook.Off
        }
        is ReadingStep.Done -> MicrophoneLook.Done
    }
    val action = if (step is ReadingStep.Listening) R.string.pause_stop_listening else R.string.pause_start_listening
    MicrophoneButton(look, stringResource(action), onClick = { onEvent(PauseEvent.TapMicrophone) })
}

@Composable
private fun OtherWayButton(step: ReadingStep, align: TextAlign, onEvent: (PauseEvent) -> Unit) {
    val way = otherWay(step) ?: return
    QuietButton(stringResource(way.text), onClick = { onEvent(way.event) }, align = align)
}

/**
 * Android is asked to keep small video windows off the buttons, but Samsung's Android 13 does not. Those windows land
 * at the bottom right, so Close is on the left.
 */
@Composable
private fun Buttons(ready: Boolean, onEvent: (PauseEvent) -> Unit) {
    Row(Modifier.fillMaxWidth().preferKeepClear(), Arrangement.spacedBy(Space.s12)) {
        GitaButton(
            stringResource(R.string.pause_close),
            ButtonStyle.Soft,
            onClick = { onEvent(PauseEvent.Close) },
            Modifier.weight(1f),
        )
        GitaButton(
            stringResource(R.string.pause_open),
            ButtonStyle.Main,
            onClick = { onEvent(PauseEvent.Open) },
            Modifier.weight(1f),
            ready,
        )
    }
}
