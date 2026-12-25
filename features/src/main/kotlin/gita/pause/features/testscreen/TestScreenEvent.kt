package gita.pause.features.testscreen

import gita.pause.domain.VerseLanguage

/** Everything the user can do on the test screen. */
sealed interface TestScreenEvent {
    data class SwitchProtection(val on: Boolean) : TestScreenEvent
    data class ChooseApp(val id: String) : TestScreenEvent
    data object OpenUsageAccess : TestScreenEvent
    data object OpenDisplayOverApps : TestScreenEvent
    data object AllowNotifications : TestScreenEvent
    data object OpenBattery : TestScreenEvent
    data object OpenAppInfo : TestScreenEvent
    data class FetchLanguage(val language: VerseLanguage) : TestScreenEvent
    data object TimeAgain : TestScreenEvent
}
