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
    val errorMessage: String? = null
)

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository,
    private val authRepository: AuthRepository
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

                observeBudgetOverview(userId)
            }
        }
    }

    private fun observeBudgetOverview(userId: Int) {
        viewModelScope.launch {
            combine(
                budgetRepository.getBudgets(),
                categoryRepository.getAllCategories(userId),
                transactionRepository.getAllTransactions(userId)
            ) { budgets, categories, transactions ->
                val cal = Calendar.getInstance()
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                val startOfMonth = cal.timeInMillis

                val thisMonthTransactions = transactions.filter { it.userId == userId && it.date in startOfMonth..Long.MAX_VALUE }

                val incomeCents = thisMonthTransactions.filter { it.transactionType == TransactionType.INCOME }.sumOf { it.amount }
                val totalExpenseCents = thisMonthTransactions.filter { it.transactionType == TransactionType.EXPENSE }.sumOf { it.amount }

                val totalMonthIncome = incomeCents.toDouble() / 100.0
                val totalMonthExpense = totalExpenseCents.toDouble() / 100.0

                val userBudgets = budgets.filter { it.userId == userId && it.isActive }
                val expenseTransactions = thisMonthTransactions.filter { it.transactionType == TransactionType.EXPENSE }

                val items = userBudgets.map { budget ->
                    val catSpentCents = expenseTransactions.filter { it.categoryId == budget.categoryId }.sumOf { it.amount }
                    val spentDollars = catSpentCents.toDouble() / 100.0
                    val limitDollars = budget.limitAmount.toDouble() / 100.0
                    val progress = if (limitDollars > 0) (spentDollars / limitDollars).toFloat().coerceAtLeast(0f) else 0f

                    val warningLevel = when {
                        limitDollars > 0 && spentDollars >= limitDollars -> BudgetWarningLevel.OVER_BUDGET_100
                        limitDollars > 0 && spentDollars >= limitDollars * 0.8 -> BudgetWarningLevel.WARNING_80
                        else -> BudgetWarningLevel.NONE
                    }

                    val category = categories.find { it.categoryId == budget.categoryId }
                    val catName = category?.categoryName ?: "Category"
                    val colorHex = category?.color ?: "#7047EB"

                    BudgetItemUi(
                        budgetId = budget.budgetId,
                        categoryId = budget.categoryId,
                        categoryName = catName,
                        spentDollars = spentDollars,
                        limitDollars = limitDollars,
                        progress = progress,
                        warningLevel = warningLevel,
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

            try {
                budgetRepository.addBudget(budget)
                _uiState.update { it.copy(isAddBudgetDialogOpen = false, errorMessage = null) }
            } catch (ex: Exception) {
                _uiState.update { it.copy(errorMessage = ex.message ?: "Failed to add budget.") }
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

    fun openAddBudgetDialog() {
        _uiState.update { it.copy(isAddBudgetDialogOpen = true, errorMessage = null) }
    }

    fun closeAddBudgetDialog() {
        _uiState.update { it.copy(isAddBudgetDialogOpen = false, errorMessage = null) }
    }
}
