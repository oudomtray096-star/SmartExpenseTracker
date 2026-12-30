package com.example.smartexpensetracker.core.common

import java.util.Locale

fun formatCompactCurrency(amountInUSD: Double, currencyCode: String = "USD"): String {
    val isKHR = currencyCode.contains("KHR", ignoreCase = true)
    val convertedAmount = if (isKHR) amountInUSD * 4100.0 else amountInUSD
    val currencySymbol = if (isKHR) "៛" else "$"
    val absAmount = Math.abs(convertedAmount)
    val sign = if (amountInUSD < 0) "-" else ""

    return when {
        absAmount >= 1_000_000_000 -> {
            val formatted = absAmount / 1_000_000_000.0
            val numStr = if (formatted % 1.0 == 0.0) "${formatted.toInt()}" else String.format(Locale.US, "%.1f", formatted)
            if (isKHR) "$sign${numStr}B $currencySymbol" else "$sign$currencySymbol${numStr}B"
        }
        absAmount >= 1_000_000 -> {
            val formatted = absAmount / 1_000_000.0
            val numStr = if (formatted % 1.0 == 0.0) "${formatted.toInt()}" else String.format(Locale.US, "%.1f", formatted)
            if (isKHR) "$sign${numStr}M $currencySymbol" else "$sign$currencySymbol${numStr}M"
        }
        absAmount >= 1_000 -> {
            val formatted = absAmount / 1_000.0
            val numStr = if (formatted % 1.0 == 0.0) "${formatted.toInt()}" else String.format(Locale.US, "%.1f", formatted)
            if (isKHR) "$sign${numStr}k $currencySymbol" else "$sign$currencySymbol${numStr}k"
        }
        else -> {
            val numStr = if (absAmount % 1.0 == 0.0) "${absAmount.toInt()}" else String.format(Locale.US, "%.2f", absAmount)
            if (isKHR) "$sign$numStr $currencySymbol" else "$sign$currencySymbol$numStr"
        }
    }
}
