package com.example.smartexpensetracker.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.smartexpensetracker.data.local.converter.AccountTypeConvert
import com.example.smartexpensetracker.data.local.converter.BudgetConverters
import com.example.smartexpensetracker.data.local.converter.RoomTypeConverters
import com.example.smartexpensetracker.data.local.dao.AccountDao
import com.example.smartexpensetracker.data.local.dao.BudgetDao
import com.example.smartexpensetracker.data.local.dao.CategoryDao
import com.example.smartexpensetracker.data.local.dao.TransactionDao
import com.example.smartexpensetracker.data.local.dao.UserDao
import com.example.smartexpensetracker.data.local.entity.Account
import com.example.smartexpensetracker.data.local.entity.Budgets
import com.example.smartexpensetracker.data.local.entity.CategoryEntity
import com.example.smartexpensetracker.data.local.entity.ExportLogEntity
import com.example.smartexpensetracker.data.local.entity.RecurringTransactionEntity
import com.example.smartexpensetracker.data.local.entity.Transaction
import com.example.smartexpensetracker.data.local.entity.UserEntity

@Database(
    entities = [
        Account::class,
        UserEntity::class,
        CategoryEntity::class,
        Transaction::class,
        Budgets::class,
        ExportLogEntity::class,
        RecurringTransactionEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(BudgetConverters::class, RoomTypeConverters::class, AccountTypeConvert::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun accountDao(): AccountDao

    abstract fun budgetDao(): BudgetDao

    abstract fun categoryDao(): CategoryDao

    abstract fun transactionDao(): TransactionDao

    abstract fun userDao(): UserDao

    companion object {

        val CALLBACK = object : Callback() {

            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)

                db.execSQL(
                    """
                    INSERT INTO users (
                        name,
                        email,
                        password,
                        defaultCurrency
                    )
                    VALUES (
                        'Odom',
                        'odom@example.com',
                        'DEMO_ONLY_NOT_A_REAL_PASSWORD',
                        'USD'
                    )
                    """.trimIndent()
                )
            }
        }
    }
}
