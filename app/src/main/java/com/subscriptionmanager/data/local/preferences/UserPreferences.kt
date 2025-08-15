package com.subscriptionmanager.data.local.preferences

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
 * Data class representing user preferences stored in DataStore
 */
data class UserPreferences(
    val theme: Theme = Theme.SYSTEM,
    val language: String = Locale.getDefault().language,
    val currency: String = getDefaultCurrencyCode(),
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
    val currency: String = getDefaultCurrencyCode()
)