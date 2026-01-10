package com.p2pbinance.supervisor.data.models

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class P2PFilter(
    val name: String = "",
    val tradeType: TradeType = TradeType.BUY,
    val paymentMethods: List<String> = emptyList(),
    val minAmount: Double? = null,
    val maxAmount: Double? = null,
    val isActive: Boolean = false
) {
    fun toJson(): String = Gson().toJson(this)

    companion object {
        fun fromJson(json: String): P2PFilter {
            return Gson().fromJson(json, P2PFilter::class.java)
        }

        fun listToJson(filters: List<P2PFilter>): String = Gson().toJson(filters)

        fun listFromJson(json: String): List<P2PFilter> {
            val type = object : TypeToken<List<P2PFilter>>() {}.type
            return Gson().fromJson(json, type)
        }
    }
}

enum class TradeType(val apiValue: String, val displayName: String) {
    BUY("BUY", "Compra"),
    SELL("SELL", "Venta");

    companion object {
        fun fromApiValue(value: String): TradeType {
            return values().find { it.apiValue == value } ?: BUY
        }
    }
}

// Common payment methods in Venezuela
object PaymentMethods {
    val ALL = listOf(
        PaymentMethod("BancoPagos", "Banco Pagos"),
        PaymentMethod("Banesco", "Banesco"),
        PaymentMethod("BDV", "Banco de Venezuela"),
        PaymentMethod("Mercantil", "Mercantil"),
        PaymentMethod("Provincial", "Provincial"),
        PaymentMethod("Venezolano", "Venezolano de Crédito"),
        PaymentMethod("Bancaribe", "Bancaribe"),
        PaymentMethod("BNC", "BNC"),
        PaymentMethod("BOD", "BOD"),
        PaymentMethod("PagoMovil", "Pago Móvil"),
        PaymentMethod("Zelle", "Zelle"),
        PaymentMethod("PayPal", "PayPal"),
        PaymentMethod("Binance", "Binance Pay"),
        PaymentMethod("Reserve", "Reserve")
    )

    fun getDisplayName(identifier: String): String {
        return ALL.find { it.identifier == identifier }?.displayName ?: identifier
    }
}

data class PaymentMethod(
    val identifier: String,
    val displayName: String
)
