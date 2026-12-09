package com.example.smartexpensetracker.data.local.entity

import androidx.compose.ui.graphics.Color
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey


// Entity is a database table structure
@Entity(tableName = "categories",
    foreignKeys = [
        ForeignKey(
            entity = Account::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("userId")
    ]

    )
data class CategoryEntity(

    @PrimaryKey(autoGenerate = true)
    val categoryId: Int,

    val categoryName: String,

    val userId: Int,

    val icon: String? = null,

    val color: String? = null


)
