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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.smartexpensetracker.core.common.BudgetNotificationHelper
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.smartexpensetracker.presentation.auth.AuthViewModel
import com.example.smartexpensetracker.presentation.auth.SignInScreen
import com.example.smartexpensetracker.presentation.auth.SignUpScreen
import com.example.smartexpensetracker.presentation.budget.BudgetScreen
import com.example.smartexpensetracker.presentation.budget.ManageBudgetScreen
import com.example.smartexpensetracker.presentation.dasboard.AddTransactionBottomSheet
import com.example.smartexpensetracker.presentation.dasboard.AllTransactionsScreen
import com.example.smartexpensetracker.presentation.dasboard.TransactionViewModel
import com.example.smartexpensetracker.presentation.settings.SettingsScreen
import com.example.smartexpensetracker.ui.theme.SmartExpenseTrackerTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.Serializable

import com.example.smartexpensetracker.presentation.dasboard.ExpenseTrackerScreen as ExpenseTrackerUI
import com.example.smartexpensetracker.presentation.reports.ReportsScreen as ReportsUI

@Serializable
data object SignInDestination

@Serializable
data object SignUpDestination

@Serializable
data object HomeDestination

@Serializable
data object ReportsDestination

@Serializable
data object BudgetDestination

@Serializable
data object SettingsDestination

@Serializable
data object AllTransactionsDestination

@Serializable
data object ManageBudgetDestination

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var isDarkMode by remember { mutableStateOf(false) }
            var selectedCurrency by remember { mutableStateOf("USD ($)") }

            SmartExpenseTrackerTheme(darkTheme = isDarkMode) {
                SmartExpenseNavigation(
                    isDarkMode = isDarkMode,
                    onDarkModeChanged = { isDarkMode = it },
                    selectedCurrency = selectedCurrency,
                    onCurrencyChanged = { selectedCurrency = it }
                )
            }
        }
    }
}

@Composable
fun SmartExpenseNavigation(
    isDarkMode: Boolean = false,
    onDarkModeChanged: (Boolean) -> Unit = {},
    selectedCurrency: String = "USD ($)",
    onCurrencyChanged: (String) -> Unit = {}
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val context = LocalContext.current
    val transactionViewModel: TransactionViewModel = hiltViewModel()
    val transactionUiState by transactionViewModel.uiState.collectAsState()
    var showAddSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            BudgetNotificationHelper.evaluateAndSendNotifications(
                context,
                transactionUiState.budgetWarnings
            )
        }
    }

    LaunchedEffect(Unit) {
        BudgetNotificationHelper.createNotificationChannel(context)
    }

    LaunchedEffect(transactionUiState.userMessage) {
        val message = transactionUiState.userMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        transactionViewModel.clearUserMessage()
    }

    val isAuthRoute = currentRoute?.contains("SignInDestination") == true ||
            currentRoute?.contains("SignUpDestination") == true

    LaunchedEffect(isAuthRoute) {
        if (!isAuthRoute &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            BudgetNotificationHelper.isNotificationsEnabled(context) &&
            !BudgetNotificationHelper.hasNotificationPermission(context)
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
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
                    },
                    onAddClick = {
                        showAddSheet = true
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
                ExpenseTrackerUI(
                    uiState = transactionUiState,
                    selectedCurrency = selectedCurrency,
                    onAddClick = {
                        showAddSheet = true
                    },
                    onSeeAllTransactionsClick = {
                        navController.navigate(AllTransactionsDestination)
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
                AllTransactionsScreen(
                    transactions = transactionUiState.transactions,
                    selectedCurrency = selectedCurrency,
                    onBackClick = { navController.popBackStack() },
                    onDeleteClick = { tx -> transactionViewModel.deleteTransaction(tx) }
                )
            }

            composable<ReportsDestination> {
                ReportsUI(
                    selectedCurrency = selectedCurrency,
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
                    selectedCurrency = selectedCurrency,
                    onManageBudgetClick = {
                        navController.navigate(ManageBudgetDestination)
                    }
                )
            }

            composable<ManageBudgetDestination> {
                ManageBudgetScreen(
                    selectedCurrency = selectedCurrency,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable<SettingsDestination> {
                SettingsScreen(
                    isDarkMode = isDarkMode,
                    onDarkModeChanged = onDarkModeChanged,
                    selectedCurrency = selectedCurrency,
                    onCurrencyChanged = onCurrencyChanged,
                    onSignOutClick = {
                        navController.navigate(SignInDestination) {
                            popUpTo<HomeDestination> { inclusive = true }
                        }
                    }
                )
            }
        }

        if (showAddSheet) {
            AddTransactionBottomSheet(
                categories = transactionUiState.categories,
                onDismissRequest = { showAddSheet = false },
                onSaveTransaction = { amount, type, categoryId, desc, note ->
                    transactionViewModel.addTransaction(amount, type, categoryId, desc, note)
                    showAddSheet = false
                }
            )
        }
    }
}

@Composable
fun AppBottomNavigationBar(
    currentRoute: String?,
    onTabSelected: (String) -> Unit,
    onAddClick: () -> Unit
) {
    val primaryPurple = Color(0xFF7047EB)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItemColumn(
                label = "Home",
                icon = Icons.Default.Home,
                isSelected = currentRoute?.contains("HomeDestination", ignoreCase = true) == true,
                onClick = { onTabSelected("home") },
                primaryPurple = primaryPurple
            )

            BottomNavItemColumn(
                label = "Reports",
                icon = Icons.Default.BarChart,
                isSelected = currentRoute?.contains("ReportsDestination", ignoreCase = true) == true,
                onClick = { onTabSelected("reports") },
                primaryPurple = primaryPurple
            )

            Box(
                modifier = Modifier.padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                FloatingActionButton(
                    onClick = onAddClick,
                    containerColor = primaryPurple,
                    contentColor = Color.White,
                    shape = CircleShape,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                    modifier = Modifier.size(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Transaction",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            BottomNavItemColumn(
                label = "Budget",
                icon = Icons.Default.TrackChanges,
                isSelected = currentRoute?.contains("BudgetDestination", ignoreCase = true) == true,
                onClick = { onTabSelected("budget") },
                primaryPurple = primaryPurple
            )

            BottomNavItemColumn(
                label = "Settings",
                icon = Icons.Default.Settings,
                isSelected = currentRoute?.contains("SettingsDestination", ignoreCase = true) == true,
                onClick = { onTabSelected("settings") },
                primaryPurple = primaryPurple
            )
        }
    }
}

@Composable
private fun BottomNavItemColumn(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    primaryPurple: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) primaryPurple else Color(0xFF9CA3AF),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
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

private fun <T : Any> NavHostController.navigateTab(route: T) {
    navigate(route) {
        popUpTo<HomeDestination> {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
