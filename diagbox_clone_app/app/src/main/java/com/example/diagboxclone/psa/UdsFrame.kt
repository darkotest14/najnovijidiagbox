package com.example.diagboxclone.psa

/**
 * Minimal UDS (ISO 14229) frame skeleton.
 */
data class UdsFrame(val serviceId: Byte, val payload: ByteArray) {
    fun toBytes(): ByteArray {
        // Stub: Single frame over ISO-TP
        val sf = byteArrayOf(serviceId) + payload
        return IsoTpFrame.encode(sf)
    }

    companion object {
        fun parse(bytes: ByteArray): UdsFrame? {
            val data = IsoTpFrame.decode(bytes)
            if (data.isEmpty()) return null
            val sid = data[0]
            val pay = data.drop(1).toByteArray()
            return UdsFrame(sid, pay)
        }

        fun encode(serviceId: Byte, payload: ByteArray): ByteArray {
            return UdsFrame(serviceId, payload).toBytes()
        }
    }
}
