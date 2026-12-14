
package com.example.smartexpensetracker.presentation.budget

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartexpensetracker.domain.model.Budget
import com.example.smartexpensetracker.data.local.entity.BudgetPeriod
import java.time.LocalDate

@Composable
fun BudgetTestScreen(
    viewModel: BudgetViewModel = hiltViewModel()
) {
    val budgets by viewModel.budgets.collectAsStateWithLifecycle()

    var userId by remember { mutableStateOf("1") }
    var categoryId by remember { mutableStateOf("1") }
    var amount by remember { mutableStateOf("") }

    var startDate by remember { mutableStateOf("2026-12-01") }
    var endDate by remember { mutableStateOf("2026-12-31") }

    var period by remember {
        mutableStateOf(BudgetPeriod.MONTHLY)
    }

    var autoRenew by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Budget Testing",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Create Budget", style = MaterialTheme.typography.titleLarge)

        OutlinedTextField(
            value = userId,
            onValueChange = { userId = it },
            label = { Text("User ID") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = categoryId,
            onValueChange = { categoryId = it },
            label = { Text("Category ID") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Budget Amount") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Budget Period")

        Box {
            OutlinedButton(
                onClick = { expanded = true }
            ) {
                Text(period.name)
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                BudgetPeriod.entries.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(item.name) },
                        onClick = {
                            period = item
                            expanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = startDate,
            onValueChange = { startDate = it },
            label = { Text("Start Date (YYYY-MM-DD)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = endDate,
            onValueChange = { endDate = it },
            label = { Text("End Date (YYYY-MM-DD)") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Checkbox(
                checked = autoRenew,
                onCheckedChange = { autoRenew = it }
            )
            Text("Auto Renew")
        }

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = {
                try {
                    val budget = Budget(
                        budgetId = 0,
                        userId = userId.toInt(),
                        categoryId = categoryId.toInt(),
                        limitAmount = amount.toLong(),
                        periodType = period,
                        startDate = LocalDate.parse(startDate),
                        endDate = LocalDate.parse(endDate),
                        autoRenew = autoRenew,
                        isActive = true
                    )

                    require(budget.limitAmount > 0) {
                        "Amount must be greater than zero"
                    }

                    require(!budget.endDate.isBefore(budget.startDate)) {
                        "End date cannot be before start date"
                    }

                    errorMessage = ""
                    viewModel.addBudget(budget)

                } catch (e: Exception) {
                    errorMessage = e.message ?: "Invalid budget information"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Budget")
        }

        HorizontalDivider()

        Text(
            "Saved Budgets (${budgets.size})",
            style = MaterialTheme.typography.titleLarge
        )

        if (budgets.isEmpty()) {
            Text("No budgets found.")
        }

        budgets.forEach { budget ->
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Budget ID: ${budget.budgetId}")
                    Text("User ID: ${budget.userId}")
                    Text("Category ID: ${budget.categoryId}")
                    Text("Amount: ${budget.limitAmount}")
                    Text("Period: ${budget.periodType}")
                    Text("Start: ${budget.startDate}")
                    Text("End: ${budget.endDate}")
                    Text("Auto Renew: ${budget.autoRenew}")

                    Button(
                        onClick = {
                            viewModel.deleteBudget(budget.budgetId)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Delete")
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun PreviewBudget() {
    BudgetTestScreen()
}
