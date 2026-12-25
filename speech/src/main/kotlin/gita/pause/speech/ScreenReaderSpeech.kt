package gita.pause.speech

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.view.accessibility.AccessibilityManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeoutOrNull

/** Lets TalkBack finish before the microphone opens. Otherwise the phone would hear itself read. */
class ScreenReaderSpeech(context: Context) {

    private val accessibility = context.getSystemService(AccessibilityManager::class.java)
    private val audio = context.getSystemService(AudioManager::class.java)

    fun thenSound(sound: Flow<ShortArray>): Flow<ShortArray> = flow {
        if (accessibility.isTouchExplorationEnabled) {
            // It answers a tap a moment later, and a phone that never reports silence must not block the reader.
            delay(TIME_TO_ANSWER_MILLIS)
            withTimeoutOrNull(LONGEST_WAIT_MILLIS) { while (isSpeaking()) delay(LOOK_AGAIN_MILLIS) }
        }
        emitAll(sound)
    }

    private fun isSpeaking(): Boolean = audio.activePlaybackConfigurations.any {
        it.audioAttributes.usage == AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY
    }

    private companion object {
        const val TIME_TO_ANSWER_MILLIS = 300L
        const val LONGEST_WAIT_MILLIS = 5_000L
        const val LOOK_AGAIN_MILLIS = 100L
    }
}
