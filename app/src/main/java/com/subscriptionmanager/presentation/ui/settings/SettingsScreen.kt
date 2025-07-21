package com.subscriptionmanager.presentation.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.subscriptionmanager.data.local.preferences.NotificationPreferences
import com.subscriptionmanager.data.local.preferences.Theme
import com.subscriptionmanager.util.LanguageOption
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToInt

/**
 * Settings screen with Material 3 components
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // Show error snackbar if there's an error
    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearError()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Display Section
            SettingsSection(title = "Display") {
                // Theme Setting
                SettingsItem(
                    title = "Theme",
                    subtitle = getThemeDisplayName(uiState.userPreferences.theme),
                    onClick = { viewModel.showThemeDialog() }
                )
                
                // Language Setting
                SettingsItem(
                    title = "Language",
                    subtitle = getLanguageDisplayName(
                        uiState.userPreferences.language,
                        uiState.availableLanguages
                    ),
                    onClick = { viewModel.showLanguageDialog() }
                )
                
                // Currency Setting
                SettingsItem(
                    title = "Currency",
                    subtitle = getCurrencyDisplayName(
                        uiState.userPreferences.currency,
                        uiState.availableCurrencies
                    ),
                    onClick = { viewModel.showCurrencyDialog() }
                )
            }
            
            // Notifications Section
            SettingsSection(title = "Notifications") {
                // Notifications Enabled
                SwitchSettingsItem(
                    title = "Enable Notifications",
                    subtitle = "Receive renewal and trial reminders",
                    checked = uiState.userPreferences.notificationsEnabled,
                    onCheckedChange = { enabled ->
                        viewModel.updateNotificationPreferences(
                            NotificationPreferences(
                                enabled = enabled,
                                renewalDays = uiState.userPreferences.renewalNotificationDays,
                                trialDays = uiState.userPreferences.trialNotificationDays
                            )
                        )
                    }
                )
                
                if (uiState.userPreferences.notificationsEnabled) {
                    // Renewal Notification Days
                    SliderSettingsItem(
                        title = "Renewal Reminder",
                        subtitle = "${uiState.userPreferences.renewalNotificationDays} days before renewal",
                        value = uiState.userPreferences.renewalNotificationDays.toFloat(),
                        valueRange = 1f..14f,
                        onValueChange = { days ->
                            viewModel.updateNotificationPreferences(
                                NotificationPreferences(
                                    enabled = uiState.userPreferences.notificationsEnabled,
                                    renewalDays = days.roundToInt(),
                                    trialDays = uiState.userPreferences.trialNotificationDays
                                )
                            )
                        }
                    )
                    
                    // Trial Notification Days
                    SliderSettingsItem(
                        title = "Trial Ending Reminder",
                        subtitle = "${uiState.userPreferences.trialNotificationDays} days before trial ends",
                        value = uiState.userPreferences.trialNotificationDays.toFloat(),
                        valueRange = 1f..7f,
                        onValueChange = { days ->
                            viewModel.updateNotificationPreferences(
                                NotificationPreferences(
                                    enabled = uiState.userPreferences.notificationsEnabled,
                                    renewalDays = uiState.userPreferences.renewalNotificationDays,
                                    trialDays = days.roundToInt()
                                )
                            )
                        }
                    )
                }
            }
            
            // Data Backup Section
            SettingsSection(title = "Data Backup") {
                // Export Data
                SettingsItem(
                    title = "Export Data",
                    subtitle = "Create encrypted backup of your subscriptions",
                    onClick = { viewModel.showExportDialog() }
                )
                
                // Import Data
                SettingsItem(
                    title = "Import Data",
                    subtitle = "Restore subscriptions from encrypted backup",
                    onClick = { viewModel.showImportDialog() }
                )
            }
        }
    }
    
    // Theme Selection Dialog
    if (uiState.showThemeDialog) {
        ThemeSelectionDialog(
            currentTheme = uiState.userPreferences.theme,
            onThemeSelected = { theme ->
                viewModel.updateTheme(theme)
                viewModel.hideThemeDialog()
            },
            onDismiss = { viewModel.hideThemeDialog() }
        )
    }
    
    // Language Selection Dialog
    if (uiState.showLanguageDialog) {
        LanguageSelectionDialog(
            currentLanguage = uiState.userPreferences.language,
            availableLanguages = uiState.availableLanguages,
            onLanguageSelected = { language ->
                viewModel.updateLanguage(language)
                viewModel.hideLanguageDialog()
                
                // Show restart notification if needed
                if (viewModel.needsRestartForLanguageChange()) {
                    // For older Android versions, the activity will restart automatically
                    // For newer versions, the language change is applied immediately
                }
            },
            onDismiss = { viewModel.hideLanguageDialog() }
        )
    }
    
    // Currency Selection Dialog
    if (uiState.showCurrencyDialog) {
        CurrencySelectionDialog(
            currentCurrency = uiState.userPreferences.currency,
            availableCurrencies = uiState.availableCurrencies,
            onCurrencySelected = { currency ->
                viewModel.updateCurrency(currency)
                viewModel.hideCurrencyDialog()
            },
            onDismiss = { viewModel.hideCurrencyDialog() }
        )
    }
    
    // Export Data Dialog
    if (uiState.showExportDialog) {
        ExportDataDialog(
            isExporting = uiState.exportInProgress,
            exportResult = uiState.exportResult,
            onExport = { password -> viewModel.exportData(password) },
            onDismiss = { viewModel.hideExportDialog() },
            onClearResult = { viewModel.clearExportResult() }
        )
    }
    
    // Import Data Dialog
    if (uiState.showImportDialog) {
        ImportDataDialog(
            isImporting = uiState.importInProgress,
            importResult = uiState.importResult,
            onImport = { encryptedData, password, replaceExisting ->
                viewModel.importData(encryptedData, password, replaceExisting)
            },
            onDismiss = { viewModel.hideImportDialog() },
            onClearResult = { viewModel.clearImportResult() }
        )
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsItem(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = false,
                onClick = onClick,
                role = Role.Button
            )
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SwitchSettingsItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun SliderSettingsItem(
    title: String,
    subtitle: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    var sliderValue by remember(value) { mutableFloatStateOf(value) }
    
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        Slider(
            value = sliderValue,
            onValueChange = { sliderValue = it },
            onValueChangeFinished = { onValueChange(sliderValue) },
            valueRange = valueRange,
            steps = (valueRange.endInclusive - valueRange.start).toInt() - 1
        )
    }
}

@Composable
private fun ThemeSelectionDialog(
    currentTheme: Theme,
    onThemeSelected: (Theme) -> Unit,
    onDismiss: () -> Unit
) {
    val themeOptions = listOf(
        ThemeOption(Theme.SYSTEM, "System Default"),
        ThemeOption(Theme.LIGHT, "Light"),
        ThemeOption(Theme.DARK, "Dark")
    )
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Theme") },
        text = {
            Column {
                themeOptions.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = currentTheme == option.theme,
                                onClick = { onThemeSelected(option.theme) },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = currentTheme == option.theme,
                            onClick = null
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(text = option.displayName)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun LanguageSelectionDialog(
    currentLanguage: String,
    availableLanguages: List<LanguageOption>,
    onLanguageSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Language") },
        text = {
            Column {
                availableLanguages.forEach { language ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = currentLanguage == language.code,
                                onClick = { onLanguageSelected(language.code) },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = currentLanguage == language.code,
                            onClick = null
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(text = language.displayName)
                            Text(
                                text = language.nativeName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun CurrencySelectionDialog(
    currentCurrency: String,
    availableCurrencies: List<CurrencyOption>,
    onCurrencySelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Currency") },
        text = {
            Column {
                availableCurrencies.forEach { currency ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = currentCurrency == currency.code,
                                onClick = { onCurrencySelected(currency.code) },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = currentCurrency == currency.code,
                            onClick = null
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(text = "${currency.symbol} ${currency.displayName}")
                            Text(
                                text = currency.code,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

private fun getThemeDisplayName(theme: Theme): String {
    return when (theme) {
        Theme.SYSTEM -> "System Default"
        Theme.LIGHT -> "Light"
        Theme.DARK -> "Dark"
    }
}

private fun getLanguageDisplayName(
    languageCode: String,
    availableLanguages: List<LanguageOption>
): String {
    return availableLanguages.find { it.code == languageCode }?.displayName ?: languageCode
}

private fun getCurrencyDisplayName(
    currencyCode: String,
    availableCurrencies: List<CurrencyOption>
): String {
    return availableCurrencies.find { it.code == currencyCode }?.let { currency ->
        "${currency.symbol} ${currency.displayName}"
    } ?: currencyCode
}

@Composable
private fun ExportDataDialog(
    isExporting: Boolean,
    exportResult: String?,
    onExport: (String) -> Unit,
    onDismiss: () -> Unit,
    onClearResult: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    
    // File picker for saving export
    val saveFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.openOutputStream(it)?.use { outputStream ->
                    exportResult?.let { data ->
                        outputStream.write(data.toByteArray())
                        outputStream.flush()
                    }
                }
                onClearResult()
                onDismiss()
            } catch (e: Exception) {
                // Handle error - could show a snackbar or error dialog
            }
        }
    }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Export Data") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (exportResult == null) {
                    Text(
                        text = "Create an encrypted backup of your subscription data. You'll need the password to restore the data later.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    
                    // Password field
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        placeholder = { Text("Enter password (min 8 characters)") },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),

                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    // Confirm password field
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("Confirm Password") },
                        placeholder = { Text("Re-enter password") },
                        visualTransformation = if (showConfirmPassword) VisualTransformation.None else PasswordVisualTransformation(),

                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = confirmPassword.isNotEmpty() && password != confirmPassword
                    )
                    
                    if (confirmPassword.isNotEmpty() && password != confirmPassword) {
                        Text(
                            text = "Passwords do not match",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    
                    if (isExporting) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            Text("Exporting data...")
                        }
                    }
                } else {
                    Text(
                        text = "Export completed successfully! Save the backup file to a secure location.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Text(
                        text = "⚠️ Keep your password safe - you'll need it to restore your data.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            if (exportResult == null) {
                Button(
                    onClick = { onExport(password) },
                    enabled = !isExporting && 
                             password.length >= 8 && 
                             password == confirmPassword
                ) {
                    Text("Export")
                }
            } else {
                Button(
                    onClick = {
                        saveFileLauncher.launch("subscription_backup.enc")
                    }
                ) {
                    Text("Save File")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ImportDataDialog(
    isImporting: Boolean,
    importResult: ImportResultUi?,
    onImport: (String, String, Boolean) -> Unit,
    onDismiss: () -> Unit,
    onClearResult: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var encryptedData by remember { mutableStateOf("") }
    var replaceExisting by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    
    // File picker for selecting import file
    val openFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.openInputStream(it)?.use { inputStream ->
                    encryptedData = inputStream.readBytes().toString(Charsets.UTF_8)
                }
            } catch (e: Exception) {
                // Handle error - could show a snackbar or error dialog
            }
        }
    }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Import Data") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (importResult == null) {
                    Text(
                        text = "Restore your subscription data from an encrypted backup file.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    
                    // File selection
                    OutlinedButton(
                        onClick = { openFileLauncher.launch(arrayOf("*/*")) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (encryptedData.isEmpty()) "Select Backup File" else "File Selected ✓",
                            textAlign = TextAlign.Center
                        )
                    }
                    
                    if (encryptedData.isNotEmpty()) {
                        // Password field
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            placeholder = { Text("Enter backup password") },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),

                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        
                        // Replace existing data option
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = replaceExisting,
                                onCheckedChange = { replaceExisting = it }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Replace existing data",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "If unchecked, data will be merged",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    
                    if (isImporting) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            Text("Importing data...")
                        }
                    }
                } else {
                    // Show import results
                    Text(
                        text = "Import completed!",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Import Summary",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Medium
                            )
                            
                            Text("Subscriptions: ${importResult.importedSubscriptions}/${importResult.totalSubscriptions} imported")
                            Text("Categories: ${importResult.importedCategories}/${importResult.totalCategories} imported")
                            
                            if (importResult.hasSkippedItems) {
                                Text(
                                    text = "Some items were skipped (duplicates or invalid data)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (importResult == null) {
                Button(
                    onClick = { onImport(encryptedData, password, replaceExisting) },
                    enabled = !isImporting && 
                             encryptedData.isNotEmpty() && 
                             password.isNotEmpty()
                ) {
                    Text("Import")
                }
            } else {
                Button(onClick = onDismiss) {
                    Text("Done")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}