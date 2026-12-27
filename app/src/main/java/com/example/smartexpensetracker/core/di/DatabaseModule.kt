package com.example.smartexpensetracker.core.di

import android.content.Context
import androidx.room.Room
import com.example.smartexpensetracker.data.local.dao.AccountDao
import com.example.smartexpensetracker.data.local.dao.BudgetDao
import com.example.smartexpensetracker.data.local.dao.CategoryDao
import com.example.smartexpensetracker.data.local.dao.TransactionDao
import com.example.smartexpensetracker.data.local.dao.UserDao
import com.example.smartexpensetracker.data.local.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "expense_database"
        )
            .fallbackToDestructiveMigration()
            .addCallback(AppDatabase.CALLBACK)
            .build()
    }

    @Provides
    fun provideAccountDao(
        database: AppDatabase
    ): AccountDao {
        return database.accountDao()
    }

    @Provides
    fun provideBudgetDao(
        database: AppDatabase
    ): BudgetDao {
        return database.budgetDao()
    }

    @Provides
    fun provideCategoryDao(
        database: AppDatabase
    ): CategoryDao {
        return database.categoryDao()
    }

    @Provides
    fun provideTransactionDao(
        database: AppDatabase
    ): TransactionDao {
        return database.transactionDao()
    }

    @Provides
    fun provideUserDao(
        database: AppDatabase
    ): UserDao {
        return database.userDao()
    }
}
