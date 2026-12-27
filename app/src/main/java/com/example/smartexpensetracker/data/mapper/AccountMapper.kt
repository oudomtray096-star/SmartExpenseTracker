package com.example.smartexpensetracker.data.mapper

import com.example.smartexpensetracker.data.local.entity.Account as AccountEntity
import com.example.smartexpensetracker.domain.model.Account

fun AccountEntity.toDomain(): Account {
    return Account(
        id = id,
        name = name,
        accountType = accountType,
        openingBalanceMinor = openingBalanceMinor,
        currencyCode = currencyCode,
        createAt = createAt,
        isArchived = isArchived
    )
}

fun Account.toEntity(): AccountEntity {
    return AccountEntity(
        id = id,
        name = name,
        accountType = accountType,
        openingBalanceMinor = openingBalanceMinor,
        currencyCode = currencyCode,
        createAt = createAt,
        isArchived = isArchived
    )
}
