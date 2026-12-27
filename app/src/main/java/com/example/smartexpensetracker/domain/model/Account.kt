package com.example.smartexpensetracker.domain.model

import com.example.smartexpensetracker.data.local.entity.AccountType

data class Account(
    val id: Int = 0,
    val name: String,
    val accountType: AccountType,
    val openingBalanceMinor: Long,
    val currencyCode: String,
    val createAt: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false
)
