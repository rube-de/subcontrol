package com.subscriptionmanager.data.local.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.subscriptionmanager.data.local.database.entity.CategoryEntity
import com.subscriptionmanager.data.local.database.entity.SubscriptionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.Job
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Currency

/**
 * Integration tests for AppDatabase and type converters
 */
@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {
    
    private lateinit var database: AppDatabase
    
    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java
        ).build()
    }
    
    @After
    fun tearDown() {
        database.close()
    }
    
    @Test
    fun testDatabaseCreation() {
        // Verify database is created successfully
        assertNotNull(database)
        assertNotNull(database.subscriptionDao())
        assertNotNull(database.categoryDao())
    }
    
    @Test
    fun testTypeConverters_LocalDate() = runTest {
        // Given
        val testDate = LocalDate.of(2024, 12, 25)
        val category = CategoryEntity(
            id = "test-category",
            name = "Test Category",
            colorHex = "#FF0000",
            icon = "test_icon"
        )
        val subscription = SubscriptionEntity(
            id = "test-subscription",
            name = "Test Subscription",
            description = "Test Description",
            costAmount = "9.99",
            costCurrency = "USD",
            billingCycle = "MONTHLY",
            nextRenewalDate = testDate,
            categoryId = category.id,
            isActive = true,
            isTrialPeriod = false,
            trialEndDate = null,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        
        // When
        database.categoryDao().insertCategory(category)
        database.subscriptionDao().insertSubscription(subscription)
        val retrievedSubscription = database.subscriptionDao().getSubscriptionByIdSync(subscription.id)
        
        // Then
        assertNotNull(retrievedSubscription)
        assertEquals(testDate, retrievedSubscription?.nextRenewalDate)
    }
    
    @Test
    fun testTypeConverters_LocalDateTime() = runTest {
        // Given
        val testDateTime = LocalDateTime.of(2024, 12, 25, 14, 30, 0)
        val category = CategoryEntity(
            id = "test-category",
            name = "Test Category",
            colorHex = "#FF0000",
            icon = "test_icon"
        )
        val subscription = SubscriptionEntity(
            id = "test-subscription",
            name = "Test Subscription",
            description = "Test Description",
            costAmount = "9.99",
            costCurrency = "USD",
            billingCycle = "MONTHLY",
            nextRenewalDate = LocalDate.now(),
            categoryId = category.id,
            isActive = true,
            isTrialPeriod = false,
            trialEndDate = null,
            createdAt = testDateTime,
            updatedAt = testDateTime
        )
        
        // When
        database.categoryDao().insertCategory(category)
        database.subscriptionDao().insertSubscription(subscription)
        val retrievedSubscription = database.subscriptionDao().getSubscriptionByIdSync(subscription.id)
        
        // Then
        assertNotNull(retrievedSubscription)
        assertEquals(testDateTime, retrievedSubscription?.createdAt)
        assertEquals(testDateTime, retrievedSubscription?.updatedAt)
    }
    
    @Test
    fun testTypeConverters_NullableLocalDate() = runTest {
        // Given
        val category = CategoryEntity(
            id = "test-category",
            name = "Test Category",
            colorHex = "#FF0000",
            icon = "test_icon"
        )
        val subscription = SubscriptionEntity(
            id = "test-subscription",
            name = "Test Subscription",
            description = "Test Description",
            costAmount = "9.99",
            costCurrency = "USD",
            billingCycle = "MONTHLY",
            nextRenewalDate = LocalDate.now(),
            categoryId = category.id,
            isActive = true,
            isTrialPeriod = false,
            trialEndDate = null, // Testing null LocalDate
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        
        // When
        database.categoryDao().insertCategory(category)
        database.subscriptionDao().insertSubscription(subscription)
        val retrievedSubscription = database.subscriptionDao().getSubscriptionByIdSync(subscription.id)
        
        // Then
        assertNotNull(retrievedSubscription)
        assertNull(retrievedSubscription?.trialEndDate)
    }
    
    @Test
    fun testDatabaseOperations_InsertAndRetrieve() = runTest {
        // Given
        val category = CategoryEntity(
            id = "test-category",
            name = "Netflix",
            colorHex = "#E50914",
            icon = "netflix"
        )
        val subscription = SubscriptionEntity(
            id = "test-subscription",
            name = "Netflix Premium",
            description = "Streaming service",
            costAmount = "15.99",
            costCurrency = "USD",
            billingCycle = "MONTHLY",
            nextRenewalDate = LocalDate.of(2024, 1, 15),
            categoryId = category.id,
            isActive = true,
            isTrialPeriod = false,
            trialEndDate = null,
            createdAt = LocalDateTime.of(2024, 1, 1, 10, 0),
            updatedAt = LocalDateTime.of(2024, 1, 1, 10, 0)
        )
        
        // When
        database.categoryDao().insertCategory(category)
        database.subscriptionDao().insertSubscription(subscription)
        
        val retrievedCategory = database.categoryDao().getCategoryByIdSync(category.id)
        val retrievedSubscription = database.subscriptionDao().getSubscriptionByIdSync(subscription.id)
        
        // Then
        assertNotNull(retrievedCategory)
        assertNotNull(retrievedSubscription)
        assertEquals(category.name, retrievedCategory?.name)
        assertEquals(subscription.name, retrievedSubscription?.name)
        assertEquals(subscription.costAmount, retrievedSubscription?.costAmount)
        assertEquals(subscription.costCurrency, retrievedSubscription?.costCurrency)
    }
    
    @Test
    fun testDatabaseOperations_Update() = runTest {
        // Given
        val category = CategoryEntity(
            id = "test-category",
            name = "Entertainment",
            colorHex = "#FF0000",
            icon = "entertainment"
        )
        val originalSubscription = SubscriptionEntity(
            id = "test-subscription",
            name = "Original Name",
            description = "Original Description",
            costAmount = "9.99",
            costCurrency = "USD",
            billingCycle = "MONTHLY",
            nextRenewalDate = LocalDate.of(2024, 1, 15),
            categoryId = category.id,
            isActive = true,
            isTrialPeriod = false,
            trialEndDate = null,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        
        // When
        database.categoryDao().insertCategory(category)
        database.subscriptionDao().insertSubscription(originalSubscription)
        
        val updatedSubscription = originalSubscription.copy(
            name = "Updated Name",
            costAmount = "12.99",
            updatedAt = LocalDateTime.now().plusHours(1)
        )
        database.subscriptionDao().updateSubscription(updatedSubscription)
        
        val retrievedSubscription = database.subscriptionDao().getSubscriptionByIdSync(originalSubscription.id)
        
        // Then
        assertNotNull(retrievedSubscription)
        assertEquals("Updated Name", retrievedSubscription?.name)
        assertEquals("12.99", retrievedSubscription?.costAmount)
        assertNotEquals(originalSubscription.updatedAt, retrievedSubscription?.updatedAt)
    }
    
    @Test
    fun testDatabaseOperations_Delete() = runTest {
        // Given
        val category = CategoryEntity(
            id = "test-category",
            name = "Test Category",
            colorHex = "#FF0000",
            icon = "test"
        )
        val subscription = SubscriptionEntity(
            id = "test-subscription",
            name = "Test Subscription",
            description = "Test Description",
            costAmount = "9.99",
            costCurrency = "USD",
            billingCycle = "MONTHLY",
            nextRenewalDate = LocalDate.now(),
            categoryId = category.id,
            isActive = true,
            isTrialPeriod = false,
            trialEndDate = null,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        
        // When
        database.categoryDao().insertCategory(category)
        database.subscriptionDao().insertSubscription(subscription)
        
        // Verify insertion
        val insertedSubscription = database.subscriptionDao().getSubscriptionByIdSync(subscription.id)
        assertNotNull(insertedSubscription)
        
        // Delete and verify
        database.subscriptionDao().deleteSubscription(subscription)
        val deletedSubscription = database.subscriptionDao().getSubscriptionByIdSync(subscription.id)
        
        // Then
        assertNull(deletedSubscription)
    }
    
    @Test
    fun testTypeConverters_EdgeCases() = runTest {
        // Test edge cases for type converters
        val category = CategoryEntity(
            id = "edge-test-category",
            name = "Edge Test Category",
            colorHex = "#000000",
            icon = "edge_test"
        )
        
        // Test with edge case dates
        val subscription = SubscriptionEntity(
            id = "edge-test-subscription",
            name = "Edge Test Subscription",
            description = null, // Test null description
            costAmount = "0.01", // Test minimal cost
            costCurrency = "JPY", // Test different currency
            billingCycle = "YEARLY",
            nextRenewalDate = LocalDate.of(2099, 12, 31), // Far future date
            categoryId = category.id,
            isActive = true,
            isTrialPeriod = true,
            trialEndDate = LocalDate.of(1970, 1, 1), // Unix epoch
            createdAt = LocalDateTime.of(2000, 2, 29, 23, 59, 59), // Leap year edge case
            updatedAt = LocalDateTime.of(2024, 1, 1, 0, 0, 0) // Start of year
        )
        
        // When
        database.categoryDao().insertCategory(category)
        database.subscriptionDao().insertSubscription(subscription)
        val retrieved = database.subscriptionDao().getSubscriptionByIdSync(subscription.id)
        
        // Then
        assertNotNull(retrieved)
        assertEquals(subscription.nextRenewalDate, retrieved?.nextRenewalDate)
        assertEquals(subscription.trialEndDate, retrieved?.trialEndDate)
        assertEquals(subscription.createdAt, retrieved?.createdAt)
        assertEquals(subscription.updatedAt, retrieved?.updatedAt)
        assertEquals(subscription.costCurrency, retrieved?.costCurrency)
        assertNull(retrieved?.description)
    }
    
    @Test
    fun testDatabaseOperations_BulkInsert() = runTest {
        // Test bulk operations for performance
        val categories = (1..10).map { index ->
            CategoryEntity(
                id = "bulk-category-$index",
                name = "Bulk Category $index",
                colorHex = "#${String.format("%06X", index * 100000)}",
                icon = "bulk_icon_$index"
            )
        }
        
        val subscriptions = (1..50).map { index ->
            SubscriptionEntity(
                id = "bulk-subscription-$index",
                name = "Bulk Subscription $index",
                description = "Bulk Description $index",
                costAmount = "${(index * 2.99)}",
                costCurrency = if (index % 2 == 0) "USD" else "EUR",
                billingCycle = if (index % 3 == 0) "YEARLY" else "MONTHLY",
                nextRenewalDate = LocalDate.now().plusDays(index.toLong()),
                categoryId = "bulk-category-${(index % 10) + 1}",
                isActive = index % 4 != 0, // Some inactive subscriptions
                isTrialPeriod = index % 5 == 0, // Some trial subscriptions
                trialEndDate = if (index % 5 == 0) LocalDate.now().plusDays(7) else null,
                createdAt = LocalDateTime.now().minusDays(index.toLong()),
                updatedAt = LocalDateTime.now()
            )
        }
        
        // When
        database.categoryDao().insertCategories(categories)
        database.subscriptionDao().insertSubscriptions(subscriptions)
        
        // Then
        val retrievedCategories = database.categoryDao().getAllCategories()
        val retrievedSubscriptions = database.subscriptionDao().getAllSubscriptions()
        
        // Verify counts (using Flow.first() to get the current value)
        val cats = retrievedCategories.first()
        assertTrue("Should have at least 10 categories", cats.size >= 10)
        
        val subs = retrievedSubscriptions.first()
        assertTrue("Should have at least 50 subscriptions", subs.size >= 50)
    }
    
    @Test
    fun testDatabaseOperations_ComplexQueries() = runTest {
        // Setup test data
        val category1 = CategoryEntity("cat1", "Entertainment", "#FF0000", "entertainment")
        val category2 = CategoryEntity("cat2", "Productivity", "#00FF00", "productivity")
        
        val now = LocalDateTime.now()
        val today = LocalDate.now()
        
        val subscriptions = listOf(
            SubscriptionEntity("sub1", "Netflix", "Streaming", "15.99", "USD", "MONTHLY", 
                today.plusDays(5), "cat1", true, false, null, now, now),
            SubscriptionEntity("sub2", "Spotify", "Music", "9.99", "USD", "MONTHLY", 
                today.plusDays(10), "cat1", true, true, today.plusDays(3), now, now),
            SubscriptionEntity("sub3", "Office 365", "Productivity", "99.99", "USD", "YEARLY", 
                today.plusDays(30), "cat2", true, false, null, now, now),
            SubscriptionEntity("sub4", "Cancelled Service", "Old service", "5.99", "USD", "MONTHLY", 
                today.minusDays(5), "cat1", false, false, null, now, now)
        )
        
        // When
        database.categoryDao().insertCategories(listOf(category1, category2))
        database.subscriptionDao().insertSubscriptions(subscriptions)
        
        // Then - Test complex queries
        val activeSubscriptions = database.subscriptionDao().getActiveSubscriptions().first()
        assertEquals(3, activeSubscriptions.size)
        
        val trialSubscriptions = database.subscriptionDao().getTrialSubscriptions().first()
        assertEquals(1, trialSubscriptions.size)
        assertEquals("Spotify", trialSubscriptions.first().name)
        
        val upcomingRenewals = database.subscriptionDao().getUpcomingRenewals(today, today.plusDays(15)).first()
        assertEquals(2, upcomingRenewals.size) // Netflix and Spotify
        
        val entertainmentSubs = database.subscriptionDao().getSubscriptionsByCategory("cat1").first()
        assertEquals(3, entertainmentSubs.size) // Netflix, Spotify, Cancelled Service
    }
    
    @Test
    fun testDatabaseOperations_ConcurrentAccess() = runTest {
        // Test concurrent database operations
        val category = CategoryEntity("concurrent-cat", "Concurrent Category", "#FFFFFF", "concurrent")
        database.categoryDao().insertCategory(category)
        
        // Launch multiple coroutines to test concurrent access
        val jobs = (1..20).map { index ->
            launch {
                val subscription = SubscriptionEntity(
                    id = "concurrent-sub-$index",
                    name = "Concurrent Sub $index",
                    description = "Concurrent test",
                    costAmount = "$index.99",
                    costCurrency = "USD",
                    billingCycle = "MONTHLY",
                    nextRenewalDate = LocalDate.now().plusDays(index.toLong()),
                    categoryId = category.id,
                    isActive = true,
                    isTrialPeriod = false,
                    trialEndDate = null,
                    createdAt = LocalDateTime.now(),
                    updatedAt = LocalDateTime.now()
                )
                database.subscriptionDao().insertSubscription(subscription)
            }
        }
        
        // Wait for all operations to complete
        jobs.forEach { it.join() }
        
        // Verify all subscriptions were inserted
        val allSubscriptions = database.subscriptionDao().getAllSubscriptions().first()
        val concurrentSubs = allSubscriptions.filter { it.id.startsWith("concurrent-sub-") }
        assertEquals(20, concurrentSubs.size)
    }
    
    @Test
    fun testDatabaseOperations_TransactionRollback() = runTest {
        // Test transaction behavior
        val category = CategoryEntity("transaction-cat", "Transaction Category", "#CCCCCC", "transaction")
        database.categoryDao().insertCategory(category)
        
        val initialCount = database.subscriptionDao().getAllSubscriptions().first().size
        
        try {
            database.runInTransaction {
                runBlocking {
                    // Insert a valid subscription
                    val validSub = SubscriptionEntity(
                        id = "valid-sub",
                        name = "Valid Subscription",
                        description = "Valid",
                        costAmount = "9.99",
                        costCurrency = "USD",
                        billingCycle = "MONTHLY",
                        nextRenewalDate = LocalDate.now(),
                        categoryId = category.id,
                        isActive = true,
                        isTrialPeriod = false,
                        trialEndDate = null,
                        createdAt = LocalDateTime.now(),
                        updatedAt = LocalDateTime.now()
                    )
                    database.subscriptionDao().insertSubscription(validSub)
                    
                    // Simulate an error that should rollback the transaction
                    throw RuntimeException("Simulated transaction error")
                }
            }
        } catch (e: RuntimeException) {
            // Expected exception
        }
        
        // Verify transaction was rolled back
        val finalCount = database.subscriptionDao().getAllSubscriptions().first().size
        assertEquals(initialCount, finalCount)
    }
}