package com.example.smartexpensetracker.domain.usecase

import com.example.smartexpensetracker.domain.model.Transaction
import com.example.smartexpensetracker.domain.repository.TransactionRepository
import javax.inject.Inject

class DeleteTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {
    suspend operator fun invoke(transaction: Transaction) {
        transactionRepository.deleteTransaction(transaction)
    }
}
