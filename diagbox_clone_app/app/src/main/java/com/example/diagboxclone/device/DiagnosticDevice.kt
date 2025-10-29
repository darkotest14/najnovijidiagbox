package com.example.diagboxclone.device

import kotlinx.coroutines.flow.StateFlow

interface DiagnosticDevice {
    val name: String
    val isConnected: StateFlow<Boolean>

    suspend fun connect(): Boolean
    suspend fun disconnect()

    suspend fun readDtc(ecu: String): List<String>
    suspend fun readPids(pids: List<String>): Map<String, String>
    suspend fun runService(functionId: String, payload: ByteArray = ByteArray(0)): ByteArray
}
