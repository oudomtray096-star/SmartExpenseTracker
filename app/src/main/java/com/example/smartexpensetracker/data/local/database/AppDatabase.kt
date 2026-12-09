package com.example.smartexpensetracker.data.local.database



import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.smartexpensetracker.data.local.dao.AccountDao
import com.example.smartexpensetracker.data.local.entity.Account
import com.example.smartexpensetracker.data.local.entity.CategoryEntity
import com.example.smartexpensetracker.data.local.entity.Transaction

@Database(
    entities = [
        Account::class,
        CategoryEntity::class,
        Transaction::class,

    ] ,
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase()

