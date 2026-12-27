package com.example.smartexpensetracker.data.repository

import com.example.smartexpensetracker.data.local.converter.CategoryType
import com.example.smartexpensetracker.data.local.dao.CategoryDao
import com.example.smartexpensetracker.data.mapper.toDomain
import com.example.smartexpensetracker.data.mapper.toEntity
import com.example.smartexpensetracker.domain.model.Category
import com.example.smartexpensetracker.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao
) : CategoryRepository {

    override fun getAllCategories(userId: Int): Flow<List<Category>> {
        return categoryDao.getAllCategories(userId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getCategoriesByType(userId: Int, type: CategoryType): Flow<List<Category>> {
        return categoryDao.getCategoriesByType(userId, type).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun insertCategory(category: Category): Long {
        return categoryDao.insertCategory(category.toEntity())
    }

    override suspend fun updateCategory(category: Category) {
        categoryDao.updateCategory(category.toEntity())
    }

    override suspend fun deleteCategory(category: Category) {
        categoryDao.deleteCategory(category.toEntity())
    }
}
