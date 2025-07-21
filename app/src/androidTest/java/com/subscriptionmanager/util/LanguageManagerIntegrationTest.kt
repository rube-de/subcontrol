package com.subscriptionmanager.util

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LanguageManagerIntegrationTest {
    
    private lateinit var context: Context
    
    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
    }
    
    @Test
    fun setLanguage_savesLanguagePreference() {
        // Given
        val languageCode = "es"
        
        // When
        LanguageManager.setLanguage(context, languageCode)
        
        // Then
        val currentLanguage = LanguageManager.getCurrentLanguage(context)
        assertEquals(languageCode, currentLanguage)
    }
    
    @Test
    fun getCurrentLanguage_returnsSystemLanguageByDefault() {
        // Given - fresh context without saved language
        val freshContext = ApplicationProvider.getApplicationContext<Context>()
        
        // When
        val currentLanguage = LanguageManager.getCurrentLanguage(freshContext)
        
        // Then
        assertNotNull(currentLanguage)
        assertTrue(currentLanguage.isNotEmpty())
    }
    
    @Test
    fun getAvailableLanguages_returnsExpectedLanguages() {
        // When
        val availableLanguages = LanguageManager.getAvailableLanguages(context)
        
        // Then
        assertEquals(5, availableLanguages.size)
        
        val languageCodes = availableLanguages.map { it.code }
        assertTrue(languageCodes.contains("en"))
        assertTrue(languageCodes.contains("es"))
        assertTrue(languageCodes.contains("fr"))
        assertTrue(languageCodes.contains("de"))
        assertTrue(languageCodes.contains("ar"))
    }
    
    @Test
    fun createLocalizedContext_createsContextWithCorrectLocale() {
        // Given
        val languageCode = "fr"
        
        // When
        val localizedContext = LanguageManager.createLocalizedContext(context, languageCode)
        
        // Then
        assertNotNull(localizedContext)
        assertEquals("fr", localizedContext.resources.configuration.locales[0].language)
    }
    
    @Test
    fun isRtl_returnsTrueForArabic() {
        // Given
        LanguageManager.setLanguage(context, "ar")
        
        // When
        val isRtl = LanguageManager.isRtl(context)
        
        // Then
        assertTrue(isRtl)
    }
    
    @Test
    fun isRtl_returnsFalseForEnglish() {
        // Given
        LanguageManager.setLanguage(context, "en")
        
        // When
        val isRtl = LanguageManager.isRtl(context)
        
        // Then
        assertFalse(isRtl)
    }
    
    @Test
    fun getLayoutDirection_returnsRtlForArabic() {
        // Given
        LanguageManager.setLanguage(context, "ar")
        
        // When
        val layoutDirection = LanguageManager.getLayoutDirection(context)
        
        // Then
        assertEquals(android.util.LayoutDirection.RTL, layoutDirection)
    }
    
    @Test
    fun getLayoutDirection_returnsLtrForEnglish() {
        // Given
        LanguageManager.setLanguage(context, "en")
        
        // When
        val layoutDirection = LanguageManager.getLayoutDirection(context)
        
        // Then
        assertEquals(android.util.LayoutDirection.LTR, layoutDirection)
    }
    
    @Test
    fun languageOption_hasCorrectProperties() {
        // Given
        val availableLanguages = LanguageManager.getAvailableLanguages(context)
        
        // When
        val englishOption = availableLanguages.find { it.code == "en" }
        val arabicOption = availableLanguages.find { it.code == "ar" }
        
        // Then
        assertNotNull(englishOption)
        assertEquals("en", englishOption!!.code)
        assertEquals("English", englishOption.displayName)
        assertEquals("English", englishOption.nativeName)
        
        assertNotNull(arabicOption)
        assertEquals("ar", arabicOption!!.code)
        assertEquals("العربية", arabicOption.nativeName)
    }
    
    @Test
    fun applySavedLanguage_doesNotCrash() {
        // Given
        LanguageManager.setLanguage(context, "de")
        
        // When & Then - should not crash
        LanguageManager.applySavedLanguage(context)
        
        // Verify language is still set
        assertEquals("de", LanguageManager.getCurrentLanguage(context))
    }
}