package com.example.diagboxclone.psa

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class Kwp2000FrameTest {
    @Test
    fun encodeProducesSidLenPayload() {
        val sid: Byte = 0x21
        val payload = byteArrayOf(0x01, 0x02, 0x03, 0x04)
        val bytes = Kwp2000Frame.encode(sid, payload)
        assertEquals(payload.size + 2, bytes.size)
        assertEquals(sid, bytes[0])
        assertEquals(payload.size, bytes[1].toInt() and 0xFF)
        assertArrayEquals(payload, bytes.drop(2).toByteArray())
    }

    @Test
    fun parseExtractsSidAndPayload() {
        val sid: Byte = 0x18
        val payload = byteArrayOf(0x7F.toByte(), 0x10, 0x13)
        val frame = byteArrayOf(sid, payload.size.toByte()) + payload
        val parsed = Kwp2000Frame.parse(frame)!!
        assertEquals(sid, parsed.serviceId)
        assertArrayEquals(payload, parsed.payload)
    }
}
