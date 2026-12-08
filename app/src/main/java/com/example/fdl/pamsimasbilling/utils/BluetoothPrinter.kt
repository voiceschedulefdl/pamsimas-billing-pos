package com.example.fdl.pamsimasbilling.utils

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.io.IOException
import java.io.OutputStream
import java.util.UUID

class BluetoothPrinter(private val context: Context) {
    private val bluetoothAdapter: BluetoothAdapter? = getBluetoothAdapter()
    private var bluetoothSocket: BluetoothSocket? = null
    private var outputStream: OutputStream? = null
    private var connectedDeviceName: String? = null

    // ✅ PERBAIKAN: Cara baru mendapatkan BluetoothAdapter (tidak deprecated)
    private fun getBluetoothAdapter(): BluetoothAdapter? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
            bluetoothManager.adapter
        } else {
            @Suppress("DEPRECATION")
            BluetoothAdapter.getDefaultAdapter()
        }
    }

    // ✅ Cek permission Bluetooth
    fun hasPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
        } else {
            context.checkSelfPermission(Manifest.permission.BLUETOOTH) == PackageManager.PERMISSION_GRANTED
        }
    }

    // ✅ Ambil daftar device yang sudah di-pairing
    fun getPairedDevices(): List<BluetoothDevice> {
        if (!hasPermission()) return emptyList()
        return bluetoothAdapter?.bondedDevices?.toList() ?: emptyList()
    }

    // ✅ Ambil alamat printer yang tersimpan
    fun getSavedPrinterAddress(): String? {
        val prefs = context.getSharedPreferences("pamsimas_prefs", Context.MODE_PRIVATE)
        return prefs.getString("bluetooth_printer_address", null)
    }

    // ✅ Simpan alamat printer
    fun savePrinterPreference(address: String) {
        val prefs = context.getSharedPreferences("pamsimas_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("bluetooth_printer_address", address).apply()
    }

    // ✅ IMPLEMENTASI: Connect ke printer Bluetooth
    fun connect(address: String): Boolean {
        if (!hasPermission()) return false
        
        try {
            val device = bluetoothAdapter?.getRemoteDevice(address)
            if (device == null) return false
            
            // UUID untuk Serial Port Profile (SPP)
            val uuid = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
            
            // Buat socket dan connect
            bluetoothSocket = device.createRfcommSocketToServiceRecord(uuid)
            bluetoothAdapter?.cancelDiscovery() // Stop discovery agar koneksi lebih cepat
            
            bluetoothSocket?.connect()
            outputStream = bluetoothSocket?.outputStream
            connectedDeviceName = device.name
            
            return true
        } catch (e: IOException) {
            e.printStackTrace()
            return false
        }
    }

    // ✅ Connect ke printer yang tersimpan di preference
    fun connectToSavedPrinter(): Boolean {
        val address = getSavedPrinterAddress()
        return if (address != null) {
            connect(address)
        } else {
            false
        }
    }

    // ✅ Cek apakah sudah terhubung
    fun isConnected(): Boolean {
        return bluetoothSocket?.isConnected == true
    }

    // ✅ Ambil nama device yang terhubung
    fun getConnectedDeviceName(): String? {
        return connectedDeviceName
    }

    // ✅ IMPLEMENTASI: Kirim teks ke printer (ESC/POS commands)
    fun printText(text: String): Boolean {
        if (!isConnected() || outputStream == null) return false
        
        try {
            // Kirim teks dengan encoding yang sesuai
            outputStream?.write(text.toByteArray(Charsets.UTF_8))
            outputStream?.flush()
            return true
        } catch (e: IOException) {
            e.printStackTrace()
            return false
        }
    }

    // ✅ Fungsi tambahan: Print struk dengan format ESC/POS
    fun printReceipt(text: String) {
        if (!isConnected()) return
        
        try {
            val cmds = StringBuilder()
            
            // Initialize printer
            cmds.append("\u001B\u0040")
            
            // Tambah teks
            cmds.append(text)
            
            // Cut paper (jika printer support)
            cmds.append("\u001D\u0056\u0042\u0000")
            
            printText(cmds.toString())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // ✅ Disconnect dari printer
    fun disconnect() {
        try {
            outputStream?.close()
            bluetoothSocket?.close()
            bluetoothSocket = null
            outputStream = null
            connectedDeviceName = null
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
}