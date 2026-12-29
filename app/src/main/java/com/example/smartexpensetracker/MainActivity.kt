package com.example.smartexpensetracker

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.smartexpensetracker.presentation.auth.AuthViewModel
import com.example.smartexpensetracker.presentation.auth.SignInScreen
import com.example.smartexpensetracker.presentation.auth.SignUpScreen
import com.example.smartexpensetracker.presentation.budget.BudgetScreen
import com.example.smartexpensetracker.presentation.settings.SettingsScreen
import com.example.smartexpensetracker.presentation.transaction.AllTransactionsScreen
import com.example.smartexpensetracker.presentation.transaction.TransactionViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.Serializable

import com.example.smartexpensetracker.presentation.dasboard.ExpenseTrackerScreen as ExpenseTrackerUI
import com.example.smartexpensetracker.presentation.dasboard.ReportsScreen as ReportsUI

@Serializable
data object SignInDestination

@Serializable
data object SignUpDestination

@Serializable
data object HomeDestination

@Serializable
data object AllTransactionsDestination

@Serializable
data object ReportsDestination

@Serializable
data object BudgetDestination

@Serializable
data object SettingsDestination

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
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val permissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { }
        LaunchedEffect(Unit) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isAuthRoute = currentRoute?.contains("SignInDestination") == true ||
            currentRoute?.contains("SignUpDestination") == true

    Scaffold(
        bottomBar = {
            if (!isAuthRoute) {
                AppBottomNavigationBar(
                    currentRoute = currentRoute,
                    onTabSelected = { route ->
                        when (route) {
                            "home" -> navController.navigateTab(HomeDestination)
                            "reports" -> navController.navigateTab(ReportsDestination)
                            "budget" -> navController.navigateTab(BudgetDestination)
                            "settings" -> navController.navigateTab(SettingsDestination)
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = SignInDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<SignInDestination> {
                val authViewModel: AuthViewModel = hiltViewModel()
                val uiState by authViewModel.uiState.collectAsState()

                SignInScreen(
                    uiState = uiState,
                    onSignInClick = { email, password ->
                        authViewModel.signIn(email, password)
                    },
                    onSignUpClick = {
                        authViewModel.resetState()
                        navController.navigate(SignUpDestination)
                    },
                    onSuccessNavigate = {
                        navController.navigate(HomeDestination) {
                            popUpTo<SignInDestination> { inclusive = true }
                        }
                    }
                )
            }

            composable<SignUpDestination> {
                val authViewModel: AuthViewModel = hiltViewModel()
                val uiState by authViewModel.uiState.collectAsState()

                SignUpScreen(
                    uiState = uiState,
                    onSignUpClick = { name, email, password, confirmPassword, currency ->
                        authViewModel.signUp(name, email, password, confirmPassword, currency)
                    },
                    onSignInClick = {
                        authViewModel.resetState()
                        navController.popBackStack()
                    },
                    onSuccessNavigate = {
                        navController.navigate(HomeDestination) {
                            popUpTo<SignInDestination> { inclusive = true }
                        }
                    }
                )
            }

            composable<HomeDestination> {
                val transactionViewModel: TransactionViewModel = hiltViewModel()
                val uiState by transactionViewModel.uiState.collectAsState()

                ExpenseTrackerUI(
                    uiState = uiState,
                    onAddClick = {
                        transactionViewModel.openAddDialog()
                    },
                    onTransactionClick = { transaction ->
                        transactionViewModel.openEditDialog(transaction)
                    },
                    onConfirmAddTransaction = { amount, type, description, categoryId, accountId, note ->
                        transactionViewModel.addTransaction(amount, type, description, categoryId, accountId, note)
                    },
                    onConfirmUpdateTransaction = { transactionId, amount, type, description, categoryId, accountId, note ->
                        transactionViewModel.updateTransaction(transactionId, amount, type, description, categoryId, accountId, note)
                    },
                    onDeleteTransaction = { transaction ->
                        transactionViewModel.deleteTransaction(transaction)
                    },
                    onDismissAddDialog = {
                        transactionViewModel.closeAddDialog()
                    },
                    onSelectPeriod = { period ->
                        transactionViewModel.selectPeriod(period)
                    },
                    onSeeAllClick = {
                        navController.navigate(AllTransactionsDestination)
                    },
                    onSetBudgetClick = {
                        navController.navigateTab(BudgetDestination)
                    },
                    onBellClick = {
                        transactionViewModel.openNotificationsDialog()
                    },
                    onDismissNotificationsDialog = {
                        transactionViewModel.closeNotificationsDialog()
                    },
                    onViewReportsClick = {
                        navController.navigateTab(ReportsDestination)
                    },
                    onNavigateTab = { route ->
                        when (route.lowercase()) {
                            "home" -> navController.navigateTab(HomeDestination)
                            "reports" -> navController.navigateTab(ReportsDestination)
                            "budget" -> navController.navigateTab(BudgetDestination)
                            "settings" -> navController.navigateTab(SettingsDestination)
                        }
                    }
                )
            }

            composable<AllTransactionsDestination> {
                val transactionViewModel: TransactionViewModel = hiltViewModel()
                val uiState by transactionViewModel.uiState.collectAsState()

                AllTransactionsScreen(
                    uiState = uiState,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onTransactionClick = { transaction ->
                        transactionViewModel.openEditDialog(transaction)
                    },
                    onConfirmAddTransaction = { amount, type, description, categoryId, accountId, note ->
                        transactionViewModel.addTransaction(amount, type, description, categoryId, accountId, note)
                    },
                    onConfirmUpdateTransaction = { transactionId, amount, type, description, categoryId, accountId, note ->
                        transactionViewModel.updateTransaction(transactionId, amount, type, description, categoryId, accountId, note)
                    },
                    onDeleteTransaction = { transaction ->
                        transactionViewModel.deleteTransaction(transaction)
                    },
                    onDismissAddDialog = {
                        transactionViewModel.closeAddDialog()
                    }
                )
            }

            composable<ReportsDestination> {
                ReportsUI(
                    onNavigateTab = { route ->
                        when (route.lowercase()) {
                            "home" -> navController.navigateTab(HomeDestination)
                            "reports" -> navController.navigateTab(ReportsDestination)
                            "budget" -> navController.navigateTab(BudgetDestination)
                            "settings" -> navController.navigateTab(SettingsDestination)
                        }
                    }
                )
            }

            composable<BudgetDestination> {
                BudgetScreen(
                    onManageBudgetClick = { }
                )
            }

            composable<SettingsDestination> {
                SettingsScreen(
                    onSignOutClick = {
                        navController.navigate(SignInDestination) {
                            popUpTo<HomeDestination> { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun AppBottomNavigationBar(
    currentRoute: String?,
    onTabSelected: (String) -> Unit
) {
    val primaryPurple = Color(0xFF7047EB)

    val items = listOf(
        NavigationTabItem("Home", "home", Icons.Default.Home),
        NavigationTabItem("Reports", "reports", Icons.Default.BarChart),
        NavigationTabItem("Budget", "budget", Icons.Default.TrackChanges),
        NavigationTabItem("Settings", "settings", Icons.Default.Settings)
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val isSelected = currentRoute?.contains(item.route, ignoreCase = true) == true

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onTabSelected(item.route) }
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (isSelected) primaryPurple else Color(0xFF9CA3AF),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) primaryPurple else Color(0xFF9CA3AF)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(1.5.dp))
                            .background(if (isSelected) primaryPurple else Color.Transparent)
                    )
                }
            }
        }
    }
}

private data class NavigationTabItem(
    val label: String,
    val route: String,
    val icon: ImageVector
)

private fun <T : Any> NavHostController.navigateTab(route: T) {
    navigate(route) {
        popUpTo<HomeDestination> {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
