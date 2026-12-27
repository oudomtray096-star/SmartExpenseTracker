package com.example.smartexpensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val userId: Int = 0,

    val name: String,

    val email: String,

    val password: String,

    val defaultCurrency: String = "USD",

    val createdAt: Long = System.currentTimeMillis()
)
