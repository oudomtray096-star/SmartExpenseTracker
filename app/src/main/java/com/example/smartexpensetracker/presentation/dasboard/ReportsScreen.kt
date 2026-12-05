package com.example.smartexpensetracker.presentation.dasboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Schedule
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
                "$192.50",
                Icons.Default.Restaurant,
                Color(0xFF5D46E8),
                Color(0xFFECE9FC)
            ),
            RecentReportRow(
                "Transportation",
                "18 transactions • 25% of total",
                "$137.50",
                Icons.Default.DirectionsBus,
                Color(0xFF3E8BF7),
                Color(0xFFE5F0FE)
            ),
            RecentReportRow(
                "Shopping",
                "12 transactions • 20% of total",
                "$110.00",
                Icons.Default.ShoppingBag,
                Color(0xFFE54D5E),
                Color(0xFFFCEEEF)
            )
        )
    }

    Scaffold(
        containerColor = BgLight,
        bottomBar = {
            ReportsBottomBar(
                selectedIndex = 1,
                onTabSelected = { index ->
                    val route = when (index) {
                        0 -> "home"
                        1 -> "reports"
                        2 -> "budget"
                        else -> "settings"
                    }
                    onNavigateTab(route)
                }
            )
        }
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
                item { ReportsIncomeExpenseRow() }
                item { SpendingOverviewCard(points = monthlyData) }
                item { CategoryAndInsightsRow(categories = categories) }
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
                    color = TextPrimary
                )
                Text(
                    text = "Track your spending habits",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
        }

        Surface(
            color = Color.White,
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
                    tint = TextPrimary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "This Month",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = TextPrimary,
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
        color = Color.White.copy(alpha = 0.85f),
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
                val contentColor = if (isSelected) Color.White else TextPrimary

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
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = contentColor
                    )
                }
            }
        }
    }
}

@Composable
fun ReportsIncomeExpenseRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SummaryMetricCard(
            modifier = Modifier.weight(1f),
            title = "Total Income",
            amount = "$1,800.00",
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
            amount = "$550.00",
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
        color = Color.White,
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
                        color = TextPrimary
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
                val yLabels = listOf("$0", "$0.5k", "$1k", "$1.5k", "$2k")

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
fun CategoryAndInsightsRow(categories: List<ReportCategoryItem>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(22.dp),
            shadowElevation = 2.dp,
            modifier = Modifier
                .weight(1.65f)
                .fillMaxHeight()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.PieChart,
                        contentDescription = null,
                        tint = PurplePrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Expense by Category",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier.size(86.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 17.dp.toPx()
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
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Total",
                                fontSize = 9.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { cat ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = cat.icon,
                                    contentDescription = null,
                                    tint = cat.color,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = cat.name,
                                    fontSize = 10.sp,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${cat.percentage}%",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        Surface(
            color = Color.White,
            shape = RoundedCornerShape(22.dp),
            shadowElevation = 2.dp,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Lightbulb,
                        contentDescription = null,
                        tint = PurplePrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Insights",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                InsightBox(
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    iconTint = PurplePrimary,
                    iconBg = PurpleSoft,
                    text = "Your spending increased by 12% compared to last month."
                )
                InsightBox(
                    icon = Icons.Default.CheckCircle,
                    iconTint = GreenIncome,
                    iconBg = GreenBgLight,
                    text = "You saved $120.00 this month!"
                )
                InsightBox(
                    icon = Icons.Default.Star,
                    iconTint = Color(0xFFFFB020),
                    iconBg = Color(0xFFFFF6E0),
                    text = "Food & Drink is your top spending category (35%)."
                )
            }
        }
    }
}

@Composable
private fun InsightBox(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    text: String
) {
    Surface(
        color = BgLight,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(12.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                fontSize = 9.5.sp,
                lineHeight = 13.sp,
                color = TextPrimary
            )
        }
    }
}

@Composable
fun RecentReportsCard(reports: List<RecentReportRow>) {
    Surface(
        color = Color.White,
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
                        text = "Recent Reports",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { }
                ) {
                    Text(
                        text = "View All",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PurplePrimary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = PurplePrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            reports.forEachIndexed { index, report ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(report.iconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = report.icon,
                            contentDescription = report.title,
                            tint = report.iconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = report.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Text(
                            text = report.subtitle,
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                    Text(
                        text = report.amount,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (index < reports.lastIndex) {
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = Color(0xFFECEEF5)
                    )
                }
            }
        }
    }
}

@Composable
fun ReportsBottomBar(
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit
) {
    val items = listOf(
        Pair("Home", Icons.Default.Home),
        Pair("Reports", Icons.Default.BarChart),
        Pair("Budget", Icons.Default.AccountBalanceWallet),
        Pair("Settings", Icons.Default.Settings)
    )

    Surface(
        color = Color.White,
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, (label, icon) ->
                val isSelected = selectedIndex == index
                val color = if (isSelected) PurplePrimary else TextSecondary

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onTabSelected(index) }
                        .padding(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = color,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = color
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(2.5.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(PurplePrimary)
                        )
                    } else {
                        Spacer(modifier = Modifier.height(2.5.dp))
                    }
                }
            }
        }
    }
}

@Preview(name = "Tecno Pova 5",
    device = "spec:width=1080px,height=2460px,dpi=396",
    showSystemUi = true)
@Composable
fun PreviewReportsScreen() {
    MaterialTheme {
        ReportsScreen()
    }
}