package com.example.bluetooth

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.model.BluetoothDeviceInfo
import com.example.model.ConnectionState
import com.example.model.IncomingEsp32Packet
import com.example.protocol.Esp32TelemetryStreamParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * BLE-only Android Bluetooth Low Energy GATT UART manager for ESP32 power supplies.
 * Supports Nordic UART Service (NUS), transparent serial UART (0xFFE0/0xFFE1),
 * and automatic fallback to any custom writable + notifiable GATT characteristic pair.
 *
 * Compatible with Android 9 (API 28) through Android 16 (API 36).
 */
class VoltifyBluetoothManager(context: Context) {

    private val appContext = context.applicationContext
    private val bluetoothManager: BluetoothManager? =
        appContext.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val adapter: BluetoothAdapter?
        get() = bluetoothManager?.adapter

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val telemetryParser = Esp32TelemetryStreamParser()

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _incomingPackets = MutableSharedFlow<IncomingEsp32Packet>(extraBufferCapacity = 32)
    val incomingPackets: SharedFlow<IncomingEsp32Packet> = _incomingPackets.asSharedFlow()

    private val _statusMessages = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val statusMessages: SharedFlow<String> = _statusMessages.asSharedFlow()

    private val _bleDevices = MutableStateFlow<List<BluetoothDeviceInfo>>(emptyList())
    val bleDevices: StateFlow<List<BluetoothDeviceInfo>> = _bleDevices.asStateFlow()

    private val _isScanningBle = MutableStateFlow(false)
    val isScanningBle: StateFlow<Boolean> = _isScanningBle.asStateFlow()

    @Volatile
    private var bluetoothGatt: BluetoothGatt? = null

    @Volatile
    private var bleWriteCharacteristic: BluetoothGattCharacteristic? = null

    private var scanCallback: ScanCallback? = null

    fun requiredPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        } else {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        }
    }

    fun hasConnectPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun hasScanPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.BLUETOOTH_SCAN
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun isBluetoothEnabled(): Boolean = adapter?.isEnabled == true

    @SuppressLint("MissingPermission")
    fun getPairedDevices(): List<BluetoothDeviceInfo> {
        if (!hasConnectPermission()) return emptyList()
        val btAdapter = adapter ?: return emptyList()
        return try {
            btAdapter.bondedDevices.orEmpty()
                .filter {
                    it.type == BluetoothDevice.DEVICE_TYPE_LE ||
                        it.type == BluetoothDevice.DEVICE_TYPE_DUAL ||
                        it.type == BluetoothDevice.DEVICE_TYPE_UNKNOWN
                }
                .map { device ->
                    BluetoothDeviceInfo(
                        name = device.name?.takeIf { it.isNotBlank() } ?: "ESP32 BLE",
                        address = device.address,
                        isBle = true
                    )
                }
                .sortedBy { it.name.lowercase() }
        } catch (_: SecurityException) {
            emptyList()
        }
    }

    @SuppressLint("MissingPermission")
    fun startBleScan() {
        val btAdapter = adapter
        if (btAdapter == null || !btAdapter.isEnabled) {
            emitStatus("Enable Bluetooth before scanning")
            return
        }
        if (!hasScanPermission()) {
            emitStatus("Bluetooth scan & Location permissions required")
            return
        }
        val scanner = btAdapter.bluetoothLeScanner ?: run {
            emitStatus("BLE Scanner not available on this device")
            return
        }
        stopBleScan()
        _bleDevices.value = emptyList()

        val callback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                val device = result.device ?: return
                val address = device.address ?: return
                val name = try {
                    if (hasConnectPermission()) {
                        device.name ?: result.scanRecord?.deviceName ?: "BLE Device"
                    } else {
                        result.scanRecord?.deviceName ?: "BLE Device"
                    }
                } catch (_: SecurityException) {
                    "BLE Device"
                }
                val info = BluetoothDeviceInfo(
                    name = name,
                    address = address,
                    isBle = true,
                    rssi = result.rssi
                )
                val current = _bleDevices.value.toMutableList()
                val idx = current.indexOfFirst { it.address.equals(address, ignoreCase = true) }
                if (idx >= 0) {
                    current[idx] = info
                } else {
                    current.add(info)
                }
                _bleDevices.value = current.sortedByDescending { it.rssi ?: -120 }
            }

            override fun onScanFailed(errorCode: Int) {
                _isScanningBle.value = false
                emitStatus("BLE scan failed (code $errorCode)")
            }
        }
        scanCallback = callback
        try {
            val settings = ScanSettings.Builder()
                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                .build()
            scanner.startScan(null, settings, callback)
            _isScanningBle.value = true
        } catch (e: SecurityException) {
            emitStatus("Scan permission denied: ${e.localizedMessage}")
        } catch (e: Exception) {
            emitStatus("Could not start BLE scan: ${e.localizedMessage}")
        }
    }

    @SuppressLint("MissingPermission")
    fun stopBleScan() {
        val cb = scanCallback ?: return
        scanCallback = null
        _isScanningBle.value = false
        try {
            if (hasScanPermission()) {
                adapter?.bluetoothLeScanner?.stopScan(cb)
            }
        } catch (_: Exception) {
            // Safe cleanup
        }
    }

    @SuppressLint("MissingPermission")
    fun connect(macAddress: String) {
        val cleanMac = macAddress.trim().uppercase()
        if (!BluetoothAdapter.checkBluetoothAddress(cleanMac)) {
            emitStatus("Invalid MAC address format")
            return
        }
        val btAdapter = adapter
        if (btAdapter == null || !btAdapter.isEnabled) {
            emitStatus("Bluetooth is turned off")
            return
        }
        if (!hasConnectPermission()) {
            emitStatus("Bluetooth Connect permission required")
            return
        }

        disconnectInternal(notifyDisconnected = false)
        telemetryParser.reset()
        _connectionState.value = ConnectionState.Connecting(cleanMac)

        val remoteDevice = try {
            btAdapter.getRemoteDevice(cleanMac)
        } catch (_: IllegalArgumentException) {
            emitStatus("Invalid Bluetooth device address")
            _connectionState.value = ConnectionState.Disconnected
            return
        }

        val deviceName = try {
            remoteDevice.name?.takeIf { it.isNotBlank() } ?: "Voltify BLE"
        } catch (_: SecurityException) {
            "Voltify BLE"
        }

        connectBleGatt(remoteDevice, deviceName, cleanMac)
    }

    @SuppressLint("MissingPermission")
    private fun connectBleGatt(device: BluetoothDevice, deviceName: String, mac: String) {
        val gattCallback = object : BluetoothGattCallback() {
            override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    closeBleGatt()
                    _connectionState.value = ConnectionState.Disconnected
                    emitStatus("BLE connection error (status $status)")
                    return
                }
                when (newState) {
                    BluetoothProfile.STATE_CONNECTED -> {
                        gatt.discoverServices()
                    }
                    BluetoothProfile.STATE_DISCONNECTED -> {
                        closeBleGatt()
                        _connectionState.value = ConnectionState.Disconnected
                        emitStatus("BLE device disconnected")
                    }
                }
            }

            override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    closeBleGatt()
                    _connectionState.value = ConnectionState.Disconnected
                    emitStatus("BLE service discovery failed")
                    return
                }

                val (writeChar, notifyChar) = resolveUartCharacteristics(gatt)
                bleWriteCharacteristic = writeChar
                if (notifyChar != null) {
                    enableNotifications(gatt, notifyChar)
                }

                _connectionState.value = ConnectionState.Connected(
                    deviceName = deviceName,
                    address = mac,
                    transportLabel = "BLE"
                )
                emitStatus("Connected to $deviceName (BLE)")
            }

            @Deprecated("Deprecated in API 33")
            override fun onCharacteristicChanged(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic
            ) {
                val value = characteristic.value ?: return
                handleBleIncomingBytes(value)
            }

            override fun onCharacteristicChanged(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic,
                value: ByteArray
            ) {
                handleBleIncomingBytes(value)
            }
        }

        try {
            bluetoothGatt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                device.connectGatt(appContext, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
            } else {
                device.connectGatt(appContext, false, gattCallback)
            }
        } catch (_: SecurityException) {
            _connectionState.value = ConnectionState.Disconnected
            emitStatus("BLE connect permission denied")
        } catch (e: Exception) {
            _connectionState.value = ConnectionState.Disconnected
            emitStatus("BLE connect failed: ${e.localizedMessage}")
        }
    }

    private fun handleBleIncomingBytes(bytes: ByteArray) {
        val frames = telemetryParser.appendAndParse(bytes)
        for (packet in frames) {
            _incomingPackets.tryEmit(packet)
        }
    }

    private fun resolveUartCharacteristics(
        gatt: BluetoothGatt
    ): Pair<BluetoothGattCharacteristic?, BluetoothGattCharacteristic?> {
        val nus = gatt.getService(NUS_SERVICE_UUID)
        if (nus != null) {
            val rx = nus.getCharacteristic(NUS_RX_CHAR_UUID)
            val tx = nus.getCharacteristic(NUS_TX_CHAR_UUID)
            if (rx != null || tx != null) return rx to tx
        }

        val serialService = gatt.getService(TRANSPARENT_UART_SERVICE_UUID)
        if (serialService != null) {
            val serialChar = serialService.getCharacteristic(TRANSPARENT_UART_CHAR_UUID)
            if (serialChar != null) return serialChar to serialChar
        }

        var fallbackWrite: BluetoothGattCharacteristic? = null
        var fallbackNotify: BluetoothGattCharacteristic? = null
        for (service in gatt.services) {
            for (ch in service.characteristics) {
                val props = ch.properties
                if (fallbackWrite == null &&
                    ((props and BluetoothGattCharacteristic.PROPERTY_WRITE) != 0 ||
                        (props and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) != 0)
                ) {
                    fallbackWrite = ch
                }
                if (fallbackNotify == null &&
                    ((props and BluetoothGattCharacteristic.PROPERTY_NOTIFY) != 0 ||
                        (props and BluetoothGattCharacteristic.PROPERTY_INDICATE) != 0)
                ) {
                    fallbackNotify = ch
                }
            }
        }
        return fallbackWrite to fallbackNotify
    }

    @SuppressLint("MissingPermission")
    private fun enableNotifications(
        gatt: BluetoothGatt,
        characteristic: BluetoothGattCharacteristic
    ) {
        try {
            gatt.setCharacteristicNotification(characteristic, true)
            val descriptor = characteristic.getDescriptor(CCCD_UUID) ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                gatt.writeDescriptor(descriptor, BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE)
            } else {
                @Suppress("DEPRECATION")
                descriptor.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                @Suppress("DEPRECATION")
                gatt.writeDescriptor(descriptor)
            }
        } catch (_: Exception) {
            // Non-fatal if descriptor write fails
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun sendBytes(data: ByteArray): Boolean = withContext(Dispatchers.IO) {
        val gatt = bluetoothGatt
        val writeChar = bleWriteCharacteristic
        if (gatt != null && writeChar != null && hasConnectPermission()) {
            return@withContext try {
                val writeType =
                    if ((writeChar.properties and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) != 0) {
                        BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
                    } else {
                        BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                    }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    gatt.writeCharacteristic(writeChar, data, writeType) == BluetoothGatt.GATT_SUCCESS
                } else {
                    @Suppress("DEPRECATION")
                    writeChar.writeType = writeType
                    @Suppress("DEPRECATION")
                    writeChar.value = data
                    @Suppress("DEPRECATION")
                    gatt.writeCharacteristic(writeChar)
                }
            } catch (e: Exception) {
                emitStatus("BLE write failed: ${e.localizedMessage}")
                false
            }
        }
        false
    }

    fun disconnect() {
        disconnectInternal(notifyDisconnected = true)
    }

    private fun disconnectInternal(notifyDisconnected: Boolean) {
        closeBleGatt()
        telemetryParser.reset()
        if (notifyDisconnected) {
            _connectionState.value = ConnectionState.Disconnected
        }
    }

    @SuppressLint("MissingPermission")
    private fun closeBleGatt() {
        try {
            if (hasConnectPermission()) {
                bluetoothGatt?.disconnect()
                bluetoothGatt?.close()
            }
        } catch (_: Exception) {
            // Safe close
        } finally {
            bluetoothGatt = null
            bleWriteCharacteristic = null
        }
    }

    private fun emitStatus(message: String) {
        _statusMessages.tryEmit(message)
    }

    fun release() {
        stopBleScan()
        disconnectInternal(notifyDisconnected = false)
        scope.cancel()
    }

    companion object {
        val NUS_SERVICE_UUID: UUID = UUID.fromString("6E400001-B5A3-F393-E0A9-E50E24DCCA9E")
        val NUS_RX_CHAR_UUID: UUID = UUID.fromString("6E400002-B5A3-F393-E0A9-E50E24DCCA9E")
        val NUS_TX_CHAR_UUID: UUID = UUID.fromString("6E400003-B5A3-F393-E0A9-E50E24DCCA9E")
        val TRANSPARENT_UART_SERVICE_UUID: UUID =
            UUID.fromString("0000FFE0-0000-1000-8000-00805F9B34FB")
        val TRANSPARENT_UART_CHAR_UUID: UUID =
            UUID.fromString("0000FFE1-0000-1000-8000-00805F9B34FB")
        val CCCD_UUID: UUID = UUID.fromString("00002902-0000-1000-8000-00805F9B34FB")
    }
}
