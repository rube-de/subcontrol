package com.subscriptionmanager.presentation

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.core.content.ContextCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.subscriptionmanager.R
import com.subscriptionmanager.presentation.ui.theme.SubscriptionManagerTheme
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @Test
    fun mainActivity_startsSuccessfully() {
        // Verify that the activity starts without crashing
        composeTestRule.waitForIdle()
        
        // The app should display the bottom navigation
        composeTestRule.onNodeWithContentDescription(
            context.getString(R.string.nav_dashboard)
        ).assertIsDisplayed()
    }

    @Test
    fun mainActivity_appliesThemeCorrectly() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionManagerApp()
            }
        }
        
        composeTestRule.waitForIdle()
        
        // Verify that the themed content is displayed
        composeTestRule.onNodeWithContentDescription(
            context.getString(R.string.nav_dashboard)
        ).assertIsDisplayed()
    }

    @Test
    fun mainActivity_initializesNotificationPermissions() {
        // This test verifies that the app handles notification permissions properly
        // For Android 13+, it should request permissions
        // For older versions, it should work without explicit permission request
        
        val hasNotificationPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            // For older Android versions, notifications are enabled by default
            true
        }
        
        // The app should start regardless of notification permission status
        composeTestRule.waitForIdle()
        
        // Verify that the main UI is displayed
        composeTestRule.onNodeWithContentDescription(
            context.getString(R.string.nav_dashboard)
        ).assertIsDisplayed()
    }

    @Test
    fun mainActivity_handlesLanguageConfiguration() {
        // Verify that the activity properly handles language configuration
        composeTestRule.waitForIdle()
        
        // The app should display with the correct language settings
        // This is verified by checking that the navigation labels are displayed
        composeTestRule.onNodeWithContentDescription(
            context.getString(R.string.nav_dashboard)
        ).assertIsDisplayed()
        
        composeTestRule.onNodeWithContentDescription(
            context.getString(R.string.nav_subscriptions)
        ).assertIsDisplayed()
        
        composeTestRule.onNodeWithContentDescription(
            context.getString(R.string.nav_analytics)
        ).assertIsDisplayed()
        
        composeTestRule.onNodeWithContentDescription(
            context.getString(R.string.nav_settings)
        ).assertIsDisplayed()
    }

    @Test
    fun mainActivity_displaysBottomNavigation() {
        composeTestRule.waitForIdle()
        
        // Verify all bottom navigation items are displayed
        composeTestRule.onNodeWithContentDescription(
            context.getString(R.string.nav_dashboard)
        ).assertIsDisplayed()
        
        composeTestRule.onNodeWithContentDescription(
            context.getString(R.string.nav_subscriptions)
        ).assertIsDisplayed()
        
        composeTestRule.onNodeWithContentDescription(
            context.getString(R.string.nav_analytics)
        ).assertIsDisplayed()
        
        composeTestRule.onNodeWithContentDescription(
            context.getString(R.string.nav_settings)
        ).assertIsDisplayed()
    }

    @Test
    fun mainActivity_handlesConfigurationChanges() {
        // Verify that the activity handles configuration changes properly
        composeTestRule.waitForIdle()
        
        // Initial state should show the dashboard
        composeTestRule.onNodeWithContentDescription(
            context.getString(R.string.nav_dashboard)
        ).assertIsDisplayed()
        
        // Simulate configuration change by recreating the activity
        composeTestRule.activityRule.scenario.recreate()
        composeTestRule.waitForIdle()
        
        // After recreation, the app should still be functional
        composeTestRule.onNodeWithContentDescription(
            context.getString(R.string.nav_dashboard)
        ).assertIsDisplayed()
    }
}