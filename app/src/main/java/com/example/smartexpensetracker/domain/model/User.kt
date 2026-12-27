package com.example.smartexpensetracker.domain.model

data class User(
    val userId: Int,
    val name: String,
    val email: String,
    val defaultCurrency: String = "USD"
)
