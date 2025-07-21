package com.subscriptionmanager.presentation.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.subscriptionmanager.data.local.preferences.NotificationPreferences
import com.subscriptionmanager.data.local.preferences.Theme
import com.subscriptionmanager.domain.repository.SettingsRepository
import com.subscriptionmanager.domain.usecase.ExportDataUseCase
import com.subscriptionmanager.domain.usecase.ImportDataUseCase
import com.subscriptionmanager.domain.usecase.ImportResult
import com.subscriptionmanager.util.LanguageManager
import com.subscriptionmanager.util.LanguageOption
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.Currency
import java.util.Locale
import javax.inject.Inject

/**
 * ViewModel for the Settings screen
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val exportDataUseCase: ExportDataUseCase,
    private val importDataUseCase: ImportDataUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()
    
    init {
        loadSettings()
    }
    
    private fun loadSettings() {
        viewModelScope.launch {
            combine(
                settingsRepository.getUserPreferences(),
                getAvailableLanguages(),
                getAvailableCurrencies()
            ) { preferences, languages, currencies ->
                // Preserve existing error state when updating other parts of the UI
                val currentState = _uiState.value
                currentState.copy(
                    userPreferences = preferences,
                    isLoading = false,
                    availableLanguages = languages,
                    availableCurrencies = currencies
                )
            }
                .catch { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Unknown error occurred"
                    )
                }
                .collect { state ->
                    _uiState.value = state
                }
        }
    }
    
    /**
     * Update theme preference
     */
    fun updateTheme(theme: Theme) {
        viewModelScope.launch {
            try {
                settingsRepository.updateTheme(theme)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to update theme: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Update language preference
     */
    fun updateLanguage(languageCode: String) {
        viewModelScope.launch {
            try {
                // Validate language code
                if (!LanguageManager.isLanguageSupported(languageCode)) {
                    _uiState.value = _uiState.value.copy(
                        error = "Unsupported language: $languageCode"
                    )
                    return@launch
                }
                
                // Update in settings repository first
                settingsRepository.updateLanguage(languageCode)
                
                // Then update language using LanguageManager
                LanguageManager.setLanguage(context, languageCode)
                
                // Sync with DataStore to ensure consistency
                LanguageManager.syncLanguageWithDataStore(context) { language ->
                    settingsRepository.updateLanguage(language)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to update language: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Update currency preference
     */
    fun updateCurrency(currencyCode: String) {
        viewModelScope.launch {
            try {
                settingsRepository.updateCurrency(currencyCode)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to update currency: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Update notification preferences
     */
    fun updateNotificationPreferences(preferences: NotificationPreferences) {
        viewModelScope.launch {
            try {
                settingsRepository.updateNotificationPreferences(preferences)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to update notification preferences: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Show language selection dialog
     */
    fun showLanguageDialog() {
        _uiState.value = _uiState.value.copy(showLanguageDialog = true)
    }
    
    /**
     * Hide language selection dialog
     */
    fun hideLanguageDialog() {
        _uiState.value = _uiState.value.copy(showLanguageDialog = false)
    }
    
    /**
     * Show currency selection dialog
     */
    fun showCurrencyDialog() {
        _uiState.value = _uiState.value.copy(showCurrencyDialog = true)
    }
    
    /**
     * Hide currency selection dialog
     */
    fun hideCurrencyDialog() {
        _uiState.value = _uiState.value.copy(showCurrencyDialog = false)
    }
    
    /**
     * Show theme selection dialog
     */
    fun showThemeDialog() {
        _uiState.value = _uiState.value.copy(showThemeDialog = true)
    }
    
    /**
     * Hide theme selection dialog
     */
    fun hideThemeDialog() {
        _uiState.value = _uiState.value.copy(showThemeDialog = false)
    }
    
    /**
     * Clear error message
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    /**
     * Check if app needs restart for language changes
     */
    fun needsRestartForLanguageChange(): Boolean {
        return LanguageManager.needsRestart()
    }
    
    /**
     * Get current language code
     */
    fun getCurrentLanguage(): String {
        return LanguageManager.getCurrentLanguage(context)
    }
    
    /**
     * Get available languages
     */
    private fun getAvailableLanguages() = kotlinx.coroutines.flow.flowOf(
        LanguageManager.getAvailableLanguages(context)
    )
    
    /**
     * Get available currencies
     */
    private fun getAvailableCurrencies() = kotlinx.coroutines.flow.flowOf(
        listOf(
            CurrencyOption("USD", "US Dollar", "$"),
            CurrencyOption("EUR", "Euro", "€"),
            CurrencyOption("GBP", "British Pound", "£"),
            CurrencyOption("JPY", "Japanese Yen", "¥"),
            CurrencyOption("CAD", "Canadian Dollar", "C$"),
            CurrencyOption("AUD", "Australian Dollar", "A$"),
            CurrencyOption("CHF", "Swiss Franc", "CHF"),
            CurrencyOption("CNY", "Chinese Yuan", "¥"),
            CurrencyOption("INR", "Indian Rupee", "₹"),
            CurrencyOption("KRW", "South Korean Won", "₩")
        )
    )
    
    /**
     * Get available theme options
     */
    fun getThemeOptions() = listOf(
        ThemeOption(Theme.SYSTEM, "System Default"),
        ThemeOption(Theme.LIGHT, "Light"),
        ThemeOption(Theme.DARK, "Dark")
    )
    
    /**
     * Show export dialog
     */
    fun showExportDialog() {
        _uiState.value = _uiState.value.copy(showExportDialog = true)
    }
    
    /**
     * Hide export dialog
     */
    fun hideExportDialog() {
        _uiState.value = _uiState.value.copy(
            showExportDialog = false,
            exportResult = null
        )
    }
    
    /**
     * Show import dialog
     */
    fun showImportDialog() {
        _uiState.value = _uiState.value.copy(showImportDialog = true)
    }
    
    /**
     * Hide import dialog
     */
    fun hideImportDialog() {
        _uiState.value = _uiState.value.copy(
            showImportDialog = false,
            importResult = null
        )
    }
    
    /**
     * Export data with password encryption
     */
    fun exportData(password: String) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(exportInProgress = true)
                
                val result = exportDataUseCase(password)
                
                result.fold(
                    onSuccess = { encryptedData ->
                        _uiState.value = _uiState.value.copy(
                            exportInProgress = false,
                            exportResult = encryptedData
                        )
                    },
                    onFailure = { error ->
                        _uiState.value = _uiState.value.copy(
                            exportInProgress = false,
                            error = "Export failed: ${error.message}"
                        )
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    exportInProgress = false,
                    error = "Export failed: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Import data with password decryption
     */
    fun importData(encryptedData: String, password: String, replaceExisting: Boolean = false) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(importInProgress = true)
                
                val result = importDataUseCase(encryptedData, password, replaceExisting)
                
                result.fold(
                    onSuccess = { importResult ->
                        _uiState.value = _uiState.value.copy(
                            importInProgress = false,
                            importResult = ImportResultUi(
                                totalSubscriptions = importResult.totalSubscriptions,
                                importedSubscriptions = importResult.importedSubscriptions,
                                skippedSubscriptions = importResult.skippedSubscriptions,
                                totalCategories = importResult.totalCategories,
                                importedCategories = importResult.importedCategories,
                                skippedCategories = importResult.skippedCategories,
                                hasSkippedItems = importResult.hasSkippedItems
                            )
                        )
                    },
                    onFailure = { error ->
                        _uiState.value = _uiState.value.copy(
                            importInProgress = false,
                            error = "Import failed: ${error.message}"
                        )
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    importInProgress = false,
                    error = "Import failed: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Clear export result
     */
    fun clearExportResult() {
        _uiState.value = _uiState.value.copy(exportResult = null)
    }
    
    /**
     * Clear import result
     */
    fun clearImportResult() {
        _uiState.value = _uiState.value.copy(importResult = null)
    }
}