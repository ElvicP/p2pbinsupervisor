package com.p2pbinance.supervisor.worker

import android.content.Context
import android.util.Log
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.p2pbinance.supervisor.utils.SettingsManager
import java.util.concurrent.TimeUnit

object WorkManagerHelper {
    private const val TAG = "WorkManagerHelper"

    fun startPriceMonitoring(context: Context) {
        val settingsManager = SettingsManager(context)
        val interval = settingsManager.checkInterval.toLong()

        Log.d(TAG, "Starting price monitoring with interval: $interval minutes")

        val workRequest = PeriodicWorkRequestBuilder<PriceMonitorWorker>(
            interval, TimeUnit.MINUTES
        ).build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PriceMonitorWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )

        settingsManager.monitoringEnabled = true
        Log.d(TAG, "Price monitoring started")
    }

    fun stopPriceMonitoring(context: Context) {
        Log.d(TAG, "Stopping price monitoring")

        WorkManager.getInstance(context).cancelUniqueWork(PriceMonitorWorker.WORK_NAME)

        val settingsManager = SettingsManager(context)
        settingsManager.monitoringEnabled = false

        Log.d(TAG, "Price monitoring stopped")
    }

    fun isMonitoringActive(context: Context): Boolean {
        val settingsManager = SettingsManager(context)
        return settingsManager.monitoringEnabled
    }

    fun restartPriceMonitoring(context: Context) {
        Log.d(TAG, "Restarting price monitoring")
        stopPriceMonitoring(context)
        startPriceMonitoring(context)
    }
}
