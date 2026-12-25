package gita.pause.app

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager

/**
 * Uses audio focus, Android's way for apps to take turns with sound. An app that loses it "for a moment" goes on by
 * itself once it gets it back. An app that loses it for good waits until someone presses play.
 */
class PhoneOtherSound(context: Context) : OtherSound {

    private val audio = context.getSystemService(AudioManager::class.java)
    private val forTheMoment = request(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
    private val forGood = request(AudioManager.AUDIOFOCUS_GAIN)

    override val isPlaying: Boolean
        get() = audio.isMusicActive

    override fun quiet() {
        audio.requestAudioFocus(forTheMoment)
    }

    override fun goOn() {
        audio.abandonAudioFocusRequest(forTheMoment)
    }

    override fun stayStopped() {
        audio.requestAudioFocus(forGood)
        audio.abandonAudioFocusRequest(forGood)
    }

    private fun request(gain: Int) = AudioFocusRequest.Builder(gain)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build(),
        )
        .build()
}
