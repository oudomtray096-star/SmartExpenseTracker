package com.example.smartexpensetracker.presentation.transaction

import com.example.smartexpensetracker.data.local.converter.TransactionType
import com.example.smartexpensetracker.domain.model.Account
import com.example.smartexpensetracker.domain.model.Category
import com.example.smartexpensetracker.domain.model.Transaction
import com.example.smartexpensetracker.domain.model.User
import com.example.smartexpensetracker.domain.usecase.BudgetWarningLevel
import com.example.smartexpensetracker.domain.usecase.CategoryBudgetWarning

data class BudgetWarning(
    val categoryName: String,
    val spentAmountDollars: Double,
    val limitAmountDollars: Double,
    val isOverBudget: Boolean
)

data class TransactionUiState(
    val isLoading: Boolean = true,
    val transactions: List<Transaction> = emptyList(),
    val categories: List<Category> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val currentUser: User? = null,
    val selectedFilter: TransactionType? = null,
    val selectedPeriod: String = "This Month",
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val totalBalance: Double = 0.0,
    val isAddDialogOpen: Boolean = false,
    val selectedTransactionForEdit: Transaction? = null,
    val categoryBudgetWarnings: List<CategoryBudgetWarning> = emptyList(),
    val isNotificationsDialogOpen: Boolean = false,
    val errorMessage: String? = null
) {
    val activeWarnings: List<CategoryBudgetWarning> get() = categoryBudgetWarnings.filter { it.warningLevel != BudgetWarningLevel.NONE }
    val hasBudgetWarnings: Boolean get() = activeWarnings.isNotEmpty()
}
