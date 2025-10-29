package com.example.diagboxclone.psa

/**
 * Minimal KWP2000 (ISO 14230) frame skeleton.
 */
data class Kwp2000Frame(val serviceId: Byte, val payload: ByteArray) {
    fun toBytes(): ByteArray {
        // Stub: [SID][LEN][PAYLOAD]
        val len = payload.size
        return byteArrayOf(serviceId, len.toByte()) + payload
    }

    companion object {
        fun parse(bytes: ByteArray): Kwp2000Frame? {
            if (bytes.size < 2) return null
            val sid = bytes[0]
            val len = bytes[1].toInt() and 0xFF
            val pay = bytes.drop(2).take(len).toByteArray()
            return Kwp2000Frame(sid, pay)
        }

        fun encode(serviceId: Byte, payload: ByteArray): ByteArray {
            return Kwp2000Frame(serviceId, payload).toBytes()
        }
    }
}
