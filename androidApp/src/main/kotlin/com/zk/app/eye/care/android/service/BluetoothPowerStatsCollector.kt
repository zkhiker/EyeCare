//package com.zk.app.eye.care.android.service
//
//import android.annotation.SuppressLint
//import android.bluetooth.BluetoothActivityEnergyInfo
//import android.bluetooth.BluetoothManager
//import android.bluetooth.BluetoothStatusCodes
//import android.content.Context
//import android.os.Build
//import android.util.Log
//import java.util.concurrent.CompletableFuture
//import java.util.concurrent.Executors
//import java.util.concurrent.TimeUnit
//import java.util.concurrent.TimeoutException
//
//@SuppressLint("MissingPermission")
//class BluetoothPowerStatsCollector(context: Context) : PowerStatsCollector(context) {
//    companion object {
//        private const val TAG = "BluetoothPowerStatsCollector"
//        private const val COLLECTION_TIMEOUT_MS = 2000L
//    }
//
//    private val bluetoothManager =
//        context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
//
//    private val bluetoothAdapter = bluetoothManager?.adapter
//
//    override fun collectStats(): BluetoothActivityEnergyInfo? {
//        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
//            Log.w(TAG, "BluetoothActivityEnergyInfo requires Android 13 or higher")
//            return null
//        }
//
//        if (!isBluetoothAvailable()) {
//            Log.w(TAG, "Bluetooth not available or disabled")
//            return null
//        }
//
//        return try {
//            collectBluetoothActivityInfoInternal()
//        } catch (e: Exception) {
//            Log.e(TAG, "Failed to collect Bluetooth power stats", e)
//            null
//        }
//    }
//
//    private fun isBluetoothAvailable(): Boolean {
//        return bluetoothAdapter?.isEnabled == true
//    }
//
//    @Throws(Exception::class)
//    private fun collectBluetoothActivityInfoInternal(): BluetoothActivityEnergyInfo? {
//        val future = CompletableFuture<BluetoothActivityEnergyInfo>()
//        val executor = Executors.newSingleThreadExecutor()
//
//        bluetoothAdapter?.requestBluetoothActivityEnergyInfo(
//            executor,
//            { info, status -> handleEnergyInfoResponse(future, info, status) }
//        )
//
//        return try {
//            future.get(COLLECTION_TIMEOUT_MS, TimeUnit.MILLISECONDS)
//        } catch (e: TimeoutException) {
//            Log.w(TAG, "Timeout while getting Bluetooth activity info")
//            null
//        } finally {
//            executor.shutdown()
//        }
//    }
//
//    private fun handleEnergyInfoResponse(
//        future: CompletableFuture<BluetoothActivityEnergyInfo>,
//        info: BluetoothActivityEnergyInfo?,
//        status: Int
//    ) {
//        when (status) {
//            BluetoothStatusCodes.SUCCESS -> future.complete(info)
//            else -> future.completeExceptionally(BluetoothStatsException("Error status: $status"))
//        }
//    }
//
//    private class BluetoothStatsException(message: String) : Exception(message)
//}
