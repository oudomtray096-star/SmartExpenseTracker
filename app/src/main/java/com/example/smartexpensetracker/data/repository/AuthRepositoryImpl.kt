package com.example.smartexpensetracker.data.repository

import android.content.Context
import com.example.smartexpensetracker.data.local.dao.UserDao
import com.example.smartexpensetracker.data.local.entity.UserEntity
import com.example.smartexpensetracker.data.mapper.toDomain
import com.example.smartexpensetracker.domain.model.User
import com.example.smartexpensetracker.domain.repository.AuthRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userDao: UserDao
) : AuthRepository {

    private val prefs = context.getSharedPreferences("auth_session_prefs", Context.MODE_PRIVATE)
    private val _currentUser = MutableStateFlow<User?>(null)

    init {
        val savedUserId = prefs.getInt("logged_in_user_id", -1)
        if (savedUserId != -1) {
            CoroutineScope(Dispatchers.IO).launch {
                val userEntity = userDao.getUserById(savedUserId)
                if (userEntity != null) {
                    _currentUser.value = userEntity.toDomain()
                }
            }
        }
    }

    override suspend fun signIn(email: String, password: String): Result<User> {
        return try {
            val userEntity = userDao.getUserByEmailAndPassword(email.trim(), password)
            if (userEntity != null) {
                val user = userEntity.toDomain()
                _currentUser.value = user
                prefs.edit().putInt("logged_in_user_id", user.userId).apply()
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
            prefs.edit().putInt("logged_in_user_id", createdUser.userId).apply()
            Result.success(createdUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateProfile(userId: Int, name: String, email: String): Result<User> {
        return try {
            val userEntity = userDao.getUserById(userId)
                ?: return Result.failure(Exception("User not found"))
            val updatedEntity = userEntity.copy(
                name = name.trim(),
                email = email.trim()
            )
            userDao.updateUser(updatedEntity)
            val updatedUser = updatedEntity.toDomain()
            _currentUser.value = updatedUser
            Result.success(updatedUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getLoggedInUser(): Flow<User?> = _currentUser.asStateFlow()

    override suspend fun signOut() {
        _currentUser.value = null
        prefs.edit().remove("logged_in_user_id").apply()
    }
}
