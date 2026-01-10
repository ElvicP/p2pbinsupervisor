package com.p2pbinance.supervisor.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.p2pbinance.supervisor.data.repository.PriceRepository
import com.p2pbinance.supervisor.utils.NotificationHelper
import com.p2pbinance.supervisor.utils.PriceAnalyzer
import com.p2pbinance.supervisor.utils.SettingsManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PriceMonitorWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val repository = PriceRepository(context)
    private val priceAnalyzer = PriceAnalyzer(context)
    private val notificationHelper = NotificationHelper(context)
    private val settingsManager = SettingsManager(context)

    companion object {
        const val TAG = "PriceMonitorWorker"
        const val WORK_NAME = "price_monitor_work"
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Starting price check...")

            // Fetch current price
            val priceResult = repository.getCurrentUsdtVesPrice()

            if (priceResult.isSuccess) {
                val priceData = priceResult.getOrNull()!!
                Log.d(TAG, "Current price: ${priceData.price}")

                // Add to analyzer
                priceAnalyzer.addPrice(priceData)

                // Analyze for movements
                val movement = priceAnalyzer.analyzeMovement(priceData)

                if (movement != null) {
                    Log.d(TAG, "Movement detected: ${movement.movementType}, change: ${movement.changePercent}%")

                    // Save last price and time
                    settingsManager.lastPrice = priceData.price
                    settingsManager.lastCheckTime = priceData.timestamp

                    // Show notification
                    withContext(Dispatchers.Main) {
                        notificationHelper.showPriceMovementAlert(movement)
                    }
                } else {
                    Log.d(TAG, "No significant movement detected")
                    // Still update last price and time
                    settingsManager.lastPrice = priceData.price
                    settingsManager.lastCheckTime = priceData.timestamp
                }

                Result.success()
            } else {
                Log.e(TAG, "Failed to fetch price: ${priceResult.exceptionOrNull()?.message}")
                Result.retry()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in PriceMonitorWorker", e)
            Result.failure()
        }
    }
}
