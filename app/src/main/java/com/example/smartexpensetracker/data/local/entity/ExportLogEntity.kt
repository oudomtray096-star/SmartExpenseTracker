package com.example.smartexpensetracker.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.smartexpensetracker.data.local.converter.ExportFormat
import com.example.smartexpensetracker.data.local.converter.ExportStatus
import com.example.smartexpensetracker.data.local.converter.StorageType

@Entity(
    tableName = "export_logs",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Account::class,
            parentColumns = ["id"],
            childColumns = ["account_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["user_id"]),
        Index(value = ["account_id"])
    ]
)
data class ExportLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "user_id")
    val userId: Long,
    @ColumnInfo(name = "account_id")
    val accountId: Long? = null,
    val format: ExportFormat,
    @ColumnInfo(name = "storage_type")
    val storageType: StorageType,
    @ColumnInfo(name = "storage_provider")
    val storageProvider: String? = null,
    @ColumnInfo(name = "file_path")
    val filePath: String,
    @ColumnInfo(name = "file_size_bytes")
    val fileSizeBytes: Long,
    @ColumnInfo(name = "filter_start_date")
    val filterStartDate: Long? = null,
    @ColumnInfo(name = "filter_end_date")
    val filterEndDate: Long? = null,
    val status: ExportStatus,
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
