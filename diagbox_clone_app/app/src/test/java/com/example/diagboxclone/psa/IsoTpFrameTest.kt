package com.example.diagboxclone.psa

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class IsoTpFrameTest {
    @Test
    fun encodeSingleFrameWithLengthHeader() {
        val payload = byteArrayOf(0x01, 0x02, 0x03)
        val encoded = IsoTpFrame.encode(payload)
        assertEquals(4, encoded.size)
        assertEquals(3, encoded[0].toInt() and 0xFF)
        assertArrayEquals(payload, encoded.drop(1).toByteArray())
    }

    @Test
    fun decodeSingleFrameRecoversPayload() {
        val payload = byteArrayOf(0x10, 0x20, 0x30, 0x40)
        val frame = byteArrayOf(payload.size.toByte()) + payload
        val decoded = IsoTpFrame.decode(frame)
        assertArrayEquals(payload, decoded)
    }
}
