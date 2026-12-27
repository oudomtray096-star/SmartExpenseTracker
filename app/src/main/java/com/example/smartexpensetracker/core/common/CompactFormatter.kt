package com.example.smartexpensetracker.core.common

import java.util.Locale

fun formatCompactCurrency(amount: Double, currencySymbol: String = "$"): String {
    val absAmount = Math.abs(amount)
    val sign = if (amount < 0) "-" else ""
    return when {
        absAmount >= 1_000_000_000 -> {
            val formatted = absAmount / 1_000_000_000.0
            if (formatted % 1.0 == 0.0) "$sign$currencySymbol${formatted.toInt()}B"
            else String.format(Locale.US, "$sign$currencySymbol%.1fB", formatted)
        }
        absAmount >= 1_000_000 -> {
            val formatted = absAmount / 1_000_000.0
            if (formatted % 1.0 == 0.0) "$sign$currencySymbol${formatted.toInt()}M"
            else String.format(Locale.US, "$sign$currencySymbol%.1fM", formatted)
        }
        absAmount >= 1_000 -> {
            val formatted = absAmount / 1_000.0
            if (formatted % 1.0 == 0.0) "$sign$currencySymbol${formatted.toInt()}k"
            else String.format(Locale.US, "$sign$currencySymbol%.1fk", formatted)
        }
        else -> {
            if (absAmount % 1.0 == 0.0) "$sign$currencySymbol${absAmount.toInt()}"
            else String.format(Locale.US, "$sign$currencySymbol%.2f", absAmount)
        }
    }
}
