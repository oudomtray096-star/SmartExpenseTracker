package com.example.smartexpensetracker.domain.model

import com.example.smartexpensetracker.data.local.entity.BudgetPeriod
import java.time.LocalDate

data class Budget(
    val budgetId: Int,
    val userId: Int,
    val categoryId: Int,
    val limitAmount: Long,
    val periodType: BudgetPeriod,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val autoRenew: Boolean,
    val isActive: Boolean
)