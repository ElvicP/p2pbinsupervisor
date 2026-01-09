package com.p2pbinance.supervisor.data.models

import com.google.gson.annotations.SerializedName

data class P2PSearchRequest(
    val asset: String = "USDT",
    val fiat: String = "VES",
    val merchantCheck: Boolean = false,
    val page: Int = 1,
    val payTypes: List<String> = emptyList(),
    val publisherType: String? = null,
    val rows: Int = 10,
    val tradeType: String = "BUY"
)

data class P2PSearchResponse(
    val code: String,
    val message: String?,
    val messageDetail: String?,
    val data: List<P2PAdvertisement>?,
    val total: Int,
    val success: Boolean
)

data class P2PAdvertisement(
    val adv: Advertisement,
    val advertiser: Advertiser
)

data class Advertisement(
    val advNo: String,
    val classify: String,
    val tradeType: String,
    val asset: String,
    val fiatUnit: String,
    val advStatus: String?,
    val priceType: String?,
    val priceFloatingRatio: String?,
    val rateFloatingRatio: String?,
    val currencyRate: String?,
    val price: String,
    val initAmount: String?,
    val surplusAmount: String?,
    val amountAfterEditing: String?,
    val maxSingleTransAmount: String,
    val minSingleTransAmount: String,
    val buyerKycLimit: Int?,
    val buyerRegDaysLimit: Int?,
    val remarks: String?,
    val autoReplyMsg: String?,
    val payTimeLimit: Int,
    val tradeMethods: List<TradeMethod>
)

data class TradeMethod(
    val payId: String?,
    val payMethodId: String?,
    val payType: String?,
    val payAccount: String?,
    val payBank: String?,
    val paySubBank: String?,
    val identifier: String,
    val iconUrlColor: String?,
    val tradeMethodName: String,
    val tradeMethodShortName: String,
    val tradeMethodBgColor: String
)

data class Advertiser(
    val userNo: String,
    val realName: String?,
    val nickName: String,
    val margin: String?,
    val marginUnit: String?,
    val orderCount: String?,
    val monthOrderCount: Int,
    val monthFinishRate: Double,
    val advConfirmTime: Int?,
    val email: String?,
    val registrationTime: String?,
    val mobile: String?,
    val userType: String,
    val tagIconUrls: List<String>?,
    val userGrade: Int,
    val userIdentity: String,
    val proMerchant: Boolean?
)

data class PriceData(
    val price: Double,
    val timestamp: Long,
    val source: String = "P2P"
)

data class PriceMovement(
    val currentPrice: Double,
    val previousPrice: Double,
    val changePercent: Double,
    val changeAmount: Double,
    val timeDifferenceMinutes: Int,
    val movementType: MovementType,
    val timestamp: Long
)

enum class MovementType {
    SUDDEN_INCREASE,
    SUDDEN_DECREASE,
    SUSTAINED_INCREASE,
    SUSTAINED_DECREASE,
    NORMAL
}
