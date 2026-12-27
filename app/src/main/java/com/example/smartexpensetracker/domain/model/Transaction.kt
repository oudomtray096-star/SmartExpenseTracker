package com.example.smartexpensetracker.domain.model

import com.example.smartexpensetracker.data.local.converter.TransactionType

data class Transaction(
    val transactionId: Int = 0,
    val userId: Int,
    val categoryId: Int,
    val accountId: Int,
    val amount: Long,
    val transactionType: TransactionType,
    val description: String,
    val note: String? = null,
    val date: Long = System.currentTimeMillis()
)
