package gita.pause.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import gita.pause.domain.hasPopUpSwitch
import gita.pause.features.testscreen.SwitchesOn
import gita.pause.features.testscreen.TestScreen
import gita.pause.features.testscreen.TestScreenEvent
import gita.pause.features.testscreen.TestScreenState
import gita.pause.watcher.WatcherService
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Shows the test screen, and starts the watcher again if the phone stopped it. */
class MainActivity : ComponentActivity() {

    private val graph get() = (application as PauseApplication).graph
    private val phoneSwitches by lazy { PhoneSwitches(this) }
    private var switchesOn by mutableStateOf<SwitchesOn?>(null)

    private val askForNotifications = registerForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        // After two refusals Android no longer asks, and only its settings page can still help.
        if (!allowed && !shouldShowRequestPermissionRationale(NOTIFICATIONS)) phoneSwitches.openNotifications()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PlainTheme {
                val record by graph.memory.record.collectAsStateWithLifecycle(initialValue = null)
                val running by WatcherService.running.collectAsStateWithLifecycle()
                val languages by graph.languageDownloads.languages.collectAsStateWithLifecycle()
                val openings by graph.pauseControl.openingTimes.collectAsStateWithLifecycle()
                TestScreen(
                    state = TestScreenState(
                        record = record ?: return@PlainTheme,
                        watcherRunning = running,
                        switches = switchesOn ?: return@PlainTheme,
                        hasPopUpSwitch = hasPopUpSwitch(brand = Build.BRAND, maker = Build.MANUFACTURER),
                        languages = languages,
                        openings = openings.summary(),
                    ),
                    onEvent = ::act,
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        graph.scope.launch {
            if (graph.memory.record.first().protectionOn) graph.watcher.startFromScreen()
        }
    }

    /** The user may come back from a settings page with a switch changed. */
    override fun onResume() {
        super.onResume()
        switchesOn = phoneSwitches.read()
        graph.languageDownloads.lookAgain()
    }

    private fun act(event: TestScreenEvent) {
        when (event) {
            is TestScreenEvent.SwitchProtection -> graph.scope.launch { switchProtection(event.on) }
            is TestScreenEvent.ChooseApp -> graph.scope.launch { graph.memory.setChosenApp(event.id) }
            TestScreenEvent.OpenUsageAccess -> phoneSwitches.openUsageAccess()
            TestScreenEvent.OpenDisplayOverApps -> phoneSwitches.openDisplayOverApps()
            TestScreenEvent.AllowNotifications -> allowNotifications()
            TestScreenEvent.OpenBattery -> phoneSwitches.openBattery()
            TestScreenEvent.OpenAppInfo -> phoneSwitches.openAppInfo()
            is TestScreenEvent.FetchLanguage -> graph.languageDownloads.start(event.language)
            TestScreenEvent.TimeAgain -> graph.pauseControl.startTimingAgain()
        }
    }

    /** Turning it off needs no more than this, because the watcher ends itself when protection is off. */
    private suspend fun switchProtection(on: Boolean) {
        graph.memory.setProtection(on)
        if (on) graph.watcher.start()
    }

    private fun allowNotifications() {
        val canAsk = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && switchesOn?.notifications == false
        if (canAsk) askForNotifications.launch(NOTIFICATIONS) else phoneSwitches.openNotifications()
    }

    private companion object {
        const val NOTIFICATIONS = Manifest.permission.POST_NOTIFICATIONS
    }
}
