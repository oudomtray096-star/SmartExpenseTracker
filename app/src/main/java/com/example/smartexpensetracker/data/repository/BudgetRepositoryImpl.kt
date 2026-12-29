package com.example.smartexpensetracker.data.repository
import com.example.smartexpensetracker.data.local.dao.BudgetDao
import com.example.smartexpensetracker.data.local.entity.Budgets
import com.example.smartexpensetracker.data.mapper.toDomain
import com.example.smartexpensetracker.data.mapper.toEntity
import com.example.smartexpensetracker.domain.model.Budget
import com.example.smartexpensetracker.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class BudgetRepositoryImpl @Inject constructor(
    private val budgetDao: BudgetDao
): BudgetRepository{
    override  fun getBudgets(): Flow<List<Budget>> {
        return budgetDao.getBudgets().map { budgets ->
            budgets.map { it.toDomain() }
        }
    }

    override suspend fun addBudget(budget: Budget) {
        budgetDao.addBudget(budget.toEntity())
    }

    override suspend fun updateBudget(budget: Budget) {
        budgetDao.updateBudget(budget.toEntity())
    }

    override suspend fun getBudgetById(id: Int): Budget? {
        return budgetDao.getBudgetById(id)?.toDomain()
    }

    override suspend fun deleteBudget(id: Int) {
        budgetDao.deleteBudget(id)
    }

}