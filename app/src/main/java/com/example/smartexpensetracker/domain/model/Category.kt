package com.example.smartexpensetracker.domain.model

import com.example.smartexpensetracker.data.local.converter.CategoryType

data class Category(
    val categoryId: Int = 0,
    val categoryName: String,
    val userId: Int,
    val type: CategoryType = CategoryType.EXPENSE,
    val icon: String? = null,
    val color: String? = null
)
