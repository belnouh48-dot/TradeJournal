package com.tradejournal.app

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
import kotlin.math.abs

enum class TradeStatus {
    OPEN,
    WON,
    LOST
}

@Entity(tableName = "trades")
data class TradeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val pairName: String,
    val amount: Double,
    val entryPrice: Double,
    val openTimeText: String,
    val timestamp: Long,
    val entryReason: String,
    val targetPrice: Double,
    val stopLossPrice: Double,
    val status: TradeStatus = TradeStatus.OPEN
) {
    val isLong: Boolean
        get() = targetPrice >= entryPrice

    val potentialProfit: Double
        get() = if (entryPrice > 0) amount * (abs(targetPrice - entryPrice) / entryPrice) else 0.0

    val potentialLoss: Double
        get() = if (entryPrice > 0) amount * (abs(entryPrice - stopLossPrice) / entryPrice) else 0.0

    val realizedPnL: Double
        get() = when (status) {
            TradeStatus.WON -> potentialProfit
            TradeStatus.LOST -> -potentialLoss
            TradeStatus.OPEN -> 0.0
        }
}

@Dao
interface TradeDao {
    @Query("SELECT * FROM trades ORDER BY timestamp DESC")
    fun getAllTrades(): Flow<List<TradeEntity>>

    @Insert
    suspend fun insertTrade(trade: TradeEntity)

    @Update
    suspend fun updateTrade(trade: TradeEntity)

    @Delete
    suspend fun deleteTrade(trade: TradeEntity)
}

@Database(entities = [TradeEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tradeDao(): TradeDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "trade_journal_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
