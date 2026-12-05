package com.example.smartexpensetracker.data.local.dao



import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.smartexpensetracker.data.local.entity.Account

@Dao
interface AccountDao {

    // Insert Account ទៅក្នុង Database
    @Insert
    suspend fun insertAccount(account: Account)

    // Read Account ទាំងអស់
    @Query("SELECT * FROM accounts")
    suspend fun getAllAccounts(): List<Account>
}