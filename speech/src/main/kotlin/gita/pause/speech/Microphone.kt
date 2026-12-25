package gita.pause.speech

import android.Manifest
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.annotation.RequiresPermission
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

/** Gives sound in pieces of 20 ms. The sound stays in memory and is gone once both judges have heard it. */
class Microphone {

    /**
     * Opens the microphone when somebody starts to collect and lets go of it when they stop, so the phone's own
     * microphone light tells the truth. Fails with [MicrophoneUnavailable] if the phone does not give it.
     */
    val frames: Flow<ShortArray> = flow {
        val recorder = try {
            openRecorder()
        } catch (_: SecurityException) {
            throw MicrophoneUnavailable()
        }
        try {
            recorder.startRecording()
            while (true) emit(recorder.nextFrame())
        } finally {
            recorder.release()
        }
    }.flowOn(Dispatchers.IO)

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    private fun openRecorder(): AudioRecord {
        val smallest = AudioRecord.getMinBufferSize(SAMPLES_PER_SECOND, CHANNEL, ENCODING)
        val recorder = AudioRecord(
            // Plain sound, without the loudness changes that phones add for calls. The voice check needs that.
            MediaRecorder.AudioSource.VOICE_RECOGNITION,
            SAMPLES_PER_SECOND,
            CHANNEL,
            ENCODING,
            maxOf(smallest, HALF_A_SECOND_IN_BYTES),
        )
        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            throw MicrophoneUnavailable()
        }
        return recorder
    }

    private fun AudioRecord.nextFrame(): ShortArray {
        val frame = ShortArray(SAMPLES_PER_FRAME)
        if (read(frame, 0, frame.size) != frame.size) throw MicrophoneUnavailable()
        return frame
    }

    private companion object {
        const val SAMPLES_PER_SECOND = 16_000
        const val SAMPLES_PER_FRAME = 320
        const val HALF_A_SECOND_IN_BYTES = SAMPLES_PER_SECOND
        const val CHANNEL = AudioFormat.CHANNEL_IN_MONO
        const val ENCODING = AudioFormat.ENCODING_PCM_16BIT
    }
}

/** The microphone was refused, is in use by a call, or is broken. The verse can then be read silently. */
class MicrophoneUnavailable : Exception("The phone did not give the microphone")
