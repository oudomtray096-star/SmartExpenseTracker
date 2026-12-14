package com.example.smartexpensetracker.data.local.converter

import androidx.room.TypeConverter
import java.math.BigDecimal

enum class CategoryType { INCOME, EXPENSE }
enum class TransactionType { INCOME, EXPENSE }
enum class RecurringFrequency { DAILY, WEEKLY, MONTHLY, YEARLY }
enum class ExportFormat { CSV, PDF, XLSX }
enum class StorageType { LOCAL, CLOUD }
enum class ExportStatus { PENDING, COMPLETED, FAILED }

class RoomTypeConverters {

    @TypeConverter
    fun fromBigDecimal(value: BigDecimal?): String? = value?.toPlainString()

    @TypeConverter
    fun toBigDecimal(value: String?): BigDecimal? = value?.let { BigDecimal(it) }

    @TypeConverter
    fun fromCategoryType(value: CategoryType): String = value.name

    @TypeConverter
    fun toCategoryType(value: String): CategoryType = CategoryType.valueOf(value)

    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)

    @TypeConverter
    fun fromRecurringFrequency(value: RecurringFrequency): String = value.name

    @TypeConverter
    fun toRecurringFrequency(value: String): RecurringFrequency = RecurringFrequency.valueOf(value)

    @TypeConverter
    fun fromExportFormat(value: ExportFormat): String = value.name

    @TypeConverter
    fun toExportFormat(value: String): ExportFormat = ExportFormat.valueOf(value)

    @TypeConverter
    fun fromStorageType(value: StorageType): String = value.name

    @TypeConverter
    fun toStorageType(value: String): StorageType = StorageType.valueOf(value)

    @TypeConverter
    fun fromExportStatus(value: ExportStatus): String = value.name

    @TypeConverter
    fun toExportStatus(value: String): ExportStatus = ExportStatus.valueOf(value)
}
