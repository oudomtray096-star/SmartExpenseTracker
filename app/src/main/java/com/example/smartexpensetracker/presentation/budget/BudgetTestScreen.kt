package com.example.smartexpensetracker.presentation.budget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.smartexpensetracker.data.local.entity.BudgetPeriod

@Composable
fun BudgetTestScreen(
    viewModel: BudgetViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val budgets = uiState.budgets

    var categoryId by remember { mutableStateOf("1") }
    var amountText by remember { mutableStateOf("") }
    var period by remember { mutableStateOf(BudgetPeriod.MONTHLY) }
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
            value = categoryId,
            onValueChange = { categoryId = it },
            label = { Text("Category ID") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it },
            label = { Text("Budget Amount ($)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Budget Period")

        Box {
            OutlinedButton(onClick = { expanded = true }) {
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

        if (uiState.errorMessage != null) {
            Text(
                text = uiState.errorMessage ?: "",
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = {
                val catId = categoryId.toIntOrNull() ?: 1
                val amt = amountText.toDoubleOrNull() ?: 0.0
                viewModel.addBudget(catId, amt, period)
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
                    Text("Category ID: ${budget.categoryId}")
                    Text("Limit Amount Cents: ${budget.limitAmount}")
                    Text("Period: ${budget.periodType}")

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
