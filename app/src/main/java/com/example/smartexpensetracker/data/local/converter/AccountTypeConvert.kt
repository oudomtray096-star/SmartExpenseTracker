package com.example.smartexpensetracker.data.local.converter

import androidx.room.TypeConverters
import com.example.smartexpensetracker.data.local.entity.AccountType

class AccountTypeConvert{

    @TypeConverters
    fun fromAccountType(accountType: AccountType): String{
        return accountType.name
    }

    @TypeConverters
    fun toAccountType(value: String) : AccountType{
        return AccountType.valueOf(value)
    }
}