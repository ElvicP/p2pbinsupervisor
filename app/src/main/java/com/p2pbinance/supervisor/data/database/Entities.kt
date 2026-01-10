package com.p2pbinance.supervisor.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

@Entity(tableName = "price_history")
@TypeConverters(Converters::class)
data class PriceHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long,
    val price: Double,
    val tradeType: String, // BUY or SELL
    val minPrice: Double,
    val maxPrice: Double,
    val avgPrice: Double,
    val totalVolume: Double,
    val totalOrders: Int,
    val paymentMethods: List<String>,
    val filterName: String? = null
)

@Entity(tableName = "price_snapshots")
@TypeConverters(Converters::class)
data class PriceSnapshotEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long,
    val tradeType: String,
    val advertisements: String, // JSON serialized list
    val filterName: String? = null
)

data class PriceVolumeData(
    val price: Double,
    val volume: Double,
    val orderCount: Int
)

class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return Gson().toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        val type = object : TypeToken<List<String>>() {}.type
        return Gson().fromJson(value, type)
    }
}
