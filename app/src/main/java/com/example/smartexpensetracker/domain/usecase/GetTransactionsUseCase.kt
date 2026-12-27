package com.example.smartexpensetracker.domain.usecase

import com.example.smartexpensetracker.domain.model.Transaction
import com.example.smartexpensetracker.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTransactionsUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {
    operator fun invoke(userId: Int): Flow<List<Transaction>> {
        return transactionRepository.getAllTransactions(userId)
    }
}
