package com.subscriptionmanager.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Currency
import java.util.Locale

/**
 * Safely get the default currency code, falling back to USD if the default locale
 * doesn't have a country or if currency retrieval fails
 */
private fun getDefaultCurrencyCode(): String {
    return try {
        val defaultLocale = Locale.getDefault()
        // If locale doesn't have a country, use US as default
        val localeWithCountry = if (defaultLocale.country.isBlank()) {
            Locale("en", "US")
        } else {
            defaultLocale
        }
        Currency.getInstance(localeWithCountry).currencyCode
    } catch (e: Exception) {
        // Fallback to USD if anything goes wrong
        "USD"
    }
}

/**
 * DataStore extension for creating preferences datastore
 */
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

/**
 * DataStore implementation for managing user preferences
 */
class PreferencesDataStore(private val context: Context) {
    
    companion object {
        private val THEME_KEY = stringPreferencesKey("theme")
        private val LANGUAGE_KEY = stringPreferencesKey("language")
        private val CURRENCY_KEY = stringPreferencesKey("currency")
        private val NOTIFICATIONS_ENABLED_KEY = booleanPreferencesKey("notifications_enabled")
        private val RENEWAL_NOTIFICATION_DAYS_KEY = intPreferencesKey("renewal_notification_days")
        private val TRIAL_NOTIFICATION_DAYS_KEY = intPreferencesKey("trial_notification_days")
        private val IS_FIRST_LAUNCH_KEY = booleanPreferencesKey("is_first_launch")
    }
    
    /**
     * Get user preferences as Flow
     */
    val userPreferences: Flow<UserPreferences> = context.dataStore.data.map { preferences ->
        UserPreferences(
            theme = Theme.valueOf(preferences[THEME_KEY] ?: Theme.SYSTEM.name),
            language = preferences[LANGUAGE_KEY] ?: Locale.getDefault().language,
            currency = preferences[CURRENCY_KEY] ?: getDefaultCurrencyCode(),
            notificationsEnabled = preferences[NOTIFICATIONS_ENABLED_KEY] ?: true,
            renewalNotificationDays = preferences[RENEWAL_NOTIFICATION_DAYS_KEY] ?: 3,
            trialNotificationDays = preferences[TRIAL_NOTIFICATION_DAYS_KEY] ?: 2,
            isFirstLaunch = preferences[IS_FIRST_LAUNCH_KEY] ?: true
        )
    }
    
    /**
     * Update theme preference
     */
    suspend fun updateTheme(theme: Theme) {
        context.dataStore.edit { preferences ->
            preferences[THEME_KEY] = theme.name
        }
    }
    
    /**
     * Update language preference
     */
    suspend fun updateLanguage(language: String) {
        context.dataStore.edit { preferences ->
            preferences[LANGUAGE_KEY] = language
        }
    }
    
    /**
     * Update currency preference
     */
    suspend fun updateCurrency(currency: String) {
        context.dataStore.edit { preferences ->
            preferences[CURRENCY_KEY] = currency
        }
    }
    
    /**
     * Update notification enabled preference
     */
    suspend fun updateNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[NOTIFICATIONS_ENABLED_KEY] = enabled
        }
    }
    
    /**
     * Update renewal notification days preference
     */
    suspend fun updateRenewalNotificationDays(days: Int) {
        context.dataStore.edit { preferences ->
            preferences[RENEWAL_NOTIFICATION_DAYS_KEY] = days
        }
    }
    
    /**
     * Update trial notification days preference
     */
    suspend fun updateTrialNotificationDays(days: Int) {
        context.dataStore.edit { preferences ->
            preferences[TRIAL_NOTIFICATION_DAYS_KEY] = days
        }
    }
    
    /**
     * Update first launch flag
     */
    suspend fun updateFirstLaunch(isFirstLaunch: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[IS_FIRST_LAUNCH_KEY] = isFirstLaunch
        }
    }
    
    /**
     * Clear all preferences
     */
    suspend fun clearAllPreferences() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}