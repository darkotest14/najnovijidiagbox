package com.example.diagboxclone.bluetooth

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.util.Log
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.*

class BluetoothManager(private val context: Context) {
    private val TAG = "BluetoothManager"
    
    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private var bluetoothSocket: BluetoothSocket? = null
    private var inputStream: InputStream? = null
    private var outputStream: OutputStream? = null
    
    // UUID for serial communication
    private val uuid: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    
    fun isBluetoothSupported(): Boolean {
        return bluetoothAdapter != null
    }
    
    fun isBluetoothEnabled(): Boolean {
        return bluetoothAdapter?.isEnabled == true
    }
    
    fun getPairedDevices(): Set<BluetoothDevice>? {
        return bluetoothAdapter?.bondedDevices
    }
    
    fun connectToDevice(device: BluetoothDevice): Boolean {
        return try {
            bluetoothSocket = device.createRfcommSocketToServiceRecord(uuid)
            bluetoothSocket?.connect()
            
            inputStream = bluetoothSocket?.inputStream
            outputStream = bluetoothSocket?.outputStream
            
            Log.d(TAG, "Connected to device: ${device.name}")
            true
        } catch (e: IOException) {
            Log.e(TAG, "Failed to connect to device: ${e.message}")
            false
        }
    }
    
    fun disconnect() {
        try {
            inputStream?.close()
            outputStream?.close()
            bluetoothSocket?.close()
        } catch (e: IOException) {
            Log.e(TAG, "Error closing connection: ${e.message}")
        }
    }
    
    fun sendCommand(command: String): Boolean {
        return try {
            outputStream?.write(command.toByteArray())
            outputStream?.flush()
            Log.d(TAG, "Sent command: $command")
            true
        } catch (e: IOException) {
            Log.e(TAG, "Failed to send command: ${e.message}")
            false
        }
    }
    
    fun readResponse(): String? {
        return try {
            val buffer = ByteArray(1024)
            val bytes = inputStream?.read(buffer)
            if (bytes != null && bytes > 0) {
                val response = String(buffer, 0, bytes)
                Log.d(TAG, "Received response: $response")
                response
            } else {
                null
            }
        } catch (e: IOException) {
            Log.e(TAG, "Failed to read response: ${e.message}")
            null
        }
    }
    
    fun isConnected(): Boolean {
        return bluetoothSocket?.isConnected == true
    }
}