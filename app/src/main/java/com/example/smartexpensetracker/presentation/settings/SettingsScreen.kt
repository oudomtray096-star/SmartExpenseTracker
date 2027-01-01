package com.example.smartexpensetracker.presentation.settings

import android.Manifest
import android.content.Context
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.LocaleListCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.smartexpensetracker.R
import com.example.smartexpensetracker.core.common.BudgetNotificationHelper
import com.example.smartexpensetracker.presentation.auth.AuthUiState
import com.example.smartexpensetracker.presentation.auth.AuthViewModel

@Composable
fun SettingsScreen(
    authViewModel: AuthViewModel = hiltViewModel(),
    isDarkMode: Boolean = false,
    onDarkModeChanged: (Boolean) -> Unit = {},
    selectedCurrency: String = "USD ($)",
    onCurrencyChanged: (String) -> Unit = {},
    onSignOutClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val authUiState by authViewModel.uiState.collectAsState()
    val user = (authUiState as? AuthUiState.Success)?.user

    var editName by remember(user) { mutableStateOf(user?.name ?: "Odom") }
    var editEmail by remember(user) { mutableStateOf(user?.email ?: "odom@example.com") }

    val initialLetter = editName.take(1).uppercase().ifBlank { "O" }
    val primaryPurple = Color(0xFF7047EB)

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val languages = listOf(
        Pair("English", "en"),
        Pair("Khmer (ខ្មែរ)", "km"),
        Pair("Spanish (Español)", "es"),
        Pair("French (Français)", "fr"),
        Pair("German (Deutsch)", "de"),
        Pair("Chinese (中文)", "zh"),
        Pair("Japanese (日本語)", "ja"),
        Pair("Korean (한국어)", "ko"),
        Pair("Vietnamese (Tiếng Việt)", "vi"),
        Pair("Indonesian (Bahasa Indonesia)", "id")
    )

    var selectedLanguageCode by remember {
        mutableStateOf(
            AppCompatDelegate.getApplicationLocales().toLanguageTags().takeIf { it.isNotEmpty() } ?: "en"
        )
    }

    val notifEnabledMsg = stringResource(R.string.notifications_enabled)
    val notifDisabledMsg = stringResource(R.string.notifications_disabled)
    val notifDeniedMsg = stringResource(R.string.notification_permission_denied)
    val exportSuccessMsg = stringResource(R.string.expenses_exported_success)
    val exportFailedPrefix = stringResource(R.string.failed_to_save_file)

    var notificationsEnabled by remember {
        mutableStateOf(
            BudgetNotificationHelper.isNotificationsEnabled(context) &&
                BudgetNotificationHelper.hasNotificationPermission(context)
        )
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsEnabled = granted
        BudgetNotificationHelper.setNotificationsEnabled(context, granted)
        val msg = if (granted) notifEnabledMsg else notifDeniedMsg
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    // System Document Picker Launcher for saving export file
    val fileSaveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    val csvHeader = "Transaction ID,Date,Type,Amount (USD),Category,Description\n"
                    val sampleData = "1,2026-12-04,EXPENSE,5.50,Food & Drink,Lunch at Restaurant\n" +
                            "2,2026-12-04,EXPENSE,1.25,Transportation,Bus Ticket\n" +
                            "3,2026-12-03,INCOME,200.00,Salary,Freelance Payment\n"
                    outputStream.write((csvHeader + sampleData).toByteArray())
                }
                Toast.makeText(context, exportSuccessMsg, Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(context, "$exportFailedPrefix${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFECE6FF)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = primaryPurple,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.settings),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.settings_subtitle),
                        fontSize = 12.sp,
                        color = Color(0xFF808191)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Profile Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(primaryPurple),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initialLetter,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = editName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = editEmail,
                            fontSize = 13.sp,
                            color = Color(0xFF6B7280)
                        )
                    }

                    IconButton(onClick = { showEditProfileDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = stringResource(R.string.edit_profile),
                            tint = primaryPurple
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 1: Preferences
            Text(
                text = stringResource(R.string.preferences),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF808191),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    SettingsRow(
                        icon = Icons.Default.Language,
                        iconBg = Color(0xFFE0F2FE),
                        iconColor = Color(0xFF0284C7),
                        title = stringResource(R.string.language),
                        subtitle = languages.find { selectedLanguageCode.startsWith(it.second) }?.first ?: "English",
                        onClick = { showLanguageDialog = true }
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFF0F0F5))

                    SettingsRow(
                        icon = Icons.Default.AttachMoney,
                        iconBg = Color(0xFFE6F7ED),
                        iconColor = Color(0xFF10B981),
                        title = stringResource(R.string.default_currency),
                        subtitle = selectedCurrency,
                        onClick = { showCurrencyDialog = true }
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFF0F0F5))

                    SettingsRowWithSwitch(
                        icon = Icons.Default.Notifications,
                        iconBg = Color(0xFFEFF6FF),
                        iconColor = Color(0xFF3B82F6),
                        title = stringResource(R.string.notifications),
                        checked = notificationsEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled &&
                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !BudgetNotificationHelper.hasNotificationPermission(context)
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                notificationsEnabled = enabled
                                BudgetNotificationHelper.setNotificationsEnabled(context, enabled)
                                Toast.makeText(
                                    context,
                                    if (enabled) notifEnabledMsg else notifDisabledMsg,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFF0F0F5))

                    SettingsRowWithSwitch(
                        icon = Icons.Default.DarkMode,
                        iconBg = Color(0xFFF3EFFF),
                        iconColor = primaryPurple,
                        title = stringResource(R.string.dark_mode),
                        checked = isDarkMode,
                        onCheckedChange = onDarkModeChanged
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 2: Account & Data
            Text(
                text = stringResource(R.string.account_and_data),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF808191),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    SettingsRow(
                        icon = Icons.Default.FileDownload,
                        iconBg = Color(0xFFFFF7ED),
                        iconColor = Color(0xFFF97316),
                        title = stringResource(R.string.export_expenses),
                        subtitle = stringResource(R.string.csv_report_subtitle),
                        onClick = { showExportDialog = true }
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFF0F0F5))

                    SettingsRow(
                        icon = Icons.Default.Info,
                        iconBg = Color(0xFFF3EFFF),
                        iconColor = primaryPurple,
                        title = stringResource(R.string.about_app),
                        subtitle = stringResource(R.string.about_subtitle),
                        onClick = { showAboutDialog = true }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Sign Out Button
            Button(
                onClick = {
                    authViewModel.signOut()
                    onSignOutClick()
                },
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFDE8E8)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = stringResource(R.string.sign_out),
                        tint = Color(0xFFEF4444)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.sign_out),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFEF4444)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        // 1. Edit Profile Dialog
        if (showEditProfileDialog) {
            AlertDialog(
                onDismissRequest = { showEditProfileDialog = false },
                title = { Text(stringResource(R.string.edit_profile), fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text(stringResource(R.string.name)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = editEmail,
                            onValueChange = { editEmail = it },
                            label = { Text(stringResource(R.string.email)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showEditProfileDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = primaryPurple)
                    ) {
                        Text(stringResource(R.string.save))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditProfileDialog = false }) {
                        Text(stringResource(R.string.cancel), color = Color.Gray)
                    }
                },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp)
            )
        }

        // 2. Language Selector Dialog
        if (showLanguageDialog) {
            AlertDialog(
                onDismissRequest = { showLanguageDialog = false },
                title = { Text(stringResource(R.string.select_language), fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 360.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        languages.forEach { (displayName, code) ->
                            val isSelected = selectedLanguageCode.startsWith(code)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        selectedLanguageCode = code
                                        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(code))
                                        showLanguageDialog = false
                                        (context as? android.app.Activity)?.recreate()
                                    }
                                    .padding(vertical = 10.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = {
                                        selectedLanguageCode = code
                                        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(code))
                                        showLanguageDialog = false
                                        (context as? android.app.Activity)?.recreate()
                                    },
                                    colors = RadioButtonDefaults.colors(selectedColor = primaryPurple)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = displayName,
                                    fontSize = 15.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showLanguageDialog = false }) {
                        Text(stringResource(R.string.close), color = primaryPurple)
                    }
                },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp)
            )
        }

        // 3. Currency Selector Dialog
        if (showCurrencyDialog) {
            AlertDialog(
                onDismissRequest = { showCurrencyDialog = false },
                title = { Text(stringResource(R.string.select_default_currency), fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("USD ($)", "KHR (៛)").forEach { currency ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onCurrencyChanged(currency)
                                        showCurrencyDialog = false
                                    }
                                    .padding(vertical = 10.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedCurrency == currency,
                                    onClick = {
                                        onCurrencyChanged(currency)
                                        showCurrencyDialog = false
                                    },
                                    colors = RadioButtonDefaults.colors(selectedColor = primaryPurple)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = currency,
                                    fontSize = 15.sp,
                                    fontWeight = if (selectedCurrency == currency) FontWeight.Bold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showCurrencyDialog = false }) {
                        Text(stringResource(R.string.close), color = primaryPurple)
                    }
                },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp)
            )
        }

        // 4. Export Expenses File Saver Dialog
        if (showExportDialog) {
            AlertDialog(
                onDismissRequest = { showExportDialog = false },
                title = { Text(stringResource(R.string.export_expense_report), fontWeight = FontWeight.Bold) },
                text = {
                    Text(stringResource(R.string.export_expense_desc))
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showExportDialog = false
                            fileSaveLauncher.launch("smart_expense_report_2026.csv")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = primaryPurple)
                    ) {
                        Text(stringResource(R.string.choose_save_location))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showExportDialog = false }) {
                        Text(stringResource(R.string.cancel), color = Color.Gray)
                    }
                },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp)
            )
        }

        // 5. About App Dialog
        if (showAboutDialog) {
            AlertDialog(
                onDismissRequest = { showAboutDialog = false },
                title = { Text(stringResource(R.string.about_dialog_title), fontWeight = FontWeight.Bold) },
                text = {
                    Text(stringResource(R.string.about_dialog_desc), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                },
                confirmButton = {
                    TextButton(onClick = { showAboutDialog = false }) {
                        Text(stringResource(R.string.close), color = primaryPurple)
                    }
                },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp)
            )
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    iconBg: Color,
    iconColor: Color,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconColor,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = Color(0xFF808191)
                )
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "Go",
            tint = Color.Gray,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun SettingsRowWithSwitch(
    icon: ImageVector,
    iconBg: Color,
    iconColor: Color,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconColor,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF7047EB)
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    MaterialTheme {
        SettingsScreen()
    }
}
