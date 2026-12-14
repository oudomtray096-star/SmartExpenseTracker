package com.example.smartexpensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate


enum class BudgetPeriod{
    WEEKLY,
    MONTHLY,
    YEARLY
}

@Entity(tableName = "budgets",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["categoryId"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("userId","categoryId")
    ]
    )
data class Budgets(
    @PrimaryKey(autoGenerate = true)
    val budgetId : Int = 0,

    val userId : Int,

    val categoryId: Int,

    val limitAmount: Long,

    val periodType: BudgetPeriod,

    val startDate: LocalDate,

    val endDate: LocalDate,

    val autoRenew: Boolean = true,

    val isActive: Boolean = true,

    val createAt: Long = System.currentTimeMillis()


)