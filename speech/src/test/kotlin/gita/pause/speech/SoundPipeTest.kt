package gita.pause.speech

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SoundPipeTest {

    @Test
    fun `sound is passed on with the low byte first`() = assertArrayEquals(
        byteArrayOf(0x01, 0x00, 0x34, 0x12, 0xFE.toByte(), 0xFF.toByte()),
        shortArrayOf(1, 0x1234, -2).toLittleEndian(),
    )

    @Test
    fun `sound that does not fit waits, so no word is lost`() = runTest {
        val arrived = mutableListOf<Byte>()
        frames(1, 2, 3).carryTo { bytes ->
            // The speech app reads one frame every 100 ms.
            if (currentTime < arrived.size * 100) Written.Full else Written.Whole.also { arrived += bytes.first() }
        }

        assertEquals(listOf<Byte>(1, 2, 3), arrived)
    }

    @Test
    fun `sound ends when nobody reads it any more`() = runTest {
        var asked = 0
        frames(1, 2, 3).carryTo { asked++; Written.NobodyReads }

        assertEquals(1, asked)
    }

    private fun frames(vararg first: Short) = first.map { shortArrayOf(it) }.asFlow()
}
