package com.example.smartexpensetracker.core.di

import com.example.smartexpensetracker.data.repository.AccountRepositoryImpl
import com.example.smartexpensetracker.data.repository.AuthRepositoryImpl
import com.example.smartexpensetracker.data.repository.BudgetRepositoryImpl
import com.example.smartexpensetracker.data.repository.CategoryRepositoryImpl
import com.example.smartexpensetracker.data.repository.TransactionRepositoryImpl
import com.example.smartexpensetracker.domain.repository.AccountRepository
import com.example.smartexpensetracker.domain.repository.AuthRepository
import com.example.smartexpensetracker.domain.repository.BudgetRepository
import com.example.smartexpensetracker.domain.repository.CategoryRepository
import com.example.smartexpensetracker.domain.repository.TransactionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindBudgetRepository(
        implementation: BudgetRepositoryImpl
    ): BudgetRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        implementation: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindAccountRepository(
        implementation: AccountRepositoryImpl
    ): AccountRepository

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(
        implementation: CategoryRepositoryImpl
    ): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindTransactionRepository(
        implementation: TransactionRepositoryImpl
    ): TransactionRepository
}
