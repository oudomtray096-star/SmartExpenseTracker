package com.example.smartexpensetracker.presentation.transaction

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartexpensetracker.core.common.BudgetNotificationHelper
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
import com.example.smartexpensetracker.domain.usecase.GetBudgetWarningsUseCase
import com.example.smartexpensetracker.domain.usecase.GetTransactionsUseCase
import com.example.smartexpensetracker.domain.usecase.UpdateTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject
import kotlin.math.round

@HiltViewModel
class TransactionViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authRepository: AuthRepository,
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val addTransactionUseCase: AddTransactionUseCase,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val categoryRepository: CategoryRepository,
    private val accountRepository: AccountRepository,
    private val getBudgetWarningsUseCase: GetBudgetWarningsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionUiState())
    val uiState: StateFlow<TransactionUiState> = _uiState.asStateFlow()

    private val prefs = context.getSharedPreferences("smart_expense_prefs", Context.MODE_PRIVATE)

    private var transactionJob: Job? = null
    private var budgetWarningJob: Job? = null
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
                observeBudgetWarnings(userId)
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
            getTransactionsUseCase(userId, null).collect { allTransactions ->
                val isSeeded = prefs.getBoolean("sample_seeded_$userId", false)

                if (allTransactions.isEmpty() && !isSeeded && _uiState.value.selectedFilter == null) {
                    seedSampleTransactions(userId)
                } else {
                    val period = _uiState.value.selectedPeriod
                    val (startDate, endDate) = getDateRangeForPeriod(period)

                    val filteredByDate = allTransactions.filter { it.date in startDate..endDate }

                    val incomeCents = filteredByDate.filter { it.transactionType == TransactionType.INCOME }
                        .sumOf { it.amount }
                    val expenseCents = filteredByDate.filter { it.transactionType == TransactionType.EXPENSE }
                        .sumOf { it.amount }

                    val accounts = accountRepository.getAllAccounts().first()
                    val totalOpeningBalanceCents = accounts.sumOf { it.openingBalanceMinor }
                    val allTimeIncomeCents = allTransactions.filter { it.transactionType == TransactionType.INCOME }.sumOf { it.amount }
                    val allTimeExpenseCents = allTransactions.filter { it.transactionType == TransactionType.EXPENSE }.sumOf { it.amount }
                    val balanceCents = totalOpeningBalanceCents + allTimeIncomeCents - allTimeExpenseCents

                    val filter = _uiState.value.selectedFilter
                    val displayedTransactions = if (filter == null) {
                        filteredByDate
                    } else {
                        filteredByDate.filter { it.transactionType == filter }
                    }

                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            transactions = displayedTransactions,
                            totalIncome = incomeCents.toDouble() / 100.0,
                            totalExpense = expenseCents.toDouble() / 100.0,
                            totalBalance = balanceCents.toDouble() / 100.0
                        )
                    }
                }
            }
        }
    }

    private fun observeBudgetWarnings(userId: Int) {
        budgetWarningJob?.cancel()
        budgetWarningJob = viewModelScope.launch {
            val period = _uiState.value.selectedPeriod
            val (startDate, endDate) = getDateRangeForPeriod(period)
            getBudgetWarningsUseCase(userId, startDate, endDate).collect { warnings ->
                _uiState.update { it.copy(categoryBudgetWarnings = warnings) }
            }
        }
    }

    private fun checkAndSendNotifications() {
        viewModelScope.launch {
            val period = _uiState.value.selectedPeriod
            val (startDate, endDate) = getDateRangeForPeriod(period)
            val warnings = getBudgetWarningsUseCase(currentUserId, startDate, endDate).first()
            BudgetNotificationHelper.evaluateAndSendNotifications(context, warnings)
        }
    }

    private fun getDateRangeForPeriod(period: String): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        return when (period) {
            "This Month" -> {
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                Pair(calendar.timeInMillis, Long.MAX_VALUE)
            }
            "Last Month" -> {
                calendar.add(Calendar.MONTH, -1)
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val start = calendar.timeInMillis

                calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
                calendar.set(Calendar.HOUR_OF_DAY, 23)
                calendar.set(Calendar.MINUTE, 59)
                calendar.set(Calendar.SECOND, 59)
                calendar.set(Calendar.MILLISECOND, 999)
                Pair(start, calendar.timeInMillis)
            }
            "This Year" -> {
                calendar.set(Calendar.DAY_OF_YEAR, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                Pair(calendar.timeInMillis, Long.MAX_VALUE)
            }
            else -> { // "All Time"
                Pair(0L, Long.MAX_VALUE)
            }
        }
    }

    fun selectPeriod(period: String) {
        _uiState.update { it.copy(selectedPeriod = period) }
        observeTransactions(currentUserId)
        observeBudgetWarnings(currentUserId)
    }

    fun openNotificationsDialog() {
        _uiState.update { it.copy(isNotificationsDialogOpen = true) }
    }

    fun closeNotificationsDialog() {
        _uiState.update { it.copy(isNotificationsDialogOpen = false) }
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
                amount = 19250L,
                transactionType = TransactionType.EXPENSE,
                description = "Lunch at Restaurant",
                note = "Team lunch",
                date = System.currentTimeMillis() - 3600000L * 2L
            ),
            Transaction(
                userId = userId,
                categoryId = transportCat,
                accountId = defaultAccount,
                amount = 13750L,
                transactionType = TransactionType.EXPENSE,
                description = "Bus Ticket",
                note = "Daily commute",
                date = System.currentTimeMillis() - 3600000L * 12L
            ),
            Transaction(
                userId = userId,
                categoryId = shoppingCat,
                accountId = defaultAccount,
                amount = 11000L,
                transactionType = TransactionType.EXPENSE,
                description = "Shoes",
                date = System.currentTimeMillis() - 3600000L * 24L
            ),
            Transaction(
                userId = userId,
                categoryId = freelanceCat,
                accountId = defaultAccount,
                amount = 80000L,
                transactionType = TransactionType.INCOME,
                description = "Freelance Project Payment",
                date = System.currentTimeMillis() - 3600000L * 48L
            )
        )

        sampleList.forEach { addTransactionUseCase(it) }
        prefs.edit().putBoolean("sample_seeded_$userId", true).apply()
    }

    fun addTransaction(
        amountDollars: Double,
        type: TransactionType,
        description: String,
        categoryId: Int,
        accountId: Int,
        note: String? = null
    ) {
        if (amountDollars <= 0 || description.isBlank()) {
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

            val amountCents = round(amountDollars * 100).toLong()

            val transaction = Transaction(
                userId = currentUserId,
                categoryId = targetCategory.categoryId,
                accountId = targetAccount.id,
                amount = amountCents,
                transactionType = type,
                description = description.trim(),
                note = note?.trim(),
                date = System.currentTimeMillis()
            )
            val result = addTransactionUseCase(transaction)
            result.onSuccess {
                _uiState.update { it.copy(isAddDialogOpen = false, selectedTransactionForEdit = null, errorMessage = null) }
                checkAndSendNotifications()
            }.onFailure { ex ->
                _uiState.update { it.copy(errorMessage = ex.message ?: "Failed to add transaction.") }
            }
        }
    }

    fun updateTransaction(
        transactionId: Int,
        amountDollars: Double,
        type: TransactionType,
        description: String,
        categoryId: Int,
        accountId: Int,
        note: String? = null
    ) {
        if (amountDollars <= 0 || description.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid amount and description.") }
            return
        }

        viewModelScope.launch {
            val original = _uiState.value.transactions.find { it.transactionId == transactionId }
            if (original == null) {
                _uiState.update { it.copy(errorMessage = "Transaction not found.") }
                return@launch
            }

            val targetCategory = _uiState.value.categories.find { it.categoryId == categoryId }
                ?: _uiState.value.categories.firstOrNull()

            val targetAccount = _uiState.value.accounts.find { it.id == accountId }
                ?: _uiState.value.accounts.firstOrNull()

            if (targetCategory == null || targetAccount == null) {
                _uiState.update { it.copy(errorMessage = "Category or Account not available.") }
                return@launch
            }

            val amountCents = round(amountDollars * 100).toLong()

            val updated = original.copy(
                categoryId = targetCategory.categoryId,
                accountId = targetAccount.id,
                amount = amountCents,
                transactionType = type,
                description = description.trim(),
                note = note?.trim()
            )

            try {
                updateTransactionUseCase(updated)
                _uiState.update { it.copy(isAddDialogOpen = false, selectedTransactionForEdit = null, errorMessage = null) }
                checkAndSendNotifications()
            } catch (ex: Exception) {
                _uiState.update { it.copy(errorMessage = ex.message ?: "Failed to update transaction.") }
            }
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            try {
                deleteTransactionUseCase(transaction)
                _uiState.update { it.copy(isAddDialogOpen = false, selectedTransactionForEdit = null, errorMessage = null) }
            } catch (ex: Exception) {
                _uiState.update { it.copy(errorMessage = ex.message ?: "Failed to delete transaction.") }
            }
        }
    }

    fun setFilter(type: TransactionType?) {
        _uiState.update { it.copy(selectedFilter = type) }
        observeTransactions(currentUserId)
    }

    fun openAddDialog() {
        _uiState.update { it.copy(isAddDialogOpen = true, selectedTransactionForEdit = null, errorMessage = null) }
    }

    fun openEditDialog(transaction: Transaction) {
        _uiState.update { it.copy(isAddDialogOpen = true, selectedTransactionForEdit = transaction, errorMessage = null) }
    }

    fun closeAddDialog() {
        _uiState.update { it.copy(isAddDialogOpen = false, selectedTransactionForEdit = null, errorMessage = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
