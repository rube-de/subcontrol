package com.subscriptionmanager

import android.content.Context
import androidx.benchmark.junit4.BenchmarkRule
import androidx.benchmark.junit4.measureRepeated
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.subscriptionmanager.data.local.database.AppDatabase
import com.subscriptionmanager.domain.model.*
import com.subscriptionmanager.domain.repository.SubscriptionRepository
import com.subscriptionmanager.presentation.MainActivity
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*
import javax.inject.Inject
import kotlin.system.measureTimeMillis
import kotlin.test.assertTrue

/**
 * Performance tests for database operations, UI performance, and optimization
 * Requirements: 8.6 - Performance testing and optimization
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class PerformanceEndToEndTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val benchmarkRule = BenchmarkRule()

    @get:Rule(order = 2)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Inject
    lateinit var database: AppDatabase

    @Inject
    lateinit var subscriptionRepository: SubscriptionRepository

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    fun setup() {
        hiltRule.inject()
        
        // Clear database before each test
        runBlocking {
            database.clearAllTables()
        }
    }

    @Test
    fun databaseInsertPerformance_handlesLargeDatasets() = runBlocking {
        val subscriptions = generateLargeSubscriptionDataset(1000)
        
        // Measure time to insert 1000 subscriptions
        val insertTime = measureTimeMillis {
            subscriptions.forEach { subscription ->
                subscriptionRepository.addSubscription(subscription)
            }
        }
        
        // Insert should complete within reasonable time (less than 5 seconds for 1000 items)
        assertTrue(insertTime < 5000, "Insert took too long: ${insertTime}ms")
        
        // Verify all subscriptions were inserted
        val allSubscriptions = subscriptionRepository.getAllSubscriptions().first()
        assertTrue(allSubscriptions.size == 1000, "Expected 1000 subscriptions, got ${allSubscriptions.size}")
    }

    @Test
    fun databaseQueryPerformance_optimizedForLargeDatasets() = runBlocking {
        // Insert test data
        val subscriptions = generateLargeSubscriptionDataset(500)
        subscriptions.forEach { subscription ->
            subscriptionRepository.addSubscription(subscription)
        }

        // Measure query performance
        benchmarkRule.measureRepeated {
            runBlocking {
                subscriptionRepository.getAllSubscriptions().first()
            }
        }
        
        // Test specific query patterns
        val searchTime = measureTimeMillis {
            runBlocking {
                subscriptionRepository.searchSubscriptions("Netflix").first()
            }
        }
        
        // Search should be fast (less than 100ms)
        assertTrue(searchTime < 100, "Search took too long: ${searchTime}ms")
        
        // Test filtering performance
        val filterTime = measureTimeMillis {
            runBlocking {
                subscriptionRepository.getActiveSubscriptions().first()
            }
        }
        
        assertTrue(filterTime < 100, "Filter took too long: ${filterTime}ms")
    }

    @Test
    fun databaseUpdatePerformance_efficientBulkOperations() = runBlocking {
        // Insert initial data
        val subscriptions = generateLargeSubscriptionDataset(200)
        subscriptions.forEach { subscription ->
            subscriptionRepository.addSubscription(subscription)
        }

        // Measure bulk update performance
        val updateTime = measureTimeMillis {
            subscriptions.forEach { subscription ->
                val updated = subscription.copy(
                    cost = Money(subscription.cost.amount.add(BigDecimal("1.00")), subscription.cost.currency),
                    updatedAt = LocalDateTime.now()
                )
                subscriptionRepository.updateSubscription(updated)
            }
        }
        
        // Bulk updates should be efficient (less than 2 seconds for 200 items)
        assertTrue(updateTime < 2000, "Bulk update took too long: ${updateTime}ms")
    }

    @Test
    fun uiPerformanceWithLargeDataset_maintainsResponsiveness() {
        // Create large dataset in database
        runBlocking {
            val subscriptions = generateLargeSubscriptionDataset(100)
            subscriptions.forEach { subscription ->
                subscriptionRepository.addSubscription(subscription)
            }
        }

        // Navigate to subscriptions list
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_subscriptions))
            .performClick()

        // Measure time to load and display list
        val loadTime = measureTimeMillis {
            composeTestRule.waitForIdle()
            
            // Verify list is displayed
            composeTestRule
                .onNodeWithText("Test Subscription 1")
                .assertIsDisplayed()
        }

        // UI should load quickly (less than 2 seconds)
        assertTrue(loadTime < 2000, "UI load took too long: ${loadTime}ms")

        // Test scrolling performance
        val scrollTime = measureTimeMillis {
            repeat(10) {
                composeTestRule
                    .onRoot()
                    .performTouchInput {
                        swipeUp()
                    }
                composeTestRule.waitForIdle()
            }
        }

        // Scrolling should be smooth (less than 1 second for 10 swipes)
        assertTrue(scrollTime < 1000, "Scrolling took too long: ${scrollTime}ms")
    }

    @Test
    fun searchPerformance_respondsQuicklyToUserInput() {
        // Create dataset with searchable content
        runBlocking {
            val subscriptions = generateSearchableSubscriptionDataset(300)
            subscriptions.forEach { subscription ->
                subscriptionRepository.addSubscription(subscription)
            }
        }

        // Navigate to subscriptions
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_subscriptions))
            .performClick()

        composeTestRule.waitForIdle()

        // Measure search performance
        val searchTime = measureTimeMillis {
            // Open search
            composeTestRule
                .onNodeWithContentDescription("Search subscriptions")
                .performClick()

            // Type search query
            composeTestRule
                .onNodeWithContentDescription("Search subscriptions")
                .performTextInput("Netflix")

            composeTestRule.waitForIdle()

            // Verify search results appear
            composeTestRule
                .onNodeWithText("Netflix Premium")
                .assertIsDisplayed()
        }

        // Search should be responsive (less than 500ms)
        assertTrue(searchTime < 500, "Search took too long: ${searchTime}ms")
    }

    @Test
    fun analyticsCalculationPerformance_handlesComplexCalculations() {
        // Create dataset with various billing cycles and costs
        runBlocking {
            val subscriptions = generateAnalyticsTestDataset(150)
            subscriptions.forEach { subscription ->
                subscriptionRepository.addSubscription(subscription)
            }
        }

        // Navigate to analytics
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_analytics))
            .performClick()

        // Measure analytics calculation time
        val calculationTime = measureTimeMillis {
            composeTestRule.waitForIdle()

            // Verify analytics are displayed
            composeTestRule
                .onNodeWithText("Spending Analytics")
                .assertIsDisplayed()

            // Switch between different views to trigger recalculations
            composeTestRule
                .onNodeWithText("Yearly")
                .performClick()

            composeTestRule.waitForIdle()

            composeTestRule
                .onNodeWithText("Monthly")
                .performClick()

            composeTestRule.waitForIdle()
        }

        // Analytics calculations should be fast (less than 1 second)
        assertTrue(calculationTime < 1000, "Analytics calculation took too long: ${calculationTime}ms")
    }

    @Test
    fun memoryUsageOptimization_efficientMemoryManagement() {
        // Get initial memory usage
        val runtime = Runtime.getRuntime()
        val initialMemory = runtime.totalMemory() - runtime.freeMemory()

        // Create and load large dataset
        runBlocking {
            val subscriptions = generateLargeSubscriptionDataset(500)
            subscriptions.forEach { subscription ->
                subscriptionRepository.addSubscription(subscription)
            }
        }

        // Navigate through different screens to load data
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_subscriptions))
            .performClick()

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_analytics))
            .performClick()

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_dashboard))
            .performClick()

        composeTestRule.waitForIdle()

        // Force garbage collection
        System.gc()
        Thread.sleep(100)

        // Check memory usage after operations
        val finalMemory = runtime.totalMemory() - runtime.freeMemory()
        val memoryIncrease = finalMemory - initialMemory

        // Memory increase should be reasonable (less than 50MB for large dataset)
        val maxMemoryIncrease = 50 * 1024 * 1024 // 50MB in bytes
        assertTrue(
            memoryIncrease < maxMemoryIncrease,
            "Memory usage increased too much: ${memoryIncrease / (1024 * 1024)}MB"
        )
    }

    @Test
    fun databaseConnectionPooling_efficientConnectionManagement() = runBlocking {
        // Test concurrent database operations
        val concurrentOperations = 20
        val operationTimes = mutableListOf<Long>()

        repeat(concurrentOperations) { index ->
            val operationTime = measureTimeMillis {
                val subscription = createTestSubscription("Concurrent Test $index", BigDecimal("${index}.99"))
                subscriptionRepository.addSubscription(subscription)
                
                // Immediately query the subscription
                subscriptionRepository.getSubscriptionById(subscription.id).first()
            }
            operationTimes.add(operationTime)
        }

        // Average operation time should be reasonable
        val averageTime = operationTimes.average()
        assertTrue(averageTime < 100, "Average operation time too high: ${averageTime}ms")

        // No single operation should take too long
        val maxTime = operationTimes.maxOrNull() ?: 0
        assertTrue(maxTime < 500, "Maximum operation time too high: ${maxTime}ms")
    }

    @Test
    fun lazyLoadingPerformance_optimizesDataLoading() {
        // Create large dataset
        runBlocking {
            val subscriptions = generateLargeSubscriptionDataset(200)
            subscriptions.forEach { subscription ->
                subscriptionRepository.addSubscription(subscription)
            }
        }

        // Measure initial load time (should only load visible items)
        val initialLoadTime = measureTimeMillis {
            composeTestRule
                .onNodeWithContentDescription(context.getString(R.string.nav_subscriptions))
                .performClick()

            composeTestRule.waitForIdle()

            // Verify first item is displayed
            composeTestRule
                .onNodeWithText("Test Subscription 1")
                .assertIsDisplayed()
        }

        // Initial load should be fast due to lazy loading
        assertTrue(initialLoadTime < 1000, "Initial load took too long: ${initialLoadTime}ms")

        // Test pagination/lazy loading during scroll
        val scrollLoadTime = measureTimeMillis {
            repeat(20) {
                composeTestRule
                    .onRoot()
                    .performTouchInput {
                        swipeUp()
                    }
                composeTestRule.waitForIdle()
            }
        }

        // Scrolling with lazy loading should be smooth
        assertTrue(scrollLoadTime < 2000, "Scroll loading took too long: ${scrollLoadTime}ms")
    }

    @Test
    fun cachePerformance_improvesRepeatAccess() = runBlocking {
        // Create test data
        val subscriptions = generateLargeSubscriptionDataset(100)
        subscriptions.forEach { subscription ->
            subscriptionRepository.addSubscription(subscription)
        }

        // First access (cold cache)
        val firstAccessTime = measureTimeMillis {
            subscriptionRepository.getAllSubscriptions().first()
        }

        // Second access (warm cache)
        val secondAccessTime = measureTimeMillis {
            subscriptionRepository.getAllSubscriptions().first()
        }

        // Third access (hot cache)
        val thirdAccessTime = measureTimeMillis {
            subscriptionRepository.getAllSubscriptions().first()
        }

        // Subsequent accesses should be faster due to caching
        assertTrue(
            secondAccessTime <= firstAccessTime,
            "Second access should be faster or equal: first=${firstAccessTime}ms, second=${secondAccessTime}ms"
        )
        
        assertTrue(
            thirdAccessTime <= secondAccessTime,
            "Third access should be faster or equal: second=${secondAccessTime}ms, third=${thirdAccessTime}ms"
        )
    }

    @Test
    fun backgroundTaskPerformance_efficientWorkManagerOperations() {
        // This test would measure performance of background tasks like notifications
        // For now, we'll test that background operations don't block the UI
        
        runBlocking {
            // Create subscriptions that would trigger notifications
            val subscriptions = generateNotificationTestDataset(50)
            subscriptions.forEach { subscription ->
                subscriptionRepository.addSubscription(subscription)
            }
        }

        // Navigate to dashboard while background tasks might be running
        val navigationTime = measureTimeMillis {
            composeTestRule
                .onNodeWithContentDescription(context.getString(R.string.nav_dashboard))
                .performClick()

            composeTestRule.waitForIdle()

            // Verify dashboard loads despite background tasks
            composeTestRule
                .onNodeWithText("Welcome back!")
                .assertIsDisplayed()
        }

        // UI should remain responsive even with background tasks
        assertTrue(navigationTime < 1000, "Navigation blocked by background tasks: ${navigationTime}ms")
    }

    /**
     * Helper function to generate large subscription dataset for testing
     */
    private fun generateLargeSubscriptionDataset(count: Int): List<Subscription> {
        val services = listOf("Netflix", "Spotify", "Adobe", "Microsoft", "Google", "Apple", "Amazon", "Dropbox")
        val billingCycles = BillingCycle.values()
        val categories = listOf(
            Category("entertainment", "Entertainment", "#E91E63", "movie"),
            Category("productivity", "Productivity", "#FF5722", "work"),
            Category("music", "Music", "#4CAF50", "music"),
            Category("storage", "Storage", "#2196F3", "cloud")
        )

        return (1..count).map { index ->
            val service = services[index % services.size]
            val billingCycle = billingCycles[index % billingCycles.size]
            val category = categories[index % categories.size]
            val cost = BigDecimal("${(index % 50) + 5}.99")

            createTestSubscription(
                name = "$service $index",
                cost = cost,
                billingCycle = billingCycle,
                category = category
            )
        }
    }

    /**
     * Helper function to generate searchable subscription dataset
     */
    private fun generateSearchableSubscriptionDataset(count: Int): List<Subscription> {
        val searchableServices = listOf(
            "Netflix Premium", "Netflix Basic", "Spotify Premium", "Spotify Family",
            "Adobe Creative Cloud", "Adobe Photoshop", "Microsoft 365", "Microsoft Teams",
            "Google Drive", "Google Workspace", "Apple Music", "Apple iCloud",
            "Amazon Prime", "Amazon Music", "Dropbox Plus", "Dropbox Business"
        )

        return (1..count).map { index ->
            val service = searchableServices[index % searchableServices.size]
            val cost = BigDecimal("${(index % 30) + 5}.99")

            createTestSubscription(
                name = "$service ${if (index > searchableServices.size) index else ""}".trim(),
                cost = cost
            )
        }
    }

    /**
     * Helper function to generate analytics test dataset with varied billing cycles
     */
    private fun generateAnalyticsTestDataset(count: Int): List<Subscription> {
        return (1..count).map { index ->
            val billingCycle = when (index % 4) {
                0 -> BillingCycle.MONTHLY
                1 -> BillingCycle.YEARLY
                2 -> BillingCycle.WEEKLY
                else -> BillingCycle.MONTHLY
            }
            
            val cost = when (billingCycle) {
                BillingCycle.WEEKLY -> BigDecimal("${(index % 10) + 2}.99")
                BillingCycle.MONTHLY -> BigDecimal("${(index % 50) + 5}.99")
                BillingCycle.YEARLY -> BigDecimal("${(index % 200) + 50}.99")
            }

            createTestSubscription(
                name = "Analytics Test $index",
                cost = cost,
                billingCycle = billingCycle
            )
        }
    }

    /**
     * Helper function to generate notification test dataset
     */
    private fun generateNotificationTestDataset(count: Int): List<Subscription> {
        return (1..count).map { index ->
            val renewalDate = LocalDate.now().plusDays((index % 7) + 1) // Renewals in next 7 days
            val isTrialPeriod = index % 5 == 0 // Every 5th subscription is a trial
            val trialEndDate = if (isTrialPeriod) LocalDate.now().plusDays((index % 3) + 1) else null

            createTestSubscription(
                name = "Notification Test $index",
                cost = BigDecimal("${(index % 30) + 5}.99"),
                renewalDate = renewalDate
            ).copy(
                isTrialPeriod = isTrialPeriod,
                trialEndDate = trialEndDate
            )
        }
    }

    /**
     * Helper function to create test subscription
     */
    private fun createTestSubscription(
        name: String,
        cost: BigDecimal,
        billingCycle: BillingCycle = BillingCycle.MONTHLY,
        category: Category = Category("test", "Test", "#2196F3", "test"),
        renewalDate: LocalDate = LocalDate.now().plusDays(30)
    ): Subscription {
        return Subscription(
            id = UUID.randomUUID().toString(),
            name = name,
            description = "Performance test subscription",
            cost = Money(cost, Currency.getInstance("USD")),
            billingCycle = billingCycle,
            nextRenewalDate = renewalDate,
            category = category,
            isActive = true,
            isTrialPeriod = false,
            trialEndDate = null,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
    }
}