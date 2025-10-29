package com.example.diagboxclone.psa

/**
 * Minimal ISO-TP frame helpers for PSA protocols.
 * This is a placeholder and does not implement segmentation.
 */
data class IsoTpFrame(val data: ByteArray) {
    companion object {
        fun encode(payload: ByteArray): ByteArray {
            // Stub: prepend a simple length header (1 byte) if <= 255
            val len = payload.size
            return byteArrayOf(len.toByte()) + payload
        }

        fun decode(frame: ByteArray): ByteArray {
            if (frame.isEmpty()) return byteArrayOf()
            val len = frame[0].toInt() and 0xFF
            return frame.drop(1).take(len).toByteArray()
        }
    }
}
