package com.example.smartexpensetracker.presentation.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartexpensetracker.data.local.converter.TransactionType
import com.example.smartexpensetracker.domain.model.Category
import com.example.smartexpensetracker.domain.model.Transaction
import com.example.smartexpensetracker.domain.repository.AuthRepository
import com.example.smartexpensetracker.domain.repository.CategoryRepository
import com.example.smartexpensetracker.domain.usecase.GetTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import kotlin.math.roundToInt

enum class ReportTab(val label: String) {
    OVERVIEW("Overview"),
    BY_CATEGORY("By Category"),
    BY_TIME("By Time"),
    TREND("Trend"),
}

data class MonthlyReportPoint(
    val month: String,
    val expense: Double,
    val income: Double,
    val transactionCount: Int = 0,
) {
    val net: Double get() = income - expense
}

data class CategoryReportItem(
    val categoryId: Int,
    val name: String,
    val amount: Double,
    val percentage: Int,
    val transactionCount: Int,
    val colorHex: String?,
)

data class ReportsUiState(
    val isLoading: Boolean = true,
    val selectedPeriod: String = ReportsViewModel.PERIOD_THIS_MONTH,
    val selectedTab: ReportTab = ReportTab.OVERVIEW,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val netBalance: Double = 0.0,
    val incomeTrend: String = "No activity",
    val expenseTrend: String = "No activity",
    val monthlyPoints: List<MonthlyReportPoint> = emptyList(),
    val categoryBreakdown: List<CategoryReportItem> = emptyList(),
    val averageMonthlyExpense: Double = 0.0,
    val peakExpenseMonth: String = "-",
    val savingsRatePercent: Int? = null,
    val topCategoryName: String? = null,
    val topCategoryAmount: Double = 0.0,
    val topCategoryPercentage: Int = 0,
    val errorMessage: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val categoryRepository: CategoryRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _selectedPeriod = MutableStateFlow(PERIOD_THIS_MONTH)
    private val _selectedTab = MutableStateFlow(ReportTab.OVERVIEW)

    private val _uiState = MutableStateFlow(ReportsUiState())
    val uiState: StateFlow<ReportsUiState> = _uiState.asStateFlow()

    init {
        observeReports()
    }

    fun selectPeriod(period: String) {
        if (period in AVAILABLE_PERIODS) {
            _selectedPeriod.value = period
        }
    }

    fun selectTab(tab: ReportTab) {
        _selectedTab.value = tab
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun observeReports() {
        viewModelScope.launch {
            val userDataFlow = authRepository.getLoggedInUser()
                .map { it?.userId ?: DEFAULT_USER_ID }
                .distinctUntilChanged()
                .flatMapLatest { userId ->
                    combine(
                        getTransactionsUseCase(userId),
                        categoryRepository.getAllCategories(userId),
                    ) { transactions, categories ->
                        transactions to categories
                    }
                }

            combine(
                userDataFlow,
                _selectedPeriod,
                _selectedTab,
            ) { (transactions, categories), period, tab ->
                buildReportsUiState(
                    transactions = transactions,
                    categories = categories,
                    selectedPeriod = period,
                    selectedTab = tab,
                )
            }
                .catch { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Failed to load reports.",
                        )
                    }
                }
                .collect { computedState ->
                    _uiState.value = computedState
                }
        }
    }

    companion object {
        const val PERIOD_THIS_MONTH = "This Month"
        const val PERIOD_LAST_MONTH = "Last Month"
        const val PERIOD_ALL_TIME = "All Time"
        private const val DEFAULT_USER_ID = 1
        private const val MONTHLY_POINT_COUNT = 5

        val AVAILABLE_PERIODS = listOf(
            PERIOD_THIS_MONTH,
            PERIOD_LAST_MONTH,
            PERIOD_ALL_TIME,
        )

        internal fun buildReportsUiState(
            transactions: List<Transaction>,
            categories: List<Category>,
            selectedPeriod: String,
            selectedTab: ReportTab,
            nowMillis: Long = System.currentTimeMillis(),
        ): ReportsUiState {
            val filteredTx = filterByPeriod(transactions, selectedPeriod, nowMillis)
            val previousTx = when (selectedPeriod) {
                PERIOD_THIS_MONTH -> transactions.filter { isInMonthOffset(it.date, -1, nowMillis) }
                PERIOD_LAST_MONTH -> transactions.filter { isInMonthOffset(it.date, -2, nowMillis) }
                else -> emptyList()
            }

            val totalIncome = filteredTx.sumByType(TransactionType.INCOME)
            val totalExpense = filteredTx.sumByType(TransactionType.EXPENSE)
            val previousIncome = previousTx.sumByType(TransactionType.INCOME)
            val previousExpense = previousTx.sumByType(TransactionType.EXPENSE)

            val incomeTxCount = filteredTx.count { it.transactionType == TransactionType.INCOME }
            val expenseTxCount = filteredTx.count { it.transactionType == TransactionType.EXPENSE }

            val monthlyPoints = buildMonthlyPoints(transactions, nowMillis)
            val categoryMap = categories.associateBy { it.categoryId }

            val categoryBreakdown = filteredTx
                .filter { it.transactionType == TransactionType.EXPENSE }
                .groupBy { it.categoryId }
                .entries
                .map { (catId, txList) ->
                    val category = categoryMap[catId]
                    val amount = txList.sumOf { it.amount } / 100.0
                    val percentage = if (totalExpense > 0.0) {
                        ((amount / totalExpense) * 100.0).roundToInt()
                    } else {
                        0
                    }
                    CategoryReportItem(
                        categoryId = catId,
                        name = category?.categoryName ?: "Other",
                        amount = amount,
                        percentage = percentage,
                        transactionCount = txList.size,
                        colorHex = category?.color,
                    )
                }
                .sortedByDescending { it.amount }

            val activeExpenseMonths = monthlyPoints.filter { it.expense > 0.0 }
            val averageMonthlyExpense = if (activeExpenseMonths.isNotEmpty()) {
                activeExpenseMonths.sumOf { it.expense } / activeExpenseMonths.size
            } else {
                0.0
            }
            val peakMonth = monthlyPoints.maxByOrNull { it.expense }?.takeIf { it.expense > 0.0 }?.month ?: "-"
            val savingsRatePercent = if (totalIncome > 0.0) {
                (((totalIncome - totalExpense) / totalIncome) * 100.0).roundToInt()
            } else {
                null
            }
            val topCategory = categoryBreakdown.firstOrNull()

            return ReportsUiState(
                isLoading = false,
                selectedPeriod = selectedPeriod,
                selectedTab = selectedTab,
                totalIncome = totalIncome,
                totalExpense = totalExpense,
                netBalance = totalIncome - totalExpense,
                incomeTrend = formatTrend(totalIncome, previousIncome, incomeTxCount, selectedPeriod),
                expenseTrend = formatTrend(totalExpense, previousExpense, expenseTxCount, selectedPeriod),
                monthlyPoints = monthlyPoints,
                categoryBreakdown = categoryBreakdown,
                averageMonthlyExpense = averageMonthlyExpense,
                peakExpenseMonth = peakMonth,
                savingsRatePercent = savingsRatePercent,
                topCategoryName = topCategory?.name,
                topCategoryAmount = topCategory?.amount ?: 0.0,
                topCategoryPercentage = topCategory?.percentage ?: 0,
                errorMessage = null,
            )
        }

        private fun List<Transaction>.sumByType(type: TransactionType): Double {
            return asSequence()
                .filter { it.transactionType == type }
                .sumOf { it.amount } / 100.0
        }

        private fun isInMonthOffset(timestamp: Long, monthOffset: Int, nowMillis: Long): Boolean {
            val calTx = Calendar.getInstance().apply { timeInMillis = timestamp }
            val calTarget = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.MONTH, monthOffset)
            }
            return (calTx[Calendar.YEAR] == calTarget[Calendar.YEAR]) &&
                (calTx[Calendar.MONTH] == calTarget[Calendar.MONTH])
        }

        private fun filterByPeriod(
            transactions: List<Transaction>,
            period: String,
            nowMillis: Long,
        ): List<Transaction> {
            return when (period) {
                PERIOD_THIS_MONTH -> transactions.filter { isInMonthOffset(it.date, 0, nowMillis) }
                PERIOD_LAST_MONTH -> transactions.filter { isInMonthOffset(it.date, -1, nowMillis) }
                else -> transactions
            }
        }

        private fun buildMonthlyPoints(
            transactions: List<Transaction>,
            nowMillis: Long,
        ): List<MonthlyReportPoint> {
            val monthFormat = SimpleDateFormat("MMM", Locale.US)
            return (MONTHLY_POINT_COUNT - 1 downTo 0).map { monthsAgo ->
                val targetCal = Calendar.getInstance().apply {
                    timeInMillis = nowMillis
                    set(Calendar.DAY_OF_MONTH, 1)
                    add(Calendar.MONTH, -monthsAgo)
                }
                val targetYear = targetCal[Calendar.YEAR]
                val targetMonth = targetCal[Calendar.MONTH]

                val monthTx = transactions.filter { tx ->
                    val calTx = Calendar.getInstance().apply { timeInMillis = tx.date }
                    (calTx[Calendar.YEAR] == targetYear) && (calTx[Calendar.MONTH] == targetMonth)
                }

                MonthlyReportPoint(
                    month = monthFormat.format(targetCal.time),
                    expense = monthTx.sumByType(TransactionType.EXPENSE),
                    income = monthTx.sumByType(TransactionType.INCOME),
                    transactionCount = monthTx.size,
                )
            }
        }

        private fun formatTrend(
            current: Double,
            previous: Double,
            txCount: Int,
            period: String,
        ): String {
            if (period == PERIOD_ALL_TIME) {
                return "$txCount ${if (txCount == 1) "transaction" else "transactions"}"
            }
            val comparisonLabel = if (period == PERIOD_THIS_MONTH) "last month" else "prior month"
            return when {
                previous > 0.0 -> {
                    val pct = (((current - previous) / previous) * 100.0).roundToInt()
                    when {
                        pct > 0 -> "↑ +$pct% vs $comparisonLabel"
                        pct < 0 -> "↓ $pct% vs $comparisonLabel"
                        else -> "0% vs $comparisonLabel"
                    }
                }
                current > 0.0 -> "New vs $comparisonLabel"
                else -> "No activity"
            }
        }
    }
}
