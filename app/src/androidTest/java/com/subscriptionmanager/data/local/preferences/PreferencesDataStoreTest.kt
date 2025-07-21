package com.subscriptionmanager.data.local.preferences

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
class PreferencesDataStoreTest {
    
    private lateinit var context: Context
    private lateinit var preferencesDataStore: PreferencesDataStore
    
    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        preferencesDataStore = PreferencesDataStore(context)
    }
    
    @After
    fun cleanup() = runTest {
        // Clear preferences after each test
        preferencesDataStore.clearAllPreferences()
    }
    
    @Test
    fun userPreferences_returnsDefaultValues() = runTest {
        preferencesDataStore.userPreferences.test {
            val preferences = awaitItem()
            assertEquals(Theme.SYSTEM, preferences.theme)
            assertTrue(preferences.notificationsEnabled)
            assertEquals(3, preferences.renewalNotificationDays)
            assertEquals(2, preferences.trialNotificationDays)
            assertTrue(preferences.isFirstLaunch)
            cancelAndIgnoreRemainingEvents()
        }
    }
    
    @Test
    fun updateTheme_updatesThemePreference() = runTest {
        // When
        preferencesDataStore.updateTheme(Theme.DARK)
        
        // Then
        preferencesDataStore.userPreferences.test {
            val preferences = awaitItem()
            assertEquals(Theme.DARK, preferences.theme)
            cancelAndIgnoreRemainingEvents()
        }
    }
    
    @Test
    fun updateLanguage_updatesLanguagePreference() = runTest {
        // When
        preferencesDataStore.updateLanguage("es")
        
        // Then
        preferencesDataStore.userPreferences.test {
            val preferences = awaitItem()
            assertEquals("es", preferences.language)
            cancelAndIgnoreRemainingEvents()
        }
    }
    
    @Test
    fun updateCurrency_updatesCurrencyPreference() = runTest {
        // When
        preferencesDataStore.updateCurrency("EUR")
        
        // Then
        preferencesDataStore.userPreferences.test {
            val preferences = awaitItem()
            assertEquals("EUR", preferences.currency)
            cancelAndIgnoreRemainingEvents()
        }
    }
    
    @Test
    fun updateNotificationsEnabled_updatesNotificationPreference() = runTest {
        // When
        preferencesDataStore.updateNotificationsEnabled(false)
        
        // Then
        preferencesDataStore.userPreferences.test {
            val preferences = awaitItem()
            assertFalse(preferences.notificationsEnabled)
            cancelAndIgnoreRemainingEvents()
        }
    }
    
    @Test
    fun updateRenewalNotificationDays_updatesRenewalDaysPreference() = runTest {
        // When
        preferencesDataStore.updateRenewalNotificationDays(7)
        
        // Then
        preferencesDataStore.userPreferences.test {
            val preferences = awaitItem()
            assertEquals(7, preferences.renewalNotificationDays)
            cancelAndIgnoreRemainingEvents()
        }
    }
    
    @Test
    fun updateTrialNotificationDays_updatesTrialDaysPreference() = runTest {
        // When
        preferencesDataStore.updateTrialNotificationDays(5)
        
        // Then
        preferencesDataStore.userPreferences.test {
            val preferences = awaitItem()
            assertEquals(5, preferences.trialNotificationDays)
            cancelAndIgnoreRemainingEvents()
        }
    }
    
    @Test
    fun updateFirstLaunch_updatesFirstLaunchPreference() = runTest {
        // When
        preferencesDataStore.updateFirstLaunch(false)
        
        // Then
        preferencesDataStore.userPreferences.test {
            val preferences = awaitItem()
            assertFalse(preferences.isFirstLaunch)
            cancelAndIgnoreRemainingEvents()
        }
    }
    
    @Test
    fun clearAllPreferences_resetsToDefaults() = runTest {
        // Given - set some non-default values
        preferencesDataStore.updateTheme(Theme.LIGHT)
        preferencesDataStore.updateLanguage("fr")
        preferencesDataStore.updateNotificationsEnabled(false)
        
        // When
        preferencesDataStore.clearAllPreferences()
        
        // Then
        preferencesDataStore.userPreferences.test {
            val preferences = awaitItem()
            assertEquals(Theme.SYSTEM, preferences.theme)
            assertTrue(preferences.notificationsEnabled)
            assertTrue(preferences.isFirstLaunch)
            cancelAndIgnoreRemainingEvents()
        }
    }
    
    @Test
    fun multipleUpdates_persistCorrectly() = runTest {
        // When
        preferencesDataStore.updateTheme(Theme.DARK)
        preferencesDataStore.updateLanguage("de")
        preferencesDataStore.updateCurrency("GBP")
        preferencesDataStore.updateNotificationsEnabled(false)
        preferencesDataStore.updateRenewalNotificationDays(10)
        
        // Then
        preferencesDataStore.userPreferences.test {
            val preferences = awaitItem()
            assertEquals(Theme.DARK, preferences.theme)
            assertEquals("de", preferences.language)
            assertEquals("GBP", preferences.currency)
            assertFalse(preferences.notificationsEnabled)
            assertEquals(10, preferences.renewalNotificationDays)
            cancelAndIgnoreRemainingEvents()
        }
    }
}