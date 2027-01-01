package com.example.smartexpensetracker.presentation.reports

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
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.smartexpensetracker.core.common.formatCompactCurrency
import com.example.smartexpensetracker.ui.theme.SmartExpenseTrackerTheme
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.pow

// Palette tokens tuned for readable contrast in both light and dark themes
private val PurplePrimary = Color(0xFF7047EB)
private val PurpleSoft = Color(0xFFECE9FC)
private val PurpleBar = Color(0xFF7A63F7)
private val PurpleBarLight = Color(0xFFDAD5FA)
private val IncomeAccentLight = Color(0xFF047857)
private val IncomeAccentDark = Color(0xFF34D399)
private val ExpenseAccentLight = Color(0xFFB91C1C)
private val ExpenseAccentDark = Color(0xFFF87171)

private val FallbackCategoryColors = listOf(
    Color(0xFF735BF2),
    Color(0xFF3E8BF7),
    Color(0xFFFF9838),
    Color(0xFF43B97F),
    Color(0xFFE54D5E),
    Color(0xFFA5B4CB),
)

@Composable
fun ReportsScreen(
    modifier: Modifier = Modifier,
    viewModel: ReportsViewModel = hiltViewModel(),
    selectedCurrency: String = "USD ($)",
    onNavigateTab: (String) -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()

    ReportsScreenContent(
        uiState = uiState,
        selectedCurrency = selectedCurrency,
        onPeriodSelected = viewModel::selectPeriod,
        onTabSelected = viewModel::selectTab,
        onDismissError = viewModel::clearError,
        onNavigateTab = onNavigateTab,
        modifier = modifier,
    )
}

@Composable
fun ReportsScreenContent(
    uiState: ReportsUiState,
    modifier: Modifier = Modifier,
    selectedCurrency: String = "USD ($)",
    onPeriodSelected: (String) -> Unit = {},
    onTabSelected: (ReportTab) -> Unit = {},
    onDismissError: () -> Unit = {},
    onNavigateTab: (String) -> Unit = {},
) {
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val secondaryText = if (isDarkTheme) Color(0xFF9CA3AF) else Color(0xFF565B73)
    val bgAccentColor = if (isDarkTheme) PurplePrimary.copy(alpha = 0.14f) else PurpleSoft

    val insightMessage = remember(
        uiState.topCategoryName,
        uiState.topCategoryAmount,
        uiState.topCategoryPercentage,
        uiState.selectedPeriod,
        selectedCurrency,
    ) {
        val topName = uiState.topCategoryName
        if (topName == null || uiState.topCategoryAmount <= 0.0) {
            "No expenses recorded for ${uiState.selectedPeriod.lowercase()}. Add a transaction to unlock spending insights."
        } else {
            val topSpent = formatCompactCurrency(uiState.topCategoryAmount, selectedCurrency)
            val potentialSave = formatCompactCurrency(uiState.topCategoryAmount * 0.2, selectedCurrency)
            "$topName is your largest expense (${uiState.topCategoryPercentage}% • $topSpent). " +
                "Setting a category budget could help you save up to $potentialSave!"
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = bgAccentColor.copy(alpha = if (isDarkTheme) 0.14f else 0.65f),
                    radius = size.width * 0.35f,
                    center = Offset(size.width * 0.65f, 0f),
                )
                drawCircle(
                    color = bgAccentColor.copy(alpha = if (isDarkTheme) 0.1f else 0.5f),
                    radius = size.width * 0.38f,
                    center = Offset(size.width * 0.98f, size.height * 0.14f),
                )
            }

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = PurplePrimary)
                }
            } else {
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
                            selectedPeriod = uiState.selectedPeriod,
                            secondaryText = secondaryText,
                            onPeriodSelected = onPeriodSelected,
                        )
                    }

                    if (!uiState.errorMessage.isNullOrBlank()) {
                        item {
                            ErrorBanner(
                                message = uiState.errorMessage,
                                onDismiss = onDismissError,
                            )
                        }
                    }

                    item {
                        FilterChipsRow(
                            selectedTab = uiState.selectedTab,
                            secondaryText = secondaryText,
                            onSelect = onTabSelected,
                        )
                    }

                    item {
                        ReportsIncomeExpenseRow(
                            income = uiState.totalIncome,
                            expense = uiState.totalExpense,
                            incomeTrend = uiState.incomeTrend,
                            expenseTrend = uiState.expenseTrend,
                            selectedCurrency = selectedCurrency,
                            secondaryText = secondaryText,
                        )
                    }

                    when (uiState.selectedTab) {
                        ReportTab.OVERVIEW -> {
                            item {
                                SpendingOverviewCard(
                                    points = uiState.monthlyPoints,
                                    selectedCurrency = selectedCurrency,
                                    secondaryText = secondaryText,
                                )
                            }
                            item {
                                ExpenseByCategoryCard(
                                    categories = uiState.categoryBreakdown,
                                    totalExpense = uiState.totalExpense,
                                    selectedCurrency = selectedCurrency,
                                    secondaryText = secondaryText,
                                )
                            }
                            item {
                                ReportSmartInsightCard(
                                    message = insightMessage,
                                    onActionClick = { onNavigateTab("budget") },
                                )
                            }
                            item {
                                CategoryReportSummaryCard(
                                    categories = uiState.categoryBreakdown,
                                    selectedCurrency = selectedCurrency,
                                    secondaryText = secondaryText,
                                )
                            }
                        }

                        ReportTab.BY_CATEGORY -> {
                            item {
                                ExpenseByCategoryCard(
                                    categories = uiState.categoryBreakdown,
                                    totalExpense = uiState.totalExpense,
                                    selectedCurrency = selectedCurrency,
                                    secondaryText = secondaryText,
                                )
                            }
                            item {
                                CategoryReportSummaryCard(
                                    categories = uiState.categoryBreakdown,
                                    selectedCurrency = selectedCurrency,
                                    secondaryText = secondaryText,
                                )
                            }
                            item {
                                ReportSmartInsightCard(
                                    message = insightMessage,
                                    onActionClick = { onNavigateTab("budget") },
                                )
                            }
                        }

                        ReportTab.BY_TIME -> {
                            item {
                                SpendingOverviewCard(
                                    points = uiState.monthlyPoints,
                                    selectedCurrency = selectedCurrency,
                                    secondaryText = secondaryText,
                                )
                            }
                            item {
                                MonthlyBreakdownCard(
                                    points = uiState.monthlyPoints.reversed(),
                                    selectedCurrency = selectedCurrency,
                                    secondaryText = secondaryText,
                                )
                            }
                        }

                        ReportTab.TREND -> {
                            item {
                                SpendingOverviewCard(
                                    points = uiState.monthlyPoints,
                                    selectedCurrency = selectedCurrency,
                                    secondaryText = secondaryText,
                                )
                            }
                            item {
                                TrendHighlightsCard(
                                    averageMonthlyExpense = uiState.averageMonthlyExpense,
                                    peakExpenseMonth = uiState.peakExpenseMonth,
                                    savingsRatePercent = uiState.savingsRatePercent,
                                    selectedCurrency = selectedCurrency,
                                    secondaryText = secondaryText,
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
}

@Composable
private fun ErrorBanner(
    message: String,
    onDismiss: () -> Unit,
) {
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
    Surface(
        color = if (isDarkTheme) Color(0xFF3A1D20) else Color(0xFFFEE2E2),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = message,
                fontSize = 13.sp,
                color = if (isDarkTheme) Color(0xFFFCA5A5) else Color(0xFF991B1B),
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(28.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Dismiss error",
                    tint = if (isDarkTheme) Color(0xFFFCA5A5) else Color(0xFF991B1B),
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun ReportsHeader(
    selectedPeriod: String,
    secondaryText: Color,
    onPeriodSelected: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(value = false) }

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
                    color = secondaryText,
                )
            }
        }

        Box {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .semantics { contentDescription = "Report period: $selectedPeriod" }
                    .clickable { expanded = true },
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
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                ReportsViewModel.AVAILABLE_PERIODS.forEach { period ->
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
private fun FilterChipsRow(
    selectedTab: ReportTab,
    secondaryText: Color,
    onSelect: (ReportTab) -> Unit,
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
            ReportTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab
                val bgColor = if (isSelected) PurplePrimary else Color.Transparent
                val contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                val icon = when (tab) {
                    ReportTab.OVERVIEW -> Icons.Default.PieChart
                    ReportTab.BY_CATEGORY -> Icons.Outlined.GridView
                    ReportTab.BY_TIME -> Icons.Outlined.Schedule
                    ReportTab.TREND -> Icons.AutoMirrored.Filled.TrendingUp
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(bgColor)
                        .clickable { onSelect(tab) }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isSelected) Color.White else secondaryText,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tab.label,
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
private fun ReportsIncomeExpenseRow(
    income: Double,
    expense: Double,
    incomeTrend: String,
    expenseTrend: String,
    selectedCurrency: String,
    secondaryText: Color,
) {
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val incomeAccent = if (isDarkTheme) IncomeAccentDark else IncomeAccentLight
    val expenseAccent = if (isDarkTheme) ExpenseAccentDark else ExpenseAccentLight

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SummaryMetricCard(
            modifier = Modifier.weight(1f),
            title = "Total Income",
            amount = formatCompactCurrency(income, selectedCurrency),
            trend = incomeTrend,
            accentColor = incomeAccent,
            secondaryText = secondaryText,
            icon = Icons.Default.ArrowDownward,
            iconBg = if (isDarkTheme) IncomeAccentDark.copy(alpha = 0.18f) else Color(0xFFC5F0DA),
            cardBg = if (isDarkTheme) Color(0xFF17261F) else Color(0xFFE6F7ED),
            amountColor = if (isDarkTheme) Color.White else Color(0xFF1E1E2D),
        )
        SummaryMetricCard(
            modifier = Modifier.weight(1f),
            title = "Total Expense",
            amount = formatCompactCurrency(expense, selectedCurrency),
            trend = expenseTrend,
            accentColor = expenseAccent,
            secondaryText = secondaryText,
            icon = Icons.Default.ArrowUpward,
            iconBg = if (isDarkTheme) ExpenseAccentDark.copy(alpha = 0.18f) else Color(0xFFFAD0D5),
            cardBg = if (isDarkTheme) Color(0xFF2B191B) else Color(0xFFFDE8E8),
            amountColor = if (isDarkTheme) Color.White else Color(0xFF1E1E2D),
        )
    }
}

@Composable
private fun SummaryMetricCard(
    modifier: Modifier = Modifier,
    title: String,
    amount: String,
    trend: String,
    accentColor: Color,
    secondaryText: Color,
    icon: ImageVector,
    iconBg: Color,
    cardBg: Color,
    amountColor: Color,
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
                    tint = accentColor,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    color = secondaryText,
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
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SpendingOverviewCard(
    points: List<MonthlyReportPoint>,
    selectedCurrency: String,
    secondaryText: Color,
) {
    val textMeasurer = rememberTextMeasurer()
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val pointInnerColor = MaterialTheme.colorScheme.surface
    val rawMax = remember(points) {
        points.maxOfOrNull { max(it.income, it.expense) } ?: 0.0
    }
    val maxVal = remember(rawMax) { computeNiceMaxValue(rawMax.toFloat()) }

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
                    LegendDot(color = PurplePrimary, label = "Expense", labelColor = secondaryText)
                    Spacer(modifier = Modifier.width(12.dp))
                    LegendDot(color = PurpleBarLight, label = "Income", labelColor = secondaryText)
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
                        color = secondaryText,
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
                            style = TextStyle(fontSize = 10.sp, color = secondaryText),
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

                        val incomeHeight = ((income.toFloat() / maxVal) * chartHeight).coerceIn(0f, chartHeight)
                        drawRoundRect(
                            color = PurpleBarLight.copy(alpha = 0.7f),
                            topLeft = Offset(centerX + 2.dp.toPx(), topPadding + chartHeight - incomeHeight),
                            size = Size(barWidth, incomeHeight),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        )

                        val expenseHeight = ((expense.toFloat() / maxVal) * chartHeight).coerceIn(0f, chartHeight)
                        drawRoundRect(
                            color = PurpleBar,
                            topLeft = Offset(centerX - barWidth - 2.dp.toPx(), topPadding + chartHeight - expenseHeight),
                            size = Size(barWidth, expenseHeight),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        )

                        linePoints.add(Offset(centerX, topPadding + chartHeight - expenseHeight))

                        val monthLayout = textMeasurer.measure(
                            text = month,
                            style = TextStyle(fontSize = 11.sp, color = secondaryText),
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
                        text = formatCompactCurrency(lastPoint.expense, selectedCurrency),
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
private fun LegendDot(color: Color, label: String, labelColor: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(text = label, fontSize = 11.sp, color = labelColor)
    }
}

@Composable
private fun ExpenseByCategoryCard(
    categories: List<CategoryReportItem>,
    totalExpense: Double,
    selectedCurrency: String,
    secondaryText: Color,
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
                    color = secondaryText,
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
                            categories.forEachIndexed { index, cat ->
                                val sweep = ((cat.amount / totalExpense) * 360.0).toFloat()
                                if (sweep > 0f) {
                                    drawArc(
                                        color = parseCategoryColor(cat.colorHex, index),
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
                            color = secondaryText,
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
                            color = secondaryText,
                        )
                    } else {
                        categories.forEachIndexed { index, cat ->
                            val color = parseCategoryColor(cat.colorHex, index)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(color),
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
private fun ReportSmartInsightCard(
    message: String,
    onActionClick: () -> Unit,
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
                            .background(if (isDarkTheme) Color(0xFF3A311C) else Color(0xFFFFF3C4)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = "Insight",
                            tint = if (isDarkTheme) Color(0xFFFBBF24) else Color(0xFFB45309),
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
                        color = if (isDarkTheme) Color(0xFFCBB9FF) else Color(0xFF5B34D6),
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
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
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
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryReportSummaryCard(
    categories: List<CategoryReportItem>,
    selectedCurrency: String,
    secondaryText: Color,
) {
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
                    text = "${categories.size} ${if (categories.size == 1) "item" else "items"}",
                    fontSize = 12.sp,
                    color = secondaryText,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (categories.isEmpty()) {
                Text(
                    text = "No category expenses to summarize for this period.",
                    fontSize = 13.sp,
                    color = secondaryText,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            } else {
                categories.forEachIndexed { index, item ->
                    val color = parseCategoryColor(item.colorHex, index)
                    val txLabel = if (item.transactionCount == 1) "transaction" else "transactions"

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
                                .background(color.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = getCategoryIcon(item.name),
                                contentDescription = item.name,
                                tint = color,
                                modifier = Modifier.size(18.dp),
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${item.transactionCount} $txLabel • ${item.percentage}% of total",
                                fontSize = 11.sp,
                                color = secondaryText,
                            )
                        }

                        Text(
                            text = formatCompactCurrency(item.amount, selectedCurrency),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    if (index < categories.lastIndex) {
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
    points: List<MonthlyReportPoint>,
    selectedCurrency: String,
    secondaryText: Color,
) {
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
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
                val netColor = if (point.net >= 0.0) {
                    if (isDarkTheme) IncomeAccentDark else IncomeAccentLight
                } else {
                    if (isDarkTheme) ExpenseAccentDark else ExpenseAccentLight
                }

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
                            text = "In ${formatCompactCurrency(point.income, selectedCurrency)} • Out ${formatCompactCurrency(point.expense, selectedCurrency)}",
                            fontSize = 11.sp,
                            color = secondaryText,
                        )
                    }
                    Text(
                        text = (if (point.net >= 0.0) "+" else "") + formatCompactCurrency(point.net, selectedCurrency),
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
private fun TrendHighlightsCard(
    averageMonthlyExpense: Double,
    peakExpenseMonth: String,
    savingsRatePercent: Int?,
    selectedCurrency: String,
    secondaryText: Color,
) {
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
                    value = formatCompactCurrency(averageMonthlyExpense, selectedCurrency),
                    secondaryText = secondaryText,
                )
                HighlightPill(
                    modifier = Modifier.weight(1f),
                    label = "Peak Month",
                    value = peakExpenseMonth,
                    secondaryText = secondaryText,
                )
                HighlightPill(
                    modifier = Modifier.weight(1f),
                    label = "Savings Rate",
                    value = savingsRatePercent?.let { "$it%" } ?: "-",
                    secondaryText = secondaryText,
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
    secondaryText: Color,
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
                color = secondaryText,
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

private fun parseCategoryColor(colorHex: String?, fallbackIndex: Int): Color {
    if (!colorHex.isNullOrBlank()) {
        try {
            return Color(colorHex.toColorInt())
        } catch (_: IllegalArgumentException) {
            // Fall through to palette color
        }
    }
    return FallbackCategoryColors[fallbackIndex % FallbackCategoryColors.size]
}

private fun getCategoryIcon(categoryName: String): ImageVector {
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

private fun computeNiceMaxValue(rawMax: Float): Float {
    if (rawMax <= 0f) return 100f
    val exponent = floor(log10(rawMax.toDouble()))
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

private fun samplePreviewState(): ReportsUiState = ReportsUiState(
    isLoading = false,
    selectedPeriod = ReportsViewModel.PERIOD_THIS_MONTH,
    selectedTab = ReportTab.OVERVIEW,
    totalIncome = 1800.0,
    totalExpense = 440.0,
    netBalance = 1360.0,
    incomeTrend = "↑ +9% vs last month",
    expenseTrend = "↑ +13% vs last month",
    monthlyPoints = listOf(
        MonthlyReportPoint("Aug", 310.0, 1550.0, 6),
        MonthlyReportPoint("Sep", 420.0, 1600.0, 9),
        MonthlyReportPoint("Oct", 480.0, 1700.0, 11),
        MonthlyReportPoint("Nov", 390.0, 1650.0, 8),
        MonthlyReportPoint("Dec", 440.0, 1800.0, 10),
    ),
    categoryBreakdown = listOf(
        CategoryReportItem(1, "Food & Drink", 192.5, 44, 5, "#735BF2"),
        CategoryReportItem(2, "Transportation", 137.5, 31, 3, "#3E8BF7"),
        CategoryReportItem(3, "Shopping", 110.0, 25, 2, "#FF9838"),
    ),
    averageMonthlyExpense = 408.0,
    peakExpenseMonth = "Oct",
    savingsRatePercent = 76,
    topCategoryName = "Food & Drink",
    topCategoryAmount = 192.5,
    topCategoryPercentage = 44,
)

@Preview(name = "Reports Light", showBackground = true)
@Composable
fun ReportsScreenLightPreview() {
    SmartExpenseTrackerTheme(darkTheme = false) {
        ReportsScreenContent(uiState = samplePreviewState())
    }
}

@Preview(name = "Reports Dark", showBackground = true)
@Composable
fun ReportsScreenDarkPreview() {
    SmartExpenseTrackerTheme(darkTheme = true) {
        ReportsScreenContent(uiState = samplePreviewState())
    }
}
