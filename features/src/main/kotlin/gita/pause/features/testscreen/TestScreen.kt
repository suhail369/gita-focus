package gita.pause.features.testscreen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import gita.pause.domain.VerseLanguage
import gita.pause.features.R

/** Milestone 1's plain screen for trying the pause on real phones. Suhail's design replaces it. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestScreen(state: TestScreenState, onEvent: (TestScreenEvent) -> Unit) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.test_title)) }) },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { insets ->
        Column(Modifier.padding(insets).verticalScroll(rememberScrollState())) {
            ProtectionRow(state, onEvent)
            HorizontalDivider()
            AppChoice(state.record.chosenApp, onEvent)
            HorizontalDivider()
            SwitchRows(state, onEvent)
            HorizontalDivider()
            state.languages.forEach { (language, onPhone) -> LanguageRow(language, onPhone, onEvent) }
            HorizontalDivider()
            ButtonRow(
                title = R.string.test_timed_opens,
                text = openingsText(state.openings),
                button = R.string.test_start_again,
            ) { onEvent(TestScreenEvent.TimeAgain) }
        }
    }
}

@Composable
private fun ProtectionRow(state: TestScreenState, onEvent: (TestScreenEvent) -> Unit) {
    val on = state.record.protectionOn
    ListItem(
        modifier = Modifier.toggleable(on, role = Role.Switch) { onEvent(TestScreenEvent.SwitchProtection(it)) },
        trailingContent = { Switch(checked = on, onCheckedChange = null) },
        supportingContent = { Text(protectionText(state)) },
    ) { Text(stringResource(R.string.test_protection)) }
}

@Composable
private fun AppChoice(chosenApp: String?, onEvent: (TestScreenEvent) -> Unit) {
    ListItem { Text(stringResource(R.string.test_app_to_pause)) }
    Column(Modifier.selectableGroup()) {
        TestApp.entries.forEach { app ->
            val chosen = app.id == chosenApp
            ListItem(
                modifier = Modifier.selectable(chosen, role = Role.RadioButton) {
                    onEvent(TestScreenEvent.ChooseApp(app.id))
                },
                leadingContent = { RadioButton(selected = chosen, onClick = null) },
            ) { Text(app.label) }
        }
    }
}

@Composable
private fun SwitchRows(state: TestScreenState, onEvent: (TestScreenEvent) -> Unit) {
    val switches = state.switches
    ButtonRow(R.string.test_usage_access, onOrOff(switches.usageAccess), R.string.test_open_settings) {
        onEvent(TestScreenEvent.OpenUsageAccess)
    }
    ButtonRow(R.string.test_display_over_apps, onOrOff(switches.displayOverApps), R.string.test_open_settings) {
        onEvent(TestScreenEvent.OpenDisplayOverApps)
    }
    val notificationButton = if (switches.notifications) R.string.test_open_settings else R.string.test_allow
    ButtonRow(R.string.test_notifications, onOrOff(switches.notifications), notificationButton) {
        onEvent(TestScreenEvent.AllowNotifications)
    }
    ButtonRow(R.string.test_battery, stringResource(R.string.test_battery_text), R.string.test_open_settings) {
        onEvent(TestScreenEvent.OpenBattery)
    }
    if (state.hasPopUpSwitch) {
        ButtonRow(R.string.test_pop_ups, stringResource(R.string.test_pop_ups_text), R.string.test_open_app_info) {
            onEvent(TestScreenEvent.OpenAppInfo)
        }
    }
}

/** The download is large and uses mobile data, so it only starts when the user asks for it. */
@Composable
private fun LanguageRow(language: VerseLanguage, onPhone: LanguageOnPhone, onEvent: (TestScreenEvent) -> Unit) {
    val title = when (language) {
        VerseLanguage.Hindi -> R.string.test_words_hindi
        VerseLanguage.English -> R.string.test_words_english
    }
    if (onPhone.canBeFetched) {
        ButtonRow(title, languageText(onPhone), R.string.test_download) {
            onEvent(TestScreenEvent.FetchLanguage(language))
        }
    } else {
        ListItem(supportingContent = { Text(languageText(onPhone)) }) { Text(stringResource(title)) }
    }
}

@Composable
private fun ButtonRow(title: Int, text: String, button: Int, onClick: () -> Unit) {
    // Beside a button, large text has so little room that words break in the middle.
    val largeText = LocalDensity.current.fontScale > 1.3f
    val action = @Composable { Button(onClick) { Text(stringResource(button)) } }
    ListItem(
        trailingContent = action.takeUnless { largeText },
        supportingContent = {
            Column {
                Text(text)
                if (largeText) action()
            }
        },
    ) { Text(stringResource(title)) }
}
