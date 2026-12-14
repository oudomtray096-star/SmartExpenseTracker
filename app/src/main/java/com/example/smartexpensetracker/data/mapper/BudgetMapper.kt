package com.example.smartexpensetracker.data.mapper

import com.example.smartexpensetracker.data.local.entity.Budgets
import com.example.smartexpensetracker.domain.model.Budget

// Convert Room Entity to Domain Model
fun Budgets.toDomain(): Budget{

    return Budget(
        budgetId = this.budgetId,
        limitAmount = this.limitAmount,
        periodType = this.periodType,
        startDate = this.startDate,
        endDate = this.endDate,
        autoRenew = this.autoRenew,
        isActive = this.isActive,
        userId = this.userId,
        categoryId = this.categoryId

    )
}

// Domain Model → Database Entity
fun Budget.toEntity(): Budgets {
    return Budgets(
        budgetId = budgetId,
        userId = userId,
        categoryId = categoryId,
        limitAmount = limitAmount,
        periodType = periodType,
        startDate = startDate,
        endDate = endDate,
        autoRenew = autoRenew,
        isActive = isActive
    )
}