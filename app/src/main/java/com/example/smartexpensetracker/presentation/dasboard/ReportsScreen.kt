package com.example.smartexpensetracker.presentation.dasboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartexpensetracker.core.common.formatCompactCurrency
import com.example.smartexpensetracker.data.local.converter.CategoryType
import com.example.smartexpensetracker.data.local.converter.TransactionType
import com.example.smartexpensetracker.domain.model.Category
import com.example.smartexpensetracker.domain.model.Transaction
import com.example.smartexpensetracker.ui.theme.SmartExpenseTrackerTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

// --- Data Models ---
data class MonthlySpendingPoint(
    val month: String,
    val expense: Float,
    val income: Float,
    val transactionCount: Int = 0,
)

data class ReportCategoryItem(
    val name: String,
    val amount: Double,
    val percentage: Int,
    val transactionCount: Int,
    val icon: ImageVector,
    val color: Color,
)

data class RecentReportRow(
    val title: String,
    val subtitle: String,
    val amount: String,
    val icon: ImageVector,
    val iconTint: Color,
    val iconBg: Color,
)

// --- Shared Theme Colors ---
val PurpleSoft = Color(0xFFECE9FC)
val PurpleBar = Color(0xFF7A63F7)
val PurpleBarLight = Color(0xFFDAD5FA)

private val FallbackCategoryColors = listOf(
    Color(0xFF735BF2),
    Color(0xFF3E8BF7),
    Color(0xFFFF9838),
    Color(0xFF43B97F),
    Color(0xFFE54D5E),
    Color(0xFFA5B4CB),
)

private val ReportPeriods = listOf("This Month", "Last Month", "All Time")

private fun isInMonthOffset(timestamp: Long, monthOffset: Int): Boolean {
    val calTx = Calendar.getInstance().apply { timeInMillis = timestamp }
    val calTarget = Calendar.getInstance().apply { add(Calendar.MONTH, monthOffset) }
    return calTx.get(Calendar.YEAR) == calTarget.get(Calendar.YEAR) &&
        calTx.get(Calendar.MONTH) == calTarget.get(Calendar.MONTH)
}

private fun filterTransactionsByPeriod(
    transactions: List<Transaction>,
    period: String,
): List<Transaction> {
    return when (period) {
        "This Month" -> transactions.filter { isInMonthOffset(it.date, 0) }
        "Last Month" -> transactions.filter { isInMonthOffset(it.date, -1) }
        else -> transactions
    }
}

private fun buildMonthlySpendingPoints(
    transactions: List<Transaction>,
): List<MonthlySpendingPoint> {
    val monthCount = 5
    val monthFormat = SimpleDateFormat("MMM", Locale.US)
    return (monthCount - 1 downTo 0).map { monthsAgo ->
        val targetCal = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, -monthsAgo)
        }
        val year = targetCal.get(Calendar.YEAR)
        val month = targetCal.get(Calendar.MONTH)

        val monthTx = transactions.filter { tx ->
            val calTx = Calendar.getInstance().apply { timeInMillis = tx.date }
            calTx.get(Calendar.YEAR) == year && calTx.get(Calendar.MONTH) == month
        }

        val expense = monthTx
            .filter { it.transactionType == TransactionType.EXPENSE }
            .sumOf { it.amount } / 100.0
        val income = monthTx
            .filter { it.transactionType == TransactionType.INCOME }
            .sumOf { it.amount } / 100.0

        MonthlySpendingPoint(
            month = monthFormat.format(targetCal.time),
            expense = expense.toFloat(),
            income = income.toFloat(),
            transactionCount = monthTx.size,
        )
    }
}

private fun parseCategoryColor(colorHex: String?, fallbackIndex: Int): Color {
    if (!colorHex.isNullOrBlank()) {
        try {
            return Color(android.graphics.Color.parseColor(colorHex))
        } catch (_: Exception) {
            // Fall through to palette color
        }
    }
    return FallbackCategoryColors[fallbackIndex % FallbackCategoryColors.size]
}

private fun getReportCategoryIcon(categoryName: String): ImageVector {
    return when {
        categoryName.contains("Food", ignoreCase = true) ||
            categoryName.contains("Drink", ignoreCase = true) -> Icons.Default.Restaurant
        categoryName.contains("Transp", ignoreCase = true) ||
            categoryName.contains("Bus", ignoreCase = true) -> Icons.Default.DirectionsBus
        categoryName.contains("Shop", ignoreCase = true) -> Icons.Default.ShoppingBag
        categoryName.contains("Entertain", ignoreCase = true) -> Icons.Default.SportsEsports
        categoryName.contains("Bill", ignoreCase = true) -> Icons.AutoMirrored.Filled.ReceiptLong
        else -> Icons.Default.MoreHoriz
    }
}

private fun formatTrendText(
    current: Double,
    previous: Double,
    txCount: Int,
    period: String,
): String {
    if (period == "All Time") {
        return "$txCount ${if (txCount == 1) "transaction" else "transactions"}"
    }
    val comparisonLabel = if (period == "This Month") "last month" else "prior month"
    return when {
        previous > 0.0 -> {
            val pct = (((current - previous) / previous) * 100.0).roundToInt()
            when {
                pct > 0 -> "↑ +$pct% vs $comparisonLabel"
                pct < 0 -> "↓ $pct% vs $comparisonLabel"
                else -> "0% vs $comparisonLabel"
            }
        }
        current > 0.0 -> "New vs $comparisonLabel"
        else -> "No activity"
    }
}

private fun computeNiceMaxValue(rawMax: Float): Float {
    if (rawMax <= 0f) return 100f
    val exponent = kotlin.math.floor(kotlin.math.log10(rawMax.toDouble()))
    val base = 10.0.pow(exponent)
    val fraction = rawMax / base
    val niceFraction = when {
        fraction <= 1.0 -> 1.0
        fraction <= 2.0 -> 2.0
        fraction <= 4.0 -> 4.0
        fraction <= 5.0 -> 5.0
        else -> 10.0
    }
    return (niceFraction * base).toFloat()
}

@Composable
fun ReportsScreen(
    uiState: TransactionUiState = TransactionUiState(),
    selectedCurrency: String = "USD ($)",
    onNavigateTab: (String) -> Unit = {},
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedPeriod by remember { mutableStateOf("This Month") }
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val filterTabs = remember {
        listOf(
            Pair("Overview", Icons.Default.PieChart),
            Pair("By Category", Icons.Outlined.GridView),
            Pair("By Time", Icons.Outlined.Schedule),
            Pair("Trend", Icons.AutoMirrored.Filled.TrendingUp),
        )
    }

    val filteredTransactions = remember(uiState.transactions, selectedPeriod) {
        filterTransactionsByPeriod(uiState.transactions, selectedPeriod)
    }

    val previousPeriodTransactions = remember(uiState.transactions, selectedPeriod) {
        when (selectedPeriod) {
            "This Month" -> uiState.transactions.filter { isInMonthOffset(it.date, -1) }
            "Last Month" -> uiState.transactions.filter { isInMonthOffset(it.date, -2) }
            else -> emptyList()
        }
    }

    val totalIncome = remember(filteredTransactions) {
        filteredTransactions
            .filter { it.transactionType == TransactionType.INCOME }
            .sumOf { it.amount } / 100.0
    }

    val totalExpense = remember(filteredTransactions) {
        filteredTransactions
            .filter { it.transactionType == TransactionType.EXPENSE }
            .sumOf { it.amount } / 100.0
    }

    val previousIncome = remember(previousPeriodTransactions) {
        previousPeriodTransactions
            .filter { it.transactionType == TransactionType.INCOME }
            .sumOf { it.amount } / 100.0
    }

    val previousExpense = remember(previousPeriodTransactions) {
        previousPeriodTransactions
            .filter { it.transactionType == TransactionType.EXPENSE }
            .sumOf { it.amount } / 100.0
    }

    val incomeTxCount = remember(filteredTransactions) {
        filteredTransactions.count { it.transactionType == TransactionType.INCOME }
    }

    val expenseTxCount = remember(filteredTransactions) {
        filteredTransactions.count { it.transactionType == TransactionType.EXPENSE }
    }

    val monthlyData = remember(uiState.transactions) {
        buildMonthlySpendingPoints(uiState.transactions)
    }

    val categoryBreakdown = remember(filteredTransactions, uiState.categories, totalExpense) {
        val expenseTx = filteredTransactions.filter { it.transactionType == TransactionType.EXPENSE }
        val categoryMap = uiState.categories.associateBy { it.categoryId }

        expenseTx
            .groupBy { it.categoryId }
            .entries
            .map { (catId, txList) ->
                val cat = categoryMap[catId]
                val name = cat?.categoryName ?: "Other"
                val amount = txList.sumOf { it.amount } / 100.0
                val pct = if (totalExpense > 0.0) ((amount / totalExpense) * 100.0).roundToInt() else 0
                Triple(name, amount, Pair(pct, Pair(txList.size, cat?.color)))
            }
            .sortedByDescending { it.second }
            .mapIndexed { index, (name, amount, meta) ->
                val (pct, countAndColor) = meta
                val (txCount, colorHex) = countAndColor
                ReportCategoryItem(
                    name = name,
                    amount = amount,
                    percentage = pct,
                    transactionCount = txCount,
                    icon = getReportCategoryIcon(name),
                    color = parseCategoryColor(colorHex, index),
                )
            }
    }

    val recentReports = remember(categoryBreakdown, selectedCurrency) {
        categoryBreakdown.map { item ->
            val txLabel = if (item.transactionCount == 1) "transaction" else "transactions"
            RecentReportRow(
                title = item.name,
                subtitle = "${item.transactionCount} $txLabel • ${item.percentage}% of total",
                amount = formatCompactCurrency(item.amount, selectedCurrency),
                icon = item.icon,
                iconTint = item.color,
                iconBg = item.color.copy(alpha = 0.14f),
            )
        }
    }

    val insightMessage = remember(categoryBreakdown, selectedPeriod, selectedCurrency) {
        val topCategory = categoryBreakdown.firstOrNull()
        if (topCategory == null || topCategory.amount <= 0.0) {
            "No expenses recorded for ${selectedPeriod.lowercase()}. Add a transaction to unlock spending insights."
        } else {
            val potentialSave = formatCompactCurrency(topCategory.amount * 0.2, selectedCurrency)
            val topSpent = formatCompactCurrency(topCategory.amount, selectedCurrency)
            "${topCategory.name} is your largest expense (${topCategory.percentage}% • $topSpent). " +
                "Setting a category budget could help you save up to $potentialSave!"
        }
    }

    val bgAccentColor = if (isDarkTheme) PurplePrimary.copy(alpha = 0.14f) else PurpleSoft

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = bgAccentColor.copy(alpha = 0.65f),
                    radius = size.width * 0.35f,
                    center = Offset(size.width * 0.65f, 0f),
                )
                drawCircle(
                    color = bgAccentColor.copy(alpha = 0.5f),
                    radius = size.width * 0.38f,
                    center = Offset(size.width * 0.98f, size.height * 0.14f),
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 14.dp, bottom = 24.dp),
            ) {
                item {
                    ReportsHeader(
                        selectedPeriod = selectedPeriod,
                        onPeriodSelected = { selectedPeriod = it },
                    )
                }
                item {
                    FilterChipsRow(
                        tabs = filterTabs,
                        selectedIndex = selectedTab,
                    ) { selectedTab = it }
                }
                item {
                    ReportsIncomeExpenseRow(
                        income = totalIncome,
                        expense = totalExpense,
                        incomeTrend = formatTrendText(totalIncome, previousIncome, incomeTxCount, selectedPeriod),
                        expenseTrend = formatTrendText(totalExpense, previousExpense, expenseTxCount, selectedPeriod),
                        selectedCurrency = selectedCurrency,
                    )
                }

                when (selectedTab) {
                    0 -> { // Overview
                        item {
                            SpendingOverviewCard(
                                points = monthlyData,
                                selectedCurrency = selectedCurrency,
                            )
                        }
                        item {
                            ExpenseByCategoryCard(
                                categories = categoryBreakdown,
                                totalExpense = totalExpense,
                                selectedCurrency = selectedCurrency,
                            )
                        }
                        item {
                            ReportSmartInsightCard(
                                message = insightMessage,
                                onActionClick = { onNavigateTab("budget") },
                            )
                        }
                        item {
                            RecentReportsCard(reports = recentReports)
                        }
                    }

                    1 -> { // By Category
                        item {
                            ExpenseByCategoryCard(
                                categories = categoryBreakdown,
                                totalExpense = totalExpense,
                                selectedCurrency = selectedCurrency,
                            )
                        }
                        item {
                            RecentReportsCard(reports = recentReports)
                        }
                        item {
                            ReportSmartInsightCard(
                                message = insightMessage,
                                onActionClick = { onNavigateTab("budget") },
                            )
                        }
                    }

                    2 -> { // By Time
                        item {
                            SpendingOverviewCard(
                                points = monthlyData,
                                selectedCurrency = selectedCurrency,
                            )
                        }
                        item {
                            MonthlyBreakdownCard(
                                points = monthlyData.reversed(),
                                selectedCurrency = selectedCurrency,
                            )
                        }
                    }

                    3 -> { // Trend
                        item {
                            SpendingOverviewCard(
                                points = monthlyData,
                                selectedCurrency = selectedCurrency,
                            )
                        }
                        item {
                            TrendSummaryCard(
                                points = monthlyData,
                                totalIncome = totalIncome,
                                totalExpense = totalExpense,
                                selectedCurrency = selectedCurrency,
                            )
                        }
                        item {
                            ReportSmartInsightCard(
                                message = insightMessage,
                                onActionClick = { onNavigateTab("budget") },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReportsHeader(
    selectedPeriod: String = "This Month",
    onPeriodSelected: (String) -> Unit = {},
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(PurplePrimary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.BarChart,
                    contentDescription = "Reports",
                    tint = PurplePrimary,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Reports",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Track your spending habits",
                    fontSize = 13.sp,
                    color = TextSecondary,
                )
            }
        }

        Box {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 1.dp,
                modifier = Modifier.clickable { expanded = true },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        tint = PurplePrimary,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = selectedPeriod,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Select Period",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                ReportPeriods.forEach { period ->
                    DropdownMenuItem(
                        text = { Text(period) },
                        onClick = {
                            onPeriodSelected(period)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun FilterChipsRow(
    tabs: List<Pair<String, ImageVector>>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEachIndexed { index, (label, icon) ->
                val isSelected = selectedIndex == index
                val bgColor = if (isSelected) PurplePrimary else Color.Transparent
                val contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(bgColor)
                        .clickable { onSelect(index) }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isSelected) Color.White else TextSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = contentColor,
                    )
                }
            }
        }
    }
}

@Composable
fun ReportsIncomeExpenseRow(
    income: Double = 0.0,
    expense: Double = 0.0,
    incomeTrend: String = "No activity",
    expenseTrend: String = "No activity",
    selectedCurrency: String = "USD ($)",
) {
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SummaryMetricCard(
            modifier = Modifier.weight(1f),
            title = "Total Income",
            amount = formatCompactCurrency(income, selectedCurrency),
            trend = incomeTrend,
            trendColor = GreenIncome,
            icon = Icons.Default.ArrowDownward,
            iconTint = GreenIncome,
            iconBg = if (isDarkTheme) GreenIncome.copy(alpha = 0.2f) else Color(0xFFD6F3E4),
            cardBg = if (isDarkTheme) Color(0xFF17261F) else GreenBgLight,
            amountColor = if (isDarkTheme) Color.White else TextPrimary,
        )
        SummaryMetricCard(
            modifier = Modifier.weight(1f),
            title = "Total Expense",
            amount = formatCompactCurrency(expense, selectedCurrency),
            trend = expenseTrend,
            trendColor = RedExpense,
            icon = Icons.Default.ArrowUpward,
            iconTint = RedExpense,
            iconBg = if (isDarkTheme) RedExpense.copy(alpha = 0.2f) else Color(0xFFFAD8DC),
            cardBg = if (isDarkTheme) Color(0xFF2B191B) else RedBgLight,
            amountColor = if (isDarkTheme) Color.White else TextPrimary,
        )
    }
}

@Composable
private fun SummaryMetricCard(
    modifier: Modifier = Modifier,
    title: String,
    amount: String,
    trend: String,
    trendColor: Color,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    cardBg: Color,
    amountColor: Color = TextPrimary,
) {
    Surface(
        modifier = modifier,
        color = cardBg,
        shape = RoundedCornerShape(20.dp),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = amount,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = amountColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = trend,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = trendColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun SpendingOverviewCard(
    points: List<MonthlySpendingPoint>,
    selectedCurrency: String = "USD ($)",
) {
    val textMeasurer = rememberTextMeasurer()
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val pointInnerColor = MaterialTheme.colorScheme.surface
    val rawMax = remember(points) {
        points.maxOfOrNull { max(it.income, it.expense) } ?: 0f
    }
    val maxVal = remember(rawMax) { computeNiceMaxValue(rawMax) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = null,
                        tint = PurplePrimary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Spending Overview",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    LegendDot(color = PurplePrimary, label = "Expense")
                    Spacer(modifier = Modifier.width(12.dp))
                    LegendDot(color = PurpleBarLight, label = "Income")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (points.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "No spending data yet",
                        fontSize = 13.sp,
                        color = TextSecondary,
                    )
                }
            } else {
                val yLabels = remember(maxVal, selectedCurrency) {
                    (0..4).map { step ->
                        val v = (maxVal * step) / 4f
                        formatCompactCurrency(v.toDouble(), selectedCurrency)
                    }
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(195.dp),
                ) {
                    val maxLabelWidth = yLabels.maxOfOrNull { label ->
                        textMeasurer.measure(
                            text = label,
                            style = TextStyle(fontSize = 10.sp),
                        ).size.width
                    }?.toFloat() ?: 34.dp.toPx()

                    val leftPadding = maxLabelWidth + 10.dp.toPx()
                    val bottomPadding = 24.dp.toPx()
                    val topPadding = 30.dp.toPx()
                    val chartWidth = (size.width - leftPadding).coerceAtLeast(1f)
                    val chartHeight = (size.height - bottomPadding - topPadding).coerceAtLeast(1f)

                    (0..4).forEach { idx ->
                        val value = (maxVal * idx) / 4f
                        val y = topPadding + (chartHeight * (1f - (value / maxVal)))
                        drawLine(
                            color = gridColor,
                            start = Offset(leftPadding, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx(),
                        )
                        val labelLayout = textMeasurer.measure(
                            text = yLabels[idx],
                            style = TextStyle(fontSize = 10.sp, color = TextSecondary),
                        )
                        drawText(
                            textLayoutResult = labelLayout,
                            topLeft = Offset(0f, y - (labelLayout.size.height / 2f)),
                        )
                    }

                    val slotWidth = chartWidth / points.size
                    val barWidth = 14.dp.toPx().coerceAtMost(slotWidth * 0.3f)
                    val linePoints = mutableListOf<Offset>()

                    points.forEachIndexed { index, (month, expense, income, _) ->
                        val centerX = leftPadding + (slotWidth * index) + (slotWidth / 2f)

                        val incomeHeight = ((income / maxVal) * chartHeight).coerceIn(0f, chartHeight)
                        drawRoundRect(
                            color = PurpleBarLight.copy(alpha = 0.7f),
                            topLeft = Offset(centerX + 2.dp.toPx(), topPadding + chartHeight - incomeHeight),
                            size = Size(barWidth, incomeHeight),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        )

                        val expenseHeight = ((expense / maxVal) * chartHeight).coerceIn(0f, chartHeight)
                        drawRoundRect(
                            color = PurpleBar,
                            topLeft = Offset(centerX - barWidth - 2.dp.toPx(), topPadding + chartHeight - expenseHeight),
                            size = Size(barWidth, expenseHeight),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        )

                        val lineY = topPadding + chartHeight - expenseHeight
                        linePoints.add(Offset(centerX, lineY))

                        val monthLayout = textMeasurer.measure(
                            text = month,
                            style = TextStyle(fontSize = 11.sp, color = TextSecondary),
                        )
                        drawText(
                            textLayoutResult = monthLayout,
                            topLeft = Offset(
                                centerX - (monthLayout.size.width / 2f),
                                topPadding + chartHeight + 6.dp.toPx(),
                            ),
                        )
                    }

                    if (linePoints.size > 1) {
                        val path = Path().apply {
                            moveTo(linePoints.first().x, linePoints.first().y)
                            for (i in 0 until linePoints.size - 1) {
                                val p0 = linePoints[i]
                                val p1 = linePoints[i + 1]
                                val midX = (p0.x + p1.x) / 2f
                                cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                            }
                        }
                        drawPath(
                            path = path,
                            color = PurplePrimary,
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }

                    linePoints.forEachIndexed { idx, pt ->
                        val isLast = idx == linePoints.lastIndex
                        drawCircle(
                            color = if (isLast) PurplePrimary else pointInnerColor,
                            radius = 4.5.dp.toPx(),
                            center = pt,
                        )
                        drawCircle(
                            color = PurplePrimary,
                            radius = 4.5.dp.toPx(),
                            center = pt,
                            style = Stroke(width = 2.dp.toPx()),
                        )
                    }

                    val lastPoint = points.last()
                    val lastPt = linePoints.last()
                    val badgeText = textMeasurer.measure(
                        text = formatCompactCurrency(lastPoint.expense.toDouble(), selectedCurrency),
                        style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White),
                    )
                    val badgeWidth = badgeText.size.width + 16.dp.toPx()
                    val badgeHeight = badgeText.size.height + 8.dp.toPx()
                    val badgeLeft = (lastPt.x - (badgeWidth / 2f))
                        .coerceIn(leftPadding, (size.width - badgeWidth).coerceAtLeast(leftPadding))
                    val badgeTop = (lastPt.y - badgeHeight - 10.dp.toPx()).coerceAtLeast(0f)

                    drawRoundRect(
                        color = PurplePrimary,
                        topLeft = Offset(badgeLeft, badgeTop),
                        size = Size(badgeWidth, badgeHeight),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    )

                    drawText(
                        textLayoutResult = badgeText,
                        topLeft = Offset(
                            badgeLeft + ((badgeWidth - badgeText.size.width) / 2f),
                            badgeTop + ((badgeHeight - badgeText.size.height) / 2f),
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(text = label, fontSize = 11.sp, color = TextSecondary)
    }
}

@Composable
fun ExpenseByCategoryCard(
    categories: List<ReportCategoryItem>,
    totalExpense: Double = 0.0,
    selectedCurrency: String = "USD ($)",
) {
    val emptyTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
    val categoryCountLabel = "${categories.size} ${if (categories.size == 1) "Category" else "Categories"}"

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.PieChart,
                        contentDescription = null,
                        tint = PurplePrimary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Expense by Category",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Text(
                    text = categoryCountLabel,
                    fontSize = 12.sp,
                    color = TextSecondary,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier.size(108.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 20.dp.toPx()
                        val arcTopLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)

                        drawArc(
                            color = emptyTrackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                        )

                        if (totalExpense > 0.0 && categories.isNotEmpty()) {
                            var startAngle = -90f
                            categories.forEach { cat ->
                                val sweep = ((cat.amount / totalExpense) * 360.0).toFloat()
                                if (sweep > 0f) {
                                    drawArc(
                                        color = cat.color,
                                        startAngle = startAngle,
                                        sweepAngle = sweep,
                                        useCenter = false,
                                        topLeft = arcTopLeft,
                                        size = arcSize,
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                                    )
                                    startAngle += sweep
                                }
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = formatCompactCurrency(totalExpense, selectedCurrency),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                        Text(
                            text = "Total",
                            fontSize = 10.sp,
                            color = TextSecondary,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (categories.isEmpty()) {
                        Text(
                            text = "No expenses in this period yet.",
                            fontSize = 13.sp,
                            color = TextSecondary,
                        )
                    } else {
                        categories.forEach { cat ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(cat.color),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = cat.name,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${cat.percentage}%",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReportSmartInsightCard(
    message: String,
    onActionClick: () -> Unit = {},
) {
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = if (isDarkTheme) Color(0xFF241F36) else Color(0xFFF4F0FF),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (isDarkTheme) Color(0xFF3A311C) else Color(0xFFFFF8E1)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = "Insight",
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "AI Financial Insight",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color.White else Color(0xFF1F1D2B),
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isDarkTheme) PurplePrimary.copy(alpha = 0.25f) else Color(0xFFE9E2FF),
                ) {
                    Text(
                        text = "Top Advice",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color(0xFFCBB9FF) else Color(0xFF7047EB),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = message,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
                color = if (isDarkTheme) Color(0xFFD6D3E5) else Color(0xFF374151),
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onActionClick,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7047EB)),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                modifier = Modifier.height(38.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Set Category Budget",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Action",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun RecentReportsCard(reports: List<RecentReportRow>) {
    val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = PurplePrimary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Category Report Summary",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Text(
                    text = "${reports.size} items",
                    fontSize = 12.sp,
                    color = TextSecondary,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (reports.isEmpty()) {
                Text(
                    text = "No category expenses to summarize for this period.",
                    fontSize = 13.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            } else {
                reports.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(item.iconBg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = item.iconTint,
                                modifier = Modifier.size(18.dp),
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = item.subtitle,
                                fontSize = 11.sp,
                                color = TextSecondary,
                            )
                        }

                        Text(
                            text = item.amount,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    if (index < reports.size - 1) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            thickness = 0.5.dp,
                            color = dividerColor,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthlyBreakdownCard(
    points: List<MonthlySpendingPoint>,
    selectedCurrency: String,
) {
    val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = PurplePrimary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Monthly Breakdown",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            points.forEachIndexed { index, point ->
                val net = (point.income - point.expense).toDouble()
                val netColor = if (net >= 0.0) GreenIncome else RedExpense
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(PurplePrimary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = point.month,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PurplePrimary,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${point.transactionCount} ${if (point.transactionCount == 1) "transaction" else "transactions"}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "In ${formatCompactCurrency(point.income.toDouble(), selectedCurrency)} • Out ${formatCompactCurrency(point.expense.toDouble(), selectedCurrency)}",
                            fontSize = 11.sp,
                            color = TextSecondary,
                        )
                    }
                    Text(
                        text = (if (net >= 0.0) "+" else "") + formatCompactCurrency(net, selectedCurrency),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = netColor,
                    )
                }

                if (index < points.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        thickness = 0.5.dp,
                        color = dividerColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun TrendSummaryCard(
    points: List<MonthlySpendingPoint>,
    totalIncome: Double,
    totalExpense: Double,
    selectedCurrency: String,
) {
    val activeMonths = points.filter { it.expense > 0f }
    val avgExpense = if (activeMonths.isNotEmpty()) {
        activeMonths.sumOf { it.expense.toDouble() } / activeMonths.size
    } else {
        0.0
    }
    val peakMonth = points.maxByOrNull { it.expense }?.takeIf { it.expense > 0f }
    val savingsRate = if (totalIncome > 0.0) {
        (((totalIncome - totalExpense) / totalIncome) * 100.0).roundToInt()
    } else {
        0
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                    contentDescription = null,
                    tint = PurplePrimary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Spending Highlights",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                HighlightPill(
                    modifier = Modifier.weight(1f),
                    label = "Avg / Month",
                    value = formatCompactCurrency(avgExpense, selectedCurrency),
                )
                HighlightPill(
                    modifier = Modifier.weight(1f),
                    label = "Peak Month",
                    value = peakMonth?.month ?: "-",
                )
                HighlightPill(
                    modifier = Modifier.weight(1f),
                    label = "Savings Rate",
                    value = if (totalIncome > 0.0) "$savingsRate%" else "-",
                )
            }
        }
    }
}

@Composable
private fun HighlightPill(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                color = TextSecondary,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ReportsScreenPreview() {
    val now = System.currentTimeMillis()
    val sampleCategories = listOf(
        Category(1, "Food & Drink", 1, CategoryType.EXPENSE, color = "#735BF2"),
        Category(2, "Transportation", 1, CategoryType.EXPENSE, color = "#3E8BF7"),
        Category(3, "Shopping", 1, CategoryType.EXPENSE, color = "#FF9838"),
        Category(4, "Salary", 1, CategoryType.INCOME, color = "#10B981"),
    )
    val sampleTransactions = listOf(
        Transaction(1, 1, 4, 1, 180000L, TransactionType.INCOME, "Monthly Salary", date = now),
        Transaction(2, 1, 1, 1, 19250L, TransactionType.EXPENSE, "Lunch & Coffee", date = now),
        Transaction(3, 1, 2, 1, 13750L, TransactionType.EXPENSE, "Commute Pass", date = now),
        Transaction(4, 1, 3, 1, 11000L, TransactionType.EXPENSE, "New Shoes", date = now),
        Transaction(
            5,
            1,
            4,
            1,
            165000L,
            TransactionType.INCOME,
            "Salary",
            date = Calendar.getInstance().apply { add(Calendar.MONTH, -1) }.timeInMillis,
        ),
        Transaction(
            6,
            1,
            1,
            1,
            39000L,
            TransactionType.EXPENSE,
            "Groceries",
            date = Calendar.getInstance().apply { add(Calendar.MONTH, -1) }.timeInMillis,
        ),
        Transaction(
            7,
            1,
            2,
            1,
            48000L,
            TransactionType.EXPENSE,
            "Travel",
            date = Calendar.getInstance().apply { add(Calendar.MONTH, -2) }.timeInMillis,
        ),
        Transaction(
            8,
            1,
            4,
            1,
            170000L,
            TransactionType.INCOME,
            "Salary",
            date = Calendar.getInstance().apply { add(Calendar.MONTH, -2) }.timeInMillis,
        ),
    )

    SmartExpenseTrackerTheme {
        ReportsScreen(
            uiState = TransactionUiState(
                transactions = sampleTransactions,
                categories = sampleCategories,
            ),
        )
    }
}
