package com.example.diagboxclone.psa

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class PsaServiceRouterTest {
    @Test
    fun protocolMappingUsesKwpForCommonFunctions() {
        assertEquals(PsaServiceRouter.Protocol.KWP2000, PsaServiceRouter.protocolFor("read_pid"))
        assertEquals(PsaServiceRouter.Protocol.KWP2000, PsaServiceRouter.protocolFor("read_dtc"))
        assertEquals(PsaServiceRouter.Protocol.KWP2000, PsaServiceRouter.protocolFor("clear_dtc"))
    }

    @Test
    fun encodeAndParseEchoPayloadForKwp() {
        val payload = byteArrayOf(0x12, 0x34)
        val bytes = PsaServiceRouter.encode("read_pid", payload)
        // Expect KWP format: [SID][LEN][PAY]
        val parsedPayload = PsaServiceRouter.parseResponse("read_pid", bytes)
        assertArrayEquals(payload, parsedPayload)
    }

    @Test
    fun encodeAndParseEchoPayloadForUds() {
        val payload = byteArrayOf(0x55, 0x66)
        val bytes = PsaServiceRouter.encode("custom_service", payload)
        // Expect UDS over ISO-TP
        val parsedPayload = PsaServiceRouter.parseResponse("custom_service", bytes)
        assertArrayEquals(payload, parsedPayload)
    }
}
