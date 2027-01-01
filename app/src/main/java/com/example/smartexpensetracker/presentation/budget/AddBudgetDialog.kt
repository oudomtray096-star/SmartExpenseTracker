package com.example.smartexpensetracker.presentation.budget

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartexpensetracker.R
import com.example.smartexpensetracker.domain.model.Category

@Composable
fun AddBudgetDialog(
    categories: List<Category>,
    budgetedCategoryIds: Set<Int> = emptySet(),
    editingBudget: BudgetItemUi? = null,
    preselectedCategoryId: Int? = null,
    selectedCurrency: String = "USD ($)",
    errorMessage: String? = null,
    onDismiss: () -> Unit,
    onConfirm: (categoryId: Int, limitAmountDollars: Double) -> Unit,
) {
    val isEditing = editingBudget != null
    val availableCategories = remember(categories, budgetedCategoryIds, isEditing) {
        if (isEditing) categories else categories.filter { it.categoryId !in budgetedCategoryIds }
    }

    var selectedCategoryId by remember(editingBudget, preselectedCategoryId, availableCategories) {
        mutableStateOf(
            when {
                editingBudget != null -> editingBudget.categoryId
                preselectedCategoryId != null && availableCategories.any { it.categoryId == preselectedCategoryId } ->
                    preselectedCategoryId
                else -> availableCategories.firstOrNull()?.categoryId
            },
        )
    }

    var amountText by remember(editingBudget) {
        mutableStateOf(
            if (editingBudget != null && editingBudget.limitDollars > 0.0) {
                if (editingBudget.limitDollars % 1.0 == 0.0) {
                    editingBudget.limitDollars.toInt().toString()
                } else {
                    editingBudget.limitDollars.toString()
                }
            } else {
                ""
            },
        )
    }
    var localError by remember { mutableStateOf<String?>(null) }

    val purplePrimary = Color(0xFF7047EB)
    val currencySymbol = if (selectedCurrency.contains("KHR", ignoreCase = true)) "USD ($)" else "$"
    val canSave = selectedCategoryId != null && (isEditing || availableCategories.isNotEmpty())
    val displayedError = localError ?: errorMessage

    val errSelectCategory = stringResource(R.string.error_select_expense_category)
    val errAmountZero = stringResource(R.string.error_amount_greater_than_zero)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = if (isEditing) stringResource(R.string.edit_category_budget) else stringResource(R.string.set_category_budget),
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = if (isEditing) stringResource(R.string.category_label) else stringResource(R.string.select_expense_category),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                when {
                    isEditing -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = purplePrimary.copy(alpha = 0.12f),
                        ) {
                            Text(
                                text = editingBudget.categoryName,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = purplePrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                        }
                    }

                    categories.isEmpty() -> {
                        Text(
                            text = stringResource(R.string.no_expense_categories_available),
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    availableCategories.isEmpty() -> {
                        Text(
                            text = stringResource(R.string.all_categories_have_budgets),
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    else -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            availableCategories.forEach { category ->
                                val isSelected = selectedCategoryId == category.categoryId
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isSelected) {
                                        purplePrimary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    modifier = Modifier.clickable {
                                        selectedCategoryId = category.categoryId
                                        localError = null
                                    },
                                ) {
                                    Text(
                                        text = category.categoryName,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) {
                                            Color.White
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                if (canSave) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = {
                            amountText = it
                            localError = null
                        },
                        label = { Text(stringResource(R.string.monthly_limit_label, currencySymbol)) },
                        placeholder = { Text(stringResource(R.string.budget_placeholder)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = purplePrimary),
                    )
                }

                if (!displayedError.isNullOrBlank()) {
                    Text(
                        text = displayedError,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val categoryId = selectedCategoryId
                    val limitVal = amountText.trim().toDoubleOrNull() ?: 0.0
                    when {
                        categoryId == null -> localError = errSelectCategory
                        limitVal <= 0.0 -> localError = errAmountZero
                        else -> onConfirm(categoryId, limitVal)
                    }
                },
                enabled = canSave,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = purplePrimary),
            ) {
                Text(
                    text = if (isEditing) stringResource(R.string.update_budget) else stringResource(R.string.save_budget),
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
    )
}
