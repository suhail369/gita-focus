package gita.pause.features.testscreen

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import gita.pause.domain.ListenerReadiness
import gita.pause.domain.OpeningSummary
import gita.pause.features.R
import java.util.Date

@Composable
internal fun onOrOff(on: Boolean): String = stringResource(if (on) R.string.test_on else R.string.test_off)

/** What the user most needs to know comes first: what stands in the way, then how the watcher is doing. */
@Composable
internal fun protectionText(state: TestScreenState): String {
    val record = state.record
    if (!record.protectionOn) return stringResource(R.string.test_protection_off)
    return listOfNotNull(
        stringResource(R.string.test_switch_missing).takeUnless { state.switches.enoughToPause },
        stringResource(R.string.test_blocked).takeIf { record.openBlocked },
        stringResource(R.string.test_check_pop_ups).takeIf { record.openBlocked && state.hasPopUpSwitch },
        stringResource(if (state.watcherRunning) R.string.test_protection_on else R.string.test_protection_stopped),
        lastSeenText(record.lastAliveAtMillis),
        pluralStringResource(R.plurals.test_times_stopped, record.timesStopped, record.timesStopped),
    ).joinToString(" ")
}

@Composable
private fun lastSeenText(atMillis: Long): String? {
    if (atMillis == 0L) return null
    // Follows the phone's own choice of a 12-hour or 24-hour clock.
    val time = DateFormat.getTimeFormat(LocalContext.current).format(Date(atMillis))
    return stringResource(R.string.test_last_seen, time)
}

@Composable
internal fun openingsText(openings: OpeningSummary): String {
    val goal = stringResource(if (openings.passes) R.string.test_openings_passed else R.string.test_openings_goal)
    if (openings.count == 0) return goal
    val slowestSeconds = openings.slowestMillis / 1_000f
    val result = stringResource(R.string.test_openings, openings.underOneSecond, openings.count, slowestSeconds)
    return "$result $goal"
}

@Composable
internal fun languageText(onPhone: LanguageOnPhone): String = when (onPhone) {
    is LanguageOnPhone.Known -> stringResource(
        when (onPhone.readiness) {
            ListenerReadiness.Ready -> R.string.test_words_ready
            ListenerReadiness.NeedsDownload -> R.string.test_words_missing
            ListenerReadiness.Downloading -> R.string.test_words_coming
            ListenerReadiness.NotOnThisPhone -> R.string.test_words_impossible
        },
    )
    is LanguageOnPhone.Coming ->
        onPhone.percent?.let { stringResource(R.string.test_words_percent, it) } ?: stringResource(R.string.test_words_coming)
    LanguageOnPhone.Failed -> stringResource(R.string.test_words_failed)
}
