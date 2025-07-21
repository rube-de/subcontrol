package com.subscriptionmanager.presentation.ui.settings

import android.content.Context
import app.cash.turbine.test
import com.subscriptionmanager.data.local.preferences.NotificationPreferences
import com.subscriptionmanager.data.local.preferences.Theme
import com.subscriptionmanager.data.local.preferences.UserPreferences
import com.subscriptionmanager.domain.repository.SettingsRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
    
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var exportDataUseCase: com.subscriptionmanager.domain.usecase.ExportDataUseCase
    private lateinit var importDataUseCase: com.subscriptionmanager.domain.usecase.ImportDataUseCase
    private lateinit var context: Context
    private lateinit var viewModel: SettingsViewModel
    private val testDispatcher = StandardTestDispatcher()
    
    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        settingsRepository = mockk(relaxed = true)
        exportDataUseCase = mockk(relaxed = true)
        importDataUseCase = mockk(relaxed = true)
        context = mockk(relaxed = true)
        
        // Default mock behavior
        every { settingsRepository.getUserPreferences() } returns flowOf(UserPreferences())
        
        viewModel = SettingsViewModel(settingsRepository, exportDataUseCase, importDataUseCase, context)
    }
    
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
    
    @Test
    fun `initial state loads user preferences`() = runTest {
        // Given
        val expectedPreferences = UserPreferences(
            theme = Theme.DARK,
            language = "es",
            currency = "EUR",
            notificationsEnabled = false
        )
        every { settingsRepository.getUserPreferences() } returns flowOf(expectedPreferences)
        
        // When
        val viewModel = SettingsViewModel(settingsRepository, exportDataUseCase, importDataUseCase, context)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals(expectedPreferences, state.userPreferences)
            assertFalse(state.isLoading)
            assertNull(state.error)
            assertTrue(state.availableLanguages.isNotEmpty())
            assertTrue(state.availableCurrencies.isNotEmpty())
        }
    }
    
    @Test
    fun `updateTheme calls repository updateTheme`() = runTest {
        // Given
        val theme = Theme.LIGHT
        coEvery { settingsRepository.updateTheme(theme) } returns Unit
        
        // When
        viewModel.updateTheme(theme)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        coVerify { settingsRepository.updateTheme(theme) }
    }
    
    @Test
    fun `updateTheme handles error`() = runTest {
        // Given
        val theme = Theme.LIGHT
        val errorMessage = "Database error"
        coEvery { settingsRepository.updateTheme(theme) } throws Exception(errorMessage)
        
        // When
        viewModel.updateTheme(theme)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        val currentState = viewModel.uiState.value
        assertTrue(currentState.error?.contains("Failed to update theme") == true)
    }
    
    @Test
    fun `updateLanguage calls repository updateLanguage`() = runTest {
        // Given
        val language = "fr"
        coEvery { settingsRepository.updateLanguage(language) } returns Unit
        
        // When
        viewModel.updateLanguage(language)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        coVerify { settingsRepository.updateLanguage(language) }
    }
    
    @Test
    fun `updateLanguage handles error`() = runTest {
        // Given
        val language = "fr"
        val errorMessage = "Update failed"
        coEvery { settingsRepository.updateLanguage(language) } throws Exception(errorMessage)
        
        // When
        viewModel.updateLanguage(language)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        val currentState = viewModel.uiState.value
        assertTrue(currentState.error?.contains("Failed to update language") == true)
    }
    
    @Test
    fun `updateLanguage handles unsupported language`() = runTest {
        // Given
        val unsupportedLanguage = "zh"
        
        // When
        viewModel.updateLanguage(unsupportedLanguage)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        val currentState = viewModel.uiState.value
        assertTrue(currentState.error?.contains("Unsupported language") == true)
    }
    
    @Test
    fun `updateCurrency calls repository updateCurrency`() = runTest {
        // Given
        val currency = "GBP"
        coEvery { settingsRepository.updateCurrency(currency) } returns Unit
        
        // When
        viewModel.updateCurrency(currency)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        coVerify { settingsRepository.updateCurrency(currency) }
    }
    
    @Test
    fun `updateCurrency handles error`() = runTest {
        // Given
        val currency = "GBP"
        val errorMessage = "Currency update failed"
        coEvery { settingsRepository.updateCurrency(currency) } throws Exception(errorMessage)
        
        // When
        viewModel.updateCurrency(currency)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        val currentState = viewModel.uiState.value
        assertTrue(currentState.error?.contains("Failed to update currency") == true)
    }
    
    @Test
    fun `updateNotificationPreferences calls repository`() = runTest {
        // Given
        val preferences = NotificationPreferences(
            enabled = false,
            renewalDays = 7,
            trialDays = 1
        )
        coEvery { settingsRepository.updateNotificationPreferences(preferences) } returns Unit
        
        // When
        viewModel.updateNotificationPreferences(preferences)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        coVerify { settingsRepository.updateNotificationPreferences(preferences) }
    }
    
    @Test
    fun `updateNotificationPreferences handles error`() = runTest {
        // Given
        val preferences = NotificationPreferences()
        val errorMessage = "Notification update failed"
        coEvery { settingsRepository.updateNotificationPreferences(preferences) } throws Exception(errorMessage)
        
        // When
        viewModel.updateNotificationPreferences(preferences)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        val currentState = viewModel.uiState.value
        assertTrue(currentState.error?.contains("Failed to update notification preferences") == true)
    }
    
    @Test
    fun `showLanguageDialog updates state`() = runTest {
        // When
        viewModel.showLanguageDialog()
        
        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.showLanguageDialog)
        }
    }
    
    @Test
    fun `hideLanguageDialog updates state`() = runTest {
        // Given
        viewModel.showLanguageDialog()
        
        // When
        viewModel.hideLanguageDialog()
        
        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.showLanguageDialog)
        }
    }
    
    @Test
    fun `showCurrencyDialog updates state`() = runTest {
        // When
        viewModel.showCurrencyDialog()
        
        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.showCurrencyDialog)
        }
    }
    
    @Test
    fun `hideCurrencyDialog updates state`() = runTest {
        // Given
        viewModel.showCurrencyDialog()
        
        // When
        viewModel.hideCurrencyDialog()
        
        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.showCurrencyDialog)
        }
    }
    
    @Test
    fun `showThemeDialog updates state`() = runTest {
        // When
        viewModel.showThemeDialog()
        
        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state.showThemeDialog)
        }
    }
    
    @Test
    fun `hideThemeDialog updates state`() = runTest {
        // Given
        viewModel.showThemeDialog()
        
        // When
        viewModel.hideThemeDialog()
        
        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertFalse(state.showThemeDialog)
        }
    }
    
    @Test
    fun `clearError removes error from state`() = runTest {
        // Given - simulate an error
        coEvery { settingsRepository.updateTheme(any()) } throws Exception("Test error")
        viewModel.updateTheme(Theme.DARK)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // When
        viewModel.clearError()
        
        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertNull(state.error)
        }
    }
    
    @Test
    fun `getThemeOptions returns all theme options`() {
        // When
        val themeOptions = viewModel.getThemeOptions()
        
        // Then
        assertEquals(3, themeOptions.size)
        assertTrue(themeOptions.any { it.theme == Theme.SYSTEM })
        assertTrue(themeOptions.any { it.theme == Theme.LIGHT })
        assertTrue(themeOptions.any { it.theme == Theme.DARK })
    }
}