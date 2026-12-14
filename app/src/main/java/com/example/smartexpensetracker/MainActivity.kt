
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
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.Serializable

import com.example.smartexpensetracker.presentation.budget.BudgetTestScreen
import com.example.smartexpensetracker.presentation.dasboard.ExpenseTrackerScreen as ExpenseTrackerUI
import com.example.smartexpensetracker.presentation.dasboard.ReportsScreen as ReportsUI

@Serializable
data object HomeDestination

@Serializable
data object ReportsDestination
@Serializable
data object BudgetDestination
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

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
        startDestination = BudgetDestination // Temporary testing
    ) {

        composable<HomeDestination> {
            ExpenseTrackerUI(
                onAddClick = {
                    // TODO
                },
                onViewReportsClick = {
                    navController.navigateTab(ReportsDestination)
                },
                onNavigateTab = { route ->
                    when (route.lowercase()) {
                        "home" -> navController.navigateTab(HomeDestination)
                        "reports" -> navController.navigateTab(ReportsDestination)
                    }
                }
            )
        }

        composable<ReportsDestination> {
            ReportsUI(
                onNavigateTab = { route ->
                    when (route.lowercase()) {
                        "home" -> navController.navigateTab(HomeDestination)
                        "reports" -> navController.navigateTab(ReportsDestination)
                    }
                }
            )
        }

        // Temporary Budget testing screen
        composable<BudgetDestination> {
            BudgetTestScreen()
        }
    }
}


private fun <T : Any> NavHostController.navigateTab(route: T) {
    navigate(route) {
        popUpTo<HomeDestination> {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
