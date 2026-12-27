package com.example.smartexpensetracker.data.mapper

import com.example.smartexpensetracker.data.local.entity.Transaction as TransactionEntity
import com.example.smartexpensetracker.domain.model.Transaction

fun TransactionEntity.toDomain(): Transaction {
    return Transaction(
        transactionId = transactionId,
        userId = userId,
        categoryId = categoryId,
        accountId = accountId,
        amount = amount,
        transactionType = transactionType,
        description = description,
        note = note,
        date = date
    )
}

fun Transaction.toEntity(): TransactionEntity {
    return TransactionEntity(
        transactionId = transactionId,
        userId = userId,
        categoryId = categoryId,
        accountId = accountId,
        amount = amount,
        transactionType = transactionType,
        description = description,
        note = note,
        date = date
    )
}
