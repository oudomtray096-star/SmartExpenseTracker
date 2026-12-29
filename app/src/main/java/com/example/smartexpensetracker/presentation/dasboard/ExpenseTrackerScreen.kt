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
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.smartexpensetracker.data.local.converter.CategoryType
import com.example.smartexpensetracker.data.local.converter.TransactionType
import com.example.smartexpensetracker.domain.model.Transaction
import com.example.smartexpensetracker.domain.usecase.BudgetWarningLevel
import com.example.smartexpensetracker.presentation.transaction.AddTransactionDialog
import com.example.smartexpensetracker.presentation.transaction.TransactionUiState
import java.text.SimpleDateFormat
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
    val id: Int,
    val title: String,
    val dateTime: String,
    val amount: String,
    val isIncome: Boolean,
    val icon: ImageVector,
    val iconTint: Color,
    val iconBg: Color,
    val rawTransaction: Transaction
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
    uiState: TransactionUiState = TransactionUiState(),
    onAddClick: () -> Unit = {},
    onTransactionClick: (Transaction) -> Unit = {},
    onConfirmAddTransaction: (
        amountDollars: Double,
        type: TransactionType,
        description: String,
        categoryId: Int,
        accountId: Int,
        note: String?
    ) -> Unit = { _, _, _, _, _, _ -> },
    onConfirmUpdateTransaction: (
        transactionId: Int,
        amountDollars: Double,
        type: TransactionType,
        description: String,
        categoryId: Int,
        accountId: Int,
        note: String?
    ) -> Unit = { _, _, _, _, _, _, _ -> },
    onDeleteTransaction: (Transaction) -> Unit = {},
    onDismissAddDialog: () -> Unit = {},
    onSelectPeriod: (String) -> Unit = {},
    onSeeAllClick: () -> Unit = {},
    onSetBudgetClick: () -> Unit = {},
    onBellClick: () -> Unit = {},
    onDismissNotificationsDialog: () -> Unit = {},
    onViewReportsClick: () -> Unit = {},
    onNavigateTab: (String) -> Unit = {}
) {
    val expenseTransactions = uiState.transactions.filter { it.transactionType == TransactionType.EXPENSE }
    val totalExpDollars = uiState.totalExpense

    val categories = remember(uiState.transactions, uiState.categories) {
        uiState.categories.filter { it.type == CategoryType.EXPENSE }.map { category ->
            val catTotalCents = expenseTransactions.filter { it.categoryId == category.categoryId }.sumOf { it.amount }
            val catTotalDollars = catTotalCents.toDouble() / 100.0
            val percentage = if (totalExpDollars > 0) ((catTotalDollars / totalExpDollars) * 100).toInt() else 0
            val colorHex = category.color ?: "#7047EB"
            val parsedColor = try {
                Color(android.graphics.Color.parseColor(colorHex))
            } catch (e: Exception) {
                Color(0xFF7047EB)
            }
            ExpenseCategory(
                name = category.categoryName,
                percentage = percentage,
                amount = formatCompactCurrency(catTotalDollars),
                color = parsedColor
            )
        }.filter { it.percentage > 0 }
    }

    val transactions = remember(uiState.transactions, uiState.categories) {
        if (uiState.transactions.isNotEmpty()) {
            uiState.transactions.map { tx ->
                val category = uiState.categories.find { it.categoryId == tx.categoryId }
                val isIncome = tx.transactionType == TransactionType.INCOME
                val amountDollars = tx.amount.toDouble() / 100.0
                val amountStr = if (isIncome) "+${formatCompactCurrency(amountDollars)}" else "-${formatCompactCurrency(amountDollars)}"
                val icon = if (isIncome) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward
                val iconTint = if (isIncome) GreenIncome else PurplePrimary
                val iconBg = if (isIncome) GreenBgLight else Color(0xFFF3EFFF)

                TransactionItem(
                    id = tx.transactionId,
                    title = tx.description.ifBlank { category?.categoryName ?: "Transaction" },
                    dateTime = formatDate(tx.date),
                    amount = amountStr,
                    isIncome = isIncome,
                    icon = icon,
                    iconTint = iconTint,
                    iconBg = iconBg,
                    rawTransaction = tx
                )
            }
        } else {
            emptyList()
        }
    }

    if (uiState.isAddDialogOpen) {
        AddTransactionDialog(
            editingTransaction = uiState.selectedTransactionForEdit,
            categories = uiState.categories,
            accounts = uiState.accounts,
            errorMessage = uiState.errorMessage,
            onDismiss = onDismissAddDialog,
            onConfirmAdd = onConfirmAddTransaction,
            onConfirmUpdate = onConfirmUpdateTransaction,
            onDelete = onDeleteTransaction
        )
    }

    if (uiState.isNotificationsDialogOpen) {
        AlertDialog(
            onDismissRequest = onDismissNotificationsDialog,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (uiState.hasBudgetWarnings) RedExpense else Color(0xFFF59E0B),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Budget Warnings", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (uiState.activeWarnings.isEmpty()) {
                        Text(
                            text = "No budget warnings! You are spending within your set budgets.",
                            fontSize = 14.sp,
                            color = TextSecondary
                        )
                    } else {
                        uiState.activeWarnings.forEach { warning ->
                            val isOver = warning.warningLevel == BudgetWarningLevel.OVER_BUDGET_100
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isOver) RedBgLight else Color(0xFFFFF8E1),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = warning.categoryName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "${formatCompactCurrency(warning.spentDollars)} / ${formatCompactCurrency(warning.limitDollars)}",
                                            fontSize = 12.sp,
                                            color = TextSecondary
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isOver) RedExpense else Color(0xFFF59E0B)
                                    ) {
                                        Text(
                                            text = if (isOver) "OVER BUDGET" else "80% USED",
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
                    onClick = {
                        onDismissNotificationsDialog()
                        onSetBudgetClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                ) {
                    Text("Manage Budgets", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissNotificationsDialog) {
                    Text("Close", color = Color.Gray)
                }
            }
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
                item {
                    TopAppBarSection(
                        hasBudgetWarnings = uiState.hasBudgetWarnings,
                        onBellClick = onBellClick
                    )
                }
                item { GreetingSection(userName = uiState.currentUser?.name ?: "Odom") }
                item {
                    BalanceCard(
                        totalBalance = uiState.totalBalance,
                        selectedPeriod = uiState.selectedPeriod,
                        onSelectPeriod = onSelectPeriod
                    )
                }
                item { IncomeExpenseRow(totalIncome = uiState.totalIncome, totalExpense = uiState.totalExpense) }

                // Budget Warning Card on Home Screen
                if (uiState.hasBudgetWarnings) {
                    item {
                        val topWarning = uiState.activeWarnings.first()
                        val isOver = topWarning.warningLevel == BudgetWarningLevel.OVER_BUDGET_100
                        val warningMsg = if (isOver) {
                            "🚨 ${topWarning.categoryName} is Over Budget! You spent ${formatCompactCurrency(topWarning.spentDollars)} of ${formatCompactCurrency(topWarning.limitDollars)}."
                        } else {
                            "⚠️ ${topWarning.categoryName} is at ${(topWarning.percentage * 100).toInt()}% of budget (${formatCompactCurrency(topWarning.spentDollars)} / ${formatCompactCurrency(topWarning.limitDollars)})."
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onBellClick() },
                            shape = RoundedCornerShape(22.dp),
                            color = if (isOver) RedBgLight else Color(0xFFFFF8E1),
                            shadowElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(if (isOver) RedExpense else Color(0xFFF59E0B)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = "Warning",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isOver) "Over Budget Warning" else "Budget Limit Warning",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = warningMsg,
                                        fontSize = 13.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    ExpenseOverviewSection(
                        categories = categories,
                        onViewDetailsClick = onViewReportsClick
                    )
                }
                item {
                    SmartInsightCard(
                        message = "You spent ${formatCompactCurrency(uiState.totalExpense)} in ${uiState.selectedPeriod.lowercase()}. Setting a limit can help you save more!",
                        onActionClick = onSetBudgetClick
                    )
                }
                item {
                    RecentTransactionsSection(
                        transactions = transactions,
                        onTransactionClick = onTransactionClick,
                        onSeeAllClick = onSeeAllClick
                    )
                }
            }
        }
    }
}

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM d, yyyy • hh:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

@Composable
fun TopAppBarSection(
    hasBudgetWarnings: Boolean = false,
    onBellClick: () -> Unit = {}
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
                color = TextPrimary,
                lineHeight = 18.sp
            )
        }

        Box(contentAlignment = Alignment.TopEnd) {
            IconButton(onClick = onBellClick) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notifications",
                    tint = TextPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }
            if (hasBudgetWarnings) {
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
fun GreetingSection(userName: String = "Odom") {
    Column {
        Text(
            text = "Hello, $userName 👋",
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
fun BalanceCard(
    totalBalance: Double = 1250.0,
    selectedPeriod: String = "This Month",
    onSelectPeriod: (String) -> Unit = {}
) {
    var isBalanceVisible by remember { mutableStateOf(true) }
    var periodDropdownExpanded by remember { mutableStateOf(false) }
    val periodOptions = listOf("This Month", "Last Month", "This Year", "All Time")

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
                        color = Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.clickable { periodDropdownExpanded = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedPeriod,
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

                    DropdownMenu(
                        expanded = periodDropdownExpanded,
                        onDismissRequest = { periodDropdownExpanded = false }
                    ) {
                        periodOptions.forEach { period ->
                            DropdownMenuItem(
                                text = { Text(period) },
                                onClick = {
                                    onSelectPeriod(period)
                                    periodDropdownExpanded = false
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
                        text = if (isBalanceVisible) formatCompactCurrency(totalBalance) else "••••••••",
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "↑ $selectedPeriod balance",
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
fun IncomeExpenseRow(totalIncome: Double = 1800.0, totalExpense: Double = 550.0) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        StatCard(
            modifier = Modifier.weight(1f),
            title = "Total Income",
            amount = formatCompactCurrency(totalIncome),
            trend = "↑ Income",
            trendColor = GreenIncome,
            icon = Icons.Default.ArrowDownward,
            iconColor = GreenIncome,
            iconBg = Color(0xFFE6F7ED),
            cardBg = Color.White
        )
        StatCard(
            modifier = Modifier.weight(1f),
            title = "Total Expense",
            amount = formatCompactCurrency(totalExpense),
            trend = "↓ Expense",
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

            if (categories.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No expense categories or transactions recorded yet",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }
            } else {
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
                                .weight(category.percentage.toFloat().coerceAtLeast(1f))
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
    onTransactionClick: (Transaction) -> Unit = {},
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
                color = TextPrimary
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
            color = Color.White,
            shape = RoundedCornerShape(24.dp),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (transactions.isEmpty()) {
                    Text(
                        text = "No transactions found",
                        fontSize = 14.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    transactions.forEachIndexed { index, item ->
                        TransactionRow(
                            item = item,
                            onClick = { onTransactionClick(item.rawTransaction) }
                        )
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
fun TransactionRow(
    item: TransactionItem,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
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
