package gita.pause.watcher

import android.annotation.SuppressLint
import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.PowerManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Follows the screen and the lock from `start` to `stop`, and knows whether a call is going on. */
class AndroidPhoneState(private val context: Context) : PhoneState {

    private val power = context.getSystemService(PowerManager::class.java)
    private val lock = context.getSystemService(KeyguardManager::class.java)
    private val audio = context.getSystemService(AudioManager::class.java)

    private val screenOnAndUnlocked = MutableStateFlow(isOnAndUnlocked())
    override val inUse: StateFlow<Boolean> = screenOnAndUnlocked

    private val screenChanges = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            screenOnAndUnlocked.value = intent.action == Intent.ACTION_USER_PRESENT || isOnAndUnlocked()
        }
    }

    fun start() {
        val changes = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        context.registerReceiver(screenChanges, changes)
        // The screen may have changed between creating this object and listening for changes.
        screenOnAndUnlocked.value = isOnAndUnlocked()
    }

    fun stop() = context.unregisterReceiver(screenChanges)

    override fun callActive(): Boolean = audio.mode in callModes

    private fun isOnAndUnlocked() = power.isInteractive && !lock.isKeyguardLocked

    // Older versions never report the newer modes. A talk with an assistant is a mode too, but it is not a call.
    @SuppressLint("InlinedApi")
    private val callModes = setOf(
        AudioManager.MODE_RINGTONE,
        AudioManager.MODE_IN_CALL,
        AudioManager.MODE_IN_COMMUNICATION,
        AudioManager.MODE_CALL_SCREENING,
        AudioManager.MODE_CALL_REDIRECT,
        AudioManager.MODE_COMMUNICATION_REDIRECT,
    )
}
