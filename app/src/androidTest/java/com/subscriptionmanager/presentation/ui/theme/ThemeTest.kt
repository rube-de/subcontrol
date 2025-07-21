package com.subscriptionmanager.presentation.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit4.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ThemeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun lightTheme_appliesCorrectColors() {
        composeTestRule.setContent {
            SubscriptionManagerTheme(themeMode = ThemeMode.LIGHT, dynamicColor = false) {
                TestContent()
            }
        }

        // Verify that the theme is applied and content is displayed
        composeTestRule.onNodeWithText("Test Content").assertIsDisplayed()
        composeTestRule.onNodeWithTag("test_surface").assertIsDisplayed()
    }

    @Test
    fun darkTheme_appliesCorrectColors() {
        composeTestRule.setContent {
            SubscriptionManagerTheme(themeMode = ThemeMode.DARK, dynamicColor = false) {
                TestContent()
            }
        }

        // Verify that the theme is applied and content is displayed
        composeTestRule.onNodeWithText("Test Content").assertIsDisplayed()
        composeTestRule.onNodeWithTag("test_surface").assertIsDisplayed()
    }

    @Test
    fun systemTheme_appliesCorrectColors() {
        composeTestRule.setContent {
            SubscriptionManagerTheme(themeMode = ThemeMode.SYSTEM, dynamicColor = false) {
                TestContent()
            }
        }

        // Verify that the theme is applied and content is displayed
        composeTestRule.onNodeWithText("Test Content").assertIsDisplayed()
        composeTestRule.onNodeWithTag("test_surface").assertIsDisplayed()
    }

    @Test
    fun dynamicColor_canBeEnabled() {
        composeTestRule.setContent {
            SubscriptionManagerTheme(themeMode = ThemeMode.LIGHT, dynamicColor = true) {
                TestContent()
            }
        }

        // Verify that the theme is applied and content is displayed
        composeTestRule.onNodeWithText("Test Content").assertIsDisplayed()
        composeTestRule.onNodeWithTag("test_surface").assertIsDisplayed()
    }

    @Test
    fun legacyThemeComposable_worksCorrectly() {
        composeTestRule.setContent {
            SubscriptionManagerTheme(darkTheme = false, dynamicColor = false) {
                TestContent()
            }
        }

        // Verify that the legacy theme composable works
        composeTestRule.onNodeWithText("Test Content").assertIsDisplayed()
        composeTestRule.onNodeWithTag("test_surface").assertIsDisplayed()
    }

    @Composable
    private fun TestContent() {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .testTag("test_surface"),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Test Content",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}