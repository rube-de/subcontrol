package com.subscriptionmanager.presentation.ui.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.subscriptionmanager.data.local.preferences.Theme
import com.subscriptionmanager.data.local.preferences.UserPreferences
import com.subscriptionmanager.presentation.ui.theme.SubscriptionManagerTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun settingsScreen_displaysAllSections() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SettingsScreen()
            }
        }
        
        // Verify main sections are displayed
        composeTestRule.onNodeWithText("Settings").assertIsDisplayed()
        composeTestRule.onNodeWithText("Display").assertIsDisplayed()
        composeTestRule.onNodeWithText("Notifications").assertIsDisplayed()
    }
    
    @Test
    fun settingsScreen_displaysDisplaySettings() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SettingsScreen()
            }
        }
        
        // Verify display settings are shown
        composeTestRule.onNodeWithText("Theme").assertIsDisplayed()
        composeTestRule.onNodeWithText("Language").assertIsDisplayed()
        composeTestRule.onNodeWithText("Currency").assertIsDisplayed()
    }
    
    @Test
    fun settingsScreen_displaysNotificationSettings() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SettingsScreen()
            }
        }
        
        // Verify notification settings are shown
        composeTestRule.onNodeWithText("Enable Notifications").assertIsDisplayed()
        composeTestRule.onNodeWithText("Receive renewal and trial reminders").assertIsDisplayed()
    }
    
    @Test
    fun themeDialog_opensWhenThemeClicked() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SettingsScreen()
            }
        }
        
        // Click on theme setting
        composeTestRule.onNodeWithText("Theme").performClick()
        
        // Verify theme dialog is displayed
        composeTestRule.onNodeWithText("Select Theme").assertIsDisplayed()
        composeTestRule.onNodeWithText("System Default").assertIsDisplayed()
        composeTestRule.onNodeWithText("Light").assertIsDisplayed()
        composeTestRule.onNodeWithText("Dark").assertIsDisplayed()
    }
    
    @Test
    fun languageDialog_opensWhenLanguageClicked() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SettingsScreen()
            }
        }
        
        // Click on language setting
        composeTestRule.onNodeWithText("Language").performClick()
        
        // Verify language dialog is displayed
        composeTestRule.onNodeWithText("Select Language").assertIsDisplayed()
        composeTestRule.onNodeWithText("English").assertIsDisplayed()
        composeTestRule.onNodeWithText("Spanish").assertIsDisplayed()
    }
    
    @Test
    fun currencyDialog_opensWhenCurrencyClicked() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SettingsScreen()
            }
        }
        
        // Click on currency setting
        composeTestRule.onNodeWithText("Currency").performClick()
        
        // Verify currency dialog is displayed
        composeTestRule.onNodeWithText("Select Currency").assertIsDisplayed()
        composeTestRule.onNodeWithText("$ US Dollar").assertIsDisplayed()
        composeTestRule.onNodeWithText("€ Euro").assertIsDisplayed()
    }
}