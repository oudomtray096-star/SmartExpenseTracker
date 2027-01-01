package com.example.smartexpensetracker.presentation.dasboard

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
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject
import kotlin.math.roundToLong

@HiltViewModel
class TransactionViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val addTransactionUseCase: AddTransactionUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val getBudgetWarningsUseCase: GetBudgetWarningsUseCase,
    private val categoryRepository: CategoryRepository,
    private val accountRepository: AccountRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionUiState())
    val uiState: StateFlow<TransactionUiState> = _uiState.asStateFlow()

    private var currentUserId: Int = 1
    private var primaryAccountId: Int? = null
    private var observeJob: Job? = null
    private val seededUserIds = mutableSetOf<Int>()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            authRepository.getLoggedInUser()
                .distinctUntilChanged()
                .collect { user ->
                    val name = user?.name?.ifBlank { "User" } ?: "User"
                    val email = user?.email ?: ""
                    val userId = user?.userId ?: 1
                    currentUserId = userId
                    _uiState.update { it.copy(userName = name, userEmail = email) }

                    ensureDefaultsForUser(userId)
                    observeUserData(userId)
                }
        }
    }

    private suspend fun ensureDefaultsForUser(userId: Int) {
        if (userId in seededUserIds) return
        seededUserIds.add(userId)

        val existingAccounts = accountRepository.getAllAccounts().first()
        if (existingAccounts.isEmpty()) {
            accountRepository.insertAccount(
                Account(
                    name = "Main Cash Account",
                    accountType = AccountType.CASH,
                    openingBalanceMinor = DEFAULT_OPENING_BALANCE_CENTS,
                    currencyCode = "USD",
                ),
            )
        }

        val existingCategories = categoryRepository.getAllCategories(userId).first()
        val missingDefaults = buildList {
            if (existingCategories.none { it.type == CategoryType.EXPENSE }) {
                add(Category(categoryName = "Food & Drink", userId = userId, type = CategoryType.EXPENSE, color = "#7047EB"))
                add(Category(categoryName = "Transportation", userId = userId, type = CategoryType.EXPENSE, color = "#3B82F6"))
                add(Category(categoryName = "Shopping", userId = userId, type = CategoryType.EXPENSE, color = "#FF9838"))
                add(Category(categoryName = "Entertainment", userId = userId, type = CategoryType.EXPENSE, color = "#10B981"))
            }
            if (existingCategories.none { it.type == CategoryType.INCOME }) {
                add(Category(categoryName = "Salary", userId = userId, type = CategoryType.INCOME, color = "#10B981"))
                add(Category(categoryName = "Freelance", userId = userId, type = CategoryType.INCOME, color = "#8B5CF6"))
            }
        }
        missingDefaults.forEach { categoryRepository.insertCategory(it) }
    }

    private fun currentMonthRange(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis

        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        return start to cal.timeInMillis
    }

    private fun observeUserData(userId: Int) {
        observeJob?.cancel()
        val (monthStart, monthEnd) = currentMonthRange()
        observeJob = viewModelScope.launch {
            combine(
                getTransactionsUseCase(userId),
                categoryRepository.getAllCategories(userId),
                accountRepository.getAllAccounts(),
                getBudgetWarningsUseCase(userId, monthStart, monthEnd),
            ) { transactions, categories, accounts, warnings ->
                val primaryAccount = accounts.firstOrNull()
                primaryAccountId = primaryAccount?.id
                val openingBalance = (primaryAccount?.openingBalanceMinor ?: DEFAULT_OPENING_BALANCE_CENTS) / 100.0
                BudgetDataSnapshot(transactions, categories, openingBalance, warnings)
            }.collect { snapshot ->
                _uiState.update {
                    it.copy(
                        transactions = snapshot.transactions,
                        categories = snapshot.categories,
                        budgetWarnings = snapshot.warnings,
                        baseOpeningBalance = snapshot.openingBalance,
                    )
                }
                BudgetNotificationHelper.evaluateAndSendNotifications(context, snapshot.warnings)
            }
        }
    }

    fun addTransaction(
        amount: Double,
        transactionType: TransactionType,
        categoryId: Int,
        description: String,
        note: String? = null,
    ) {
        if (amount <= 0.0 || amount.isNaN() || amount.isInfinite()) {
            _uiState.update { it.copy(userMessage = "Amount must be greater than zero.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val targetCategoryType = if (transactionType == TransactionType.INCOME) {
                CategoryType.INCOME
            } else {
                CategoryType.EXPENSE
            }
            val currentCategories = _uiState.value.categories.ifEmpty {
                categoryRepository.getAllCategories(currentUserId).first()
            }
            val resolvedCategory = currentCategories.find { it.categoryId == categoryId }
                ?: currentCategories.firstOrNull { it.type == targetCategoryType }
                ?: currentCategories.firstOrNull()

            if (resolvedCategory == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        userMessage = "No category available. Please try again.",
                    )
                }
                return@launch
            }

            val resolvedAccountId = primaryAccountId
                ?: accountRepository.getAllAccounts().first().firstOrNull()?.id
                ?: accountRepository.insertAccount(
                    Account(
                        name = "Main Cash Account",
                        accountType = AccountType.CASH,
                        openingBalanceMinor = DEFAULT_OPENING_BALANCE_CENTS,
                        currencyCode = "USD",
                    ),
                ).toInt()

            val amountInCents = (amount * 100.0).roundToLong()
            val newTransaction = Transaction(
                userId = currentUserId,
                categoryId = resolvedCategory.categoryId,
                accountId = resolvedAccountId,
                amount = amountInCents,
                transactionType = transactionType,
                description = description.trim().ifBlank { resolvedCategory.categoryName },
                note = note,
                date = System.currentTimeMillis(),
            )

            val result = addTransactionUseCase(newTransaction)
            result.onSuccess {
                BudgetNotificationHelper.notifyTransactionAdded(
                    context = context,
                    isIncome = transactionType == TransactionType.INCOME,
                    amountUSD = amountInCents / 100.0,
                    categoryName = resolvedCategory.categoryName,
                    description = description.trim(),
                )
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        isTransactionAdded = true,
                        userMessage = "Transaction added successfully!",
                    )
                }
            }.onFailure { e ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        userMessage = e.message ?: "Failed to add transaction",
                    )
                }
            }
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            deleteTransactionUseCase(transaction)
            _uiState.update { it.copy(userMessage = "Transaction deleted.") }
        }
    }

    fun clearUserMessage() {
        _uiState.update { it.copy(userMessage = null, isTransactionAdded = false) }
    }

    private data class BudgetDataSnapshot(
        val transactions: List<Transaction>,
        val categories: List<Category>,
        val openingBalance: Double,
        val warnings: List<com.example.smartexpensetracker.domain.usecase.CategoryBudgetWarning>,
    )

    companion object {
        private const val DEFAULT_OPENING_BALANCE_CENTS = 100000L
    }
}
