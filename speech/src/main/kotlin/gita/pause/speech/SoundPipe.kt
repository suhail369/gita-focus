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
import kotlinx.coroutines.delay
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
            sound.carryTo(::write)
        } finally {
            writeEnd.close()
        }
    }

    private fun write(bytes: ByteArray): Written = try {
        Os.write(writeEnd.fileDescriptor, bytes, 0, bytes.size)
        Written.Whole
    } catch (e: ErrnoException) {
        when (e.errno) {
            OsConstants.EAGAIN -> Written.Full
            OsConstants.EPIPE -> Written.NobodyReads
            else -> throw e
        }
    }

    override fun close() = ends.forEach { it.close() }
}

internal enum class Written { Whole, Full, NobodyReads }

/**
 * The pipe holds two seconds. What was said while the phone looked up the language is more than that, so it waits
 * for room. The microphone runs on its own and does not wait here.
 */
internal suspend fun Flow<ShortArray>.carryTo(write: (ByteArray) -> Written) {
    takeWhile { frame ->
        val bytes = frame.toLittleEndian()
        var written = write(bytes)
        while (written == Written.Full) {
            delay(ONE_FRAME_MILLIS)
            written = write(bytes)
        }
        written == Written.Whole
    }.collect()
}

private const val ONE_FRAME_MILLIS = 20L

/** The byte order that Google's library expects. */
internal fun ShortArray.toLittleEndian(): ByteArray {
    val bytes = ByteBuffer.allocate(size * Short.SIZE_BYTES).order(ByteOrder.LITTLE_ENDIAN)
    bytes.asShortBuffer().put(this)
    return bytes.array()
}
