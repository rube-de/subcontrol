package com.subscriptionmanager.util

import android.content.Context
import android.content.res.Configuration
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.*

/**
 * Utility class for locale-specific formatting
 */
object LocaleUtils {
    
    /**
     * Format currency amount according to the current locale
     */
    fun formatCurrency(amount: Double, currency: Currency, locale: Locale = Locale.getDefault()): String {
        val formatter = NumberFormat.getCurrencyInstance(locale)
        formatter.currency = currency
        return formatter.format(amount)
    }
    
    /**
     * Format date according to the current locale
     */
    fun formatDate(date: LocalDate, locale: Locale = Locale.getDefault()): String {
        val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
        return date.format(formatter)
    }
    
    /**
     * Format date and time according to the current locale
     */
    fun formatDateTime(dateTime: LocalDateTime, locale: Locale = Locale.getDefault()): String {
        val formatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT).withLocale(locale)
        return dateTime.format(formatter)
    }
    
    /**
     * Format short date according to the current locale
     */
    fun formatShortDate(date: LocalDate, locale: Locale = Locale.getDefault()): String {
        val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT).withLocale(locale)
        return date.format(formatter)
    }
    
    /**
     * Format number according to the current locale
     */
    fun formatNumber(number: Double, locale: Locale = Locale.getDefault()): String {
        val formatter = NumberFormat.getNumberInstance(locale)
        formatter.maximumFractionDigits = 2
        formatter.minimumFractionDigits = 2
        return formatter.format(number)
    }
    
    /**
     * Get display name for currency in the current locale
     */
    fun getCurrencyDisplayName(currency: Currency, locale: Locale = Locale.getDefault()): String {
        return currency.getDisplayName(locale)
    }
    
    /**
     * Get currency symbol for the current locale
     */
    fun getCurrencySymbol(currency: Currency, locale: Locale = Locale.getDefault()): String {
        return currency.getSymbol(locale)
    }
    
    /**
     * Check if the current locale uses RTL layout
     */
    fun isRtlLocale(locale: Locale = Locale.getDefault()): Boolean {
        return when (locale.language) {
            "ar", "he", "fa", "ur", "yi" -> true
            else -> false
        }
    }
    
    /**
     * Get layout direction for the current locale
     */
    fun getLayoutDirection(locale: Locale = Locale.getDefault()): Int {
        return if (isRtlLocale(locale)) {
            android.util.LayoutDirection.RTL
        } else {
            android.util.LayoutDirection.LTR
        }
    }
    
    /**
     * Create a context with the specified locale
     */
    fun createLocalizedContext(context: Context, locale: Locale): Context {
        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(locale)
        return context.createConfigurationContext(configuration)
    }
    
    /**
     * Get supported locales for the app
     */
    fun getSupportedLocales(): List<Locale> {
        return listOf(
            Locale.ENGLISH,
            Locale("es"), // Spanish
            Locale.FRENCH,
            Locale.GERMAN,
            Locale("ar") // Arabic
        )
    }
    
    /**
     * Get display name for locale in its native language
     */
    fun getLocaleDisplayName(locale: Locale): String {
        return locale.getDisplayName(locale)
    }
    
    /**
     * Get display name for locale in the current locale
     */
    fun getLocaleDisplayName(locale: Locale, displayLocale: Locale): String {
        return locale.getDisplayName(displayLocale)
    }
    
    /**
     * Parse locale from language code
     */
    fun parseLocale(languageCode: String): Locale {
        return when (languageCode) {
            "en" -> Locale.ENGLISH
            "es" -> Locale("es")
            "fr" -> Locale.FRENCH
            "de" -> Locale.GERMAN
            "ar" -> Locale("ar")
            else -> Locale.ENGLISH
        }
    }
    
    /**
     * Get language code from locale
     */
    fun getLanguageCode(locale: Locale): String {
        return locale.language
    }
    
    /**
     * Format percentage according to the current locale
     */
    fun formatPercentage(value: Double, locale: Locale = Locale.getDefault()): String {
        val formatter = NumberFormat.getPercentInstance(locale)
        formatter.maximumFractionDigits = 1
        return formatter.format(value / 100.0)
    }
    
    /**
     * Get common currencies for the locale
     */
    fun getCommonCurrencies(locale: Locale = Locale.getDefault()): List<Currency> {
        val commonCurrencies = mutableListOf<Currency>()
        
        // Add locale-specific currency first
        try {
            val localeCurrency = Currency.getInstance(locale)
            commonCurrencies.add(localeCurrency)
        } catch (e: IllegalArgumentException) {
            // Locale doesn't have a currency, skip
        }
        
        // Add other common currencies
        val otherCurrencies = listOf("USD", "EUR", "GBP", "JPY", "CAD", "AUD", "CHF", "CNY", "INR", "BRL")
            .mapNotNull { 
                try { 
                    Currency.getInstance(it) 
                } catch (e: IllegalArgumentException) { 
                    null 
                } 
            }
            .filter { !commonCurrencies.contains(it) }
        
        commonCurrencies.addAll(otherCurrencies)
        return commonCurrencies
    }
}