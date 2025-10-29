package com.example.diagboxclone.device

import android.content.Context
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import com.hoho.android.usbserial.driver.UsbSerialDriver
import com.hoho.android.usbserial.driver.UsbSerialPort
import com.hoho.android.usbserial.driver.UsbSerialProber
import com.hoho.android.usbserial.util.SerialInputOutputManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.nio.ByteBuffer
import com.example.diagboxclone.psa.PsaServiceRouter

class Lexia3Device(private val context: Context, private val targetDevice: UsbDevice? = null) : DiagnosticDevice, SerialInputOutputManager.Listener {
    override val name: String = "Lexia 3"
    private val _isConnected = MutableStateFlow(false)
    override val isConnected: StateFlow<Boolean> get() = _isConnected

    private var port: UsbSerialPort? = null
    private var ioManager: SerialInputOutputManager? = null
    private val scope = CoroutineScope(Dispatchers.IO)

    override suspend fun connect(): Boolean {
        return try {
            val usbManager = context.getSystemService(Context.USB_SERVICE) as UsbManager
            val availableDrivers = UsbSerialProber.getDefaultProber().findAllDrivers(usbManager)
            val driver: UsbSerialDriver? = availableDrivers.firstOrNull { d ->
                val device = d.device
                if (targetDevice != null) {
                    device.vendorId == targetDevice.vendorId && device.productId == targetDevice.productId
                } else true
            }
            if (driver == null) return false
            val connection = usbManager.openDevice(driver.device) ?: return false
            port = driver.ports.firstOrNull()
            port?.open(connection)
            port?.setParameters(115200, 8, UsbSerialPort.STOPBITS_1, UsbSerialPort.PARITY_NONE)
            ioManager = SerialInputOutputManager(port, this)
            scope.launch { ioManager?.start() }
            _isConnected.value = true
            true
        } catch (e: Exception) {
            _isConnected.value = false
            false
        }
    }

    override suspend fun disconnect() {
        ioManager?.stop()
        ioManager = null
        port?.close()
        port = null
        _isConnected.value = false
    }

    override suspend fun readDtc(ecu: String): List<String> {
        return emptyList()
    }

    override suspend fun readPids(pids: List<String>): Map<String, String> {
        return pids.associateWith { "N/A" }
    }

    override suspend fun runService(functionId: String, payload: ByteArray): ByteArray {
        val engineFamily: String? = null // future: pass in selected vehicle engine family
        val frame = PsaServiceRouter.encode(functionId, payload, engineFamily)
        val localPort = port
        if (localPort == null) {
            // Fallback: parse stubbed response
            return PsaServiceRouter.parseResponse(functionId, frame, engineFamily)
        }
        return try {
            // Write request frame
            localPort.write(frame, 500)
            // Read response
            val buffer = ByteArray(256)
            val len = localPort.read(buffer, 500)
            val resp = if (len > 0) buffer.copyOf(len) else byteArrayOf()
            PsaServiceRouter.parseResponse(functionId, resp, engineFamily)
        } catch (e: Exception) {
            byteArrayOf()
        }
    }

    override fun onNewData(data: ByteArray?) {
        // Parse frames once protocol is implemented
    }

    override fun onRunError(e: Exception?) {
        _isConnected.value = false
    }
}