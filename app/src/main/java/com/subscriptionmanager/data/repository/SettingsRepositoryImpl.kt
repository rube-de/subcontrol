package com.subscriptionmanager.data.repository

import com.subscriptionmanager.data.local.preferences.NotificationPreferences
import com.subscriptionmanager.data.local.preferences.PreferencesDataStore
import com.subscriptionmanager.data.local.preferences.Theme
import com.subscriptionmanager.data.local.preferences.UserPreferences
import com.subscriptionmanager.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of SettingsRepository using DataStore
 */
@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val preferencesDataStore: PreferencesDataStore
) : SettingsRepository {
    
    override fun getUserPreferences(): Flow<UserPreferences> {
        return preferencesDataStore.userPreferences
    }
    
    override suspend fun updateTheme(theme: Theme) {
        preferencesDataStore.updateTheme(theme)
    }
    
    override suspend fun updateLanguage(language: String) {
        preferencesDataStore.updateLanguage(language)
    }
    
    override suspend fun updateCurrency(currency: String) {
        preferencesDataStore.updateCurrency(currency)
    }
    
    override suspend fun updateNotificationPreferences(preferences: NotificationPreferences) {
        preferencesDataStore.updateNotificationsEnabled(preferences.enabled)
        preferencesDataStore.updateRenewalNotificationDays(preferences.renewalDays)
        preferencesDataStore.updateTrialNotificationDays(preferences.trialDays)
    }
    
    override suspend fun updateFirstLaunch(isFirstLaunch: Boolean) {
        preferencesDataStore.updateFirstLaunch(isFirstLaunch)
    }
    
    override suspend fun clearAllPreferences() {
        preferencesDataStore.clearAllPreferences()
    }
}