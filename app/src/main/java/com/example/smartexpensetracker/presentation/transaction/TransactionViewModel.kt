package com.example.smartexpensetracker.presentation.transaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartexpensetracker.data.local.converter.CategoryType
import com.example.smartexpensetracker.data.local.converter.TransactionType
import com.example.smartexpensetracker.data.local.entity.AccountType
import com.example.smartexpensetracker.domain.model.Account
import com.example.smartexpensetracker.domain.model.Category
import com.example.smartexpensetracker.domain.model.Transaction
import com.example.smartexpensetracker.domain.repository.AccountRepository
import com.example.smartexpensetracker.domain.repository.AuthRepository
import com.example.smartexpensetracker.domain.repository.CategoryRepository
import com.example.smartexpensetracker.domain.usecase.AddTransactionUseCase
import com.example.smartexpensetracker.domain.usecase.DeleteTransactionUseCase
import com.example.smartexpensetracker.domain.usecase.GetTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val addTransactionUseCase: AddTransactionUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val categoryRepository: CategoryRepository,
    private val accountRepository: AccountRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionUiState())
    val uiState: StateFlow<TransactionUiState> = _uiState.asStateFlow()

    private var transactionJob: Job? = null
    private var currentUserId: Int = 1

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            authRepository.getLoggedInUser().collect { user ->
                val userId = user?.userId ?: 1
                currentUserId = userId
                _uiState.update { it.copy(currentUser = user) }

                ensureDefaultCategoriesAndAccount(userId)
                observeCategoriesAndAccounts(userId)
                observeTransactions(userId)
            }
        }
    }

    private fun observeCategoriesAndAccounts(userId: Int) {
        viewModelScope.launch {
            categoryRepository.getAllCategories(userId).collect { categories ->
                _uiState.update { it.copy(categories = categories) }
            }
        }
        viewModelScope.launch {
            accountRepository.getAllAccounts().collect { accounts ->
                _uiState.update { it.copy(accounts = accounts) }
            }
        }
    }

    private fun observeTransactions(userId: Int) {
        transactionJob?.cancel()
        transactionJob = viewModelScope.launch {
            getTransactionsUseCase(userId, _uiState.value.selectedFilter).collect { transactions ->
                if (transactions.isEmpty() && _uiState.value.selectedFilter == null) {
                    seedSampleTransactions(userId)
                } else {
                    val income = transactions.filter { it.transactionType == TransactionType.INCOME }
                        .sumOf { it.amount }.toDouble()
                    val expense = transactions.filter { it.transactionType == TransactionType.EXPENSE }
                        .sumOf { it.amount }.toDouble()
                    val balance = income - expense

                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            transactions = transactions,
                            totalIncome = income,
                            totalExpense = expense,
                            totalBalance = balance
                        )
                    }
                }
            }
        }
    }

    private suspend fun ensureDefaultCategoriesAndAccount(userId: Int) {
        val categories = categoryRepository.getAllCategories(userId).first()
        if (categories.isEmpty()) {
            val defaults = listOf(
                Category(categoryName = "Food & Drink", userId = userId, type = CategoryType.EXPENSE, color = "#7047EB"),
                Category(categoryName = "Transportation", userId = userId, type = CategoryType.EXPENSE, color = "#3B82F6"),
                Category(categoryName = "Shopping", userId = userId, type = CategoryType.EXPENSE, color = "#FF9838"),
                Category(categoryName = "Entertainment", userId = userId, type = CategoryType.EXPENSE, color = "#10B981"),
                Category(categoryName = "Salary", userId = userId, type = CategoryType.INCOME, color = "#10B981"),
                Category(categoryName = "Freelance", userId = userId, type = CategoryType.INCOME, color = "#8B5CF6")
            )
            defaults.forEach { categoryRepository.insertCategory(it) }
        }

        val accounts = accountRepository.getAllAccounts().first()
        if (accounts.isEmpty()) {
            accountRepository.insertAccount(
                Account(
                    name = "Main Cash Account",
                    accountType = AccountType.CASH,
                    openingBalanceMinor = 100000,
                    currencyCode = "USD"
                )
            )
        }
    }

    private suspend fun seedSampleTransactions(userId: Int) {
        val categories = categoryRepository.getAllCategories(userId).first()
        val accounts = accountRepository.getAllAccounts().first()

        val foodCat = categories.find { it.categoryName.contains("Food", ignoreCase = true) }?.categoryId ?: categories.firstOrNull()?.categoryId ?: 1
        val transportCat = categories.find { it.categoryName.contains("Transport", ignoreCase = true) }?.categoryId ?: categories.firstOrNull()?.categoryId ?: 1
        val shoppingCat = categories.find { it.categoryName.contains("Shopping", ignoreCase = true) }?.categoryId ?: categories.firstOrNull()?.categoryId ?: 1
        val freelanceCat = categories.find { it.categoryName.contains("Freelance", ignoreCase = true) }?.categoryId ?: categories.firstOrNull()?.categoryId ?: 1
        val defaultAccount = accounts.firstOrNull()?.id ?: 1

        val sampleList = listOf(
            Transaction(
                userId = userId,
                categoryId = foodCat,
                accountId = defaultAccount,
                amount = 192,
                transactionType = TransactionType.EXPENSE,
                description = "Lunch at Restaurant",
                note = "Team lunch",
                date = System.currentTimeMillis() - 3600000 * 2
            ),
            Transaction(
                userId = userId,
                categoryId = transportCat,
                accountId = defaultAccount,
                amount = 137,
                transactionType = TransactionType.EXPENSE,
                description = "Bus Ticket",
                note = "Daily commute",
                date = System.currentTimeMillis() - 3600000 * 12
            ),
            Transaction(
                userId = userId,
                categoryId = shoppingCat,
                accountId = defaultAccount,
                amount = 110,
                transactionType = TransactionType.EXPENSE,
                description = "Shoes",
                date = System.currentTimeMillis() - 3600000 * 24
            ),
            Transaction(
                userId = userId,
                categoryId = freelanceCat,
                accountId = defaultAccount,
                amount = 800,
                transactionType = TransactionType.INCOME,
                description = "Freelance Project Payment",
                date = System.currentTimeMillis() - 3600000 * 48
            )
        )

        sampleList.forEach { addTransactionUseCase(it) }
    }

    fun addTransaction(
        amount: Double,
        type: TransactionType,
        description: String,
        categoryId: Int,
        accountId: Int,
        note: String? = null
    ) {
        if (amount <= 0 || description.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid amount and description.") }
            return
        }

        viewModelScope.launch {
            val targetCategory = _uiState.value.categories.find { it.categoryId == categoryId }
                ?: _uiState.value.categories.firstOrNull()

            val targetAccount = _uiState.value.accounts.find { it.id == accountId }
                ?: _uiState.value.accounts.firstOrNull()

            if (targetCategory == null || targetAccount == null) {
                _uiState.update { it.copy(errorMessage = "Category or Account not available. Please try again.") }
                return@launch
            }

            val transaction = Transaction(
                userId = currentUserId,
                categoryId = targetCategory.categoryId,
                accountId = targetAccount.id,
                amount = amount.toLong(),
                transactionType = type,
                description = description.trim(),
                note = note?.trim(),
                date = System.currentTimeMillis()
            )
            val result = addTransactionUseCase(transaction)
            result.onSuccess {
                _uiState.update { it.copy(isAddDialogOpen = false, errorMessage = null) }
            }.onFailure { ex ->
                _uiState.update { it.copy(errorMessage = ex.message ?: "Failed to add transaction.") }
            }
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            deleteTransactionUseCase(transaction)
        }
    }

    fun setFilter(type: TransactionType?) {
        _uiState.update { it.copy(selectedFilter = type) }
        observeTransactions(currentUserId)
    }

    fun openAddDialog() {
        _uiState.update { it.copy(isAddDialogOpen = true, errorMessage = null) }
    }

    fun closeAddDialog() {
        _uiState.update { it.copy(isAddDialogOpen = false, errorMessage = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
