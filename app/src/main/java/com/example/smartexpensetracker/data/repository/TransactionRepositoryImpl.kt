package com.example.smartexpensetracker.data.repository

import com.example.smartexpensetracker.data.local.converter.TransactionType
import com.example.smartexpensetracker.data.local.dao.TransactionDao
import com.example.smartexpensetracker.data.mapper.toDomain
import com.example.smartexpensetracker.data.mapper.toEntity
import com.example.smartexpensetracker.domain.model.Transaction
import com.example.smartexpensetracker.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao
) : TransactionRepository {

    override fun getAllTransactions(userId: Int): Flow<List<Transaction>> {
        return transactionDao.getAllTransactions(userId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getTransactionsByType(userId: Int, type: TransactionType): Flow<List<Transaction>> {
        return transactionDao.getTransactionsByType(userId, type).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getTransactionsByDateRange(
        userId: Int,
        startDate: Long,
        endDate: Long
    ): Flow<List<Transaction>> {
        return transactionDao.getTransactionsByDateRange(userId, startDate, endDate).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun getTransactionById(id: Int): Transaction? {
        return transactionDao.getTransactionById(id)?.toDomain()
    }

    override suspend fun insertTransaction(transaction: Transaction): Long {
        return transactionDao.insertTransaction(transaction.toEntity())
    }

    override suspend fun updateTransaction(transaction: Transaction) {
        transactionDao.updateTransaction(transaction.toEntity())
    }

    override suspend fun deleteTransaction(transaction: Transaction) {
        transactionDao.deleteTransaction(transaction.toEntity())
    }
}
