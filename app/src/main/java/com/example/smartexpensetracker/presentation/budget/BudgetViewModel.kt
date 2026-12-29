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

                observeBudgetOverview(userId)
            }
        }
    }

    private fun observeBudgetOverview(userId: Int) {
        viewModelScope.launch {
            combine(
                budgetRepository.getBudgets(),
                categoryRepository.getAllCategories(userId),
                transactionRepository.getAllTransactions(userId),
                getBudgetWarningsUseCase(userId)
            ) { budgets, categories, transactions, warnings ->
                val userTransactions = transactions.filter { it.userId == userId }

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
