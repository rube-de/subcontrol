package com.subscriptionmanager.presentation.ui.settings

import com.subscriptionmanager.data.local.preferences.Theme
import com.subscriptionmanager.data.local.preferences.UserPreferences
import com.subscriptionmanager.util.LanguageOption

/**
 * UI state for the Settings screen
 */
data class SettingsUiState(
    val userPreferences: UserPreferences = UserPreferences(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val availableLanguages: List<LanguageOption> = emptyList(),
    val availableCurrencies: List<CurrencyOption> = emptyList(),
    val showLanguageDialog: Boolean = false,
    val showCurrencyDialog: Boolean = false,
    val showThemeDialog: Boolean = false,
    val showExportDialog: Boolean = false,
    val showImportDialog: Boolean = false,
    val exportInProgress: Boolean = false,
    val importInProgress: Boolean = false,
    val exportResult: String? = null,
    val importResult: ImportResultUi? = null
)

/**
 * Currency option for selection
 */
data class CurrencyOption(
    val code: String,
    val displayName: String,
    val symbol: String
)

/**
 * Theme option for selection
 */
data class ThemeOption(
    val theme: Theme,
    val displayName: String
)

/**
 * UI representation of import result
 */
data class ImportResultUi(
    val totalSubscriptions: Int,
    val importedSubscriptions: Int,
    val skippedSubscriptions: Int,
    val totalCategories: Int,
    val importedCategories: Int,
    val skippedCategories: Int,
    val hasSkippedItems: Boolean
)