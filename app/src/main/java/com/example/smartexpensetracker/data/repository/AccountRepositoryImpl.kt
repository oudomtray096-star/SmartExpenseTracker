package com.example.smartexpensetracker.data.repository

import com.example.smartexpensetracker.data.local.dao.AccountDao
import com.example.smartexpensetracker.data.mapper.toDomain
import com.example.smartexpensetracker.data.mapper.toEntity
import com.example.smartexpensetracker.domain.model.Account
import com.example.smartexpensetracker.domain.repository.AccountRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccountRepositoryImpl @Inject constructor(
    private val accountDao: AccountDao
) : AccountRepository {

    override fun getAllAccounts(): Flow<List<Account>> {
        return accountDao.getAllAccounts().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun getAccountById(id: Int): Account? {
        return accountDao.getAccountById(id)?.toDomain()
    }

    override suspend fun insertAccount(account: Account): Long {
        return accountDao.insertAccount(account.toEntity())
    }

    override suspend fun updateAccount(account: Account) {
        accountDao.updateAccount(account.toEntity())
    }

    override suspend fun deleteAccount(account: Account) {
        accountDao.deleteAccount(account.toEntity())
    }
}
