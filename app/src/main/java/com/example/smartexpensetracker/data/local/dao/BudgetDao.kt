package com.example.smartexpensetracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.smartexpensetracker.data.local.entity.Budgets
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addBudget(budgets: Budgets)

    @Update
    suspend fun updateBudget(budgets: Budgets)

    @Query("SELECT * FROM Budgets")
    fun getBudgets(): Flow<List<Budgets>>

    @Query("DELETE FROM Budgets WHERE budgetId = :id")
    suspend fun deleteBudget(id: Int)

    @Query("SELECT * FROM Budgets WHERE budgetId = :id LIMIT 1")
    suspend fun getBudgetById(id: Int): Budgets?
}
