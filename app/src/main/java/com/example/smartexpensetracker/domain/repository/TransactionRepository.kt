package com.example.smartexpensetracker.domain.repository

import com.example.smartexpensetracker.data.local.converter.TransactionType
import com.example.smartexpensetracker.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun getAllTransactions(userId: Int): Flow<List<Transaction>>
    fun getTransactionsByType(userId: Int, type: TransactionType): Flow<List<Transaction>>
    fun getTransactionsByDateRange(userId: Int, startDate: Long, endDate: Long): Flow<List<Transaction>>
    suspend fun getTransactionById(id: Int): Transaction?
    suspend fun insertTransaction(transaction: Transaction): Long
    suspend fun updateTransaction(transaction: Transaction)
    suspend fun deleteTransaction(transaction: Transaction)
}
