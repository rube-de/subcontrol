package com.subscriptionmanager.util

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.*

/**
 * Integration tests for dynamic language switching functionality
 */
@RunWith(AndroidJUnit4::class)
class DynamicLanguageSwitchingTest {
    
    private lateinit var context: Context
    private val Context.testDataStore by preferencesDataStore(name = "test_preferences")
    
    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        
        // Clear any existing preferences
        runBlocking {
            context.testDataStore.edit { it.clear() }
        }
    }
    
    @Test
    fun setLanguage_persistsLanguageAcrossAppSessions() = runBlocking {
        // Given
        val languageCode = "es"
        
        // When
        LanguageManager.setLanguage(context, languageCode)
        
        // Then - language should be persisted
        val persistedLanguage = LanguageManager.getCurrentLanguage(context)
        assertEquals(languageCode, persistedLanguage)
        
        // Simulate app restart by creating new context
        val newContext = ApplicationProvider.getApplicationContext<Context>()
        val languageAfterRestart = LanguageManager.getCurrentLanguage(newContext)
        assertEquals(languageCode, languageAfterRestart)
    }
    
    @Test
    fun setLanguage_updatesConfigurationImmediately() {
        // Given
        val originalLanguage = LanguageManager.getCurrentLanguage(context)
        val newLanguage = if (originalLanguage == "en") "es" else "en"
        
        // When
        LanguageManager.setLanguage(context, newLanguage)
        
        // Then
        val currentLanguage = LanguageManager.getCurrentLanguage(context)
        assertEquals(newLanguage, currentLanguage)
        
        // Verify configuration is updated
        val localizedContext = LanguageManager.createLocalizedContext(context, newLanguage)
        assertEquals(newLanguage, localizedContext.resources.configuration.locales[0].language)
    }
    
    @Test
    fun applySavedLanguage_appliesCorrectLanguageOnStartup() {
        // Given
        val languageCode = "fr"
        LanguageManager.setLanguage(context, languageCode)
        
        // When - simulate app startup
        LanguageManager.applySavedLanguage(context)
        
        // Then
        val appliedLanguage = LanguageManager.getCurrentLanguage(context)
        assertEquals(languageCode, appliedLanguage)
    }
    
    @Test
    fun createLocalizedContext_createsContextWithCorrectLocale() {
        // Given
        val languageCode = "de"
        
        // When
        val localizedContext = LanguageManager.createLocalizedContext(context, languageCode)
        
        // Then
        assertNotNull(localizedContext)
        assertEquals(languageCode, localizedContext.resources.configuration.locales[0].language)
        
        // Verify layout direction is set correctly
        val locale = LocaleUtils.parseLocale(languageCode)
        val expectedLayoutDirection = LocaleUtils.getLayoutDirection(locale)
        assertEquals(expectedLayoutDirection, localizedContext.resources.configuration.layoutDirection)
    }
    
    @Test
    fun createLocalizedContext_handlesRtlLanguagesCorrectly() {
        // Given
        val rtlLanguage = "ar"
        
        // When
        val localizedContext = LanguageManager.createLocalizedContext(context, rtlLanguage)
        
        // Then
        assertEquals(rtlLanguage, localizedContext.resources.configuration.locales[0].language)
        assertEquals(
            android.util.LayoutDirection.RTL,
            localizedContext.resources.configuration.layoutDirection
        )
    }
    
    @Test
    fun languageSwitching_handlesAllSupportedLanguages() {
        val supportedLanguages = listOf("en", "es", "fr", "de", "ar")
        
        supportedLanguages.forEach { languageCode ->
            // When
            LanguageManager.setLanguage(context, languageCode)
            
            // Then
            val currentLanguage = LanguageManager.getCurrentLanguage(context)
            assertEquals("Failed for language: $languageCode", languageCode, currentLanguage)
            
            // Verify localized context works
            val localizedContext = LanguageManager.createLocalizedContext(context, languageCode)
            assertEquals(
                "Localized context failed for language: $languageCode",
                languageCode,
                localizedContext.resources.configuration.locales[0].language
            )
        }
    }
    
    @Test
    fun languageSwitching_maintainsLayoutDirectionConsistency() {
        val testCases = mapOf(
            "en" to android.util.LayoutDirection.LTR,
            "es" to android.util.LayoutDirection.LTR,
            "fr" to android.util.LayoutDirection.LTR,
            "de" to android.util.LayoutDirection.LTR,
            "ar" to android.util.LayoutDirection.RTL
        )
        
        testCases.forEach { (languageCode, expectedDirection) ->
            // When
            LanguageManager.setLanguage(context, languageCode)
            
            // Then
            val layoutDirection = LanguageManager.getLayoutDirection(context)
            assertEquals(
                "Layout direction mismatch for language: $languageCode",
                expectedDirection,
                layoutDirection
            )
            
            val isRtl = LanguageManager.isRtl(context)
            val expectedRtl = expectedDirection == android.util.LayoutDirection.RTL
            assertEquals(
                "RTL flag mismatch for language: $languageCode",
                expectedRtl,
                isRtl
            )
        }
    }
    
    @Test
    fun syncLanguageWithDataStore_maintainsConsistency() = runBlocking {
        // Given
        val languageCode = "es"
        val dataStoreKey = stringPreferencesKey("language")
        
        // Set language in LanguageManager
        LanguageManager.setLanguage(context, languageCode)
        
        // When - sync with DataStore
        var dataStoreLanguage: String? = null
        LanguageManager.syncLanguageWithDataStore(context) { language ->
            dataStoreLanguage = language
            context.testDataStore.edit { preferences ->
                preferences[dataStoreKey] = language
            }
        }
        
        // Then
        assertEquals(languageCode, dataStoreLanguage)
        
        // Verify DataStore contains the correct language
        val storedLanguage = context.testDataStore.data.first()[dataStoreKey]
        assertEquals(languageCode, storedLanguage)
    }
    
    @Test
    fun setLanguageFromDataStore_appliesLanguageCorrectly() {
        // Given
        val languageCode = "fr"
        
        // When
        LanguageManager.setLanguageFromDataStore(context, languageCode)
        
        // Then
        val currentLanguage = LanguageManager.getCurrentLanguage(context)
        assertEquals(languageCode, currentLanguage)
        
        // Verify configuration is updated
        val localizedContext = LanguageManager.createLocalizedContext(context)
        assertEquals(languageCode, localizedContext.resources.configuration.locales[0].language)
    }
    
    @Test
    fun isLanguageSupported_returnsCorrectResults() {
        // Test supported languages
        val supportedLanguages = listOf("en", "es", "fr", "de", "ar")
        supportedLanguages.forEach { language ->
            assertTrue("$language should be supported", LanguageManager.isLanguageSupported(language))
        }
        
        // Test unsupported languages
        val unsupportedLanguages = listOf("zh", "ja", "ko", "ru", "pt")
        unsupportedLanguages.forEach { language ->
            assertFalse("$language should not be supported", LanguageManager.isLanguageSupported(language))
        }
    }
    
    @Test
    fun getSupportedLanguageCodes_returnsExpectedLanguages() {
        // When
        val supportedCodes = LanguageManager.getSupportedLanguageCodes()
        
        // Then
        assertEquals(5, supportedCodes.size)
        assertTrue(supportedCodes.contains("en"))
        assertTrue(supportedCodes.contains("es"))
        assertTrue(supportedCodes.contains("fr"))
        assertTrue(supportedCodes.contains("de"))
        assertTrue(supportedCodes.contains("ar"))
    }
    
    @Test
    fun needsRestart_returnsCorrectValueBasedOnAndroidVersion() {
        // When
        val needsRestart = LanguageManager.needsRestart()
        
        // Then
        val expectedNeedsRestart = android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU
        assertEquals(expectedNeedsRestart, needsRestart)
    }
    
    @Test
    fun getAvailableLanguages_returnsCorrectLanguageOptions() {
        // When
        val availableLanguages = LanguageManager.getAvailableLanguages(context)
        
        // Then
        assertEquals(5, availableLanguages.size)
        
        // Verify each language option has required properties
        availableLanguages.forEach { option ->
            assertNotNull("Language code should not be null", option.code)
            assertNotNull("Display name should not be null", option.displayName)
            assertNotNull("Native name should not be null", option.nativeName)
            assertTrue("Language code should not be empty", option.code.isNotEmpty())
            assertTrue("Display name should not be empty", option.displayName.isNotEmpty())
            assertTrue("Native name should not be empty", option.nativeName.isNotEmpty())
        }
        
        // Verify specific language options
        val englishOption = availableLanguages.find { it.code == "en" }
        assertNotNull(englishOption)
        assertEquals("English", englishOption!!.displayName)
        assertEquals("English", englishOption.nativeName)
        
        val arabicOption = availableLanguages.find { it.code == "ar" }
        assertNotNull(arabicOption)
        assertEquals("العربية", arabicOption!!.nativeName)
    }
}