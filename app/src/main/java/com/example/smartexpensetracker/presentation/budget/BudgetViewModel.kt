package com.example.smartexpensetracker.presentation.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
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
    val colorHex: String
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
    val errorMessage: String? = null
)

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository,
    private val authRepository: AuthRepository,
    private val getBudgetWarningsUseCase: GetBudgetWarningsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(BudgetUiState())
    val uiState: StateFlow<BudgetUiState> = _uiState.asStateFlow()

    private var currentUserId: Int = 1

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            authRepository.getLoggedInUser().collect { user ->
                val userId = user?.userId ?: 1
                currentUserId = userId

                observeBudgetOverview(userId, _uiState.value.selectedMonth)
            }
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
        val (startDate, endDate) = getDateRangeForMonth(monthStr)

        viewModelScope.launch {
            combine(
                budgetRepository.getBudgets(),
                categoryRepository.getAllCategories(userId),
                transactionRepository.getAllTransactions(userId),
                getBudgetWarningsUseCase(userId, startDate, endDate)
            ) { budgets, categories, transactions, warnings ->
                val userTransactions = transactions.filter {
                    it.userId == userId && it.date in startDate..endDate
                }

                val incomeCents = userTransactions.filter { it.transactionType == TransactionType.INCOME }.sumOf { it.amount }
                val totalExpenseCents = userTransactions.filter { it.transactionType == TransactionType.EXPENSE }.sumOf { it.amount }

                val totalMonthIncome = incomeCents.toDouble() / 100.0
                val totalMonthExpense = totalExpenseCents.toDouble() / 100.0

                val userBudgets = budgets.filter { it.userId == userId && it.isActive }

                val items = warnings.map { warning ->
                    val category = categories.find { it.categoryId == warning.categoryId }
                    val colorHex = category?.color ?: "#7047EB"

                    BudgetItemUi(
                        budgetId = warning.budgetId,
                        categoryId = warning.categoryId,
                        categoryName = warning.categoryName,
                        spentDollars = warning.spentDollars,
                        limitDollars = warning.limitDollars,
                        progress = warning.percentage.coerceAtLeast(0f),
                        warningLevel = warning.warningLevel,
                        colorHex = colorHex
                    )
                }

                val totalBudgetLimit = items.sumOf { it.limitDollars }
                val totalSpentInBudgeted = items.sumOf { it.spentDollars }
                val remaining = totalBudgetLimit - totalSpentInBudgeted
                val usedPct = if (totalBudgetLimit > 0) (totalSpentInBudgeted / totalBudgetLimit).toFloat().coerceIn(0f, 1f) else 0f

                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        budgets = userBudgets,
                        categories = categories.filter { it.type == CategoryType.EXPENSE },
                        budgetItems = items,
                        totalBudgetLimitDollars = totalBudgetLimit,
                        totalSpentInBudgetedCategoriesDollars = totalSpentInBudgeted,
                        totalMonthIncomeDollars = totalMonthIncome,
                        totalMonthExpenseDollars = totalMonthExpense,
                        remainingDollars = remaining,
                        usedPercentage = usedPct
                    )
                }
            }.collect {}
        }
    }

    fun addBudget(categoryId: Int, limitAmountDollars: Double, period: BudgetPeriod = BudgetPeriod.MONTHLY) {
        if (limitAmountDollars <= 0) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid budget limit.") }
            return
        }

        viewModelScope.launch {
            val limitCents = round(limitAmountDollars * 100).toLong()
            val now = LocalDate.now()

            // One budget per category; saving again updates it
            val existing = _uiState.value.budgets.find { it.userId == currentUserId && it.categoryId == categoryId }

            try {
                if (existing != null) {
                    val updated = existing.copy(
                        limitAmount = limitCents,
                        periodType = period
                    )
                    budgetRepository.updateBudget(updated)
                } else {
                    val budget = Budget(
                        budgetId = 0,
                        userId = currentUserId,
                        categoryId = categoryId,
                        limitAmount = limitCents,
                        periodType = period,
                        startDate = now,
                        endDate = now.plusMonths(1),
                        autoRenew = true,
                        isActive = true
                    )
                    budgetRepository.addBudget(budget)
                }
                _uiState.update { it.copy(isAddBudgetDialogOpen = false, selectedBudgetForEdit = null, errorMessage = null) }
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

        viewModelScope.launch {
            val limitCents = round(limitAmountDollars * 100).toLong()
            val existing = _uiState.value.budgets.find { it.budgetId == budgetId } ?: _uiState.value.budgets.find { it.categoryId == categoryId }

            try {
                if (existing != null) {
                    val updated = existing.copy(
                        categoryId = categoryId,
                        limitAmount = limitCents
                    )
                    budgetRepository.updateBudget(updated)
                } else {
                    addBudget(categoryId, limitAmountDollars)
                    return@launch
                }
                _uiState.update { it.copy(isAddBudgetDialogOpen = false, selectedBudgetForEdit = null, errorMessage = null) }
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

    fun openAddBudgetDialog(editingBudget: BudgetItemUi? = null) {
        _uiState.update { it.copy(isAddBudgetDialogOpen = true, selectedBudgetForEdit = editingBudget, errorMessage = null) }
    }

    fun closeAddBudgetDialog() {
        _uiState.update { it.copy(isAddBudgetDialogOpen = false, selectedBudgetForEdit = null, errorMessage = null) }
    }
}
