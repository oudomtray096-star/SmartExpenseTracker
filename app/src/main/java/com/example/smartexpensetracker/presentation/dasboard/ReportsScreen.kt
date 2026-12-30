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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartexpensetracker.core.common.formatCompactCurrency

// --- Data Models ---
data class MonthlySpendingPoint(
    val month: String,
    val expense: Float,
    val income: Float
)

data class ReportCategoryItem(
    val name: String,
    val percentage: Int,
    val icon: ImageVector,
    val color: Color
)

data class RecentReportRow(
    val title: String,
    val subtitle: String,
    val amount: String,
    val icon: ImageVector,
    val iconTint: Color,
    val iconBg: Color
)

// --- Shared Theme Colors ---
val PurpleSoft = Color(0xFFECE9FC)
val PurpleBar = Color(0xFF7A63F7)
val PurpleBarLight = Color(0xFFDAD5FA)

@Composable
fun ReportsScreen(
    uiState: TransactionUiState = TransactionUiState(),
    selectedCurrency: String = "USD ($)",
    onNavigateTab: (String) -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val filterTabs = listOf(
        Pair("Overview", Icons.Default.PieChart),
        Pair("By Category", Icons.Outlined.GridView),
        Pair("By Time", Icons.Outlined.Schedule),
        Pair("Trend", Icons.AutoMirrored.Filled.TrendingUp)
    )

    val monthlyData = remember {
        listOf(
            MonthlySpendingPoint("Jun", 420f, 1580f),
            MonthlySpendingPoint("Jul", 500f, 1720f),
            MonthlySpendingPoint("Aug", 590f, 1800f),
            MonthlySpendingPoint("Sep", 490f, 1800f),
            MonthlySpendingPoint("Nov", 550f, 1800f)
        )
    }

    val categories = remember {
        listOf(
            ReportCategoryItem("Food & Drink", 35, Icons.Default.Restaurant, Color(0xFF735BF2)),
            ReportCategoryItem("Transportation", 25, Icons.Default.DirectionsBus, Color(0xFF3E8BF7)),
            ReportCategoryItem("Shopping", 20, Icons.Default.ShoppingBag, Color(0xFFFF9838)),
            ReportCategoryItem("Entertainment", 15, Icons.Default.SportsEsports, Color(0xFF43B97F)),
            ReportCategoryItem("Others", 5, Icons.Default.Circle, Color(0xFFA5B4CB))
        )
    }

    val recentReports = remember {
        listOf(
            RecentReportRow(
                "Food & Drink",
                "120 transactions • 35% of total",
                formatCompactCurrency(192.50, selectedCurrency),
                Icons.Default.Restaurant,
                Color(0xFF5D46E8),
                Color(0xFFECE9FC)
            ),
            RecentReportRow(
                "Transportation",
                "18 transactions • 25% of total",
                formatCompactCurrency(137.50, selectedCurrency),
                Icons.Default.DirectionsBus,
                Color(0xFF3E8BF7),
                Color(0xFFE5F0FE)
            ),
            RecentReportRow(
                "Shopping",
                "12 transactions • 20% of total",
                formatCompactCurrency(110.00, selectedCurrency),
                Icons.Default.ShoppingBag,
                Color(0xFFE54D5E),
                Color(0xFFFCEEEF)
            )
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = PurpleSoft.copy(alpha = 0.65f),
                    radius = size.width * 0.35f,
                    center = Offset(size.width * 0.65f, 0f)
                )
                drawCircle(
                    color = PurpleSoft.copy(alpha = 0.55f),
                    radius = size.width * 0.38f,
                    center = Offset(size.width * 0.98f, size.height * 0.14f)
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 14.dp, bottom = 24.dp)
            ) {
                item { ReportsHeader() }
                item {
                    FilterChipsRow(
                        tabs = filterTabs,
                        selectedIndex = selectedTab,
                        onSelect = { selectedTab = it }
                    )
                }
                item {
                    ReportsIncomeExpenseRow(
                        income = uiState.totalIncome,
                        expense = uiState.totalExpense,
                        selectedCurrency = selectedCurrency
                    )
                }
                item { SpendingOverviewCard(points = monthlyData) }
                item { ExpenseByCategoryCard(categories = categories) }
                item {
                    ReportSmartInsightCard(
                        message = "Food & Drink is your largest expense category. Setting a category budget could save you up to $70 this month!"
                    )
                }
                item { RecentReportsCard(reports = recentReports) }
            }
        }
    }
}

@Composable
fun ReportsHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(PurpleSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.BarChart,
                    contentDescription = "Reports",
                    tint = PurplePrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Reports",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Track your spending habits",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(20.dp),
            shadowElevation = 1.dp,
            modifier = Modifier.clickable { }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "This Month",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun FilterChipsRow(
    tabs: List<Pair<String, ImageVector>>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isSelected) Color.White else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = contentColor
                    )
                }
            }
        }
    }
}

@Composable
fun ReportsIncomeExpenseRow(
    income: Double = 1800.0,
    expense: Double = 550.0,
    selectedCurrency: String = "USD ($)"
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SummaryMetricCard(
            modifier = Modifier.weight(1f),
            title = "Total Income",
            amount = formatCompactCurrency(income, selectedCurrency),
            trend = "↑ +8% vs last month",
            trendColor = GreenIncome,
            icon = Icons.Default.ArrowDownward,
            iconTint = GreenIncome,
            iconBg = Color(0xFFD6F3E4),
            cardBg = GreenBgLight
        )
        SummaryMetricCard(
            modifier = Modifier.weight(1f),
            title = "Total Expense",
            amount = formatCompactCurrency(expense, selectedCurrency),
            trend = "↑ +12% vs last month",
            trendColor = RedExpense,
            icon = Icons.Default.ArrowUpward,
            iconTint = RedExpense,
            iconBg = Color(0xFFFAD8DC),
            cardBg = RedBgLight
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
    cardBg: Color
) {
    Surface(
        modifier = modifier,
        color = cardBg,
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(text = title, fontSize = 11.sp, color = TextSecondary)
                Text(
                    text = amount,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = trend,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = trendColor
                )
            }
        }
    }
}

@Composable
fun SpendingOverviewCard(points: List<MonthlySpendingPoint>) {
    val textMeasurer = rememberTextMeasurer()

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = null,
                        tint = PurplePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Spending Overview",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    LegendDot(color = PurplePrimary, label = "Expense")
                    Spacer(modifier = Modifier.width(12.dp))
                    LegendDot(color = PurpleBarLight, label = "Income")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
            ) {
                val leftPadding = 38.dp.toPx()
                val bottomPadding = 24.dp.toPx()
                val topPadding = 12.dp.toPx()
                val chartWidth = size.width - leftPadding
                val chartHeight = size.height - bottomPadding - topPadding
                val maxVal = 2000f

                val yLevels = listOf(0f, 500f, 1000f, 1500f, 2000f)
                val yLabels = listOf("$0", "$500", "$1k", "$1.5k", "$2k")

                yLevels.forEachIndexed { idx, value ->
                    val y = topPadding + chartHeight * (1f - value / maxVal)
                    drawLine(
                        color = Color(0xFFF0F1F8),
                        start = Offset(leftPadding, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                    val labelLayout = textMeasurer.measure(
                        text = yLabels[idx],
                        style = TextStyle(fontSize = 10.sp, color = TextSecondary)
                    )
                    drawText(
                        textLayoutResult = labelLayout,
                        topLeft = Offset(0f, y - labelLayout.size.height / 2f)
                    )
                }

                val slotWidth = chartWidth / points.size
                val barWidth = 14.dp.toPx()
                val linePoints = mutableListOf<Offset>()

                points.forEachIndexed { index, point ->
                    val centerX = leftPadding + slotWidth * index + slotWidth / 2f

                    val incomeHeight = (point.income / maxVal) * chartHeight
                    drawRoundRect(
                        color = PurpleBarLight.copy(alpha = 0.7f),
                        topLeft = Offset(centerX + 2.dp.toPx(), topPadding + chartHeight - incomeHeight),
                        size = Size(barWidth, incomeHeight),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )

                    val expenseHeight = (point.expense / maxVal) * chartHeight
                    drawRoundRect(
                        color = PurpleBar,
                        topLeft = Offset(centerX - barWidth - 2.dp.toPx(), topPadding + chartHeight - expenseHeight),
                        size = Size(barWidth, expenseHeight),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )

                    val lineY = topPadding + chartHeight - ((point.expense + 120f) / maxVal) * chartHeight
                    linePoints.add(Offset(centerX, lineY))

                    val monthLayout = textMeasurer.measure(
                        text = point.month,
                        style = TextStyle(fontSize = 11.sp, color = TextSecondary)
                    )
                    drawText(
                        textLayoutResult = monthLayout,
                        topLeft = Offset(centerX - monthLayout.size.width / 2f, topPadding + chartHeight + 6.dp.toPx())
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
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                linePoints.forEachIndexed { idx, pt ->
                    val isLast = idx == linePoints.lastIndex
                    drawCircle(
                        color = if (isLast) PurplePrimary else Color.White,
                        radius = 4.5.dp.toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = PurplePrimary,
                        radius = 4.5.dp.toPx(),
                        center = pt,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }

                val lastPt = linePoints.last()
                val badgeWidth = 58.dp.toPx()
                val badgeHeight = 22.dp.toPx()
                val badgeLeft = (lastPt.x - badgeWidth / 2f).coerceAtMost(size.width - badgeWidth)
                val badgeTop = lastPt.y - badgeHeight - 12.dp.toPx()

                drawRoundRect(
                    color = PurplePrimary,
                    topLeft = Offset(badgeLeft, badgeTop),
                    size = Size(badgeWidth, badgeHeight),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )

                val badgeText = textMeasurer.measure(
                    text = "$550.00",
                    style = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                )
                drawText(
                    textLayoutResult = badgeText,
                    topLeft = Offset(
                        badgeLeft + (badgeWidth - badgeText.size.width) / 2f,
                        badgeTop + (badgeHeight - badgeText.size.height) / 2f
                    )
                )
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
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(text = label, fontSize = 11.sp, color = TextSecondary)
    }
}

@Composable
fun ExpenseByCategoryCard(categories: List<ReportCategoryItem>) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.PieChart,
                        contentDescription = null,
                        tint = PurplePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Expense by Category",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = "5 Categories",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.size(105.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 20.dp.toPx()
                        var startAngle = -90f
                        categories.forEach { cat ->
                            val sweep = (cat.percentage / 100f) * 360f
                            drawArc(
                                color = cat.color,
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f),
                                size = Size(size.width - strokeWidth, size.height - strokeWidth),
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                            )
                            startAngle += sweep
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$550",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Total",
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    categories.forEach { cat ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(cat.color)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = cat.name,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${cat.percentage}%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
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
    onActionClick: () -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFFF4F0FF),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF8E1)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = "Insight",
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "💡 AI Financial Insight",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F1D2B)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFE9E2FF)
                ) {
                    Text(
                        text = "Top Advice",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF7047EB),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = message,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF374151)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onActionClick,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7047EB)),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                modifier = Modifier.height(38.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Set Category Budget",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Action",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun RecentReportsCard(reports: List<RecentReportRow>) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = PurplePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Category Report Summary",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            reports.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(item.iconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            tint = item.iconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = item.subtitle,
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }

                    Text(
                        text = item.amount,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (index < reports.size - 1) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        thickness = 0.5.dp,
                        color = Color(0xFFF0F0F5)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ReportsScreenPreview() {
    MaterialTheme {
        ReportsScreen()
    }
}
