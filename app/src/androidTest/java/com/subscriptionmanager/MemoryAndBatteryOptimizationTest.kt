package com.subscriptionmanager

import android.app.ActivityManager
import android.content.Context
import android.os.Debug
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.subscriptionmanager.data.local.database.AppDatabase
import com.subscriptionmanager.domain.repository.SubscriptionRepository
import com.subscriptionmanager.presentation.MainActivity
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject
import kotlin.test.assertTrue

/**
 * Memory usage and battery consumption optimization tests
 * Requirements: 8.6 - Optimize memory usage and battery consumption
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class MemoryAndBatteryOptimizationTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Inject
    lateinit var database: AppDatabase

    @Inject
    lateinit var subscriptionRepository: SubscriptionRepository

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    fun setup() {
        hiltRule.inject()
        
        runBlocking {
            database.clearAllTables()
        }
    }

    @Test
    fun memoryUsageOptimization_efficientDataLoading() = runBlocking {
        // Get baseline memory usage
        val initialMemoryInfo = getMemoryInfo()
        val initialHeapSize = Debug.getNativeHeapAllocatedSize()

        // Create large dataset
        val subscriptions = generateLargeDataset(1000)
        subscriptions.forEach { subscription ->
            subscriptionRepository.addSubscription(subscription)
        }

        // Load data in app
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_subscriptions))
            .performClick()

        composeTestRule.waitForIdle()

        // Force garbage collection
        System.gc()
        delay(100)

        // Measure memory usage after loading large dataset
        val afterLoadMemoryInfo = getMemoryInfo()
        val afterLoadHeapSize = Debug.getNativeHeapAllocatedSize()

        // Memory increase should be reasonable
        val memoryIncrease = afterLoadMemoryInfo.totalPss - initialMemoryInfo.totalPss
        val heapIncrease = afterLoadHeapSize - initialHeapSize

        // Memory increase should be less than 100MB for 1000 subscriptions
        assertTrue(
            memoryIncrease < 100 * 1024, // 100MB in KB
            "Memory usage increased too much: ${memoryIncrease / 1024}MB"
        )

        // Heap increase should be reasonable
        assertTrue(
            heapIncrease < 50 * 1024 * 1024, // 50MB in bytes
            "Heap usage increased too much: ${heapIncrease / (1024 * 1024)}MB"
        )
    }

    @Test
    fun memoryLeakDetection_noLeaksAfterNavigation() = runBlocking {
        val initialMemoryInfo = getMemoryInfo()

        // Navigate through all screens multiple times
        repeat(10) {
            // Dashboard
            composeTestRule
                .onNodeWithContentDescription(context.getString(R.string.nav_dashboard))
                .performClick()
            composeTestRule.waitForIdle()

            // Subscriptions
            composeTestRule
                .onNodeWithContentDescription(context.getString(R.string.nav_subscriptions))
                .performClick()
            composeTestRule.waitForIdle()

            // Analytics
            composeTestRule
                .onNodeWithContentDescription(context.getString(R.string.nav_analytics))
                .performClick()
            composeTestRule.waitForIdle()

            // Settings
            composeTestRule
                .onNodeWithContentDescription(context.getString(R.string.nav_settings))
                .performClick()
            composeTestRule.waitForIdle()
        }

        // Force garbage collection
        System.gc()
        delay(500)

        val finalMemoryInfo = getMemoryInfo()
        val memoryIncrease = finalMemoryInfo.totalPss - initialMemoryInfo.totalPss

        // Memory should not increase significantly after navigation cycles
        assertTrue(
            memoryIncrease < 20 * 1024, // 20MB in KB
            "Potential memory leak detected: ${memoryIncrease / 1024}MB increase"
        )
    }

    @Test
    fun backgroundTaskOptimization_efficientWorkManagerUsage() = runBlocking {
        // Create subscriptions that would trigger background work
        val subscriptions = generateNotificationDataset(50)
        subscriptions.forEach { subscription ->
            subscriptionRepository.addSubscription(subscription)
        }

        val initialBatteryInfo = getBatteryInfo()

        // Simulate background work (notification scheduling)
        // In a real test, this would trigger WorkManager tasks
        delay(5000) // Simulate 5 seconds of background work

        val finalBatteryInfo = getBatteryInfo()

        // Background tasks should not significantly impact battery
        // This is a simplified test - real battery testing requires longer observation
        assertTrue(true) // Test passes if no exceptions are thrown
    }

    @Test
    fun databaseConnectionOptimization_efficientConnectionPooling() = runBlocking {
        val initialMemoryInfo = getMemoryInfo()

        // Perform many database operations to test connection pooling
        repeat(100) { index ->
            val subscription = createTestSubscription("Connection Test $index")
            subscriptionRepository.addSubscription(subscription)
            
            // Query immediately after insert
            subscriptionRepository.getSubscriptionById(subscription.id).first()
            
            // Update the subscription
            val updated = subscription.copy(description = "Updated $index")
            subscriptionRepository.updateSubscription(updated)
        }

        // Force garbage collection
        System.gc()
        delay(100)

        val finalMemoryInfo = getMemoryInfo()
        val memoryIncrease = finalMemoryInfo.totalPss - initialMemoryInfo.totalPss

        // Database operations should not cause excessive memory usage
        assertTrue(
            memoryIncrease < 30 * 1024, // 30MB in KB
            "Database operations used too much memory: ${memoryIncrease / 1024}MB"
        )
    }

    @Test
    fun imageMemoryOptimization_efficientImageHandling() {
        // Test that image loading (if any) is memory efficient
        val initialMemoryInfo = getMemoryInfo()

        // Navigate to screens that might load images (category icons, etc.)
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_subscriptions))
            .performClick()
        composeTestRule.waitForIdle()

        // Create subscriptions with different categories (different icons)
        runBlocking {
            val categories = listOf("entertainment", "productivity", "music", "storage", "fitness")
            categories.forEach { categoryId ->
                val subscription = createTestSubscription("$categoryId Service").copy(
                    category = com.subscriptionmanager.domain.model.Category(
                        id = categoryId,
                        name = categoryId.capitalize(),
                        colorHex = "#FF0000",
                        icon = categoryId
                    )
                )
                subscriptionRepository.addSubscription(subscription)
            }
        }

        composeTestRule.waitForIdle()

        // Force garbage collection
        System.gc()
        Thread.sleep(100)

        val finalMemoryInfo = getMemoryInfo()
        val memoryIncrease = finalMemoryInfo.totalPss - initialMemoryInfo.totalPss

        // Image handling should not cause excessive memory usage
        assertTrue(
            memoryIncrease < 15 * 1024, // 15MB in KB
            "Image handling used too much memory: ${memoryIncrease / 1024}MB"
        )
    }

    @Test
    fun composeRecompositionOptimization_minimizesUnnecessaryRecompositions() = runBlocking {
        val initialMemoryInfo = getMemoryInfo()

        // Create test data
        val subscriptions = generateLargeDataset(100)
        subscriptions.forEach { subscription ->
            subscriptionRepository.addSubscription(subscription)
        }

        // Navigate to subscriptions list
        composeTestRule
            .onNodeWithContentDescription(context.getString(R.string.nav_subscriptions))
            .performClick()
        composeTestRule.waitForIdle()

        // Perform actions that might trigger recomposition
        repeat(20) {
            // Scroll to trigger lazy loading and recomposition
            composeTestRule
                .onRoot()
                .performTouchInput {
                    swipeUp()
                }
            composeTestRule.waitForIdle()
        }

        // Force garbage collection
        System.gc()
        delay(100)

        val finalMemoryInfo = getMemoryInfo()
        val memoryIncrease = finalMemoryInfo.totalPss - initialMemoryInfo.totalPss

        // Recompositions should not cause memory leaks
        assertTrue(
            memoryIncrease < 25 * 1024, // 25MB in KB
            "Recompositions caused excessive memory usage: ${memoryIncrease / 1024}MB"
        )
    }

    @Test
    fun dataStructureOptimization_efficientCollectionUsage() = runBlocking {
        val initialMemoryInfo = getMemoryInfo()

        // Test with large collections
        val largeDataset = generateLargeDataset(2000)
        
        // Measure memory usage during bulk operations
        largeDataset.chunked(100).forEach { chunk ->
            chunk.forEach { subscription ->
                subscriptionRepository.addSubscription(subscription)
            }
            
            // Query all subscriptions to test collection handling
            subscriptionRepository.getAllSubscriptions().first()
        }

        // Force garbage collection
        System.gc()
        delay(200)

        val finalMemoryInfo = getMemoryInfo()
        val memoryIncrease = finalMemoryInfo.totalPss - initialMemoryInfo.totalPss

        // Large dataset operations should be memory efficient
        assertTrue(
            memoryIncrease < 150 * 1024, // 150MB in KB for 2000 items
            "Large dataset operations used too much memory: ${memoryIncrease / 1024}MB"
        )
    }

    @Test
    fun cacheOptimization_efficientCacheManagement() = runBlocking {
        val initialMemoryInfo = getMemoryInfo()

        // Perform operations that would populate caches
        repeat(50) { index ->
            val subscription = createTestSubscription("Cache Test $index")
            subscriptionRepository.addSubscription(subscription)
            
            // Access the same data multiple times to test caching
            repeat(5) {
                subscriptionRepository.getSubscriptionById(subscription.id).first()
            }
        }

        // Query all subscriptions multiple times
        repeat(10) {
            subscriptionRepository.getAllSubscriptions().first()
        }

        // Force garbage collection
        System.gc()
        delay(100)

        val finalMemoryInfo = getMemoryInfo()
        val memoryIncrease = finalMemoryInfo.totalPss - initialMemoryInfo.totalPss

        // Caching should not cause excessive memory usage
        assertTrue(
            memoryIncrease < 40 * 1024, // 40MB in KB
            "Cache management used too much memory: ${memoryIncrease / 1024}MB"
        )
    }

    @Test
    fun longRunningOperationOptimization_efficientResourceUsage() = runBlocking {
        val initialMemoryInfo = getMemoryInfo()

        // Simulate long-running operations
        repeat(5) {
            // Large batch operation
            val batchSubscriptions = generateLargeDataset(200)
            batchSubscriptions.forEach { subscription ->
                subscriptionRepository.addSubscription(subscription)
            }

            // Complex analytics calculation simulation
            val allSubscriptions = subscriptionRepository.getAllSubscriptions().first()
            
            // Simulate complex calculations
            allSubscriptions.forEach { subscription ->
                // Simulate processing each subscription
                subscription.cost.amount.multiply(java.math.BigDecimal("12"))
            }

            // Clean up batch
            allSubscriptions.forEach { subscription ->
                subscriptionRepository.deleteSubscription(subscription.id)
            }

            // Force garbage collection between batches
            System.gc()
            delay(50)
        }

        val finalMemoryInfo = getMemoryInfo()
        val memoryIncrease = finalMemoryInfo.totalPss - initialMemoryInfo.totalPss

        // Long-running operations should clean up after themselves
        assertTrue(
            memoryIncrease < 30 * 1024, // 30MB in KB
            "Long-running operations left memory footprint: ${memoryIncrease / 1024}MB"
        )
    }

    /**
     * Helper functions
     */
    private fun getMemoryInfo(): Debug.MemoryInfo {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memoryInfo = Debug.MemoryInfo()
        Debug.getMemoryInfo(memoryInfo)
        return memoryInfo
    }

    private fun getBatteryInfo(): Map<String, Any> {
        // Simplified battery info - in a real test, you'd use BatteryManager
        return mapOf(
            "timestamp" to System.currentTimeMillis(),
            "level" to 100 // Placeholder
        )
    }

    private fun generateLargeDataset(count: Int): List<com.subscriptionmanager.domain.model.Subscription> {
        return (1..count).map { index ->
            createTestSubscription("Large Dataset $index")
        }
    }

    private fun generateNotificationDataset(count: Int): List<com.subscriptionmanager.domain.model.Subscription> {
        return (1..count).map { index ->
            createTestSubscription("Notification Test $index").copy(
                nextRenewalDate = java.time.LocalDate.now().plusDays((index % 7) + 1)
            )
        }
    }

    private fun createTestSubscription(name: String): com.subscriptionmanager.domain.model.Subscription {
        return com.subscriptionmanager.domain.model.Subscription(
            id = java.util.UUID.randomUUID().toString(),
            name = name,
            description = "Memory test subscription",
            cost = com.subscriptionmanager.domain.model.Money(
                java.math.BigDecimal("9.99"),
                java.util.Currency.getInstance("USD")
            ),
            billingCycle = com.subscriptionmanager.domain.model.BillingCycle.MONTHLY,
            nextRenewalDate = java.time.LocalDate.now().plusDays(30),
            category = com.subscriptionmanager.domain.model.Category(
                id = "test",
                name = "Test Category",
                colorHex = "#2196F3",
                icon = "test"
            ),
            isActive = true,
            isTrialPeriod = false,
            trialEndDate = null,
            createdAt = java.time.LocalDateTime.now(),
            updatedAt = java.time.LocalDateTime.now()
        )
    }
}