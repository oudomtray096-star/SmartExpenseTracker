package com.example.smartexpensetracker.data.local.converter

import androidx.room.TypeConverter
import com.example.smartexpensetracker.data.local.entity.AccountType

class AccountTypeConvert {

    @TypeConverter
    fun fromAccountType(accountType: AccountType): String {
        return accountType.name
    }

    @TypeConverter
    fun toAccountType(value: String): AccountType {
        return AccountType.valueOf(value)
    }
}
