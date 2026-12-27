package com.example.smartexpensetracker.data.mapper

import com.example.smartexpensetracker.data.local.entity.CategoryEntity
import com.example.smartexpensetracker.domain.model.Category

fun CategoryEntity.toDomain(): Category {
    return Category(
        categoryId = categoryId,
        categoryName = categoryName,
        userId = userId,
        type = type,
        icon = icon,
        color = color
    )
}

fun Category.toEntity(): CategoryEntity {
    return CategoryEntity(
        categoryId = categoryId,
        categoryName = categoryName,
        userId = userId,
        type = type,
        icon = icon,
        color = color
    )
}
