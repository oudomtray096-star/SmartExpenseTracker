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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartexpensetracker.core.common.formatCompactCurrency

// --- Data Models ---
data class ExpenseCategory(
    val name: String,
    val percentage: Int,
    val amount: String,
    val color: Color
)

data class TransactionItem(
    val title: String,
    val dateTime: String,
    val amount: String,
    val isIncome: Boolean,
    val icon: ImageVector,
    val iconTint: Color,
    val iconBg: Color
)

// --- Color Palette ---
val BgLight = Color(0xFFF6F7FB)
val TextPrimary = Color(0xFF1E1E2D)
val TextSecondary = Color(0xFF7A7E9A)
val PurplePrimary = Color(0xFF7047EB)
val PurpleGradientStart = Color(0xFF6B4EE6)
val PurpleGradientEnd = Color(0xFF9066FF)
val GreenIncome = Color(0xFF10B981)
val GreenBgLight = Color(0xFFE6F7ED)
val RedExpense = Color(0xFFEF4444)
val RedBgLight = Color(0xFFFDE8E8)

// --- Main Screen ---
@Composable
fun ExpenseTrackerScreen(
    onAddClick: () -> Unit,
    onViewReportsClick: () -> Unit,
    onNavigateTab: (String) -> Unit
) {
    val categories = remember {
        listOf(
            ExpenseCategory("Food & Drink", 35, "$192.50", Color(0xFF7047EB)),
            ExpenseCategory("Transportation", 25, "$137.50", Color(0xFF3B82F6)),
            ExpenseCategory("Shopping", 20, "$110.00", Color(0xFFFF9838)),
            ExpenseCategory("Entertainment", 15, "$82.50", Color(0xFF10B981)),
            ExpenseCategory("Others", 5, "$27.50", Color(0xFF6B7280))
        )
    }

    val transactions = remember {
        listOf(
            TransactionItem(
                "Lunch at Restaurant",
                "Dec 4, 2026 • 12:30 PM",
                "-$5.50",
                false,
                Icons.Default.Restaurant,
                Color(0xFF7047EB),
                Color(0xFFF3EFFF)
            ),
            TransactionItem(
                "Bus Ticket",
                "Dec 4, 2026 • 08:15 AM",
                "-$1.25",
                false,
                Icons.Default.DirectionsBus,
                Color(0xFF3B82F6),
                Color(0xFFEFF6FF)
            ),
            TransactionItem(
                "Shoes",
                "Dec 3, 2026 • 06:20 PM",
                "-$45.00",
                false,
                Icons.Default.ShoppingBag,
                Color(0xFFFF9838),
                Color(0xFFFFF7ED)
            ),
            TransactionItem(
                "Freelance Payment",
                "Dec 3, 2026 • 03:10 PM",
                "+$200",
                true,
                Icons.Default.ArrowDownward,
                GreenIncome,
                GreenBgLight
            )
        )
    }

    Scaffold(
        containerColor = BgLight,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = PurplePrimary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .offset(y = 12.dp)
                    .size(56.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(28.dp))
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color(0xFFECE9FC).copy(alpha = 0.6f),
                    radius = size.width * 0.45f,
                    center = Offset(size.width * 0.95f, size.height * 0.05f)
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
            ) {
                item { TopAppBarSection() }
                item { GreetingSection() }
                item { BalanceCard() }
                item { IncomeExpenseRow() }
                item {
                    ExpenseOverviewSection(
                        categories = categories,
                        onViewDetailsClick = onViewReportsClick
                    )
                }
                item {
                    SmartInsightCard(
                        message = "You spent $230 on Food & Drinks this month. Setting a $300 budget limit can save you up to $70!"
                    )
                }
                item { RecentTransactionsSection(transactions = transactions) }
            }
        }
    }
}

@Composable
fun TopAppBarSection() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(listOf(PurpleGradientStart, PurpleGradientEnd))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBalanceWallet,
                    contentDescription = "Logo",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Smart Expense\nTracker",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                lineHeight = 18.sp
            )
        }

        Box(contentAlignment = Alignment.TopEnd) {
            IconButton(onClick = { }) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notifications",
                    tint = TextPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, end = 10.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(RedExpense)
            )
        }
    }
}

@Composable
fun GreetingSection() {
    Column {
        Text(
            text = "Hello, Odom 👋",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Let's track your money today!",
            fontSize = 14.sp,
            color = TextSecondary
        )
    }
}

@Composable
fun BalanceCard() {
    var isBalanceVisible by remember { mutableStateOf(true) }
    val totalBalance = 1250.0

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(24.dp), spotColor = PurplePrimary.copy(alpha = 0.3f))
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.horizontalGradient(listOf(PurpleGradientStart, PurpleGradientEnd))
            )
            .padding(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { isBalanceVisible = !isBalanceVisible }
                ) {
                    Icon(
                        imageVector = if (isBalanceVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                        contentDescription = "Toggle Balance",
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Total Balance",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Surface(
                    color = Color.White.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "This Month",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Select Period",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = if (isBalanceVisible) formatCompactCurrency(totalBalance) else "••••••••",
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "↑ +$120 vs last month",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                }

                Canvas(
                    modifier = Modifier
                        .width(120.dp)
                        .height(50.dp)
                ) {
                    val path = Path().apply {
                        moveTo(0f, size.height * 0.85f)
                        cubicTo(
                            size.width * 0.25f, size.height * 0.4f,
                            size.width * 0.45f, size.height * 0.75f,
                            size.width * 0.65f, size.height * 0.45f
                        )
                        quadraticTo(
                            size.width * 0.8f, size.height * 0.35f,
                            size.width * 0.95f, size.height * 0.1f
                        )
                    }
                    drawPath(
                        path = path,
                        color = Color.White.copy(alpha = 0.8f),
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 4.dp.toPx(),
                        center = Offset(size.width * 0.95f, size.height * 0.1f)
                    )
                }
            }
        }
    }
}

@Composable
fun IncomeExpenseRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        StatCard(
            modifier = Modifier.weight(1f),
            title = "Total Income",
            amount = formatCompactCurrency(1800.0),
            trend = "↑ +8%",
            trendColor = GreenIncome,
            icon = Icons.Default.ArrowDownward,
            iconColor = GreenIncome,
            iconBg = Color(0xFFE6F7ED),
            cardBg = Color.White
        )
        StatCard(
            modifier = Modifier.weight(1f),
            title = "Total Expense",
            amount = formatCompactCurrency(550.0),
            trend = "↑ +12%",
            trendColor = RedExpense,
            icon = Icons.Default.ArrowUpward,
            iconColor = RedExpense,
            iconBg = Color(0xFFFDE8E8),
            cardBg = Color.White
        )
    }
}

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    title: String,
    amount: String,
    trend: String,
    trendColor: Color,
    icon: ImageVector,
    iconColor: Color,
    iconBg: Color,
    cardBg: Color
) {
    Surface(
        modifier = modifier,
        color = cardBg,
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = title, fontSize = 12.sp, color = TextSecondary)
                Text(
                    text = amount,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = trend,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = trendColor
                )
            }
        }
    }
}

@Composable
fun ExpenseOverviewSection(
    categories: List<ExpenseCategory>,
    onViewDetailsClick: () -> Unit
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Expense Overview",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Monthly category breakdown",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                Row(
                    modifier = Modifier.clickable { onViewDetailsClick() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Details",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PurplePrimary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Details",
                        tint = PurplePrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Multi-segment Category Progress Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
            ) {
                categories.forEach { category ->
                    Box(
                        modifier = Modifier
                            .weight(category.percentage.toFloat())
                            .fillMaxSize()
                            .background(category.color)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Category Items List
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                categories.forEach { category ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(category.color)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = category.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = category.amount,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${category.percentage}%",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SmartInsightCard(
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
                        text = "💡 Smart AI Insight",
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
                        text = "Recommendation",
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
fun RecentTransactionsSection(transactions: List<TransactionItem>) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent Transactions",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "See All",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = PurplePrimary,
                modifier = Modifier.clickable { }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            color = Color.White,
            shape = RoundedCornerShape(24.dp),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                transactions.forEachIndexed { index, item ->
                    TransactionRow(item = item)
                    if (index < transactions.size - 1) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 10.dp),
                            thickness = 0.5.dp,
                            color = Color(0xFFF0F0F5)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionRow(item: TransactionItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(item.iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                tint = item.iconTint,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.dateTime,
                fontSize = 12.sp,
                color = TextSecondary
            )
        }

        Text(
            text = item.amount,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = if (item.isIncome) GreenIncome else TextPrimary
        )
    }
}
