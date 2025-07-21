package com.subscriptionmanager.data.local.preferences

import java.util.Currency
import java.util.Locale

/**
 * Data class representing user preferences stored in DataStore
 */
data class UserPreferences(
    val theme: Theme = Theme.SYSTEM,
    val language: String = Locale.getDefault().language,
    val currency: String = Currency.getInstance(Locale.getDefault()).currencyCode,
    val notificationsEnabled: Boolean = true,
    val renewalNotificationDays: Int = 3,
    val trialNotificationDays: Int = 2,
    val isFirstLaunch: Boolean = true
)

/**
 * Theme options for the application
 */
enum class Theme {
    LIGHT,
    DARK,
    SYSTEM
}

/**
 * Notification preferences data class
 */
data class NotificationPreferences(
    val enabled: Boolean = true,
    val renewalDays: Int = 3,
    val trialDays: Int = 2
)

/**
 * Display preferences data class
 */
data class DisplayPreferences(
    val theme: Theme = Theme.SYSTEM,
    val language: String = Locale.getDefault().language,
    val currency: String = Currency.getInstance(Locale.getDefault()).currencyCode
)