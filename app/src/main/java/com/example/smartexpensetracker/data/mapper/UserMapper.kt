package com.example.smartexpensetracker.data.mapper

import com.example.smartexpensetracker.data.local.entity.UserEntity
import com.example.smartexpensetracker.domain.model.User

fun UserEntity.toDomain(): User {
    return User(
        userId = userId,
        name = name,
        email = email,
        defaultCurrency = defaultCurrency
    )
}
