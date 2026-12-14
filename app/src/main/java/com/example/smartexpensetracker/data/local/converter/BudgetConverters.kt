package com.example.smartexpensetracker.data.local.converter



import androidx.room.TypeConverter
import com.example.smartexpensetracker.data.local.entity.BudgetPeriod
import java.time.LocalDate

class BudgetConverters {

    // LocalDate -> Long
    @TypeConverter
    fun fromLocalDate(date: LocalDate): Long {
        return date.toEpochDay()
    }

    // Long -> LocalDate
    @TypeConverter
    fun toLocalDate(value: Long): LocalDate {
        return LocalDate.ofEpochDay(value)
    }

    // BudgetPeriod -> String
    @TypeConverter
    fun fromBudgetPeriod(period: BudgetPeriod): String {
        return period.name
    }

    // String -> BudgetPeriod
    @TypeConverter
    fun toBudgetPeriod(value: String): BudgetPeriod {
        return BudgetPeriod.valueOf(value)
    }
}