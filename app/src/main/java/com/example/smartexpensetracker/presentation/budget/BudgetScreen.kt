package com.example.smartexpensetracker.presentation.budget

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.smartexpensetracker.core.common.formatCompactCurrency
import com.example.smartexpensetracker.domain.usecase.BudgetWarningLevel

@Composable
fun BudgetScreen(
    viewModel: BudgetViewModel = hiltViewModel(),
    onManageBudgetClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    val primaryPurple = Color(0xFF7047EB)
    val backgroundLavender = Color(0xFFF9F8FD)
    var dropdownExpanded by remember { mutableStateOf(false) }

    var selectedItemForAction by remember { mutableStateOf<BudgetItemUi?>(null) }
    var showDeleteConfirmDialog by remember { mutableStateOf<BudgetItemUi?>(null) }

    if (uiState.isAddBudgetDialogOpen) {
        AddBudgetDialog(
            categories = uiState.categories,
            editingBudget = uiState.selectedBudgetForEdit,
            errorMessage = uiState.errorMessage,
            onDismiss = { viewModel.closeAddBudgetDialog() },
            onConfirm = { categoryId, limitDollars ->
                val editing = uiState.selectedBudgetForEdit
                if (editing != null) {
                    viewModel.updateBudget(editing.budgetId, categoryId, limitDollars)
                } else {
                    viewModel.addBudget(categoryId, limitDollars)
                }
            }
        )
    }

    // Action Dialog when tapping a budget row (Edit or Delete)
    if (selectedItemForAction != null) {
        val item = selectedItemForAction!!
        AlertDialog(
            onDismissRequest = { selectedItemForAction = null },
            title = {
                Text(text = "Manage ${item.categoryName} Budget", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            },
            text = {
                Text(text = "Choose an action for this budget limit.", fontSize = 14.sp)
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedItemForAction = null
                        viewModel.openAddBudgetDialog(item)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryPurple)
                ) {
                    Text("Edit Budget", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            selectedItemForAction = null
                            showDeleteConfirmDialog = item
                        }
                    ) {
                        Text("Delete", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = { selectedItemForAction = null }) {
                        Text("Cancel", color = Color.Gray)
                    }
                }
            }
        )
    }

    // Delete Confirmation Dialog
    if (showDeleteConfirmDialog != null) {
        val item = showDeleteConfirmDialog!!
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = null },
            title = {
                Text(text = "Delete Budget", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            },
            text = {
                Text(text = "Are you sure you want to delete the budget for ${item.categoryName}?", fontSize = 14.sp)
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmDialog = null
                        viewModel.deleteBudget(item.budgetId)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Confirm Delete", fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = null }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = backgroundLavender
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // 1. Header Section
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
                            .background(Color(0xFFECE6FF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.TrackChanges,
                            contentDescription = "Budget Icon",
                            tint = primaryPurple,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Budget",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1F1D2B)
                        )
                        Text(
                            text = "Plan smarter, spend better",
                            fontSize = 12.sp,
                            color = Color(0xFF808191)
                        )
                    }
                }

                // Month Filter Selector Dropdown (This Month & Last Month)
                Box {
                    Surface(
                        onClick = { dropdownExpanded = true },
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = "Select Date",
                                tint = primaryPurple,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = uiState.selectedMonth,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1F1D2B)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Dropdown",
                                tint = Color.Gray,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        listOf("This Month", "Last Month").forEach { month ->
                            DropdownMenuItem(
                                text = { Text(month) },
                                onClick = {
                                    viewModel.selectMonth(month)
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. Hero Monthly Budget Card (Purple Gradient)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF6B4EE6), Color(0xFF9066FF))
                        )
                    )
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Monthly Budget (${uiState.selectedMonth})",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.8f),
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatCompactCurrency(uiState.totalBudgetLimitDollars),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Remaining Pill Badge
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Check",
                                    tint = if (uiState.remainingDollars >= 0) Color(0xFF10B981) else Color(0xFFEF4444),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${formatCompactCurrency(uiState.remainingDollars)} remaining",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (uiState.remainingDollars >= 0) Color(0xFF10B981) else Color(0xFFEF4444)
                                )
                            }
                        }
                    }

                    CircularProgressMeter(percentage = uiState.usedPercentage)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Summary Cards Row (Income & Expense following selected month)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard(
                    title = "Total Income",
                    amount = formatCompactCurrency(uiState.totalMonthIncomeDollars),
                    percentage = "↑ Income",
                    isPositive = true,
                    iconBgColor = Color(0xFFE6F7ED),
                    iconColor = Color(0xFF10B981),
                    icon = Icons.Default.ArrowDownward,
                    modifier = Modifier.weight(1f)
                )

                SummaryCard(
                    title = "Total Expense",
                    amount = formatCompactCurrency(uiState.totalMonthExpenseDollars),
                    percentage = "↓ Expense",
                    isPositive = false,
                    iconBgColor = Color(0xFFFDE8E8),
                    iconColor = Color(0xFFEF4444),
                    icon = Icons.Default.ArrowUpward,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 4. Budget Categories Header & List
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Budget Categories",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F1D2B)
                )
                Row(
                    modifier = Modifier.clickable {
                        viewModel.openAddBudgetDialog(null)
                        onManageBudgetClick()
                    },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Set Budget",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = primaryPurple
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Arrow",
                        tint = primaryPurple,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.budgetItems.isEmpty()) {
                // Empty state card when no budgets are set
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    shadowElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFECE6FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.TrackChanges,
                                contentDescription = "Set Budget",
                                tint = primaryPurple,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Text(
                            text = "No Category Budgets Set",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1F1D2B)
                        )
                        Text(
                            text = "Set category budget limits to manage your monthly spending effectively.",
                            fontSize = 13.sp,
                            color = Color(0xFF808191),
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = {
                                viewModel.openAddBudgetDialog(null)
                                onManageBudgetClick()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = primaryPurple)
                        ) {
                            Text("Set First Budget", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    shadowElevation = 1.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        uiState.budgetItems.forEachIndexed { index, item ->
                            val color = when (item.warningLevel) {
                                BudgetWarningLevel.OVER_BUDGET_100 -> Color(0xFFEF4444)
                                BudgetWarningLevel.WARNING_80 -> Color(0xFFF59E0B)
                                BudgetWarningLevel.NONE -> try {
                                    Color(android.graphics.Color.parseColor(item.colorHex))
                                } catch (e: Exception) {
                                    primaryPurple
                                }
                            }
                            val icon = when {
                                item.categoryName.contains("Food", true) -> Icons.Default.Restaurant
                                item.categoryName.contains("Transport", true) -> Icons.Default.DirectionsCar
                                item.categoryName.contains("Shop", true) -> Icons.Default.ShoppingBag
                                item.categoryName.contains("Entertainment", true) -> Icons.Default.SportsEsports
                                else -> Icons.Default.MoreHoriz
                            }

                            BudgetItemRow(
                                item = BudgetItemData(
                                    name = item.categoryName,
                                    spent = formatCompactCurrency(item.spentDollars),
                                    total = formatCompactCurrency(item.limitDollars),
                                    progress = item.progress,
                                    warningLevel = item.warningLevel,
                                    color = color,
                                    iconBg = color.copy(alpha = 0.15f),
                                    icon = icon
                                ),
                                onClick = {
                                    selectedItemForAction = item
                                }
                            )

                            if (index < uiState.budgetItems.size - 1) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    thickness = 0.5.dp,
                                    color = Color(0xFFF0F0F5)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 5. Budget Tips Section (Dynamic based on state)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "💡 Budget Tips",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F1D2B)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val hasNoBudgets = uiState.budgetItems.isEmpty()
            val hasOverBudget = uiState.budgetItems.any { it.warningLevel == BudgetWarningLevel.OVER_BUDGET_100 }
            val hasNearLimit = uiState.budgetItems.any { it.warningLevel == BudgetWarningLevel.WARNING_80 }

            val (tipTitle, tipText, tipIcon, tipIconTint, tipBg) = when {
                hasNoBudgets -> {
                    Tuple5(
                        "No Budgets Set",
                        "Set category budgets to track your spending and get smart financial tips.",
                        Icons.Default.TrackChanges,
                        primaryPurple,
                        Color(0xFFF4F0FF)
                    )
                }
                hasOverBudget -> {
                    Tuple5(
                        "Over Budget Alert!",
                        "You have exceeded your budget limits in one or more categories. Review your expenses to avoid further overspending.",
                        Icons.Default.Warning,
                        Color(0xFFEF4444),
                        Color(0xFFFDE8E8)
                    )
                }
                hasNearLimit -> {
                    Tuple5(
                        "Approaching Limit",
                        "You're getting close to your budget limits. Monitor your spending carefully for the rest of the month.",
                        Icons.Default.Warning,
                        Color(0xFFF59E0B),
                        Color(0xFFFFF8E1)
                    )
                }
                else -> {
                    Tuple5(
                        "You're on track!",
                        "Keep going! You have ${formatCompactCurrency(uiState.remainingDollars)} left in budgeted limits.",
                        Icons.Default.AccountBalanceWallet,
                        primaryPurple,
                        Color(0xFFF4F0FF)
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = tipBg
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(tipIconTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = tipIcon,
                            contentDescription = "Tip Icon",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tipTitle,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1F1D2B)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tipText,
                            fontSize = 12.sp,
                            color = Color(0xFF6B7280)
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                        contentDescription = "Growth",
                        tint = tipIconTint,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

private data class Tuple5<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)

@Composable
fun SummaryCard(
    title: String,
    amount: String,
    percentage: String,
    isPositive: Boolean,
    iconBgColor: Color,
    iconColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(iconBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    fontSize = 12.sp,
                    color = Color(0xFF6B7280),
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = amount,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F1D2B)
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = percentage,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isPositive) Color(0xFF10B981) else Color(0xFFEF4444)
            )
        }
    }
}

private data class BudgetItemData(
    val name: String,
    val spent: String,
    val total: String,
    val progress: Float,
    val warningLevel: BudgetWarningLevel = BudgetWarningLevel.NONE,
    val color: Color,
    val iconBg: Color,
    val icon: ImageVector
)

@Composable
private fun BudgetItemRow(
    item: BudgetItemData,
    onClick: () -> Unit = {}
) {
    val animatedProgress by animateFloatAsState(
        targetValue = item.progress,
        animationSpec = tween(durationMillis = 800),
        label = "ProgressAnimation"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp),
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
                contentDescription = item.name,
                tint = item.color,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = item.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F1D2B)
                )

                if (item.warningLevel != BudgetWarningLevel.NONE) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (item.warningLevel == BudgetWarningLevel.OVER_BUDGET_100) Color(0xFFFDE8E8) else Color(0xFFFFF8E1)
                    ) {
                        Text(
                            text = if (item.warningLevel == BudgetWarningLevel.OVER_BUDGET_100) "Over Budget" else "Near Limit",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (item.warningLevel == BudgetWarningLevel.OVER_BUDGET_100) Color(0xFFEF4444) else Color(0xFFF59E0B),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${item.spent} / ${item.total}",
                fontSize = 12.sp,
                color = Color(0xFF6B7280)
            )
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = item.color,
                trackColor = item.color.copy(alpha = 0.15f)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${(item.progress * 100).toInt()}%",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = item.color
            )
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Details",
                tint = Color.Gray,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun CircularProgressMeter(percentage: Float) {
    val animatedPercent by animateFloatAsState(
        targetValue = percentage,
        animationSpec = tween(durationMillis = 1000),
        label = "CircularProgress"
    )

    Box(
        modifier = Modifier.size(90.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(90.dp)) {
            val strokeWidth = 10.dp.toPx()
            // Track background arc
            drawArc(
                color = Color.White.copy(alpha = 0.25f),
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            // Progress arc
            drawArc(
                color = Color.White,
                startAngle = 140f,
                sweepAngle = 260f * animatedPercent,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${(animatedPercent * 100).toInt()}%",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "used",
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}
