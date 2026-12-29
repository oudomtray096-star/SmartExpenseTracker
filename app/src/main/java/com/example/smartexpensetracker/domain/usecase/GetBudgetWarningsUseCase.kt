package com.example.smartexpensetracker.domain.usecase

import com.example.smartexpensetracker.data.local.converter.TransactionType
import com.example.smartexpensetracker.data.local.entity.BudgetPeriod
import com.example.smartexpensetracker.domain.repository.BudgetRepository
import com.example.smartexpensetracker.domain.repository.CategoryRepository
import com.example.smartexpensetracker.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

enum class BudgetWarningLevel {
    NONE,
    WARNING_80,      // >= 80% and < 100%
    OVER_BUDGET_100  // >= 100%
}

data class CategoryBudgetWarning(
    val budgetId: Int,
    val categoryId: Int,
    val categoryName: String,
    val spentCents: Long,
    val limitCents: Long,
    val percentage: Float,
    val warningLevel: BudgetWarningLevel,
    val periodType: BudgetPeriod = BudgetPeriod.MONTHLY
) {
    val spentDollars: Double get() = spentCents.toDouble() / 100.0
    val limitDollars: Double get() = limitCents.toDouble() / 100.0
}

class GetBudgetWarningsUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository
) {
    operator fun invoke(userId: Int, startDate: Long = 0L, endDate: Long = Long.MAX_VALUE): Flow<List<CategoryBudgetWarning>> {
        return combine(
            budgetRepository.getBudgets(),
            categoryRepository.getAllCategories(userId),
            transactionRepository.getAllTransactions(userId)
        ) { budgets, categories, transactions ->
            val userBudgets = budgets.filter { it.userId == userId && it.isActive }
            val expenseTransactions = transactions.filter {
                it.userId == userId && it.transactionType == TransactionType.EXPENSE && it.date in startDate..endDate
            }

            userBudgets.mapNotNull { budget ->
                val category = categories.find { it.categoryId == budget.categoryId } ?: return@mapNotNull null

                val spentCents = expenseTransactions
                    .filter { it.categoryId == budget.categoryId }
                    .sumOf { it.amount }

                val limitCents = budget.limitAmount
                if (limitCents <= 0) return@mapNotNull null

                val percentage = spentCents.toFloat() / limitCents.toFloat()
                val warningLevel = when {
                    percentage >= 1.0f -> BudgetWarningLevel.OVER_BUDGET_100
                    percentage >= 0.8f -> BudgetWarningLevel.WARNING_80
                    else -> BudgetWarningLevel.NONE
                }

                CategoryBudgetWarning(
                    budgetId = budget.budgetId,
                    categoryId = budget.categoryId,
                    categoryName = category.categoryName,
                    spentCents = spentCents,
                    limitCents = limitCents,
                    percentage = percentage,
                    warningLevel = warningLevel,
                    periodType = budget.periodType
                )
            }
        }
    }
}
