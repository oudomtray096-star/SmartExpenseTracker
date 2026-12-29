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
    version = 4,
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

                db.execSQL(
                    """
                    INSERT INTO accounts (name, accountType, openingBalanceMinor, currencyCode, createAt, isArchived)
                    VALUES ('Main Cash Account', 'CASH', 100000, 'USD', CAST((strftime('%s','now') || '000') AS INTEGER), 0)
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    INSERT INTO categories (categoryName, userId, type, icon, color) VALUES
                    ('Food & Drink', 1, 'EXPENSE', NULL, '#7047EB'),
                    ('Transportation', 1, 'EXPENSE', NULL, '#3B82F6'),
                    ('Shopping', 1, 'EXPENSE', NULL, '#FF9838'),
                    ('Entertainment', 1, 'EXPENSE', NULL, '#10B981'),
                    ('Salary', 1, 'INCOME', NULL, '#10B981'),
                    ('Freelance', 1, 'INCOME', NULL, '#8B5CF6')
                    """.trimIndent()
                )
            }
        }
    }
}
