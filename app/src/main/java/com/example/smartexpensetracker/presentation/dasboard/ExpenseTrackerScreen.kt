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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartexpensetracker.core.common.AppNotification
import com.example.smartexpensetracker.core.common.AppNotificationType
import com.example.smartexpensetracker.core.common.BudgetNotificationHelper
import com.example.smartexpensetracker.core.common.formatCompactCurrency
import com.example.smartexpensetracker.core.common.formatExactCurrency
import com.example.smartexpensetracker.data.local.converter.CategoryType
import com.example.smartexpensetracker.data.local.converter.TransactionType
import com.example.smartexpensetracker.domain.model.Category
import com.example.smartexpensetracker.domain.usecase.BudgetWarningLevel
import com.example.smartexpensetracker.domain.usecase.CategoryBudgetWarning
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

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

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

private fun isTimestampInPeriod(timestamp: Long, period: String): Boolean {
    if (period == "All Time") return true
    val calTx = Calendar.getInstance().apply { timeInMillis = timestamp }
    val calNow = Calendar.getInstance()

    return when (period) {
        "This Month" -> {
            calTx.get(Calendar.YEAR) == calNow.get(Calendar.YEAR) &&
                    calTx.get(Calendar.MONTH) == calNow.get(Calendar.MONTH)
        }
        "Last Month" -> {
            val calLast = Calendar.getInstance().apply { add(Calendar.MONTH, -1) }
            calTx.get(Calendar.YEAR) == calLast.get(Calendar.YEAR) &&
                    calTx.get(Calendar.MONTH) == calLast.get(Calendar.MONTH)
        }
        else -> {
            try {
                val sdf = SimpleDateFormat("MMM yyyy", Locale.US)
                val filterDate = sdf.parse(period)
                if (filterDate != null) {
                    val calFilter = Calendar.getInstance().apply { time = filterDate }
                    calTx.get(Calendar.YEAR) == calFilter.get(Calendar.YEAR) &&
                            calTx.get(Calendar.MONTH) == calFilter.get(Calendar.MONTH)
                } else true
            } catch (e: Exception) {
                true
            }
        }
    }
}

// --- Main Screen ---
@Composable
fun ExpenseTrackerScreen(
    uiState: TransactionUiState = TransactionUiState(),
    selectedCurrency: String = "USD ($)",
    onAddClick: () -> Unit = {},
    onSeeAllTransactionsClick: () -> Unit = {},
    onConfirmAddTransaction: (
        amount: Double,
        type: TransactionType,
        description: String,
        categoryId: Int,
        accountId: Int,
        note: String?
    ) -> Unit = { _, _, _, _, _, _ -> },
    onDismissAddDialog: () -> Unit = {},
    onViewReportsClick: () -> Unit = {},
    onNavigateTab: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val historyVersion by BudgetNotificationHelper.historyVersion.collectAsState()
    val notificationHistory = remember(historyVersion) {
        BudgetNotificationHelper.getNotificationHistory(context)
    }
    val hasUnreadNotifications = remember(historyVersion) {
        BudgetNotificationHelper.getUnreadCount(context) > 0
    }

    var selectedPeriod by remember { mutableStateOf("This Month") }
    var showMonthYearPicker by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }

    val filteredTxList = remember(uiState.transactions, selectedPeriod) {
        uiState.transactions.filter { isTimestampInPeriod(it.date, selectedPeriod) }
    }

    val totalIncomeAmount = remember(filteredTxList) {
        filteredTxList
            .filter { it.transactionType == TransactionType.INCOME }
            .sumOf { it.amount } / 100.0
    }

    val totalExpenseAmount = remember(filteredTxList) {
        filteredTxList
            .filter { it.transactionType == TransactionType.EXPENSE }
            .sumOf { it.amount } / 100.0
    }

    val totalBalanceAmount = remember(uiState.totalBalance) {
        uiState.totalBalance
    }

    val categories = remember(filteredTxList, uiState.categories, selectedCurrency) {
        val expenseTxList = filteredTxList.filter { it.transactionType == TransactionType.EXPENSE }
        val sumExpense = expenseTxList.sumOf { it.amount } / 100.0

        val sourceCategories = if (uiState.categories.isNotEmpty()) {
            uiState.categories.filter { it.type == CategoryType.EXPENSE }
        } else {
            emptyList()
        }

        sourceCategories.map { cat ->
            val catSum = expenseTxList.filter { it.categoryId == cat.categoryId }.sumOf { it.amount } / 100.0
            val pct = if (sumExpense > 0) ((catSum / sumExpense) * 100).toInt() else 0
            val colorHex = cat.color ?: "#7047EB"
            val parsedColor = try {
                Color(android.graphics.Color.parseColor(colorHex))
            } catch (e: Exception) {
                Color(0xFF7047EB)
            }
            ExpenseCategory(
                name = cat.categoryName,
                percentage = pct,
                amount = formatCompactCurrency(catSum, selectedCurrency),
                color = parsedColor
            )
        }
    }

    val transactions = remember(filteredTxList, uiState.categories, selectedCurrency) {
        filteredTxList.take(6).map { tx ->
            val cat = uiState.categories.find { it.categoryId == tx.categoryId }
            val isIncome = tx.transactionType == TransactionType.INCOME
            val amtInDollars = tx.amount / 100.0
            val amtStr = (if (isIncome) "+" else "-") + formatCompactCurrency(amtInDollars, selectedCurrency)
            val icon = if (isIncome) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward
            val iconTint = if (isIncome) GreenIncome else Color(0xFF7047EB)
            val iconBg = if (isIncome) GreenBgLight else Color(0xFFF3EFFF)

            TransactionItem(
                title = tx.description.ifBlank { cat?.categoryName ?: "Transaction" },
                dateTime = formatDate(tx.date),
                amount = amtStr,
                isIncome = isIncome,
                icon = icon,
                iconTint = iconTint,
                iconBg = iconBg
            )
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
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
                item {
                    TopAppBarSection(
                        hasAlerts = uiState.hasBudgetWarnings || hasUnreadNotifications,
                        onNotificationsClick = {
                            BudgetNotificationHelper.markAllRead(context)
                            showNotificationsDialog = true
                        }
                    )
                }
                item { GreetingSection(userName = uiState.userName) }
                item {
                    BalanceCard(
                        balance = totalBalanceAmount,
                        selectedCurrency = selectedCurrency,
                        selectedPeriod = selectedPeriod,
                        onPeriodSelected = { period ->
                            if (period == "Select Month & Year") {
                                showMonthYearPicker = true
                            } else {
                                selectedPeriod = period
                            }
                        }
                    )
                }
                item {
                    IncomeExpenseRow(
                        income = totalIncomeAmount,
                        expense = totalExpenseAmount,
                        selectedCurrency = selectedCurrency
                    )
                }
                item {
                    ExpenseOverviewSection(
                        categories = categories,
                        onViewDetailsClick = onViewReportsClick
                    )
                }
                item {
                    SmartInsightCard(
                        message = "You spent ${formatCompactCurrency(totalExpenseAmount, selectedCurrency)} during $selectedPeriod. Track categories to stay within budget!"
                    )
                }
                item {
                    RecentTransactionsSection(
                        transactions = transactions,
                        onSeeAllClick = onSeeAllTransactionsClick
                    )
                }
            }
        }

        if (showMonthYearPicker) {
            MonthYearPickerDialog(
                onDismiss = { showMonthYearPicker = false },
                onMonthYearSelected = { monthYearStr ->
                    selectedPeriod = monthYearStr
                }
            )
        }

        if (showNotificationsDialog) {
            BudgetAlertsDialog(
                warnings = uiState.activeWarnings,
                history = notificationHistory,
                selectedCurrency = selectedCurrency,
                onClearHistory = { BudgetNotificationHelper.clearHistory(context) },
                onDismiss = { showNotificationsDialog = false },
                onOpenBudget = {
                    showNotificationsDialog = false
                    onNavigateTab("budget")
                }
            )
        }
    }
}

@Composable
fun TopAppBarSection(
    hasAlerts: Boolean = false,
    onNotificationsClick: () -> Unit = {}
) {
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
                color = MaterialTheme.colorScheme.onBackground,
                lineHeight = 18.sp
            )
        }

        Box(contentAlignment = Alignment.TopEnd) {
            IconButton(onClick = onNotificationsClick) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notifications",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(26.dp)
                )
            }
            if (hasAlerts) {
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
}

@Composable
private fun BudgetAlertsDialog(
    warnings: List<CategoryBudgetWarning>,
    history: List<AppNotification>,
    selectedCurrency: String,
    onClearHistory: () -> Unit,
    onDismiss: () -> Unit,
    onOpenBudget: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Notifications",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (history.isNotEmpty()) {
                    TextButton(onClick = onClearHistory) {
                        Text(
                            text = "Clear All",
                            fontSize = 12.sp,
                            color = PurplePrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        },
        text = {
            if (warnings.isEmpty() && history.isEmpty()) {
                Text(
                    text = "No notifications yet. Add a transaction or set a budget to see alerts here.",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (warnings.isNotEmpty()) {
                        Text(
                            text = "Active Budget Alerts",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                        warnings.forEach { warning ->
                            val isOver = warning.warningLevel == BudgetWarningLevel.OVER_BUDGET_100
                            val pct = (warning.percentage * 100).toInt()
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isOver) RedBgLight else Color(0xFFFFF7ED),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = if (isOver) {
                                            "Over Budget: ${warning.categoryName}"
                                        } else {
                                            "Budget Warning: ${warning.categoryName}"
                                        },
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isOver) Color(0xFFB91C1C) else Color(0xFFB45309)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "$pct% used (${formatCompactCurrency(warning.spentDollars, selectedCurrency)} / ${formatCompactCurrency(warning.limitDollars, selectedCurrency)})",
                                        fontSize = 12.sp,
                                        color = Color(0xFF374151)
                                    )
                                }
                            }
                        }
                    }

                    if (history.isNotEmpty()) {
                        Text(
                            text = "Recent Activity",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                        history.forEach { item ->
                            val accentColor = when (item.type) {
                                AppNotificationType.OVER_BUDGET -> RedExpense
                                AppNotificationType.BUDGET_WARNING -> Color(0xFFD97706)
                                AppNotificationType.BUDGET_SAVED -> PurplePrimary
                                AppNotificationType.TRANSACTION -> GreenIncome
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item.title,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = accentColor,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = formatDate(item.timestamp),
                                            fontSize = 10.sp,
                                            color = TextSecondary
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = item.message,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onOpenBudget,
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("View Budgets", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = TextSecondary)
            }
        }
    )
}

@Composable
fun GreetingSection(userName: String = "User") {
    Column {
        Text(
            text = "Hello, $userName 👋",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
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
fun BalanceCard(
    balance: Double = 1250.0,
    selectedCurrency: String = "USD ($)",
    selectedPeriod: String = "This Month",
    onPeriodSelected: (String) -> Unit = {}
) {
    var isBalanceVisible by remember { mutableStateOf(true) }
    var dropdownExpanded by remember { mutableStateOf(false) }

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

                Box {
                    Surface(
                        color = Color.White.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.clickable { dropdownExpanded = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedPeriod,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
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

                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        listOf("This Month", "Last Month", "Select Month & Year", "All Time").forEach { period ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (period.contains("Select Month")) {
                                            Icon(
                                                imageVector = Icons.Default.CalendarMonth,
                                                contentDescription = null,
                                                tint = PurplePrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                        }
                                        Text(period)
                                    }
                                },
                                onClick = {
                                    onPeriodSelected(period)
                                    dropdownExpanded = false
                                }
                            )
                        }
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
                        text = if (isBalanceVisible) formatExactCurrency(balance, selectedCurrency) else "••••••••",
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Opening + all-time income − expense",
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
fun MonthYearPickerDialog(
    onDismiss: () -> Unit,
    onMonthYearSelected: (String) -> Unit
) {
    var selectedYear by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.YEAR)) }
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val primaryPurple = Color(0xFF7047EB)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { selectedYear -= 1 }) {
                    Icon(imageVector = Icons.Default.ChevronLeft, contentDescription = "Prev Year")
                }
                Text(
                    text = "$selectedYear",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(onClick = { selectedYear += 1 }) {
                    Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Next Year")
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Select Month & Year",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Gray
                )

                val rows = months.chunked(3)
                rows.forEach { rowMonths ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowMonths.forEach { monthName ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = primaryPurple.copy(alpha = 0.1f),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        onMonthYearSelected("$monthName $selectedYear")
                                        onDismiss()
                                    }
                            ) {
                                Text(
                                    text = monthName,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryPurple,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun IncomeExpenseRow(
    income: Double = 1800.0,
    expense: Double = 550.0,
    selectedCurrency: String = "USD ($)"
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        StatCard(
            modifier = Modifier.weight(1f),
            title = "Total Income",
            amount = formatCompactCurrency(income, selectedCurrency),
            trend = "↑ +8%",
            trendColor = GreenIncome,
            icon = Icons.Default.ArrowDownward,
            iconColor = GreenIncome,
            iconBg = Color(0xFFE6F7ED),
            cardBg = MaterialTheme.colorScheme.surface
        )
        StatCard(
            modifier = Modifier.weight(1f),
            title = "Total Expense",
            amount = formatCompactCurrency(expense, selectedCurrency),
            trend = "↑ +12%",
            trendColor = RedExpense,
            icon = Icons.Default.ArrowUpward,
            iconColor = RedExpense,
            iconBg = Color(0xFFFDE8E8),
            cardBg = MaterialTheme.colorScheme.surface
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
                    color = MaterialTheme.colorScheme.onSurface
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
        color = MaterialTheme.colorScheme.surface,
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
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Category breakdown",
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

            val totalPct = categories.sumOf { it.percentage }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
            ) {
                if (totalPct > 0) {
                    categories.filter { it.percentage > 0 }.forEach { category ->
                        Box(
                            modifier = Modifier
                                .weight(category.percentage.toFloat())
                                .fillMaxSize()
                                .background(category.color)
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFE5E7EB))
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (categories.isEmpty()) {
                Text(
                    text = "No expenses recorded in this period.",
                    fontSize = 13.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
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
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = category.amount,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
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
fun RecentTransactionsSection(
    transactions: List<TransactionItem>,
    onSeeAllClick: () -> Unit = {}
) {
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
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "See All",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = PurplePrimary,
                modifier = Modifier.clickable { onSeeAllClick() }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (transactions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No transactions recorded for this period.\nTap (+) to add a transaction!",
                            fontSize = 14.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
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
                color = MaterialTheme.colorScheme.onSurface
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
            color = if (item.isIncome) GreenIncome else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ExpenseTrackerScreenPreview() {
    MaterialTheme {
        ExpenseTrackerScreen()
    }
}
