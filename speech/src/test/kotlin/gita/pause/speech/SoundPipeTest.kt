package gita.pause.speech

import org.junit.Assert.assertArrayEquals
import org.junit.Test

class SoundPipeTest {

    @Test
    fun `sound is passed on with the low byte first`() = assertArrayEquals(
        byteArrayOf(0x01, 0x00, 0x34, 0x12, 0xFE.toByte(), 0xFF.toByte()),
        shortArrayOf(1, 0x1234, -2).toLittleEndian(),
    )
}
