package gita.pause.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.PowerManager
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withResumed
import gita.pause.features.pause.PauseScreen
import gita.pause.features.testscreen.TestApp
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.launch

/** Draws the pause that was asked for. It ends when the pause ends, and the pause ends when it leaves the screen. */
class PauseActivity : ComponentActivity() {

    private val control get() = (application as PauseApplication).graph.pauseControl

    /** Stays set while the screen closes, so that it never closes empty. */
    private var pause by mutableStateOf<AskedPause?>(null)

    /** The pause that people have really seen here. */
    private var drawnPause: AskedPause? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            control.asked.takeWhile { it != null }.collect { pause = it }
            finish()
        }
        enableEdgeToEdge()
        onBackPressedDispatcher.addCallback(this) { goHome() }
        setContent {
            PlainTheme {
                pause?.let {
                    PauseScreen(appName = TestApp.nameOf(it.app), onOpen = control::open, onClose = ::goHome)
                    LaunchedEffect(it) { reportDrawn(it) }
                }
            }
        }
    }

    /** The user goes home or to another app by a swipe. A call that comes up does not count as walking away. */
    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        control.walkingAway()
    }

    override fun onStop() {
        super.onStop()
        // Turning or folding the phone rebuilds this screen. That is not leaving it.
        if (isChangingConfigurations) return
        if (!getSystemService(PowerManager::class.java).isInteractive) control.walkingAway()
        drawnPause?.let(control::left)
    }

    /** A screen that is on its way out can still draw. Only one that is in front counts. */
    private suspend fun reportDrawn(pause: AskedPause) {
        lifecycle.withResumed { }
        withFrameNanos { }
        drawnPause = pause
        control.drawn(pause)
    }

    /** The home screen goes on top before the pause ends, so the chosen app never flashes up. */
    private fun goHome() {
        control.walkingAway()
        startActivity(
            Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_HOME)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
        control.hide()
    }

    companion object {
        fun intent(context: Context): Intent =
            Intent(context, PauseActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
