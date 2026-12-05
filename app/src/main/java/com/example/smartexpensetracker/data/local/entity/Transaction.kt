package com.example.smartexpensetracker.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey



@Entity(tableName = "transactions",
    foreignKeys = [ // it tells room that this table has relation with other tables
        ForeignKey(
            entity = Account::class,//Specifies which Entity is the parent table.
            parentColumns = ["id"] ,// primary key
            childColumns = ["userId"],// Foreig key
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
        Index("userId"),
        Index("categoryId")
    ]
    )
data class Transaction (

    @PrimaryKey(autoGenerate = true)
    val transactionId: Int,

    val userId: Int,

    val categoryId : Int,

    val amount: Long,

    val description: String,

    val date: Long = System.currentTimeMillis()

)