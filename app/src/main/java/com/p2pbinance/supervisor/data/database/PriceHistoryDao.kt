package com.p2pbinance.supervisor.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PriceHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPriceHistory(priceHistory: PriceHistoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPriceSnapshot(snapshot: PriceSnapshotEntity): Long

    @Query("SELECT * FROM price_history WHERE tradeType = :tradeType ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getPriceHistory(tradeType: String, limit: Int = 100): List<PriceHistoryEntity>

    @Query("SELECT * FROM price_history WHERE tradeType = :tradeType AND timestamp >= :startTime ORDER BY timestamp ASC")
    suspend fun getPriceHistoryByTimeRange(tradeType: String, startTime: Long): List<PriceHistoryEntity>

    @Query("SELECT * FROM price_history WHERE filterName = :filterName ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getPriceHistoryByFilter(filterName: String, limit: Int = 100): List<PriceHistoryEntity>

    @Query("SELECT * FROM price_history WHERE tradeType = :tradeType ORDER BY timestamp DESC LIMIT :limit")
    fun observePriceHistory(tradeType: String, limit: Int = 100): Flow<List<PriceHistoryEntity>>

    @Query("SELECT * FROM price_snapshots WHERE tradeType = :tradeType ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestSnapshot(tradeType: String): PriceSnapshotEntity?

    @Query("DELETE FROM price_history WHERE timestamp < :timestamp")
    suspend fun deleteOldHistory(timestamp: Long)

    @Query("DELETE FROM price_snapshots WHERE timestamp < :timestamp")
    suspend fun deleteOldSnapshots(timestamp: Long)

    @Query("SELECT COUNT(*) FROM price_history")
    suspend fun getHistoryCount(): Int
}
