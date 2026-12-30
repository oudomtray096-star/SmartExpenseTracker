package com.example.smartexpensetracker.presentation.dasboard

import com.example.smartexpensetracker.data.local.converter.TransactionType
import com.example.smartexpensetracker.domain.model.Category
import com.example.smartexpensetracker.domain.model.Transaction

data class TransactionUiState(
    val userName: String = "User",
    val userEmail: String = "",
    val transactions: List<Transaction> = emptyList(),
    val categories: List<Category> = emptyList(),
    val baseOpeningBalance: Double = 1000.0,
    val isLoading: Boolean = false,
    val userMessage: String? = null,
    val isTransactionAdded: Boolean = false
) {
    val totalIncome: Double
        get() = transactions
            .filter { it.transactionType == TransactionType.INCOME }
            .sumOf { it.amount } / 100.0

    val totalExpense: Double
        get() = transactions
            .filter { it.transactionType == TransactionType.EXPENSE }
            .sumOf { it.amount } / 100.0

    val totalBalance: Double
        get() = baseOpeningBalance + totalIncome - totalExpense
}
