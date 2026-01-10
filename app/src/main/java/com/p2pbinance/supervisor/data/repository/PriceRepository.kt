package com.p2pbinance.supervisor.data.repository

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.p2pbinance.supervisor.data.api.RetrofitClient
import com.p2pbinance.supervisor.data.database.AppDatabase
import com.p2pbinance.supervisor.data.database.PriceHistoryEntity
import com.p2pbinance.supervisor.data.database.PriceSnapshotEntity
import com.p2pbinance.supervisor.data.database.PriceVolumeData
import com.p2pbinance.supervisor.data.models.P2PAdvertisement
import com.p2pbinance.supervisor.data.models.P2PFilter
import com.p2pbinance.supervisor.data.models.P2PSearchRequest
import com.p2pbinance.supervisor.data.models.PriceData
import com.p2pbinance.supervisor.data.models.TradeType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PriceRepository(context: Context) {
    private val api = RetrofitClient.binanceP2PApi
    private val database = AppDatabase.getDatabase(context)
    private val priceHistoryDao = database.priceHistoryDao()
    private val TAG = "PriceRepository"

    suspend fun getCurrentUsdtVesPrice(filter: P2PFilter? = null): Result<PriceData> = withContext(Dispatchers.IO) {
        try {
            val request = buildRequest(filter)
            val response = api.searchP2PAdvertisements(request)

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success && !body.data.isNullOrEmpty()) {
                    val filteredAds = applyFilters(body.data, filter)

                    if (filteredAds.isNotEmpty()) {
                        val prices = filteredAds.mapNotNull { it.adv.price.toDoubleOrNull() }
                        val averagePrice = prices.average()

                        val priceData = PriceData(
                            price = averagePrice,
                            timestamp = System.currentTimeMillis()
                        )

                        // Save to history
                        saveToHistory(filteredAds, filter)

                        Log.d(TAG, "Successfully fetched price: ${priceData.price}")
                        Result.success(priceData)
                    } else {
                        Log.e(TAG, "No prices match the filter criteria")
                        Result.failure(Exception("No prices match the filter criteria"))
                    }
                } else {
                    Log.e(TAG, "API returned unsuccessful response")
                    Result.failure(Exception("API returned unsuccessful response"))
                }
            } else {
                Log.e(TAG, "API call failed: ${response.code()}")
                Result.failure(Exception("API call failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching price", e)
            Result.failure(e)
        }
    }

    suspend fun getDetailedPriceData(filter: P2PFilter? = null): Result<PriceHistoryEntity> = withContext(Dispatchers.IO) {
        try {
            val request = buildRequest(filter)
            val response = api.searchP2PAdvertisements(request)

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success && !body.data.isNullOrEmpty()) {
                    val filteredAds = applyFilters(body.data, filter)

                    if (filteredAds.isNotEmpty()) {
                        val priceHistory = createPriceHistoryEntity(filteredAds, filter)
                        priceHistoryDao.insertPriceHistory(priceHistory)
                        Result.success(priceHistory)
                    } else {
                        Result.failure(Exception("No prices match the filter criteria"))
                    }
                } else {
                    Result.failure(Exception("API returned unsuccessful response"))
                }
            } else {
                Result.failure(Exception("API call failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching detailed price data", e)
            Result.failure(e)
        }
    }

    suspend fun getPriceVolumeDistribution(filter: P2PFilter? = null): Result<List<PriceVolumeData>> = withContext(Dispatchers.IO) {
        try {
            val request = buildRequest(filter, rows = 50)
            val response = api.searchP2PAdvertisements(request)

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success && !body.data.isNullOrEmpty()) {
                    val filteredAds = applyFilters(body.data, filter)

                    val volumeData = filteredAds
                        .mapNotNull { ad ->
                            val price = ad.adv.price.toDoubleOrNull()
                            val volume = ad.adv.surplusAmount?.toDoubleOrNull()
                            if (price != null && volume != null) {
                                Triple(price, volume, 1)
                            } else null
                        }
                        .groupBy { (price, _, _) ->
                            // Group by price ranges (rounded to nearest 0.5)
                            (price * 2).toInt() / 2.0
                        }
                        .map { (price, items) ->
                            PriceVolumeData(
                                price = price,
                                volume = items.sumOf { it.second },
                                orderCount = items.size
                            )
                        }
                        .sortedBy { it.price }

                    Result.success(volumeData)
                } else {
                    Result.failure(Exception("API returned unsuccessful response"))
                }
            } else {
                Result.failure(Exception("API call failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching volume distribution", e)
            Result.failure(e)
        }
    }

    suspend fun getPriceHistory(tradeType: TradeType, limit: Int = 100): List<PriceHistoryEntity> {
        return priceHistoryDao.getPriceHistory(tradeType.apiValue, limit)
    }

    suspend fun getPriceHistoryByTimeRange(tradeType: TradeType, startTime: Long): List<PriceHistoryEntity> {
        return priceHistoryDao.getPriceHistoryByTimeRange(tradeType.apiValue, startTime)
    }

    suspend fun cleanOldHistory(daysToKeep: Int = 30) {
        val cutoffTime = System.currentTimeMillis() - (daysToKeep * 24 * 60 * 60 * 1000L)
        priceHistoryDao.deleteOldHistory(cutoffTime)
        priceHistoryDao.deleteOldSnapshots(cutoffTime)
    }

    private fun buildRequest(filter: P2PFilter?, rows: Int = 20): P2PSearchRequest {
        return P2PSearchRequest(
            asset = "USDT",
            fiat = "VES",
            tradeType = filter?.tradeType?.apiValue ?: TradeType.BUY.apiValue,
            payTypes = filter?.paymentMethods ?: emptyList(),
            rows = rows
        )
    }

    private fun applyFilters(ads: List<P2PAdvertisement>, filter: P2PFilter?): List<P2PAdvertisement> {
        if (filter == null) return ads

        return ads.filter { ad ->
            val price = ad.adv.price.toDoubleOrNull() ?: return@filter false
            val minAmount = ad.adv.minSingleTransAmount.toDoubleOrNull() ?: 0.0
            val maxAmount = ad.adv.maxSingleTransAmount.toDoubleOrNull() ?: Double.MAX_VALUE

            // Check if price matches amount filter
            val amountMatches = when {
                filter.minAmount != null && filter.maxAmount != null -> {
                    minAmount <= filter.maxAmount && maxAmount >= filter.minAmount
                }
                filter.minAmount != null -> maxAmount >= filter.minAmount
                filter.maxAmount != null -> minAmount <= filter.maxAmount
                else -> true
            }

            // Check payment methods if specified
            val paymentMatches = if (filter.paymentMethods.isNotEmpty()) {
                ad.adv.tradeMethods.any { method ->
                    filter.paymentMethods.contains(method.identifier) ||
                    filter.paymentMethods.contains(method.tradeMethodName)
                }
            } else {
                true
            }

            amountMatches && paymentMatches
        }
    }

    private suspend fun saveToHistory(ads: List<P2PAdvertisement>, filter: P2PFilter?) {
        try {
            val priceHistory = createPriceHistoryEntity(ads, filter)
            priceHistoryDao.insertPriceHistory(priceHistory)

            // Save snapshot
            val snapshot = PriceSnapshotEntity(
                timestamp = System.currentTimeMillis(),
                tradeType = filter?.tradeType?.apiValue ?: TradeType.BUY.apiValue,
                advertisements = Gson().toJson(ads.take(10)),
                filterName = filter?.name
            )
            priceHistoryDao.insertPriceSnapshot(snapshot)
        } catch (e: Exception) {
            Log.e(TAG, "Error saving to history", e)
        }
    }

    private fun createPriceHistoryEntity(ads: List<P2PAdvertisement>, filter: P2PFilter?): PriceHistoryEntity {
        val prices = ads.mapNotNull { it.adv.price.toDoubleOrNull() }
        val volumes = ads.mapNotNull { it.adv.surplusAmount?.toDoubleOrNull() }

        return PriceHistoryEntity(
            timestamp = System.currentTimeMillis(),
            price = prices.average(),
            tradeType = filter?.tradeType?.apiValue ?: TradeType.BUY.apiValue,
            minPrice = prices.minOrNull() ?: 0.0,
            maxPrice = prices.maxOrNull() ?: 0.0,
            avgPrice = prices.average(),
            totalVolume = volumes.sum(),
            totalOrders = ads.size,
            paymentMethods = ads.flatMap { it.adv.tradeMethods.map { m -> m.identifier } }.distinct(),
            filterName = filter?.name
        )
    }
}
