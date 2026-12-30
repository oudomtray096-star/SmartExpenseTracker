package com.example.smartexpensetracker.presentation.dasboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartexpensetracker.data.local.converter.TransactionType
import com.example.smartexpensetracker.domain.model.Category

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionBottomSheet(
    categories: List<Category>,
    onDismissRequest: () -> Unit,
    onSaveTransaction: (amount: Double, type: TransactionType, categoryId: Int, description: String, note: String?) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var selectedCurrencyInput by remember { mutableStateOf("USD ($)") }
    var selectedType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var selectedCategoryId by remember { mutableIntStateOf(categories.firstOrNull()?.categoryId ?: 1) }
    var description by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    val primaryPurple = Color(0xFF7047EB)
    val greenIncome = Color(0xFF10B981)
    val redExpense = Color(0xFFEF4444)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Add Transaction",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F1D2B)
                )
                IconButton(onClick = onDismissRequest) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Transaction Type Segmented Toggle (Expense vs Income)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFFF3F4F6),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                ) {
                    // Expense Option
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selectedType == TransactionType.EXPENSE) redExpense else Color.Transparent)
                            .clickable { selectedType = TransactionType.EXPENSE },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ArrowUpward,
                                contentDescription = null,
                                tint = if (selectedType == TransactionType.EXPENSE) Color.White else Color(0xFF6B7280),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Expense",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedType == TransactionType.EXPENSE) Color.White else Color(0xFF6B7280)
                            )
                        }
                    }

                    // Income Option
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selectedType == TransactionType.INCOME) greenIncome else Color.Transparent)
                            .clickable { selectedType = TransactionType.INCOME },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ArrowDownward,
                                contentDescription = null,
                                tint = if (selectedType == TransactionType.INCOME) Color.White else Color(0xFF6B7280),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Income",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedType == TransactionType.INCOME) Color.White else Color(0xFF6B7280)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Amount Header + Currency Input Selector (USD $ vs KHR ៛)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Amount",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF374151)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("USD ($)", "KHR (៛)").forEach { curr ->
                        val isSelected = selectedCurrencyInput == curr
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) primaryPurple else Color(0xFFF3F4F6),
                            modifier = Modifier.clickable { selectedCurrencyInput = curr }
                        ) {
                            Text(
                                text = curr,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else Color(0xFF4B5563),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Amount Input Field
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = {
                    Text(if (selectedCurrencyInput.contains("KHR")) "Amount in KHR (៛)" else "Amount in USD ($)")
                },
                placeholder = {
                    Text(if (selectedCurrencyInput.contains("KHR")) "e.g. 410000" else "0.00")
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = primaryPurple,
                    unfocusedBorderColor = Color(0xFFE5E7EB)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (selectedCurrencyInput.contains("KHR")) {
                Text(
                    text = "⚡ Converted at 1 USD = 4,100 KHR",
                    fontSize = 11.sp,
                    color = Color(0xFF10B981),
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Category Selector
            Text(
                text = "Category",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF374151),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            val categoryList = if (categories.isNotEmpty()) categories else listOf(
                Category(1, "Food & Drink", 1),
                Category(2, "Transportation", 1),
                Category(3, "Shopping", 1),
                Category(4, "Entertainment", 1),
                Category(5, "Others", 1)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categoryList.forEach { category ->
                    val isSelected = selectedCategoryId == category.categoryId
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) primaryPurple else Color(0xFFF3F4F6),
                        modifier = Modifier.clickable { selectedCategoryId = category.categoryId }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = category.categoryName,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else Color(0xFF4B5563)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Description Input
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                placeholder = { Text("e.g. Grocery shopping") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = primaryPurple,
                    unfocusedBorderColor = Color(0xFFE5E7EB)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Save Button
            Button(
                onClick = {
                    val rawAmount = amountText.toDoubleOrNull() ?: 0.0
                    if (rawAmount > 0) {
                        val amountInUSD = if (selectedCurrencyInput.contains("KHR")) rawAmount / 4100.0 else rawAmount
                        onSaveTransaction(
                            amountInUSD,
                            selectedType,
                            selectedCategoryId,
                            description,
                            note.ifBlank { null }
                        )
                    }
                },
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryPurple),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = "Save Transaction",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}
