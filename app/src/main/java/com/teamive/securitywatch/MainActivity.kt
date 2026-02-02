package com.teamive.securitywatch

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import no.nordicsemi.android.support.v18.scanner.BluetoothLeScannerCompat
import no.nordicsemi.android.support.v18.scanner.ScanCallback
import no.nordicsemi.android.support.v18.scanner.ScanResult
import no.nordicsemi.android.support.v18.scanner.ScanSettings

class MainActivity : AppCompatActivity() {

    // UI Variables
    private lateinit var statusText: TextView
    private lateinit var scanButton: Button

    // Permission List (Handles Android 10, 11, 12+)
    private val REQUIRED_PERMISSIONS = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    } else {
        arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Link the variables to your XML layout
        statusText = findViewById(R.id.statusText)
        scanButton = findViewById(R.id.scanButton)

        scanButton.setOnClickListener {
            if (allPermissionsGranted()) {
                startScanning()
            } else {
                ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, 101)
            }
        }
    }

    private fun startScanning() {
        statusText.text = "Scanning..."
        val scanner = BluetoothLeScannerCompat.getScanner()

        // Configure Settings: Low Latency = Fast Scanning (Uses more battery, good for testing)
        val settings = ScanSettings.Builder()
            .setLegacy(false)
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .setReportDelay(0)
            .setUseHardwareBatchingIfSupported(false)
            .build()

        // The Callback: What to do when a device is found
        val scanCallback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                val deviceName = result.device.name ?: "Unknown Device"
                val rssi = result.rssi

                // Log to the "Logcat" tab at the bottom of Android Studio
                Log.d("BLE_SCAN", "Found: $deviceName ($rssi)")

                // Show it on the phone screen
                statusText.text = "Found: $deviceName\nSignal: $rssi dBm"
            }

            override fun onScanFailed(errorCode: Int) {
                statusText.text = "Scan Failed: Error $errorCode"
            }
        }

        // Start!
        scanner.startScan(null, settings, scanCallback)

        // Stop after 10 seconds (Safety timeout)
        statusText.postDelayed({
            scanner.stopScan(scanCallback)
            Toast.makeText(this, "Scan Finished", Toast.LENGTH_SHORT).show()
        }, 10000)
    }

    // --- Permission Helper Functions ---
    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(baseContext, it) == PackageManager.PERMISSION_GRANTED
    }

    // If the user clicks "Allow" on the popup, this function runs
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 101) {
            if (allPermissionsGranted()) {
                startScanning()
            } else {
                Toast.makeText(this, "Permissions denied. App cannot scan.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}   