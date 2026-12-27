package com.example.smartexpensetracker.domain.repository

import com.example.smartexpensetracker.data.local.converter.CategoryType
import com.example.smartexpensetracker.domain.model.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun getAllCategories(userId: Int): Flow<List<Category>>
    fun getCategoriesByType(userId: Int, type: CategoryType): Flow<List<Category>>
    suspend fun insertCategory(category: Category): Long
    suspend fun updateCategory(category: Category)
    suspend fun deleteCategory(category: Category)
}
