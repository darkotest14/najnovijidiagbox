package com.example.diagboxclone.psa

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class UdsFrameTest {
    @Test
    fun encodeWrapsWithIsoTp() {
        val sid: Byte = 0x10
        val payload = byteArrayOf(0x01, 0x02)
        val encoded = UdsFrame.encode(sid, payload)
        // First byte is ISO-TP length header
        assertEquals(3, encoded[0].toInt() and 0xFF)
        // After length, first is SID, then payload
        val sf = IsoTpFrame.decode(encoded)
        assertEquals(sid, sf[0])
        assertArrayEquals(payload, sf.drop(1).toByteArray())
    }

    @Test
    fun parseRecoversSidAndPayload() {
        val sid: Byte = 0x3E
        val pay = byteArrayOf(0x00)
        val bytes = UdsFrame.encode(sid, pay)
        val parsed = UdsFrame.parse(bytes)!!
        assertEquals(sid, parsed.serviceId)
        assertArrayEquals(pay, parsed.payload)
    }
}
