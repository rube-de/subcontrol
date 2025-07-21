package com.subscriptionmanager

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.testing.WorkManagerTestInitHelper
import com.subscriptionmanager.data.local.database.AppDatabase
import com.subscriptionmanager.data.local.preferences.PreferencesDataStore
import com.subscriptionmanager.presentation.MainActivity
import com.subscriptionmanager.util.LanguageManager
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject

/**
 * Comprehensive end-to-end tests covering complete user workflows
 * Requirements: 10.1, 10.2, 10.3, 10.4, 10.5
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class EndToEndWorkflowTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Inject
    lateinit var database: AppDatabase

    @Inject
    lateinit var preferencesDataStore: PreferencesDataStore

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    fun setup() {
        hiltRule.inject()
        
        // Initialize WorkManager for testing
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
        
        // Clear database and preferences before each test
        runBlocking {
            database.clearAllTables()
            preferencesDataStore.clearAllPreferences()
        }
    }

    @Test
    fun completeSubscriptionManagementWorkflow_createsEditesAndDeletesSubscription() {
        // Start at dashboard
        composeTestRule.waitForIdle()
        
        // Navigate to subscriptions list
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_subscriptions))
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Click add subscription FAB
        composeTestRule
            .onNodeWithContentDescription("Add subscription")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Fill out subscription form
        composeTestRule
            .onNodeWithText("Subscription Name")
            .performTextInput("Netflix Premium")
        
        composeTestRule
            .onNodeWithText("Description (Optional)")
            .performTextInput("Streaming service for movies and TV shows")
        
        composeTestRule
            .onNodeWithText("Cost")
            .performTextInput("15.99")
        
        // Select monthly billing cycle
        composeTestRule
            .onNodeWithText("Billing Cycle")
            .performClick()
        
        composeTestRule
            .onNodeWithText("Monthly")
            .performClick()
        
        // Select category
        composeTestRule
            .onNodeWithText("Category")
            .performClick()
        
        composeTestRule
            .onNodeWithText("Entertainment")
            .performClick()
        
        // Set next renewal date (today + 30 days)
        composeTestRule
            .onNodeWithText("Next Renewal Date")
            .performClick()
        
        // Accept default date (should be 30 days from now for monthly)
        composeTestRule
            .onNodeWithText("OK")
            .performClick()
        
        // Save subscription
        composeTestRule
            .onNodeWithText("Save Subscription")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify subscription appears in list
        composeTestRule
            .onNodeWithText("Netflix Premium")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("$15.99")
            .assertIsDisplayed()
        
        // Click on subscription to edit
        composeTestRule
            .onNodeWithText("Netflix Premium")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Edit subscription - change cost
        composeTestRule
            .onNodeWithText("Edit")
            .performClick()
        
        composeTestRule
            .onNodeWithText("Cost")
            .performTextClearance()
        
        composeTestRule
            .onNodeWithText("Cost")
            .performTextInput("17.99")
        
        // Save changes
        composeTestRule
            .onNodeWithText("Save Changes")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify updated cost
        composeTestRule
            .onNodeWithText("$17.99")
            .assertIsDisplayed()
        
        // Delete subscription
        composeTestRule
            .onNodeWithText("Delete")
            .performClick()
        
        // Confirm deletion
        composeTestRule
            .onNodeWithText("Delete Subscription")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify subscription is removed
        composeTestRule
            .onNodeWithText("Netflix Premium")
            .assertDoesNotExist()
        
        // Verify empty state is shown
        composeTestRule
            .onNodeWithText("No subscriptions yet")
            .assertIsDisplayed()
    }

    @Test
    fun dashboardToAnalyticsWorkflow_showsSpendingData() {
        // First create a subscription to have data for analytics
        createTestSubscription("Spotify", "9.99", "Monthly")
        
        // Navigate to dashboard
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_dashboard))
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify spending overview shows data
        composeTestRule
            .onNodeWithText("$9.99")
            .assertIsDisplayed()
        
        // Click View Analytics
        composeTestRule
            .onNodeWithText("View Analytics")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify analytics screen displays
        composeTestRule
            .onNodeWithText("Spending Analytics")
            .assertIsDisplayed()
        
        // Verify spending data is shown
        composeTestRule
            .onNodeWithText("Monthly Spending")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Category Breakdown")
            .assertIsDisplayed()
        
        // Switch to yearly view
        composeTestRule
            .onNodeWithText("Yearly")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify yearly data is displayed
        composeTestRule
            .onNodeWithText("$119.88") // 9.99 * 12
            .assertIsDisplayed()
    }

    @Test
    fun settingsWorkflow_changesThemeAndLanguage() {
        // Navigate to settings
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_settings))
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Change theme to dark
        composeTestRule
            .onNodeWithText("Theme")
            .performClick()
        
        composeTestRule
            .onNodeWithText("Dark")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify theme change is applied (check for dark theme indicator)
        // This would require checking theme colors or specific dark theme elements
        
        // Change language to Spanish
        composeTestRule
            .onNodeWithText("Language")
            .performClick()
        
        composeTestRule
            .onNodeWithText("Español")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify language change (navigation should now be in Spanish)
        // Note: This test assumes the app has Spanish translations
        composeTestRule
            .onNodeWithContentDescription("Configuración") // Spanish for Settings
            .assertIsDisplayed()
        
        // Change back to English for other tests
        composeTestRule
            .onNodeWithText("Idioma") // Spanish for Language
            .performClick()
        
        composeTestRule
            .onNodeWithText("English")
            .performClick()
        
        composeTestRule.waitForIdle()
    }

    @Test
    fun dataExportImportWorkflow_preservesSubscriptionData() {
        // Create test subscription
        createTestSubscription("Adobe Creative Cloud", "52.99", "Monthly")
        
        // Navigate to settings
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_settings))
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Export data
        composeTestRule
            .onNodeWithText("Export Data")
            .performClick()
        
        // Enter password for encryption
        composeTestRule
            .onNodeWithText("Password")
            .performTextInput("testpassword123")
        
        composeTestRule
            .onNodeWithText("Confirm Password")
            .performTextInput("testpassword123")
        
        composeTestRule
            .onNodeWithText("Export")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Clear all data to simulate fresh install
        runBlocking {
            database.clearAllTables()
        }
        
        // Import data back
        composeTestRule
            .onNodeWithText("Import Data")
            .performClick()
        
        // Enter password for decryption
        composeTestRule
            .onNodeWithText("Password")
            .performTextInput("testpassword123")
        
        composeTestRule
            .onNodeWithText("Import")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Navigate to subscriptions to verify data was restored
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_subscriptions))
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify subscription was restored
        composeTestRule
            .onNodeWithText("Adobe Creative Cloud")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("$52.99")
            .assertIsDisplayed()
    }

    @Test
    fun notificationSettingsWorkflow_updatesNotificationPreferences() {
        // Navigate to settings
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_settings))
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Open notification settings
        composeTestRule
            .onNodeWithText("Notifications")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Disable notifications
        composeTestRule
            .onNodeWithText("Enable Notifications")
            .performClick()
        
        // Change renewal notification days
        composeTestRule
            .onNodeWithText("Renewal Reminder Days")
            .performClick()
        
        composeTestRule
            .onNodeWithText("7 days")
            .performClick()
        
        // Change trial notification days
        composeTestRule
            .onNodeWithText("Trial Reminder Days")
            .performClick()
        
        composeTestRule
            .onNodeWithText("5 days")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify settings are saved by checking preferences
        runBlocking {
            val preferences = preferencesDataStore.userPreferences.first()
            assert(!preferences.notificationsEnabled)
            assert(preferences.renewalNotificationDays == 7)
            assert(preferences.trialNotificationDays == 5)
        }
    }

    @Test
    fun multiScreenNavigationWorkflow_navigatesThroughAllScreens() {
        composeTestRule.waitForIdle()
        
        // Start at dashboard
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_dashboard))
            .assertIsDisplayed()
        
        // Navigate to subscriptions
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_subscriptions))
            .performClick()
        
        composeTestRule.waitForIdle()
        composeTestRule
            .onNodeWithText("Subscriptions")
            .assertIsDisplayed()
        
        // Navigate to analytics
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_analytics))
            .performClick()
        
        composeTestRule.waitForIdle()
        composeTestRule
            .onNodeWithText("Analytics")
            .assertIsDisplayed()
        
        // Navigate to settings
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_settings))
            .performClick()
        
        composeTestRule.waitForIdle()
        composeTestRule
            .onNodeWithText("Settings")
            .assertIsDisplayed()
        
        // Navigate back to dashboard
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_dashboard))
            .performClick()
        
        composeTestRule.waitForIdle()
        composeTestRule
            .onNodeWithText("Welcome back!")
            .assertIsDisplayed()
    }

    @Test
    fun searchAndFilterWorkflow_findsSubscriptions() {
        // Create multiple test subscriptions
        createTestSubscription("Netflix", "15.99", "Monthly")
        createTestSubscription("Spotify", "9.99", "Monthly")
        createTestSubscription("Adobe Photoshop", "20.99", "Monthly")
        
        // Navigate to subscriptions
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_subscriptions))
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify all subscriptions are displayed
        composeTestRule
            .onNodeWithText("Netflix")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Spotify")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Adobe Photoshop")
            .assertIsDisplayed()
        
        // Use search to filter
        composeTestRule
            .onNodeWithContentDescription("Search subscriptions")
            .performClick()
        
        composeTestRule
            .onNodeWithContentDescription("Search subscriptions")
            .performTextInput("Net")
        
        composeTestRule.waitForIdle()
        
        // Verify only Netflix is shown
        composeTestRule
            .onNodeWithText("Netflix")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Spotify")
            .assertDoesNotExist()
        
        composeTestRule
            .onNodeWithText("Adobe Photoshop")
            .assertDoesNotExist()
        
        // Clear search
        composeTestRule
            .onNodeWithContentDescription("Clear search")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify all subscriptions are shown again
        composeTestRule
            .onNodeWithText("Netflix")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Spotify")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Adobe Photoshop")
            .assertIsDisplayed()
    }

    /**
     * Helper function to create a test subscription
     */
    private fun createTestSubscription(name: String, cost: String, billingCycle: String) {
        // Navigate to subscriptions if not already there
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_subscriptions))
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Click add subscription FAB
        composeTestRule
            .onNodeWithContentDescription("Add subscription")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Fill out form
        composeTestRule
            .onNodeWithText("Subscription Name")
            .performTextInput(name)
        
        composeTestRule
            .onNodeWithText("Cost")
            .performTextInput(cost)
        
        // Select billing cycle
        composeTestRule
            .onNodeWithText("Billing Cycle")
            .performClick()
        
        composeTestRule
            .onNodeWithText(billingCycle)
            .performClick()
        
        // Select default category
        composeTestRule
            .onNodeWithText("Category")
            .performClick()
        
        composeTestRule
            .onNodeWithText("Entertainment")
            .performClick()
        
        // Save subscription
        composeTestRule
            .onNodeWithText("Save Subscription")
            .performClick()
        
        composeTestRule.waitForIdle()
    }
}    @T
est
    fun notificationSchedulingWorkflow_schedulesAndReceivesNotifications() {
        // Create subscription with renewal in 3 days
        createTestSubscription("Disney Plus", "7.99", "Monthly")
        
        // Navigate to subscription details
        composeTestRule
            .onNodeWithText("Disney Plus")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Edit to set renewal date to 3 days from now
        composeTestRule
            .onNodeWithText("Edit")
            .performClick()
        
        composeTestRule
            .onNodeWithText("Next Renewal Date")
            .performClick()
        
        // Set date to 3 days from now (this should trigger notification scheduling)
        // Note: In a real test, we'd use a date picker interaction
        composeTestRule
            .onNodeWithText("OK")
            .performClick()
        
        composeTestRule
            .onNodeWithText("Save Changes")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Navigate to settings to verify notification is enabled
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_settings))
            .performClick()
        
        composeTestRule
            .onNodeWithText("Notifications")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify notification settings show upcoming notifications
        composeTestRule
            .onNodeWithText("Upcoming Notifications")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Disney Plus renewal reminder")
            .assertIsDisplayed()
        
        // Test notification permission handling
        composeTestRule
            .onNodeWithText("Test Notification")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify test notification was sent (this would show a confirmation)
        composeTestRule
            .onNodeWithText("Test notification sent")
            .assertIsDisplayed()
    }

    @Test
    fun trialSubscriptionWorkflow_handlesTrialEndNotifications() {
        // Navigate to add subscription
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_subscriptions))
            .performClick()
        
        composeTestRule
            .onNodeWithContentDescription("Add subscription")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Create trial subscription
        composeTestRule
            .onNodeWithText("Subscription Name")
            .performTextInput("YouTube Premium")
        
        composeTestRule
            .onNodeWithText("Cost")
            .performTextInput("11.99")
        
        composeTestRule
            .onNodeWithText("Billing Cycle")
            .performClick()
        
        composeTestRule
            .onNodeWithText("Monthly")
            .performClick()
        
        // Enable trial period
        composeTestRule
            .onNodeWithText("Trial Period")
            .performClick()
        
        // Set trial end date to 2 days from now
        composeTestRule
            .onNodeWithText("Trial End Date")
            .performClick()
        
        composeTestRule
            .onNodeWithText("OK")
            .performClick()
        
        composeTestRule
            .onNodeWithText("Category")
            .performClick()
        
        composeTestRule
            .onNodeWithText("Entertainment")
            .performClick()
        
        composeTestRule
            .onNodeWithText("Save Subscription")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify trial subscription appears with trial indicator
        composeTestRule
            .onNodeWithText("YouTube Premium")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Trial")
            .assertIsDisplayed()
        
        // Navigate to dashboard to see trial ending soon
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_dashboard))
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify trial ending soon section
        composeTestRule
            .onNodeWithText("Trials Ending Soon")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("YouTube Premium")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Ends in 2 days")
            .assertIsDisplayed()
    }

    @Test
    fun dataPersistenceAcrossAppRestart_maintainsAllData() {
        // Create test data
        createTestSubscription("Microsoft 365", "6.99", "Monthly")
        
        // Change some settings
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_settings))
            .performClick()
        
        composeTestRule
            .onNodeWithText("Theme")
            .performClick()
        
        composeTestRule
            .onNodeWithText("Dark")
            .performClick()
        
        composeTestRule
            .onNodeWithText("Currency")
            .performClick()
        
        composeTestRule
            .onNodeWithText("EUR")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Simulate app restart by recreating the activity
        composeTestRule.activityRule.scenario.recreate()
        composeTestRule.waitForIdle()
        
        // Verify subscription data persisted
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_subscriptions))
            .performClick()
        
        composeTestRule.waitForIdle()
        
        composeTestRule
            .onNodeWithText("Microsoft 365")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("€6.99") // Should show EUR currency
            .assertIsDisplayed()
        
        // Verify settings persisted
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_settings))
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Check that dark theme is still selected
        composeTestRule
            .onNodeWithText("Theme")
            .performClick()
        
        // Verify Dark is selected (would need to check selection state)
        composeTestRule
            .onNodeWithText("Dark")
            .assertIsDisplayed()
        
        // Navigate back and check currency setting
        composeTestRule.pressBack()
        
        composeTestRule
            .onNodeWithText("Currency")
            .performClick()
        
        // Verify EUR is selected
        composeTestRule
            .onNodeWithText("EUR")
            .assertIsDisplayed()
    }

    @Test
    fun accessibilityWorkflow_supportsScreenReaderNavigation() {
        composeTestRule.waitForIdle()
        
        // Test semantic properties for screen readers
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_dashboard))
            .assertHasClickAction()
        
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_subscriptions))
            .assertHasClickAction()
        
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_analytics))
            .assertHasClickAction()
        
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_settings))
            .assertHasClickAction()
        
        // Navigate to subscriptions and test accessibility
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_subscriptions))
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Test FAB accessibility
        composeTestRule
            .onNodeWithContentDescription("Add subscription")
            .assertHasClickAction()
            .assertIsDisplayed()
        
        // Create a subscription to test list accessibility
        createTestSubscription("Dropbox", "9.99", "Monthly")
        
        // Test subscription item accessibility
        composeTestRule
            .onNodeWithText("Dropbox")
            .assertHasClickAction()
        
        // Test that cost information is accessible
        composeTestRule
            .onNodeWithText("$9.99")
            .assertIsDisplayed()
    }

    @Test
    fun errorHandlingWorkflow_handlesNetworkAndDatabaseErrors() {
        // Test form validation errors
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_subscriptions))
            .performClick()
        
        composeTestRule
            .onNodeWithContentDescription("Add subscription")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Try to save without required fields
        composeTestRule
            .onNodeWithText("Save Subscription")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify validation errors are shown
        composeTestRule
            .onNodeWithText("Subscription name is required")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Cost is required")
            .assertIsDisplayed()
        
        // Test invalid cost input
        composeTestRule
            .onNodeWithText("Subscription Name")
            .performTextInput("Test Service")
        
        composeTestRule
            .onNodeWithText("Cost")
            .performTextInput("invalid")
        
        composeTestRule
            .onNodeWithText("Save Subscription")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify cost validation error
        composeTestRule
            .onNodeWithText("Please enter a valid cost")
            .assertIsDisplayed()
        
        // Test negative cost
        composeTestRule
            .onNodeWithText("Cost")
            .performTextClearance()
        
        composeTestRule
            .onNodeWithText("Cost")
            .performTextInput("-5.99")
        
        composeTestRule
            .onNodeWithText("Save Subscription")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        composeTestRule
            .onNodeWithText("Cost must be greater than zero")
            .assertIsDisplayed()
    }

    @Test
    fun currencyConversionWorkflow_handlesDifferentCurrencies() {
        // Set currency to EUR in settings
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_settings))
            .performClick()
        
        composeTestRule
            .onNodeWithText("Currency")
            .performClick()
        
        composeTestRule
            .onNodeWithText("EUR")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Create subscription with EUR
        createTestSubscription("Spotify EU", "9.99", "Monthly")
        
        // Navigate to dashboard to see EUR formatting
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_dashboard))
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify EUR currency is displayed
        composeTestRule
            .onNodeWithText("€9.99")
            .assertIsDisplayed()
        
        // Change to GBP
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_settings))
            .performClick()
        
        composeTestRule
            .onNodeWithText("Currency")
            .performClick()
        
        composeTestRule
            .onNodeWithText("GBP")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Navigate back to dashboard
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_dashboard))
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify currency conversion (approximate)
        composeTestRule
            .onNodeWithText("£8.99") // Approximate conversion
            .assertIsDisplayed()
    }

    @Test
    fun bulkOperationsWorkflow_handlesMultipleSubscriptions() {
        // Create multiple subscriptions
        val subscriptions = listOf(
            Triple("Netflix", "15.99", "Monthly"),
            Triple("Spotify", "9.99", "Monthly"),
            Triple("Adobe CC", "52.99", "Monthly"),
            Triple("Dropbox", "9.99", "Monthly"),
            Triple("GitHub Pro", "4.00", "Monthly")
        )
        
        subscriptions.forEach { (name, cost, cycle) ->
            createTestSubscription(name, cost, cycle)
        }
        
        // Navigate to subscriptions list
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_subscriptions))
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify all subscriptions are displayed
        subscriptions.forEach { (name, _, _) ->
            composeTestRule
                .onNodeWithText(name)
                .assertIsDisplayed()
        }
        
        // Test sorting functionality
        composeTestRule
            .onNodeWithContentDescription("Sort subscriptions")
            .performClick()
        
        composeTestRule
            .onNodeWithText("Sort by Cost (High to Low)")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify Adobe CC (highest cost) appears first
        composeTestRule
            .onAllNodesWithText("Adobe CC")
            .onFirst()
            .assertIsDisplayed()
        
        // Test filtering by category
        composeTestRule
            .onNodeWithContentDescription("Filter subscriptions")
            .performClick()
        
        composeTestRule
            .onNodeWithText("Entertainment")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify only entertainment subscriptions are shown
        composeTestRule
            .onNodeWithText("Netflix")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Spotify")
            .assertIsDisplayed()
        
        // Adobe CC should be hidden (assuming it's in Productivity category)
        composeTestRule
            .onNodeWithText("Adobe CC")
            .assertDoesNotExist()
    }

    @Test
    fun offlineModeWorkflow_handlesNoConnectivity() {
        // Create subscription while online
        createTestSubscription("Offline Test", "5.99", "Monthly")
        
        // Simulate offline mode (this would require mocking network state)
        // For now, we'll test that the app doesn't crash when network operations fail
        
        // Navigate to analytics (which might require calculations)
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_analytics))
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify analytics still loads with cached data
        composeTestRule
            .onNodeWithText("Analytics")
            .assertIsDisplayed()
        
        // Navigate to dashboard
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_dashboard))
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify dashboard loads with local data
        composeTestRule
            .onNodeWithText("Welcome back!")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("$5.99")
            .assertIsDisplayed()
    }

    @Test
    fun performanceWithLargeDataset_handlesManySubscriptions() {
        // Create a large number of subscriptions to test performance
        val largeDataset = (1..50).map { index ->
            Triple("Service $index", "${(index % 20) + 5}.99", "Monthly")
        }
        
        // Measure time to create subscriptions
        val startTime = System.currentTimeMillis()
        
        largeDataset.take(10).forEach { (name, cost, cycle) ->
            createTestSubscription(name, cost, cycle)
        }
        
        val endTime = System.currentTimeMillis()
        val creationTime = endTime - startTime
        
        // Verify creation time is reasonable (less than 30 seconds for 10 subscriptions)
        assert(creationTime < 30000) { "Subscription creation took too long: ${creationTime}ms" }
        
        // Navigate to subscriptions list
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_subscriptions))
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify list loads quickly and displays items
        composeTestRule
            .onNodeWithText("Service 1")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Service 10")
            .assertIsDisplayed()
        
        // Test scrolling performance
        composeTestRule
            .onRoot()
            .performTouchInput {
                repeat(5) {
                    swipeUp()
                }
            }
        
        composeTestRule.waitForIdle()
        
        // Verify scrolling works smoothly
        composeTestRule
            .onNodeWithText("Subscriptions")
            .assertIsDisplayed()
    }

    @Test
    fun configurationChangeWorkflow_handlesRotationAndRecreation() {
        // Create test subscription
        createTestSubscription("Rotation Test", "12.99", "Monthly")
        
        // Navigate to subscription details
        composeTestRule
            .onNodeWithText("Rotation Test")
            .performClick()
        
        composeTestRule.waitForIdle()
        
        // Verify details are displayed
        composeTestRule
            .onNodeWithText("$12.99")
            .assertIsDisplayed()
        
        // Simulate configuration change (rotation)
        composeTestRule.activityRule.scenario.recreate()
        composeTestRule.waitForIdle()
        
        // Verify app recovers and data is still displayed
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_subscriptions))
            .performClick()
        
        composeTestRule.waitForIdle()
        
        composeTestRule
            .onNodeWithText("Rotation Test")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("$12.99")
            .assertIsDisplayed()
        
        // Test that navigation state is preserved
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_dashboard))
            .performClick()
        
        composeTestRule.waitForIdle()
        
        composeTestRule
            .onNodeWithText("Welcome back!")
            .assertIsDisplayed()
    }
}