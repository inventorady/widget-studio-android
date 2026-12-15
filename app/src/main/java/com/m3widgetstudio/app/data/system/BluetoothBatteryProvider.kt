package com.m3widgetstudio.app.data.system

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.m3widgetstudio.app.domain.model.BluetoothBatterySnapshot
import com.m3widgetstudio.app.domain.model.BluetoothDeviceBatteryInfo

class BluetoothBatteryProvider(private val context: Context) {

    fun hasBluetoothPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    @SuppressLint("MissingPermission")
    fun captureSnapshot(): BluetoothBatterySnapshot {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            ?: return BluetoothBatterySnapshot(
                hasPermission = false,
                bluetoothEnabled = false,
                devices = emptyList()
            )
        val adapter: BluetoothAdapter = manager.adapter ?: return BluetoothBatterySnapshot(
            hasPermission = false,
            bluetoothEnabled = false,
            devices = emptyList()
        )
        val granted = hasBluetoothPermission()
        val enabled = runCatching { adapter.isEnabled }.getOrDefault(false)
        if (!granted || !enabled) {
            return BluetoothBatterySnapshot(
                hasPermission = granted,
                bluetoothEnabled = enabled,
                devices = emptyList()
            )
        }

        val gattConnected: Set<String> = runCatching {
            manager.getConnectedDevices(BluetoothProfile.GATT)
                .map { it.address }
                .toSet()
        }.getOrDefault(emptySet())

        val bonded = runCatching { adapter.bondedDevices.orEmpty() }.getOrDefault(emptySet())
        val items = bonded.mapNotNull { device ->
            val connected = isDeviceConnected(device) || gattConnected.contains(device.address)
            if (!connected) return@mapNotNull null
            val rawName = runCatching { device.name }.getOrNull().orEmpty().trim()
            val safeName = rawName.ifBlank { "Bluetooth Device" }.take(28)
            val batteryLevel = readBatteryLevelOrNull(device)
            val deviceType = classifyDevice(device)
            BluetoothDeviceBatteryInfo(
                name = safeName,
                deviceTypeLabel = deviceType,
                batteryPercent = batteryLevel,
                isConnected = true
            )
        }.sortedWith(compareByDescending<BluetoothDeviceBatteryInfo> { it.batteryPercent != null }.thenBy { it.name })

        return BluetoothBatterySnapshot(
            hasPermission = true,
            bluetoothEnabled = true,
            devices = items
        )
    }

    private fun isDeviceConnected(device: BluetoothDevice): Boolean {
        return runCatching {
            val method = BluetoothDevice::class.java.getMethod("isConnected")
            method.invoke(device) as? Boolean ?: false
        }.getOrDefault(false)
    }

    /**
     * Reads cached HF/GATT battery percentage exposed by Android's BluetoothDevice
     * when supported by the connected device and vendor stack; otherwise returns null
     * (never fabricated).
     */
    private fun readBatteryLevelOrNull(device: BluetoothDevice): Int? {
        val raw = runCatching {
            val method = BluetoothDevice::class.java.getMethod("getBatteryLevel")
            method.invoke(device) as? Int ?: -1
        }.getOrDefault(-1)
        return raw.takeIf { it in 0..100 }
    }

    @SuppressLint("MissingPermission")
    private fun classifyDevice(device: BluetoothDevice): String {
        val major = runCatching { device.bluetoothClass?.majorDeviceClass }.getOrNull()
        val full = runCatching { device.bluetoothClass?.deviceClass }.getOrNull()
        return when {
            full == BluetoothClass.Device.WEARABLE_WRIST_WATCH -> "Smartwatch"
            major == BluetoothClass.Device.Major.WEARABLE -> "Wearable"
            major == BluetoothClass.Device.Major.AUDIO_VIDEO -> "Audio / Earbuds"
            major == BluetoothClass.Device.Major.PERIPHERAL -> "Peripheral"
            else -> "Connected Device"
        }
    }
}
