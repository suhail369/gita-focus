package gita.pause.speech

import android.os.Build
import android.os.ParcelFileDescriptor
import android.system.ErrnoException
import android.system.Os
import android.system.OsConstants
import androidx.annotation.RequiresApi
import java.io.Closeable
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.takeWhile

/** Carries our own sound to Google's speech app on this phone. It runs through memory and never through a file. */
@RequiresApi(Build.VERSION_CODES.S)
internal class SoundPipe : Closeable {

    private val ends = ParcelFileDescriptor.createPipe()
    private val writeEnd = ends[1]
    val readEnd: ParcelFileDescriptor = ends[0]

    init {
        // Otherwise a speech app that stops reading would hold us up, and the microphone would stay open.
        Os.fcntlInt(writeEnd.fileDescriptor, OsConstants.F_SETFL, OsConstants.O_NONBLOCK)
    }

    /** Ends with the sound, or as soon as nobody reads it any more. */
    suspend fun carry(sound: Flow<ShortArray>) {
        try {
            sound.takeWhile { frame -> write(frame.toLittleEndian()) }.collect()
        } finally {
            writeEnd.close()
        }
    }

    private fun write(bytes: ByteArray): Boolean = try {
        Os.write(writeEnd.fileDescriptor, bytes, 0, bytes.size)
        true
    } catch (e: ErrnoException) {
        when (e.errno) {
            // The pipe holds two seconds of unread sound. Leaving out 20 ms is better than waiting.
            OsConstants.EAGAIN -> true
            OsConstants.EPIPE -> false
            else -> throw e
        }
    }

    override fun close() = ends.forEach { it.close() }
}

/** The byte order that Google's library expects. */
internal fun ShortArray.toLittleEndian(): ByteArray {
    val bytes = ByteBuffer.allocate(size * Short.SIZE_BYTES).order(ByteOrder.LITTLE_ENDIAN)
    bytes.asShortBuffer().put(this)
    return bytes.array()
}
