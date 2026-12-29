package com.example.smartexpensetracker.core.common

import android.R
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.smartexpensetracker.domain.usecase.BudgetWarningLevel
import com.example.smartexpensetracker.domain.usecase.CategoryBudgetWarning
import java.util.Calendar

object BudgetNotificationHelper {

    private const val CHANNEL_ID = "budget_warnings_channel"
    private const val CHANNEL_NAME = "Budget Warnings & Alerts"

    fun evaluateAndSendNotifications(context: Context, warnings: List<CategoryBudgetWarning>) {
        val prefs = context.getSharedPreferences("budget_notifications_prefs", Context.MODE_PRIVATE)
        val cal = Calendar.getInstance()
        val periodKey = "${cal.get(Calendar.YEAR)}_${cal.get(Calendar.MONTH) + 1}"

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications when category budget reaches 80% or 100%"
            }
            notificationManager.createNotificationChannel(channel)
        }

        warnings.forEach { warning ->
            when (warning.warningLevel) {
                BudgetWarningLevel.WARNING_80 -> {
                    val key = "notified_80_${warning.budgetId}_$periodKey"
                    if (!prefs.getBoolean(key, false)) {
                        sendNotification(
                            context = context,
                            notificationManager = notificationManager,
                            id = warning.budgetId * 10 + 1,
                            title = "⚠️ Budget Warning: ${warning.categoryName}",
                            message = "You've reached ${(warning.percentage * 100).toInt()}% of your ${warning.categoryName} budget!"
                        )
                        prefs.edit().putBoolean(key, true).apply()
                    }
                }
                BudgetWarningLevel.OVER_BUDGET_100 -> {
                    val key = "notified_100_${warning.budgetId}_$periodKey"
                    if (!prefs.getBoolean(key, false)) {
                        sendNotification(
                            context = context,
                            notificationManager = notificationManager,
                            id = warning.budgetId * 10 + 2,
                            title = "🚨 Over Budget: ${warning.categoryName}",
                            message = "You have exceeded your ${warning.categoryName} budget!"
                        )
                        prefs.edit().putBoolean(key, true).apply()
                    }
                }
                else -> {}
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun sendNotification(
        context: Context,
        notificationManager: NotificationManager,
        id: Int,
        title: String,
        message: String
    ) {
        try {
            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_dialog_alert)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)

            notificationManager.notify(id, builder.build())
        } catch (e: SecurityException) {
            // Permission not granted or denied; silent fallback for in-app UI
        }
    }
}
