package com.example.smartexpensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AccountType {
    CASH,
    BANK,
    WALLET,
    CREDIT_CARD,
    SAVINGS
}

@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,

    val accountType: AccountType,

    val openingBalanceMinor: Long,

    val currencyCode: String,

    val createAt: Long = System.currentTimeMillis(),

    val isArchived: Boolean = false
)
