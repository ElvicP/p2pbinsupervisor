package com.p2pbinance.supervisor.data.repository

import android.util.Log
import com.p2pbinance.supervisor.data.api.RetrofitClient
import com.p2pbinance.supervisor.data.models.P2PSearchRequest
import com.p2pbinance.supervisor.data.models.PriceData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PriceRepository {
    private val api = RetrofitClient.binanceP2PApi
    private val TAG = "PriceRepository"

    suspend fun getCurrentUsdtVesPrice(): Result<PriceData> = withContext(Dispatchers.IO) {
        try {
            val request = P2PSearchRequest(
                asset = "USDT",
                fiat = "VES",
                tradeType = "BUY",
                rows = 5
            )

            val response = api.searchP2PAdvertisements(request)

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success && !body.data.isNullOrEmpty()) {
                    // Calculate average of top 5 prices
                    val prices = body.data.mapNotNull { it.adv.price.toDoubleOrNull() }
                    if (prices.isNotEmpty()) {
                        val averagePrice = prices.take(5).average()
                        val priceData = PriceData(
                            price = averagePrice,
                            timestamp = System.currentTimeMillis()
                        )
                        Log.d(TAG, "Successfully fetched price: ${priceData.price}")
                        Result.success(priceData)
                    } else {
                        Log.e(TAG, "No valid prices found")
                        Result.failure(Exception("No valid prices found"))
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
}
