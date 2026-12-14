package com.example.smartexpensetracker.core.di



import com.example.smartexpensetracker.data.repository.BudgetRepositoryImpl
import com.example.smartexpensetracker.domain.repository.BudgetRepository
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
}
