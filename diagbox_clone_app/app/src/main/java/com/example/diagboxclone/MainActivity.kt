package com.example.diagboxclone

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.Intent
import android.hardware.usb.UsbDevice
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.diagboxclone.bluetooth.BluetoothManager
import com.example.diagboxclone.data.DataManager
import com.example.diagboxclone.data.model.Vehicle
import com.example.diagboxclone.presentation.PidListAdapter
import com.example.diagboxclone.presentation.DtcListAdapter
import com.example.diagboxclone.presentation.ActuatorListAdapter
import com.example.diagboxclone.data.model.Actuator
import com.example.diagboxclone.device.DiagnosticDevice
import com.example.diagboxclone.device.Lexia3Device
import com.example.diagboxclone.device.DiagboxD150EDevice
import com.example.diagboxclone.device.UsbDeviceManager

class MainActivity : AppCompatActivity() {
    private val TAG = "MainActivity"
    
    private lateinit var dataManager: DataManager
    private lateinit var bluetoothManager: BluetoothManager
    private lateinit var usbDeviceManager: UsbDeviceManager
    private var usbDevice: DiagnosticDevice? = null
    
    private lateinit var pidRecyclerView: RecyclerView
    private lateinit var dtcRecyclerView: RecyclerView
    private lateinit var actuatorRecyclerView: RecyclerView
    private lateinit var statusTextView: TextView
    private lateinit var connectButton: Button
    private lateinit var loadButton: Button
    private lateinit var startLiveDataButton: Button
    private lateinit var stopLiveDataButton: Button
    
    private var selectedDevice: BluetoothDevice? = null
    private var selectedVehicle: Vehicle? = null
    private var selectedUsbDevice: UsbDevice? = null
    private var isLiveDataActive = false
    private val handler = Handler(Looper.getMainLooper())
    private val liveDataRunnable = object : Runnable {
        override fun run() {
            if (isLiveDataActive) {
                pollLiveData()
                handler.postDelayed(this, 1000) // Poll every second
            }
        }
    }
    
    companion object {
        private const val REQUEST_ENABLE_BT = 1
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        // Get vehicle selection from intent
        val make = intent.getStringExtra("selected_make") ?: "Peugeot"
        val model = intent.getStringExtra("selected_model") ?: "308"
        val year = intent.getIntExtra("selected_year", 2015)
        selectedVehicle = Vehicle("temp_id", make, model, year)
        
        initializeComponents()
        setupUI()
    }
    
    private fun initializeComponents() {
        dataManager = DataManager(this)
        bluetoothManager = BluetoothManager(this)
        usbDeviceManager = UsbDeviceManager(this)
        usbDeviceManager.onPermissionGranted = { device: UsbDevice ->
            updateStatus("USB permission granted for ${device.deviceName}")
            selectedUsbDevice = device
            updateUsbStatusInfo()
            connectToDevice()
        }
        usbDeviceManager.start()
        
        pidRecyclerView = findViewById(R.id.pid_recycler_view)
        dtcRecyclerView = findViewById(R.id.dtc_recycler_view)
        actuatorRecyclerView = findViewById(R.id.actuator_recycler_view)
        statusTextView = findViewById(R.id.status_text_view)
        connectButton = findViewById(R.id.connect_button)
        loadButton = findViewById(R.id.load_button)
        startLiveDataButton = findViewById(R.id.start_live_data_button)
        stopLiveDataButton = findViewById(R.id.stop_live_data_button)
    }
    
    private fun connectToDevice() {
        // Ensure device list is current
        usbDeviceManager.refreshDevices()
        val devices = usbDeviceManager.connectedDevices.value
        if (devices.size > 1 && selectedUsbDevice == null) {
            showUsbDevicePicker(devices)
            return
        } else if (devices.size == 1 && selectedUsbDevice == null) {
            selectedUsbDevice = devices.first()
        }
        
        selectedUsbDevice?.let { device ->
            if (!usbDeviceManager.hasPermission(device)) {
                updateStatus("Requesting USB permission for ${device.deviceName}")
                usbDeviceManager.requestPermission(device)
                return
            }
        }
        
        // Try USB Lexia3 with selected device if any
        usbDevice = Lexia3Device(this, selectedUsbDevice)
        try {
            val ok = kotlinx.coroutines.runBlocking { usbDevice?.connect() ?: false }
            if (ok) {
                updateStatus("Connected via USB to ${usbDevice?.name}")
                Toast.makeText(this, "Connected to ${usbDevice?.name}", Toast.LENGTH_SHORT).show()
                return
            }
        } catch (e: Exception) {
            Log.e(TAG, "Lexia3 connect error: ${e.message}")
        }
        // Try USB D150E
        usbDevice = DiagboxD150EDevice(this, selectedUsbDevice)
        try {
            val ok = kotlinx.coroutines.runBlocking { usbDevice?.connect() ?: false }
            if (ok) {
                updateStatus("Connected via USB to ${usbDevice?.name}")
                Toast.makeText(this, "Connected to ${usbDevice?.name}", Toast.LENGTH_SHORT).show()
                return
            }
        } catch (e: Exception) {
            Log.e(TAG, "D150E connect error: ${e.message}")
        }
        
        // Fallback to Bluetooth
        connectToBluetoothDevice()
    }

    private fun showUsbDevicePicker(devices: List<UsbDevice>) {
        val names = devices.map { d ->
            val vid = d.vendorId
            val pid = d.productId
            "${d.deviceName} (VID: $vid, PID: $pid)"
        }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Select USB device")
            .setItems(names) { _, which ->
                selectedUsbDevice = devices[which]
                updateStatus("Selected USB device: ${selectedUsbDevice?.deviceName}")
                updateUsbStatusInfo()
                connectToDevice()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .show()
    }
    
    private fun connectToBluetoothDevice() {
        if (!bluetoothManager.isBluetoothSupported()) {
            Toast.makeText(this, "Bluetooth not supported", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (!bluetoothManager.isBluetoothEnabled()) {
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT)
            return
        }
        
        val pairedDevices = bluetoothManager.getPairedDevices()
        if (pairedDevices != null && pairedDevices.isNotEmpty()) {
            selectedDevice = pairedDevices.first()
            statusTextView.text = "Connected to: ${selectedDevice?.name}"
            Toast.makeText(this, "Connected to ${selectedDevice?.name}", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "No paired devices found", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun loadData() {
        val pids = if (selectedVehicle != null) {
            dataManager.loadPidsForVehicle(selectedVehicle!!)
        } else {
            dataManager.loadPids()
        }
        Log.d(TAG, "Loaded ${pids.size} PIDs")
        
        val dtcs = if (selectedVehicle != null) {
            dataManager.loadDtcsForVehicle(selectedVehicle!!)
        } else {
            dataManager.loadDtcs()
        }
        Log.d(TAG, "Loaded ${dtcs.size} DTCs")
        
        val actuators = dataManager.loadActuators()
        Log.d(TAG, "Loaded ${actuators.size} actuators")
        
        pidRecyclerView.adapter = PidListAdapter(pids)
        dtcRecyclerView.adapter = DtcListAdapter(dtcs)
        actuatorRecyclerView.adapter = ActuatorListAdapter(actuators) { actuator ->
            executeActuatorTest(actuator)
        }
        
        updateStatus("Loaded ${pids.size} PIDs, ${dtcs.size} DTCs, and ${actuators.size} actuators")
    }
    
    private fun startLiveData() {
        if (usbDevice == null && !bluetoothManager.isConnected()) {
            Toast.makeText(this, "Not connected to any device", Toast.LENGTH_SHORT).show()
            return
        }
        
        isLiveDataActive = true
        handler.post(liveDataRunnable)
        startLiveDataButton.isEnabled = false
        stopLiveDataButton.isEnabled = true
        updateStatus("Live data polling started")
    }
    
    private fun stopLiveData() {
        isLiveDataActive = false
        handler.removeCallbacks(liveDataRunnable)
        startLiveDataButton.isEnabled = true
        stopLiveDataButton.isEnabled = false
        updateStatus("Live data polling stopped")
    }
    
    private fun pollLiveData() {
        // Stub: request sample PIDs and update UI
        val samplePids = listOf("010C", "0105", "010D")
        val values = kotlinx.coroutines.runBlocking { usbDevice?.readPids(samplePids) ?: emptyMap() }
        Log.d(TAG, "Live data: $values")
    }
    
    private fun executeActuatorTest(actuator: Actuator) {
        // Stub for actuator execution
        when (actuator.name) {
            "DPF Regeneration" -> startDpfRegenerationMonitoring()
            "EGR Learning" -> startEgrLearningProcess()
            else -> Toast.makeText(this, "Executing ${actuator.name}", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun startDpfRegenerationMonitoring() {
        Toast.makeText(this, "Monitoring DPF regeneration...", Toast.LENGTH_SHORT).show()
    }
    
    private fun startEgrLearningProcess() {
        Toast.makeText(this, "Starting EGR learning...", Toast.LENGTH_SHORT).show()
    }
    
    private fun updateStatus(message: String) {
        statusTextView.text = message
        Log.d(TAG, message)
    }
    
    private fun updateUsbStatusInfo() {
        val dev = selectedUsbDevice
        if (dev != null) {
            val vid = dev.vendorId
            val pid = dev.productId
            val hasPerm = usbDeviceManager.hasPermission(dev)
            val info = "USB: ${dev.deviceName} (VID:$vid PID:$pid) Perm=${if (hasPerm) "Yes" else "No"}"
            statusTextView.text = info
            Log.d(TAG, info)
        }
    }
    
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_ENABLE_BT) {
            connectToBluetoothDevice()
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        usbDeviceManager.stop()
        kotlinx.coroutines.runBlocking { usbDevice?.disconnect() }
    }
    
    private fun setupUI() {
        pidRecyclerView.layoutManager = LinearLayoutManager(this)
        dtcRecyclerView.layoutManager = LinearLayoutManager(this)
        actuatorRecyclerView.layoutManager = LinearLayoutManager(this)
        
        connectButton.setOnClickListener {
            connectToDevice()
        }
        
        loadButton.setOnClickListener {
            loadData()
        }
        
        startLiveDataButton.setOnClickListener {
            startLiveData()
        }
        
        stopLiveDataButton.setOnClickListener {
            stopLiveData()
        }
        
        updateStatus("Selected vehicle: ${selectedVehicle?.make} ${selectedVehicle?.model} ${selectedVehicle?.year}")
        updateUsbStatusInfo()
    }
}