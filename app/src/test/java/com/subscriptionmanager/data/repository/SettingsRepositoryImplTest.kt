package com.subscriptionmanager.data.repository

import app.cash.turbine.test
import com.subscriptionmanager.data.local.preferences.NotificationPreferences
import com.subscriptionmanager.data.local.preferences.PreferencesDataStore
import com.subscriptionmanager.data.local.preferences.Theme
import com.subscriptionmanager.data.local.preferences.UserPreferences
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals

class SettingsRepositoryImplTest {
    
    private lateinit var preferencesDataStore: PreferencesDataStore
    private lateinit var settingsRepository: SettingsRepositoryImpl
    
    @Before
    fun setup() {
        preferencesDataStore = mockk()
        settingsRepository = SettingsRepositoryImpl(preferencesDataStore)
    }
    
    @Test
    fun `getUserPreferences returns flow from datastore`() = runTest {
        // Given
        val expectedPreferences = UserPreferences(
            theme = Theme.DARK,
            language = "en",
            currency = "USD",
            notificationsEnabled = true,
            renewalNotificationDays = 3,
            trialNotificationDays = 2,
            isFirstLaunch = false
        )
        every { preferencesDataStore.userPreferences } returns flowOf(expectedPreferences)
        
        // When & Then
        settingsRepository.getUserPreferences().test {
            assertEquals(expectedPreferences, awaitItem())
            awaitComplete()
        }
    }
    
    @Test
    fun `updateTheme calls datastore updateTheme`() = runTest {
        // Given
        val theme = Theme.LIGHT
        coEvery { preferencesDataStore.updateTheme(theme) } returns Unit
        
        // When
        settingsRepository.updateTheme(theme)
        
        // Then
        coVerify { preferencesDataStore.updateTheme(theme) }
    }
    
    @Test
    fun `updateLanguage calls datastore updateLanguage`() = runTest {
        // Given
        val language = "es"
        coEvery { preferencesDataStore.updateLanguage(language) } returns Unit
        
        // When
        settingsRepository.updateLanguage(language)
        
        // Then
        coVerify { preferencesDataStore.updateLanguage(language) }
    }
    
    @Test
    fun `updateCurrency calls datastore updateCurrency`() = runTest {
        // Given
        val currency = "EUR"
        coEvery { preferencesDataStore.updateCurrency(currency) } returns Unit
        
        // When
        settingsRepository.updateCurrency(currency)
        
        // Then
        coVerify { preferencesDataStore.updateCurrency(currency) }
    }
    
    @Test
    fun `updateNotificationPreferences calls all notification methods`() = runTest {
        // Given
        val preferences = NotificationPreferences(
            enabled = false,
            renewalDays = 5,
            trialDays = 1
        )
        coEvery { preferencesDataStore.updateNotificationsEnabled(false) } returns Unit
        coEvery { preferencesDataStore.updateRenewalNotificationDays(5) } returns Unit
        coEvery { preferencesDataStore.updateTrialNotificationDays(1) } returns Unit
        
        // When
        settingsRepository.updateNotificationPreferences(preferences)
        
        // Then
        coVerify { preferencesDataStore.updateNotificationsEnabled(false) }
        coVerify { preferencesDataStore.updateRenewalNotificationDays(5) }
        coVerify { preferencesDataStore.updateTrialNotificationDays(1) }
    }
    
    @Test
    fun `updateFirstLaunch calls datastore updateFirstLaunch`() = runTest {
        // Given
        val isFirstLaunch = false
        coEvery { preferencesDataStore.updateFirstLaunch(isFirstLaunch) } returns Unit
        
        // When
        settingsRepository.updateFirstLaunch(isFirstLaunch)
        
        // Then
        coVerify { preferencesDataStore.updateFirstLaunch(isFirstLaunch) }
    }
    
    @Test
    fun `clearAllPreferences calls datastore clearAllPreferences`() = runTest {
        // Given
        coEvery { preferencesDataStore.clearAllPreferences() } returns Unit
        
        // When
        settingsRepository.clearAllPreferences()
        
        // Then
        coVerify { preferencesDataStore.clearAllPreferences() }
    }
}