package com.example.smartexpensetracker.domain.repository

import com.example.smartexpensetracker.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun signIn(email: String, password: String): Result<User>
    suspend fun signUp(name: String, email: String, password: String, defaultCurrency: String = "USD"): Result<User>
    suspend fun updateProfile(userId: Int, name: String, email: String): Result<User>
    fun getLoggedInUser(): Flow<User?>
    suspend fun signOut()
}
