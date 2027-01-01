package com.example.smartexpensetracker.presentation.budget

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartexpensetracker.core.common.BudgetNotificationHelper
import com.example.smartexpensetracker.data.local.converter.CategoryType
import com.example.smartexpensetracker.data.local.converter.TransactionType
import com.example.smartexpensetracker.data.local.entity.BudgetPeriod
import com.example.smartexpensetracker.domain.model.Budget
import com.example.smartexpensetracker.domain.model.Category
import com.example.smartexpensetracker.domain.repository.AuthRepository
import com.example.smartexpensetracker.domain.repository.BudgetRepository
import com.example.smartexpensetracker.domain.repository.CategoryRepository
import com.example.smartexpensetracker.domain.repository.TransactionRepository
import com.example.smartexpensetracker.domain.usecase.BudgetWarningLevel
import com.example.smartexpensetracker.domain.usecase.GetBudgetWarningsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Calendar
import javax.inject.Inject
import kotlin.math.round

data class BudgetItemUi(
    val budgetId: Int,
    val categoryId: Int,
    val categoryName: String,
    val spentDollars: Double,
    val limitDollars: Double,
    val progress: Float,
    val warningLevel: BudgetWarningLevel,
    val colorHex: String,
)

data class BudgetUiState(
    val isLoading: Boolean = true,
    val selectedMonth: String = "This Month",
    val budgets: List<Budget> = emptyList(),
    val categories: List<Category> = emptyList(),
    val budgetItems: List<BudgetItemUi> = emptyList(),
    val totalBudgetLimitDollars: Double = 0.0,
    val totalSpentInBudgetedCategoriesDollars: Double = 0.0,
    val totalMonthIncomeDollars: Double = 0.0,
    val totalMonthExpenseDollars: Double = 0.0,
    val remainingDollars: Double = 0.0,
    val usedPercentage: Float = 0f,
    val isAddBudgetDialogOpen: Boolean = false,
    val selectedBudgetForEdit: BudgetItemUi? = null,
    val preselectedCategoryId: Int? = null,
    val errorMessage: String? = null,
) {
    val budgetedCategoryIds: Set<Int>
        get() = budgetItems.map { it.categoryId }.toSet()

    val unbudgetedCategories: List<Category>
        get() = categories.filter { it.categoryId !in budgetedCategoryIds }
}

@HiltViewModel
class BudgetViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val budgetRepository: BudgetRepository,
    private val categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository,
    private val authRepository: AuthRepository,
    private val getBudgetWarningsUseCase: GetBudgetWarningsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BudgetUiState())
    val uiState: StateFlow<BudgetUiState> = _uiState.asStateFlow()

    private var currentUserId: Int = 1
    private var observeJob: Job? = null
    private val seededUserIds = mutableSetOf<Int>()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            authRepository.getLoggedInUser()
                .map { it?.userId ?: 1 }
                .distinctUntilChanged()
                .collect { userId ->
                    currentUserId = userId
                    ensureDefaultExpenseCategories(userId)
                    observeBudgetOverview(userId, _uiState.value.selectedMonth)
                }
        }
    }

    private suspend fun ensureDefaultExpenseCategories(userId: Int) {
        if (userId in seededUserIds) return
        seededUserIds.add(userId)
        val existing = categoryRepository.getAllCategories(userId).first()
        if (existing.none { it.type == CategoryType.EXPENSE }) {
            val defaults = listOf(
                Category(categoryName = "Food & Drink", userId = userId, type = CategoryType.EXPENSE, color = "#7047EB"),
                Category(categoryName = "Transportation", userId = userId, type = CategoryType.EXPENSE, color = "#3B82F6"),
                Category(categoryName = "Shopping", userId = userId, type = CategoryType.EXPENSE, color = "#FF9838"),
                Category(categoryName = "Entertainment", userId = userId, type = CategoryType.EXPENSE, color = "#10B981"),
            )
            defaults.forEach { categoryRepository.insertCategory(it) }
        }
    }

    fun selectMonth(month: String) {
        _uiState.update { it.copy(selectedMonth = month) }
        observeBudgetOverview(currentUserId, month)
    }

    private fun getDateRangeForMonth(monthStr: String): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        return when (monthStr) {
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
            else -> { // "This Month"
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
        }
    }

    private fun observeBudgetOverview(userId: Int, monthStr: String) {
        observeJob?.cancel()
        val (startDate, endDate) = getDateRangeForMonth(monthStr)

        observeJob = viewModelScope.launch {
            combine(
                budgetRepository.getBudgets(),
                categoryRepository.getAllCategories(userId),
                transactionRepository.getAllTransactions(userId),
                getBudgetWarningsUseCase(userId, startDate, endDate),
            ) { budgets, categories, transactions, warnings ->
                val userTransactions = transactions.filter {
                    it.userId == userId && it.date in startDate..endDate
                }

                val incomeCents = userTransactions
                    .filter { it.transactionType == TransactionType.INCOME }
                    .sumOf { it.amount }
                val totalExpenseCents = userTransactions
                    .filter { it.transactionType == TransactionType.EXPENSE }
                    .sumOf { it.amount }

                val totalMonthIncome = incomeCents.toDouble() / 100.0
                val totalMonthExpense = totalExpenseCents.toDouble() / 100.0

                val expenseCategories = categories.filter { it.type == CategoryType.EXPENSE }
                val userBudgets = budgets.filter { it.userId == userId && it.isActive }

                val items = warnings.mapNotNull { warning ->
                    val category = expenseCategories.find { it.categoryId == warning.categoryId }
                        ?: return@mapNotNull null
                    val colorHex = category.color ?: "#7047EB"

                    BudgetItemUi(
                        budgetId = warning.budgetId,
                        categoryId = warning.categoryId,
                        categoryName = warning.categoryName,
                        spentDollars = warning.spentDollars,
                        limitDollars = warning.limitDollars,
                        progress = warning.percentage.coerceAtLeast(0f),
                        warningLevel = warning.warningLevel,
                        colorHex = colorHex,
                    )
                }

                val totalBudgetLimit = items.sumOf { it.limitDollars }
                val totalSpentInBudgeted = items.sumOf { it.spentDollars }
                val remaining = totalBudgetLimit - totalSpentInBudgeted
                val usedPct = if (totalBudgetLimit > 0) {
                    (totalSpentInBudgeted / totalBudgetLimit).toFloat().coerceIn(0f, 1f)
                } else {
                    0f
                }

                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        budgets = userBudgets,
                        categories = expenseCategories,
                        budgetItems = items,
                        totalBudgetLimitDollars = totalBudgetLimit,
                        totalSpentInBudgetedCategoriesDollars = totalSpentInBudgeted,
                        totalMonthIncomeDollars = totalMonthIncome,
                        totalMonthExpenseDollars = totalMonthExpense,
                        remainingDollars = remaining,
                        usedPercentage = usedPct,
                    )
                }
            }.collect {}
        }
    }

    fun addBudget(
        categoryId: Int,
        limitAmountDollars: Double,
        period: BudgetPeriod = BudgetPeriod.MONTHLY,
    ) {
        val validCategory = _uiState.value.categories.find {
            it.categoryId == categoryId && it.type == CategoryType.EXPENSE
        }
        if (validCategory == null) {
            _uiState.update { it.copy(errorMessage = "Please select an expense category.") }
            return
        }
        if (limitAmountDollars <= 0) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid budget limit.") }
            return
        }

        viewModelScope.launch {
            val limitCents = round(limitAmountDollars * 100).toLong()
            val now = LocalDate.now()

            // Enforce one active budget per expense category
            val existing = _uiState.value.budgets.find {
                it.userId == currentUserId && it.categoryId == validCategory.categoryId
            }

            try {
                if (existing != null) {
                    budgetRepository.updateBudget(
                        existing.copy(
                            limitAmount = limitCents,
                            periodType = period,
                            isActive = true,
                        ),
                    )
                    BudgetNotificationHelper.notifyBudgetSaved(
                        context = context,
                        categoryName = validCategory.categoryName,
                        limitUSD = limitCents / 100.0,
                        isUpdate = true,
                    )
                } else {
                    budgetRepository.addBudget(
                        Budget(
                            budgetId = 0,
                            userId = currentUserId,
                            categoryId = validCategory.categoryId,
                            limitAmount = limitCents,
                            periodType = period,
                            startDate = now,
                            endDate = now.plusMonths(1),
                            autoRenew = true,
                            isActive = true,
                        ),
                    )
                    BudgetNotificationHelper.notifyBudgetSaved(
                        context = context,
                        categoryName = validCategory.categoryName,
                        limitUSD = limitCents / 100.0,
                        isUpdate = false,
                    )
                }
                _uiState.update {
                    it.copy(
                        isAddBudgetDialogOpen = false,
                        selectedBudgetForEdit = null,
                        preselectedCategoryId = null,
                        errorMessage = null,
                    )
                }
            } catch (ex: Exception) {
                _uiState.update { it.copy(errorMessage = ex.message ?: "Failed to save budget.") }
            }
        }
    }

    fun updateBudget(budgetId: Int, categoryId: Int, limitAmountDollars: Double) {
        if (limitAmountDollars <= 0) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid budget limit.") }
            return
        }

        val existing = _uiState.value.budgets.find { it.budgetId == budgetId }
        val targetCategoryId = existing?.categoryId ?: categoryId
        val validCategory = _uiState.value.categories.find {
            it.categoryId == targetCategoryId && it.type == CategoryType.EXPENSE
        }
        if (validCategory == null) {
            _uiState.update { it.copy(errorMessage = "Budgets can only be set for expense categories.") }
            return
        }

        viewModelScope.launch {
            val limitCents = round(limitAmountDollars * 100).toLong()
            try {
                if (existing != null) {
                    budgetRepository.updateBudget(
                        existing.copy(
                            categoryId = validCategory.categoryId,
                            limitAmount = limitCents,
                        ),
                    )
                    BudgetNotificationHelper.notifyBudgetSaved(
                        context = context,
                        categoryName = validCategory.categoryName,
                        limitUSD = limitCents / 100.0,
                        isUpdate = true,
                    )
                } else {
                    addBudget(validCategory.categoryId, limitAmountDollars)
                    return@launch
                }
                _uiState.update {
                    it.copy(
                        isAddBudgetDialogOpen = false,
                        selectedBudgetForEdit = null,
                        preselectedCategoryId = null,
                        errorMessage = null,
                    )
                }
            } catch (ex: Exception) {
                _uiState.update { it.copy(errorMessage = ex.message ?: "Failed to update budget.") }
            }
        }
    }

    fun deleteBudget(id: Int) {
        viewModelScope.launch {
            try {
                budgetRepository.deleteBudget(id)
            } catch (ex: Exception) {
                _uiState.update { it.copy(errorMessage = ex.message ?: "Failed to delete budget.") }
            }
        }
    }

    fun openAddBudgetDialog(
        editingBudget: BudgetItemUi? = null,
        preselectedCategoryId: Int? = null,
    ) {
        _uiState.update {
            it.copy(
                isAddBudgetDialogOpen = true,
                selectedBudgetForEdit = editingBudget,
                preselectedCategoryId = preselectedCategoryId,
                errorMessage = null,
            )
        }
    }

    fun closeAddBudgetDialog() {
        _uiState.update {
            it.copy(
                isAddBudgetDialogOpen = false,
                selectedBudgetForEdit = null,
                preselectedCategoryId = null,
                errorMessage = null,
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
