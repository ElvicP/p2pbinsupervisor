package com.p2pbinance.supervisor.utils

import android.content.Context
import com.p2pbinance.supervisor.data.models.MovementType
import com.p2pbinance.supervisor.data.models.PriceData
import com.p2pbinance.supervisor.data.models.PriceMovement
import kotlin.math.abs

class PriceAnalyzer(private val context: Context) {
    private val settingsManager = SettingsManager(context)
    private val priceHistory = mutableListOf<PriceData>()

    companion object {
        private const val MAX_HISTORY_SIZE = 20
        private const val SUSTAINED_PERIOD_MINUTES = 15
    }

    fun addPrice(priceData: PriceData) {
        priceHistory.add(priceData)
        if (priceHistory.size > MAX_HISTORY_SIZE) {
            priceHistory.removeAt(0)
        }
    }

    fun analyzeMovement(currentPrice: PriceData): PriceMovement? {
        if (priceHistory.isEmpty()) {
            return null
        }

        val previousPrice = priceHistory.last()
        val changeAmount = currentPrice.price - previousPrice.price
        val changePercent = (changeAmount / previousPrice.price) * 100
        val timeDiffMinutes = ((currentPrice.timestamp - previousPrice.timestamp) / 60000).toInt()

        val threshold = settingsManager.alertThreshold
        val movementType = determineMovementType(changePercent, threshold, timeDiffMinutes)

        return if (movementType != MovementType.NORMAL) {
            PriceMovement(
                currentPrice = currentPrice.price,
                previousPrice = previousPrice.price,
                changePercent = changePercent,
                changeAmount = changeAmount,
                timeDifferenceMinutes = timeDiffMinutes,
                movementType = movementType,
                timestamp = currentPrice.timestamp
            )
        } else {
            null
        }
    }

    private fun determineMovementType(
        changePercent: Double,
        threshold: Float,
        timeDiffMinutes: Int
    ): MovementType {
        val absChange = abs(changePercent)

        // Sudden movement: large change in short time
        if (absChange >= threshold && timeDiffMinutes <= 5) {
            return if (changePercent > 0) {
                MovementType.SUDDEN_INCREASE
            } else {
                MovementType.SUDDEN_DECREASE
            }
        }

        // Sustained movement: consistent direction over longer period
        if (timeDiffMinutes >= SUSTAINED_PERIOD_MINUTES) {
            val sustainedChange = calculateSustainedChange()
            if (sustainedChange != null && abs(sustainedChange) >= threshold) {
                return if (sustainedChange > 0) {
                    MovementType.SUSTAINED_INCREASE
                } else {
                    MovementType.SUSTAINED_DECREASE
                }
            }
        }

        return MovementType.NORMAL
    }

    private fun calculateSustainedChange(): Double? {
        if (priceHistory.size < 5) return null

        val recentPrices = priceHistory.takeLast(5)
        val oldestPrice = recentPrices.first().price
        val newestPrice = recentPrices.last().price
        val timeDiff = recentPrices.last().timestamp - recentPrices.first().timestamp

        // Only consider if we have at least 15 minutes of data
        if (timeDiff < SUSTAINED_PERIOD_MINUTES * 60000) return null

        return ((newestPrice - oldestPrice) / oldestPrice) * 100
    }

    fun getPriceHistory(): List<PriceData> = priceHistory.toList()

    fun clearHistory() {
        priceHistory.clear()
    }
}
