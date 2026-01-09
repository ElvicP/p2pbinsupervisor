package com.p2pbinance.supervisor.data.api

import com.p2pbinance.supervisor.data.models.P2PSearchRequest
import com.p2pbinance.supervisor.data.models.P2PSearchResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface BinanceP2PApi {
    @POST("bapi/c2c/v2/friendly/c2c/adv/search")
    suspend fun searchP2PAdvertisements(
        @Body request: P2PSearchRequest
    ): Response<P2PSearchResponse>
}
