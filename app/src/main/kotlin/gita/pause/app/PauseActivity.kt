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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withResumed
import gita.pause.designsystem.GitaTheme
import gita.pause.domain.ReadingEvent.CannotSpeakTapped
import gita.pause.domain.ReadingEvent.LanguageChosen
import gita.pause.domain.ReadingEvent.MicrophoneMissing
import gita.pause.domain.ReadingEvent.MicrophoneTapped
import gita.pause.features.pause.PauseEvent
import gita.pause.features.pause.PauseScreen
import gita.pause.features.testscreen.TestApp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.launch

/** Draws the pause that was asked for. It ends when the pause ends, and the pause ends when it leaves the screen. */
class PauseActivity : ComponentActivity() {

    private val graph get() = (application as PauseApplication).graph
    private val control get() = graph.pauseControl
    private val microphone = MicrophoneQuestion(this, ::microphoneAnswered)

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
            GitaTheme {
                pause?.let {
                    val reading by it.reading.now.collectAsStateWithLifecycle()
                    PauseScreen(reading, TestApp.nameOf(it.app), PauseActivityControl.PASS_MINUTES, ::act)
                    LaunchedEffect(it) { reportDrawn(it) }
                }
            }
        }
    }

    /** The user goes home or to another app by a swipe. A call that comes up does not count as walking away. */
    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (!microphone.isOpen) control.walkingAway()
    }

    override fun onStop() {
        super.onStop()
        // Turning or folding the phone rebuilds this screen. That is not leaving it.
        if (isChangingConfigurations) return
        // Who leaves while the microphone question is open leaves the pause too, and Android gives no other sign.
        val screenIsOff = !getSystemService(PowerManager::class.java).isInteractive
        if (screenIsOff || microphone.isOpen) control.walkingAway()
        drawnPause?.let(control::left)
    }

    private fun act(event: PauseEvent) {
        val reading = pause?.reading ?: return
        when (event) {
            PauseEvent.TapMicrophone -> if (microphone.isAllowed) reading.act(MicrophoneTapped) else microphone.ask()
            PauseEvent.ReadSilently -> reading.act(CannotSpeakTapped)
            is PauseEvent.ChooseLanguage -> {
                reading.act(LanguageChosen(event.language))
                graph.scope.launch { graph.readingMemory.setLanguage(event.language) }
            }
            PauseEvent.Open -> control.open()
            PauseEvent.Close -> goHome()
        }
    }

    /** Listening starts right after a yes, because the user has already tapped the microphone. */
    private fun microphoneAnswered(answer: MicrophoneQuestion.Answer) {
        pause?.reading?.act(if (answer == MicrophoneQuestion.Answer.Allowed) MicrophoneTapped else MicrophoneMissing)
        lifecycleScope.launch {
            val refusedBefore = graph.readingMemory.choices.first().microphoneRefused
            graph.readingMemory.setMicrophoneRefused(answer != MicrophoneQuestion.Answer.Allowed)
            // Android stays silent now, and "Turn the microphone on" would do nothing. Its settings still can.
            if (refusedBefore && answer == MicrophoneQuestion.Answer.NotAskedAgain) {
                PhoneSwitches(this@PauseActivity).openAppInfo()
            }
        }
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
