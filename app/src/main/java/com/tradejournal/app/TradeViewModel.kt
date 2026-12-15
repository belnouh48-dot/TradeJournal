package com.tradejournal.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class TimeFilter(val label: String) {
    WEEK("هذا الأسبوع"),
    MONTH("هذا الشهر"),
    ALL("الكل")
}

data class ReasonGroupStats(
    val reasonTitle: String,
    val trades: List<TradeEntity>,
    val totalClosed: Int,
    val wonCount: Int,
    val lostCount: Int,
    val winRate: Double,
    val netPnL: Double,
    val isGroupedCategory: Boolean
)

class TradeViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).tradeDao()

    private val _timeFilter = MutableStateFlow(TimeFilter.ALL)
    val timeFilter: StateFlow<TimeFilter> = _timeFilter.asStateFlow()

    val allTrades: StateFlow<List<TradeEntity>> = dao.getAllTrades()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val existingReasons: StateFlow<List<String>> = allTrades.map { list ->
        list.map { it.entryReason.trim() }.filter { it.isNotEmpty() }.distinct()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredTrades: StateFlow<List<TradeEntity>> = combine(allTrades, _timeFilter) { trades, filter ->
        val now = System.currentTimeMillis()
        val cutoff = when (filter) {
            TimeFilter.WEEK -> now - 7L * 24 * 60 * 60 * 1000
            TimeFilter.MONTH -> now - 30L * 24 * 60 * 60 * 1000
            TimeFilter.ALL -> 0L
        }
        trades.filter { it.timestamp >= cutoff }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val groupedByReason: StateFlow<List<ReasonGroupStats>> = filteredTrades.map { trades ->
        val grouped = trades.groupBy { it.entryReason.trim().lowercase() }
        val result = mutableListOf<ReasonGroupStats>()
        val singleTrades = mutableListOf<TradeEntity>()

        grouped.forEach { (_, groupList) ->
            if (groupList.size >= 2) {
                val displayTitle = groupList.first().entryReason.trim()
                result.add(buildGroupStats(displayTitle, groupList, isGrouped = true))
            } else {
                singleTrades.addAll(groupList)
            }
        }

        result.sortByDescending { it.trades.size }

        if (singleTrades.isNotEmpty()) {
            result.add(buildGroupStats("صفقات بأسباب منفردة (أقل من صفقتين)", singleTrades, isGrouped = false))
        }
        result
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun buildGroupStats(title: String, list: List<TradeEntity>, isGrouped: Boolean): ReasonGroupStats {
        val closed = list.filter { it.status != TradeStatus.OPEN }
        val won = closed.count { it.status == TradeStatus.WON }
        val lost = closed.count { it.status == TradeStatus.LOST }
        val winRate = if (closed.isNotEmpty()) (won.toDouble() / closed.size) * 100.0 else 0.0
        val netPnL = closed.sumOf { it.realizedPnL }
        return ReasonGroupStats(
            reasonTitle = title,
            trades = list,
            totalClosed = closed.size,
            wonCount = won,
            lostCount = lost,
            winRate = winRate,
            netPnL = netPnL,
            isGroupedCategory = isGrouped
        )
    }

    fun setTimeFilter(filter: TimeFilter) {
        _timeFilter.value = filter
    }

    fun addTrade(
        pair: String,
        amount: Double,
        entry: Double,
        openTimeText: String,
        reason: String,
        target: Double,
        stopLoss: Double
    ) {
        viewModelScope.launch {
            dao.insertTrade(
                TradeEntity(
                    pairName = pair.uppercase().trim(),
                    amount = amount,
                    entryPrice = entry,
                    openTimeText = openTimeText.trim(),
                    timestamp = System.currentTimeMillis(),
                    entryReason = reason.trim(),
                    targetPrice = target,
                    stopLossPrice = stopLoss,
                    status = TradeStatus.OPEN
                )
            )
        }
    }

    fun markTradeResult(trade: TradeEntity, newStatus: TradeStatus) {
        viewModelScope.launch {
            dao.updateTrade(trade.copy(status = newStatus))
        }
    }

    fun deleteTrade(trade: TradeEntity) {
        viewModelScope.launch {
            dao.deleteTrade(trade)
        }
    }
}
