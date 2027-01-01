package com.example.smartexpensetracker.core.common

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.smartexpensetracker.MainActivity
import com.example.smartexpensetracker.domain.usecase.BudgetWarningLevel
import com.example.smartexpensetracker.domain.usecase.CategoryBudgetWarning
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.concurrent.atomic.AtomicInteger

enum class AppNotificationType {
    BUDGET_WARNING,
    OVER_BUDGET,
    TRANSACTION,
    BUDGET_SAVED,
}

data class AppNotification(
    val id: Long,
    val title: String,
    val message: String,
    val type: AppNotificationType,
    val timestamp: Long,
    val isRead: Boolean = false,
)

object BudgetNotificationHelper {

    private const val PREFS_NAME = "budget_notifications_prefs"
    private const val KEY_ENABLED = "notifications_enabled"
    private const val KEY_HISTORY = "notification_history_json"
    private const val MAX_HISTORY_ITEMS = 50

    private const val CHANNEL_ID = "budget_warnings_channel"
    private const val CHANNEL_NAME = "Budget Warnings & Alerts"

    private val dynamicNotificationId = AtomicInteger(1000)

    private val _historyVersion = MutableStateFlow(0)
    val historyVersion: StateFlow<Int> = _historyVersion.asStateFlow()

    fun isNotificationsEnabled(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_ENABLED, true)
    }

    fun setNotificationsEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, enabled)
            .apply()
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Notifications for transactions, budgets, and spending alerts"
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun getNotificationHistory(context: Context): List<AppNotification> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_HISTORY, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val type = runCatching {
                        AppNotificationType.valueOf(obj.getString("type"))
                    }.getOrDefault(AppNotificationType.TRANSACTION)
                    add(
                        AppNotification(
                            id = obj.getLong("id"),
                            title = obj.getString("title"),
                            message = obj.getString("message"),
                            type = type,
                            timestamp = obj.getLong("timestamp"),
                            isRead = obj.optBoolean("isRead", false),
                        ),
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun getUnreadCount(context: Context): Int {
        return getNotificationHistory(context).count { !it.isRead }
    }

    fun markAllRead(context: Context) {
        val current = getNotificationHistory(context)
        if (current.none { !it.isRead }) return
        saveHistory(context, current.map { it.copy(isRead = true) })
    }

    fun clearHistory(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_HISTORY)
            .apply()
        _historyVersion.value += 1
    }

    private fun recordNotification(
        context: Context,
        title: String,
        message: String,
        type: AppNotificationType,
    ) {
        val existing = getNotificationHistory(context)
        val newItem = AppNotification(
            id = System.currentTimeMillis() * 100 + (dynamicNotificationId.incrementAndGet() % 100),
            title = title,
            message = message,
            type = type,
            timestamp = System.currentTimeMillis(),
            isRead = false,
        )
        saveHistory(context, (listOf(newItem) + existing).take(MAX_HISTORY_ITEMS))
    }

    private fun saveHistory(context: Context, items: List<AppNotification>) {
        val array = JSONArray()
        items.forEach { item ->
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("message", item.message)
                    put("type", item.type.name)
                    put("timestamp", item.timestamp)
                    put("isRead", item.isRead)
                },
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_HISTORY, array.toString())
            .apply()
        _historyVersion.value += 1
    }

    fun notifyTransactionAdded(
        context: Context,
        isIncome: Boolean,
        amountUSD: Double,
        categoryName: String,
        description: String,
    ) {
        val sign = if (isIncome) "+" else "-"
        val title = if (isIncome) "Income Added" else "Expense Added"
        val detail = if (description.isNotBlank() && description != categoryName) {
            "$sign${formatExactCurrency(amountUSD)} • $categoryName ($description)"
        } else {
            "$sign${formatExactCurrency(amountUSD)} • $categoryName"
        }

        recordNotification(context, title, detail, AppNotificationType.TRANSACTION)
        if (canPostSystemNotification(context)) {
            createNotificationChannel(context)
            sendNotification(context, dynamicNotificationId.incrementAndGet(), title, detail)
        }
    }

    fun notifyBudgetSaved(
        context: Context,
        categoryName: String,
        limitUSD: Double,
        isUpdate: Boolean,
    ) {
        val title = if (isUpdate) "Budget Updated: $categoryName" else "Budget Set: $categoryName"
        val message = "Monthly limit set to ${formatExactCurrency(limitUSD)}"

        recordNotification(context, title, message, AppNotificationType.BUDGET_SAVED)
        if (canPostSystemNotification(context)) {
            createNotificationChannel(context)
            sendNotification(context, dynamicNotificationId.incrementAndGet(), title, message)
        }
    }

    fun evaluateAndSendNotifications(context: Context, warnings: List<CategoryBudgetWarning>) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val cal = Calendar.getInstance()
        val periodKey = "${cal.get(Calendar.YEAR)}_${cal.get(Calendar.MONTH) + 1}"
        val canPostSystem = canPostSystemNotification(context)

        if (canPostSystem) {
            createNotificationChannel(context)
        }

        warnings.forEach { warning ->
            val pct = (warning.percentage * 100).toInt()
            when (warning.warningLevel) {
                BudgetWarningLevel.WARNING_80 -> {
                    val key = "notified_80_${warning.budgetId}_$periodKey"
                    if (!prefs.getBoolean(key, false)) {
                        val title = "Budget Warning: ${warning.categoryName}"
                        val message = "You've reached $pct% of your ${warning.categoryName} budget " +
                            "(${formatExactCurrency(warning.spentDollars)} / ${formatExactCurrency(warning.limitDollars)})."
                        recordNotification(context, title, message, AppNotificationType.BUDGET_WARNING)
                        val sent = if (canPostSystem) {
                            sendNotification(context, warning.budgetId * 10 + 1, title, message)
                        } else {
                            false
                        }
                        if (sent || !canPostSystem) {
                            prefs.edit().putBoolean(key, true).apply()
                        }
                    }
                }

                BudgetWarningLevel.OVER_BUDGET_100 -> {
                    val key = "notified_100_${warning.budgetId}_$periodKey"
                    if (!prefs.getBoolean(key, false)) {
                        val title = "Over Budget: ${warning.categoryName}"
                        val message = "You exceeded your ${warning.categoryName} budget at $pct% " +
                            "(${formatExactCurrency(warning.spentDollars)} / ${formatExactCurrency(warning.limitDollars)})."
                        recordNotification(context, title, message, AppNotificationType.OVER_BUDGET)
                        val sent = if (canPostSystem) {
                            sendNotification(context, warning.budgetId * 10 + 2, title, message)
                        } else {
                            false
                        }
                        if (sent || !canPostSystem) {
                            prefs.edit().putBoolean(key, true).apply()
                        }
                    }
                }

                BudgetWarningLevel.NONE -> Unit
            }
        }
    }

    private fun canPostSystemNotification(context: Context): Boolean {
        return isNotificationsEnabled(context) &&
            hasNotificationPermission(context) &&
            NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    @SuppressLint("MissingPermission")
    private fun sendNotification(
        context: Context,
        id: Int,
        title: String,
        message: String,
    ): Boolean {
        return try {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()

            NotificationManagerCompat.from(context).notify(id, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }
}
