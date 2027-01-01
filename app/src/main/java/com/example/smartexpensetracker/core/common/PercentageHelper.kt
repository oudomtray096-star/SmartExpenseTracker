package com.example.smartexpensetracker.core.common

import com.example.smartexpensetracker.data.local.converter.TransactionType
import com.example.smartexpensetracker.domain.model.Transaction
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

fun calculatePercentageChange(currentAmount: Double, previousAmount: Double, period: String): String {
    if (period.equals("All Time", ignoreCase = true) || previousAmount <= 0.0) {
        return "—"
    }
    val change = ((currentAmount - previousAmount) / previousAmount) * 100.0
    return String.format(Locale.US, "%+.0f%%", change)
}

fun getPreviousPeriodIncomeAndExpense(
    transactions: List<Transaction>,
    currentPeriod: String,
    isTimestampInPeriod: (Long, String) -> Boolean
): Pair<Double, Double> {
    if (currentPeriod.equals("All Time", ignoreCase = true)) {
        return Pair(0.0, 0.0)
    }
    val cal = Calendar.getInstance()
    val previousPeriodStr = when {
        currentPeriod == "This Month" -> {
            cal.add(Calendar.MONTH, -1)
            SimpleDateFormat("MMM yyyy", Locale.US).format(cal.time)
        }
        currentPeriod == "Last Month" -> {
            cal.add(Calendar.MONTH, -2)
            SimpleDateFormat("MMM yyyy", Locale.US).format(cal.time)
        }
        currentPeriod.contains(" ") -> { // e.g. "May 2025"
            try {
                val sdf = SimpleDateFormat("MMM yyyy", Locale.US)
                val date = sdf.parse(currentPeriod)
                if (date != null) {
                    cal.time = date
                    cal.add(Calendar.MONTH, -1)
                    sdf.format(cal.time)
                } else return Pair(0.0, 0.0)
            } catch (_: Exception) {
                return Pair(0.0, 0.0)
            }
        }
        else -> return Pair(0.0, 0.0)
    }

    val prevTx = transactions.filter { isTimestampInPeriod(it.date, previousPeriodStr) }
    val prevIncome = prevTx.filter { it.transactionType == TransactionType.INCOME }.sumOf { it.amount } / 100.0
    val prevExpense = prevTx.filter { it.transactionType == TransactionType.EXPENSE }.sumOf { it.amount } / 100.0
    return Pair(prevIncome, prevExpense)
}
