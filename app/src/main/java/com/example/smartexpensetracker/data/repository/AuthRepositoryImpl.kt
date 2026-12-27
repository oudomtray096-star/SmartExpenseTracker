package com.example.smartexpensetracker.data.repository

import com.example.smartexpensetracker.data.local.dao.UserDao
import com.example.smartexpensetracker.data.local.entity.UserEntity
import com.example.smartexpensetracker.data.mapper.toDomain
import com.example.smartexpensetracker.domain.model.User
import com.example.smartexpensetracker.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao
) : AuthRepository {

    private val _currentUser = MutableStateFlow<User?>(null)

    override suspend fun signIn(email: String, password: String): Result<User> {
        return try {
            val userEntity = userDao.getUserByEmailAndPassword(email.trim(), password)
            if (userEntity != null) {
                val user = userEntity.toDomain()
                _currentUser.value = user
                Result.success(user)
            } else {
                val existingEmail = userDao.getUserByEmail(email.trim())
                if (existingEmail != null) {
                    Result.failure(Exception("Incorrect password. Please try again."))
                } else {
                    Result.failure(Exception("Account not found. Please sign up."))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signUp(
        name: String,
        email: String,
        password: String,
        defaultCurrency: String
    ): Result<User> {
        return try {
            val cleanEmail = email.trim()
            val existing = userDao.getUserByEmail(cleanEmail)
            if (existing != null) {
                return Result.failure(Exception("Email is already registered. Please sign in."))
            }

            val newUserEntity = UserEntity(
                name = name.trim(),
                email = cleanEmail,
                password = password,
                defaultCurrency = defaultCurrency
            )
            val generatedId = userDao.insertUser(newUserEntity)
            val createdUser = newUserEntity.copy(userId = generatedId.toInt()).toDomain()
            _currentUser.value = createdUser
            Result.success(createdUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getLoggedInUser(): Flow<User?> = _currentUser.asStateFlow()

    override suspend fun signOut() {
        _currentUser.value = null
    }
}
