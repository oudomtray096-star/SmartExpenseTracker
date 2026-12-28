package com.example.smartexpensetracker.domain.usecase

import com.example.smartexpensetracker.data.local.converter.TransactionType
import com.example.smartexpensetracker.domain.model.Transaction
import com.example.smartexpensetracker.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTransactionsUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {
    operator fun invoke(userId: Int, type: TransactionType? = null): Flow<List<Transaction>> {
        return if (type == null) {
            transactionRepository.getAllTransactions(userId)
        } else {
            transactionRepository.getTransactionsByType(userId, type)
        }
    }
}
