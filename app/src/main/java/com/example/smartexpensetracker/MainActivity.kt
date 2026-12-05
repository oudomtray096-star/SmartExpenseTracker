
package com.example.smartexpensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

import com.example.smartexpensetracker.data.local.database.AppDatabase
import com.example.smartexpensetracker.presentation.dasboard.ExpenseTrackerScreen as ExpenseTrackerUI
import com.example.smartexpensetracker.presentation.dasboard.ReportsScreen as ReportsUI

// Navigation destinations
@Serializable
data object HomeDestination

@Serializable
data object ReportsDestination


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "expense_database"
        ).build()

        // Test Room Database
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val sqliteDb = db.openHelper.writableDatabase

                android.util.Log.d(
                    "ROOM_TEST",
                    "Database opened successfully!"
                )

                val cursor = sqliteDb.query(
                    "SELECT name FROM sqlite_master WHERE type='table'"
                )

                cursor.use {
                    while (it.moveToNext()) {
                        android.util.Log.d(
                            "ROOM_TEST",
                            "Table: ${it.getString(0)}"
                        )
                    }
                }

            } catch (e: Exception) {
                android.util.Log.e(
                    "ROOM_TEST",
                    "Database failed!",
                    e
                )
            }
        }

        setContent {
            MaterialTheme {
                SmartExpenseNavigation()
            }
        }
    }
}


@Composable
fun SmartExpenseNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = HomeDestination
    ) {

        composable<HomeDestination> {
            ExpenseTrackerUI(
                onAddClick = {
                    // TODO: Navigate to Add Transaction
                },

                onViewReportsClick = {
                    navController.navigateTab(ReportsDestination)
                },

                onNavigateTab = { route ->

                    when (route.lowercase()) {

                        "home" -> {
                            navController.navigateTab(HomeDestination)
                        }

                        "reports" -> {
                            navController.navigateTab(ReportsDestination)
                        }
                    }
                }
            )
        }

        composable<ReportsDestination> {

            ReportsUI(
                onNavigateTab = { route ->

                    when (route.lowercase()) {

                        "home" -> {
                            navController.navigateTab(HomeDestination)
                        }

                        "reports" -> {
                            navController.navigateTab(ReportsDestination)
                        }
                    }
                }
            )
        }
    }
}


// Reusable Navigation Function
private fun <T : Any> NavHostController.navigateTab(route: T) {

    navigate(route) {

        popUpTo<HomeDestination> {
            saveState = true
        }

        launchSingleTop = true
        restoreState = true
    }
}
