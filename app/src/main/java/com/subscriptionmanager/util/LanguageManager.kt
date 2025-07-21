package com.subscriptionmanager.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import java.util.*

/**
 * Manager for handling dynamic language switching and locale persistence
 */
object LanguageManager {
    
    private const val PREF_SELECTED_LANGUAGE = "selected_language"
    private const val PREF_NAME = "language_preferences"
    
    /**
     * Set the app language and persist the choice
     */
    fun setLanguage(context: Context, languageCode: String) {
        // Save the language preference
        saveLanguagePreference(context, languageCode)
        
        // Apply the language configuration
        updateConfiguration(context, languageCode)
        
        // For older versions, we need to restart the activity
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            restartActivity(context)
        } else {
            // For newer versions, trigger configuration change
            if (context is Activity) {
                context.recreate()
            }
        }
    }
    
    /**
     * Get the currently selected language
     */
    fun getCurrentLanguage(context: Context): String {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString(PREF_SELECTED_LANGUAGE, getSystemLanguage()) ?: getSystemLanguage()
    }
    
    /**
     * Get the system default language
     */
    private fun getSystemLanguage(): String {
        return Locale.getDefault().language
    }
    
    /**
     * Save language preference to SharedPreferences
     */
    private fun saveLanguagePreference(context: Context, languageCode: String) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(PREF_SELECTED_LANGUAGE, languageCode).apply()
    }
    
    /**
     * Update configuration for older Android versions
     */
    private fun updateConfiguration(context: Context, languageCode: String) {
        val locale = LocaleUtils.parseLocale(languageCode)
        Locale.setDefault(locale)
        
        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(locale)
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            configuration.setLayoutDirection(locale)
        }
        
        context.resources.updateConfiguration(configuration, context.resources.displayMetrics)
    }
    
    /**
     * Restart the current activity to apply language changes
     */
    private fun restartActivity(context: Context) {
        if (context is Activity) {
            val intent = context.intent
            context.finish()
            context.startActivity(intent)
        }
    }
    
    /**
     * Apply saved language on app startup
     */
    fun applySavedLanguage(context: Context) {
        val savedLanguage = getCurrentLanguage(context)
        updateConfiguration(context, savedLanguage)
    }
    
    /**
     * Create a context with the specified locale
     */
    fun createLocalizedContext(context: Context, languageCode: String? = null): Context {
        val language = languageCode ?: getCurrentLanguage(context)
        val locale = LocaleUtils.parseLocale(language)
        
        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(locale)
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            configuration.setLayoutDirection(locale)
        }
        
        return context.createConfigurationContext(configuration)
    }
    
    /**
     * Get available languages with their display names
     */
    fun getAvailableLanguages(context: Context): List<LanguageOption> {
        val currentLocale = LocaleUtils.parseLocale(getCurrentLanguage(context))
        
        return listOf(
            LanguageOption(
                code = "en",
                displayName = "English",
                nativeName = "English"
            ),
            LanguageOption(
                code = "es",
                displayName = Locale("es").getDisplayName(currentLocale),
                nativeName = "Español"
            ),
            LanguageOption(
                code = "fr",
                displayName = Locale.FRENCH.getDisplayName(currentLocale),
                nativeName = "Français"
            ),
            LanguageOption(
                code = "de",
                displayName = Locale.GERMAN.getDisplayName(currentLocale),
                nativeName = "Deutsch"
            ),
            LanguageOption(
                code = "ar",
                displayName = Locale("ar").getDisplayName(currentLocale),
                nativeName = "العربية"
            )
        )
    }
    
    /**
     * Check if the app needs to restart for language changes
     */
    fun needsRestart(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
    }
    
    /**
     * Get the layout direction for the current language
     */
    fun getLayoutDirection(context: Context): Int {
        val language = getCurrentLanguage(context)
        val locale = LocaleUtils.parseLocale(language)
        return LocaleUtils.getLayoutDirection(locale)
    }
    
    /**
     * Check if current language is RTL
     */
    fun isRtl(context: Context): Boolean {
        val language = getCurrentLanguage(context)
        val locale = LocaleUtils.parseLocale(language)
        return LocaleUtils.isRtlLocale(locale)
    }
    
    /**
     * Synchronize language preference with DataStore
     * This ensures consistency between SharedPreferences and DataStore
     */
    suspend fun syncLanguageWithDataStore(context: Context, updateDataStore: suspend (String) -> Unit) {
        val currentLanguage = getCurrentLanguage(context)
        updateDataStore(currentLanguage)
    }
    
    /**
     * Set language from DataStore (used when DataStore is the source of truth)
     */
    fun setLanguageFromDataStore(context: Context, languageCode: String) {
        // Save the language preference
        saveLanguagePreference(context, languageCode)
        
        // Apply the language configuration
        updateConfiguration(context, languageCode)
    }
    
    /**
     * Get supported language codes
     */
    fun getSupportedLanguageCodes(): List<String> {
        return listOf("en", "es", "fr", "de", "ar")
    }
    
    /**
     * Check if a language code is supported
     */
    fun isLanguageSupported(languageCode: String): Boolean {
        return getSupportedLanguageCodes().contains(languageCode)
    }
}

/**
 * Data class representing a language option
 */
data class LanguageOption(
    val code: String,
    val displayName: String,
    val nativeName: String
)