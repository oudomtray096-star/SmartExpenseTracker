package com.example.smartexpensetracker.domain.repository

import com.example.smartexpensetracker.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun getAllTransactions(userId: Int): Flow<List<Transaction>>
    fun getTransactionsByDateRange(userId: Int, startDate: Long, endDate: Long): Flow<List<Transaction>>
    suspend fun insertTransaction(transaction: Transaction): Long
    suspend fun updateTransaction(transaction: Transaction)
    suspend fun deleteTransaction(transaction: Transaction)
}
