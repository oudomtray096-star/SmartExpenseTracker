package com.example.smartexpensetracker.domain.repository


import com.example.smartexpensetracker.domain.model.Budget
import kotlinx.coroutines.flow.Flow

interface BudgetRepository{
     fun getBudgets() : Flow<List<Budget>>

    suspend fun addBudget(budget: Budget)

    suspend fun updateBudget(budget: Budget)

    suspend fun getBudgetById(id: Int): Budget?

    suspend fun deleteBudget(id: Int)
}