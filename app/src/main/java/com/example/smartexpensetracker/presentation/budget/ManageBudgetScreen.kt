package com.example.smartexpensetracker.presentation.budget

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.smartexpensetracker.core.common.formatCompactCurrency
import com.example.smartexpensetracker.domain.model.Category

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageBudgetScreen(
    viewModel: BudgetViewModel = hiltViewModel(),
    selectedCurrency: String = "USD ($)",
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val primaryPurple = Color(0xFF7047EB)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Manage Budgets",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Summary Card Header
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = primaryPurple,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Total Monthly Budget Set",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatCompactCurrency(uiState.totalBudgetLimitDollars, selectedCurrency),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${uiState.budgetItems.size} Categories Budgeted",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }

                    Button(
                        onClick = { viewModel.openAddBudgetDialog(null) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Set Budget",
                                tint = primaryPurple,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Set Budget",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryPurple
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Active Category Budgets",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (uiState.budgetItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No category budgets set yet.",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap (+ Set Budget) to create a budget for a category!",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    LazyColumn(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(uiState.budgetItems, key = { it.budgetId }) { item ->
                            ManageBudgetItemRow(
                                item = item,
                                selectedCurrency = selectedCurrency,
                                onEditClick = { viewModel.openAddBudgetDialog(item) },
                                onDeleteClick = { viewModel.deleteBudget(item.budgetId) }
                            )
                        }
                    }
                }
            }
        }

        // Add / Edit Budget Dialog
        if (uiState.isAddBudgetDialogOpen) {
            ManageBudgetDialog(
                categories = uiState.categories,
                editingBudget = uiState.selectedBudgetForEdit,
                onDismiss = { viewModel.closeAddBudgetDialog() },
                onSave = { categoryId, limitDollars ->
                    if (uiState.selectedBudgetForEdit != null) {
                        viewModel.updateBudget(uiState.selectedBudgetForEdit!!.budgetId, categoryId, limitDollars)
                    } else {
                        viewModel.addBudget(categoryId, limitDollars)
                    }
                }
            )
        }
    }
}

@Composable
private fun ManageBudgetItemRow(
    item: BudgetItemUi,
    selectedCurrency: String,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val primaryPurple = Color(0xFF7047EB)
    val color = try {
        Color(android.graphics.Color.parseColor(item.colorHex))
    } catch (e: Exception) {
        primaryPurple
    }
    val icon = getManageCategoryIcon(item.categoryName)
    val isOverLimit = item.spentDollars > item.limitDollars

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = item.categoryName,
                    tint = color,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.categoryName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Spent: ${formatCompactCurrency(item.spentDollars, selectedCurrency)} / Limit: ${formatCompactCurrency(item.limitDollars, selectedCurrency)}",
                    fontSize = 12.sp,
                    color = if (isOverLimit) Color(0xFFEF4444) else Color(0xFF6B7280)
                )
            }

            Row {
                IconButton(onClick = onEditClick, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = primaryPurple,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onDeleteClick, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { item.progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = if (isOverLimit) Color(0xFFEF4444) else color,
            trackColor = color.copy(alpha = 0.15f)
        )
    }
}

@Composable
private fun ManageBudgetDialog(
    categories: List<Category>,
    editingBudget: BudgetItemUi?,
    onDismiss: () -> Unit,
    onSave: (categoryId: Int, limitDollars: Double) -> Unit
) {
    var selectedCategoryId by remember { mutableIntStateOf(editingBudget?.categoryId ?: categories.firstOrNull()?.categoryId ?: 1) }
    var limitText by remember { mutableStateOf(editingBudget?.limitDollars?.toString() ?: "") }
    val primaryPurple = Color(0xFF7047EB)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (editingBudget != null) "Edit Category Budget" else "Set Category Budget",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "Category",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { category ->
                        val isSelected = selectedCategoryId == category.categoryId
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) primaryPurple else Color(0xFFF3F4F6),
                            modifier = Modifier.clickable { selectedCategoryId = category.categoryId }
                        ) {
                            Text(
                                text = category.categoryName,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else Color(0xFF4B5563),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = limitText,
                    onValueChange = { limitText = it },
                    label = { Text("Monthly Limit ($)") },
                    placeholder = { Text("e.g. 300.00") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val limit = limitText.toDoubleOrNull() ?: 0.0
                    if (limit > 0) {
                        onSave(selectedCategoryId, limit)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = primaryPurple)
            ) {
                Text("Save Budget")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp)
    )
}

private fun getManageCategoryIcon(categoryName: String): ImageVector {
    return when {
        categoryName.contains("Food", ignoreCase = true) -> Icons.Default.Restaurant
        categoryName.contains("Transp", ignoreCase = true) -> Icons.Default.DirectionsCar
        categoryName.contains("Shop", ignoreCase = true) -> Icons.Default.ShoppingBag
        categoryName.contains("Entertain", ignoreCase = true) -> Icons.Default.SportsEsports
        else -> Icons.Default.MoreHoriz
    }
}

@Preview(showBackground = true)
@Composable
fun ManageBudgetScreenPreview() {
    MaterialTheme {
        ManageBudgetScreen(onBackClick = {})
    }
}
