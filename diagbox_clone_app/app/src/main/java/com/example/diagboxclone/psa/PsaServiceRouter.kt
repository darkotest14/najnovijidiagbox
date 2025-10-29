package com.example.diagboxclone.psa

/**
 * PSA service router decides protocol and wraps payload accordingly.
 * Expanded mappings for common Peugeot 307 ECUs (TU/EW/DW10).
 */
object PsaServiceRouter {
    enum class Protocol { KWP2000, UDS }

    // Basic function set used across TU/EW/DW10 ECUs
    private val kwpFunctions = setOf("read_pid", "read_dtc", "clear_dtc", "start_session")
    private val udsFunctions = setOf(
        "read_data_by_identifier",
        "read_dtc_information",
        "clear_dtc_uds",
        "request_download",
        "tester_present"
    )

    // Engine-specific preferences (can tailor later as needed)
    // TU/EW older ECUs often KWP2000; DW10 more likely UDS for later years
    fun protocolFor(functionId: String?, engineFamily: String? = null): Protocol {
        return when {
            functionId == null -> Protocol.KWP2000
            kwpFunctions.contains(functionId) -> Protocol.KWP2000
            udsFunctions.contains(functionId) -> Protocol.UDS
            engineFamily?.startsWith("DW") == true -> Protocol.UDS
            else -> Protocol.KWP2000
        }
    }

    fun encode(functionId: String, payload: ByteArray, engineFamily: String? = null): ByteArray {
        return when (protocolFor(functionId, engineFamily)) {
            Protocol.KWP2000 -> Kwp2000Frame.encode(serviceIdFor(functionId, engineFamily), payloadFor(functionId, payload, engineFamily))
            Protocol.UDS -> UdsFrame.encode(serviceIdFor(functionId, engineFamily), payloadFor(functionId, payload, engineFamily))
        }
    }

    fun parseResponse(functionId: String, bytes: ByteArray, engineFamily: String? = null): ByteArray {
        return when (protocolFor(functionId, engineFamily)) {
            Protocol.KWP2000 -> Kwp2000Frame.parse(bytes)?.payload ?: byteArrayOf()
            Protocol.UDS -> UdsFrame.parse(bytes)?.payload ?: byteArrayOf()
        }
    }

    private fun serviceIdFor(functionId: String, engineFamily: String? = null): Byte {
        return when (functionId) {
            // KWP2000 common services
            "start_session" -> 0x10.toByte() // Start diagnostic session
            "read_pid" -> 0x21.toByte()     // Read local identifier (analogous to PID)
            "read_dtc" -> 0x18.toByte()     // Read DTCs
            "clear_dtc" -> 0x14.toByte()    // Clear DTCs
            // UDS common services
            "read_data_by_identifier" -> 0x22.toByte()
            "read_dtc_information" -> 0x19.toByte()
            "clear_dtc_uds" -> 0x14.toByte()
            "request_download" -> 0x34.toByte()
            "tester_present" -> 0x3E.toByte()
            else -> if (engineFamily?.startsWith("DW") == true) 0x22.toByte() else 0x21.toByte()
        }
    }

    // Build payloads with simple defaults; can be expanded per ECU later
    private fun payloadFor(functionId: String, payload: ByteArray, engineFamily: String? = null): ByteArray {
        if (payload.isNotEmpty()) return payload // allow caller to override
        return when (functionId) {
            // KWP examples: identifiers vary; use demo identifiers
            "start_session" -> byteArrayOf(0x81.toByte()) // Start extended session (example)
            "read_pid" -> byteArrayOf(0x00, 0x0C) // Example local identifier for RPM
            "read_dtc" -> byteArrayOf(0x00) // Read all DTCs
            "clear_dtc" -> byteArrayOf(0x00) // Clear all
            // UDS examples: DID/DTCS formatting simplified
            "read_data_by_identifier" -> byteArrayOf(0x01, 0x0C) // DID for RPM example
            "read_dtc_information" -> byteArrayOf(0x02, 0xFF.toByte()) // Read all DTCs
            "clear_dtc_uds" -> byteArrayOf(0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte())
            "request_download" -> byteArrayOf(0x00) // Placeholder
            "tester_present" -> byteArrayOf(0x00)
            else -> byteArrayOf()
        }
    }
}