package com.subscriptionmanager.domain.repository

import com.subscriptionmanager.data.local.preferences.NotificationPreferences
import com.subscriptionmanager.data.local.preferences.Theme
import com.subscriptionmanager.data.local.preferences.UserPreferences
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for managing user settings and preferences
 */
interface SettingsRepository {
    
    /**
     * Get all user preferences as a Flow
     */
    fun getUserPreferences(): Flow<UserPreferences>
    
    /**
     * Update theme preference
     */
    suspend fun updateTheme(theme: Theme)
    
    /**
     * Update language preference
     */
    suspend fun updateLanguage(language: String)
    
    /**
     * Update currency preference
     */
    suspend fun updateCurrency(currency: String)
    
    /**
     * Update notification preferences
     */
    suspend fun updateNotificationPreferences(preferences: NotificationPreferences)
    
    /**
     * Update first launch flag
     */
    suspend fun updateFirstLaunch(isFirstLaunch: Boolean)
    
    /**
     * Clear all preferences (reset to defaults)
     */
    suspend fun clearAllPreferences()
}