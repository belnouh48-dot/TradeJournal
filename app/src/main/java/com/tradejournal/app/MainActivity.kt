package com.tradejournal.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme(
                    colorScheme = darkColorScheme(
                        primary = Color(0xFF00C853),
                        secondary = Color(0xFF2979FF),
                        background = Color(0xFF0F1419),
                        surface = Color(0xFF1A222D),
                        onBackground = Color.White,
                        onSurface = Color.White
                    )
                ) {
                    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        TradeJournalApp()
                    }
                }
            }
        }
    }
}

enum class Screen { HOME, NEW_TRADE, REVIEW }

@Composable
fun TradeJournalApp(vm: TradeViewModel = viewModel()) {
    var currentScreen by remember { mutableStateOf(Screen.HOME) }

    when (currentScreen) {
        Screen.HOME -> HomeScreen(
            onNewTradeClick = { currentScreen = Screen.NEW_TRADE },
            onReviewClick = { currentScreen = Screen.REVIEW }
        )
        Screen.NEW_TRADE -> NewTradeScreen(
            vm = vm,
            onBack = { currentScreen = Screen.HOME },
            onSaved = { currentScreen = Screen.REVIEW }
        )
        Screen.REVIEW -> ReviewScreen(
            vm = vm,
            onBack = { currentScreen = Screen.HOME }
        )
    }
}

@Composable
fun HomeScreen(onNewTradeClick: () -> Unit, onReviewClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.ShowChart,
            contentDescription = null,
            tint = Color(0xFF00C853),
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "مفكرة وإحصائيات التداول",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = onNewTradeClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853))
        ) {
            Icon(Icons.Default.AddCircleOutline, contentDescription = null, tint = Color.Black)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "بيانات صفقة جديدة",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onReviewClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2979FF))
        ) {
            Icon(Icons.Default.Assessment, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "مراجعة سجل الصفقات",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewTradeScreen(vm: TradeViewModel, onBack: () -> Unit, onSaved: () -> Unit) {
    val defaultTime = remember {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
    }
    var pair by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var entry by remember { mutableStateOf("") }
    var openTime by remember { mutableStateOf(defaultTime) }
    var reason by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }
    var stopLoss by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val existingReasons by vm.existingReasons.collectAsState()

    val amtVal = amount.toDoubleOrNull() ?: 0.0
    val entVal = entry.toDoubleOrNull() ?: 0.0
    val tgtVal = target.toDoubleOrNull() ?: 0.0
    val slVal = stopLoss.toDoubleOrNull() ?: 0.0

    val estProfit = if (entVal > 0 && tgtVal > 0) amtVal * (kotlin.math.abs(tgtVal - entVal) / entVal) else 0.0
    val estLoss = if (entVal > 0 && slVal > 0) amtVal * (kotlin.math.abs(entVal - slVal) / entVal) else 0.0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("بيانات صفقة جديدة", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = pair,
                onValueChange = { pair = it },
                label = { Text("اسم الزوج (مثال: BTCUSDT)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("مبلغ الصفقة ($)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = entry,
                onValueChange = { entry = it },
                label = { Text("سعر الدخول") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = openTime,
                onValueChange = { openTime = it },
                label = { Text("وقت افتتاح الصفقة باليوم والساعة") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text("سبب الدخول (مثال: Order Block)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            if (existingReasons.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    existingReasons.take(4).forEach { prevReason ->
                        AssistChip(
                            onClick = { reason = prevReason },
                            label = { Text(prevReason, fontSize = 12.sp) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = target,
                onValueChange = { target = it },
                label = { Text("السعر المستهدف") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = stopLoss,
                onValueChange = { stopLoss = it },
                label = { Text("سعر وقف الخسارة") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            if (estProfit > 0 || estLoss > 0) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A222D)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "الربح المتوقع: +$${String.format(Locale.US, "%.2f", estProfit)}",
                            color = Color(0xFF00C853),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "الخسارة المتوقعة: -$${String.format(Locale.US, "%.2f", estLoss)}",
                            color = Color(0xFFFF5252),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            errorMessage?.let {
                Text(text = it, color = Color(0xFFFF5252), fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (pair.isBlank() || reason.isBlank() || amtVal <= 0 || entVal <= 0 || tgtVal <= 0 || slVal <= 0) {
                        errorMessage = "يرجى تعبئة جميع الحقول بأرقام صحيحة"
                    } else {
                        vm.addTrade(pair, amtVal, entVal, openTime, reason, tgtVal, slVal)
                        onSaved()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("حفظ الصفقة", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen(vm: TradeViewModel, onBack: () -> Unit) {
    val timeFilter by vm.timeFilter.collectAsState()
    val filteredTrades by vm.filteredTrades.collectAsState()
    val groupedReasons by vm.groupedByReason.collectAsState()

    val closedTrades = filteredTrades.filter { it.status != TradeStatus.OPEN }
    val wonCount = closedTrades.count { it.status == TradeStatus.WON }
    val totalNetPnL = closedTrades.sumOf { it.realizedPnL }
    val overallWinRate = if (closedTrades.isNotEmpty()) (wonCount.toDouble() / closedTrades.size) * 100.0 else 0.0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("سجل الصفقات والإحصائيات", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TimeFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = timeFilter == filter,
                        onClick = { vm.setTimeFilter(filter) },
                        label = { Text(filter.label) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A222D)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("الملخص الإحصائي (${timeFilter.label})", fontWeight = FontWeight.Bold, color = Color.LightGray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatItem("إجمالي الصفقات", "${filteredTrades.size}")
                        StatItem("نسبة النجاح", "${String.format(Locale.US, "%.1f", overallWinRate)}%")
                        val pnlColor = if (totalNetPnL >= 0) Color(0xFF00C853) else Color(0xFFFF5252)
                        val sign = if (totalNetPnL >= 0) "+" else ""
                        StatItem("صافي الربح/الخسارة", "$sign$${String.format(Locale.US, "%.2f", totalNetPnL)}", pnlColor)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (groupedReasons.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("لا توجد صفقات مسجلة في هذه الفترة", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(groupedReasons) { group ->
                        ReasonSectionCard(
                            group = group,
                            onMarkWon = { vm.markTradeResult(it, TradeStatus.WON) },
                            onMarkLost = { vm.markTradeResult(it, TradeStatus.LOST) },
                            onDelete = { vm.deleteTrade(it) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String, valueColor: Color = Color.White) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 12.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

@Composable
fun ReasonSectionCard(
    group: ReasonGroupStats,
    onMarkWon: (TradeEntity) -> Unit,
    onMarkLost: (TradeEntity) -> Unit,
    onDelete: (TradeEntity) -> Unit
) {
    var expanded by remember { mutableStateOf(true) }
    val borderColor = if (group.isGroupedCategory) Color(0xFF2979FF) else Color(0xFF455A64)

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161D26)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .background(borderColor.copy(alpha = 0.18f), RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (group.isGroupedCategory) "قسم: ${group.reasonTitle}" else group.reasonTitle,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val pnlColor = if (group.netPnL >= 0) Color(0xFF00C853) else Color(0xFFFF5252)
                    val sign = if (group.netPnL >= 0) "+" else ""
                    Text(
                        text = "العدد: ${group.trades.size} | النجاح: ${String.format(Locale.US, "%.0f", group.winRate)}% | الصافي: $sign$${String.format(Locale.US, "%.2f", group.netPnL)}",
                        fontSize = 13.sp,
                        color = pnlColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = Color.White
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    group.trades.forEach { trade ->
                        TradeItemRow(
                            trade = trade,
                            onMarkWon = { onMarkWon(trade) },
                            onMarkLost = { onMarkLost(trade) },
                            onDelete = { onDelete(trade) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TradeItemRow(
    trade: TradeEntity,
    onMarkWon: () -> Unit,
    onMarkLost: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2733)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = trade.pairName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    val typeText = if (trade.isLong) "LONG" else "SHORT"
                    val typeColor = if (trade.isLong) Color(0xFF00C853) else Color(0xFFFF5252)
                    Text(text = typeText, color = typeColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "حذف", tint = Color.Gray)
                }
            }

            Text(
                text = "المبلغ: $${trade.amount} | الدخول: ${trade.entryPrice} | الهدف: ${trade.targetPrice} | الوقف: ${trade.stopLossPrice}",
                fontSize = 12.sp,
                color = Color.LightGray
            )
            Text(
                text = "الوقت: ${trade.openTimeText} | السبب: ${trade.entryReason}",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(8.dp))

            when (trade.status) {
                TradeStatus.OPEN -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onMarkWon,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853)),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 6.dp)
                        ) {
                            Text(
                                text = "نجحت (+$${String.format(Locale.US, "%.2f", trade.potentialProfit)})",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        Button(
                            onClick = onMarkLost,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252)),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 6.dp)
                        ) {
                            Text(
                                text = "وقف خسارة (-$${String.format(Locale.US, "%.2f", trade.potentialLoss)})",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
                TradeStatus.WON -> {
                    Text(
                        text = "✅ النتيجة: نجحت | الربح المحقق: +$${String.format(Locale.US, "%.2f", trade.potentialProfit)}",
                        color = Color(0xFF00C853),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                TradeStatus.LOST -> {
                    Text(
                        text = "❌ النتيجة: ضربت وقف الخسارة | الخسارة: -$${String.format(Locale.US, "%.2f", trade.potentialLoss)}",
                        color = Color(0xFFFF5252),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
