package gita.pause.features.testscreen

import gita.pause.domain.OpeningSummary
import gita.pause.domain.VerseLanguage
import gita.pause.domain.WatcherRecord

data class TestScreenState(
    val record: WatcherRecord,
    val watcherRunning: Boolean,
    val switches: SwitchesOn,
    /** Only some brands have this switch, and no app can read whether it is on. */
    val hasPopUpSwitch: Boolean,
    /** Empty until the phone has answered. */
    val languages: Map<VerseLanguage, LanguageOnPhone>,
    val openings: OpeningSummary,
)

/** Which of Android's switches for our app are on. */
data class SwitchesOn(
    val usageAccess: Boolean,
    val displayOverApps: Boolean,
    val notifications: Boolean,
) {
    /** Without either of these, no pause can open. */
    val enoughToPause: Boolean get() = usageAccess && displayOverApps
}
