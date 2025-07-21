package com.subscriptionmanager.testutil

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.subscriptionmanager.data.local.database.AppDatabase
import com.subscriptionmanager.data.local.database.dao.CategoryDao
import com.subscriptionmanager.data.local.database.dao.SubscriptionDao
import com.subscriptionmanager.data.local.database.entity.CategoryEntity
import com.subscriptionmanager.data.local.database.entity.SubscriptionEntity
import kotlinx.coroutines.runBlocking
import java.io.IOException

/**
 * Utilities for database testing with Room in-memory database
 */
object DatabaseTestUtils {

    /**
     * Creates an in-memory Room database for testing
     */
    fun createInMemoryDatabase(): AppDatabase {
        return Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()
    }

    /**
     * Closes the database and releases resources
     */
    @Throws(IOException::class)
    fun closeDatabase(database: AppDatabase) {
        database.close()
    }

    /**
     * Populates the database with test categories
     */
    suspend fun populateTestCategories(categoryDao: CategoryDao) {
        val testCategories = listOf(
            CategoryEntityBuilder()
                .id("entertainment")
                .name("Entertainment")
                .colorHex("#E91E63")
                .icon("play_circle")
                .build(),
            CategoryEntityBuilder()
                .id("productivity")
                .name("Productivity")
                .colorHex("#2196F3")
                .icon("work")
                .build(),
            CategoryEntityBuilder()
                .id("health_fitness")
                .name("Health & Fitness")
                .colorHex("#4CAF50")
                .icon("fitness_center")
                .build(),
            CategoryEntityBuilder()
                .id("education")
                .name("Education")
                .colorHex("#FF9800")
                .icon("school")
                .build()
        )
        
        categoryDao.insertCategories(testCategories)
    }

    /**
     * Populates the database with test subscriptions
     */
    suspend fun populateTestSubscriptions(subscriptionDao: SubscriptionDao) {
        val testSubscriptions = listOf(
            SubscriptionEntityBuilder()
                .id("netflix-test")
                .name("Netflix")
                .description("Streaming service")
                .costAmount("15.99")
                .costCurrency("USD")
                .billingCycle("MONTHLY")
                .categoryId("entertainment")
                .build(),
            SubscriptionEntityBuilder()
                .id("spotify-test")
                .name("Spotify Premium")
                .description("Music streaming")
                .costAmount("9.99")
                .costCurrency("USD")
                .billingCycle("MONTHLY")
                .categoryId("entertainment")
                .build(),
            SubscriptionEntityBuilder()
                .id("office365-test")
                .name("Microsoft Office 365")
                .description("Productivity suite")
                .costAmount("99.99")
                .costCurrency("USD")
                .billingCycle("YEARLY")
                .categoryId("productivity")
                .build()
        )
        
        subscriptionDao.insertSubscriptions(testSubscriptions)
    }

    /**
     * Populates the database with both test categories and subscriptions
     */
    suspend fun populateTestData(database: AppDatabase) {
        populateTestCategories(database.categoryDao())
        populateTestSubscriptions(database.subscriptionDao())
    }

    /**
     * Clears all data from the database
     */
    suspend fun clearAllData(database: AppDatabase) {
        database.subscriptionDao().deleteAllSubscriptions()
        database.categoryDao().deleteAllCategories()
    }

    /**
     * Creates a database with test data pre-populated
     */
    fun createPopulatedTestDatabase(): AppDatabase {
        val database = createInMemoryDatabase()
        runBlocking {
            populateTestData(database)
        }
        return database
    }

    /**
     * Asserts that two SubscriptionEntity objects are equal (ignoring timestamps)
     */
    fun assertSubscriptionEntitiesEqual(
        expected: SubscriptionEntity,
        actual: SubscriptionEntity,
        ignoreTimestamps: Boolean = true
    ) {
        assert(expected.id == actual.id) { "IDs don't match: expected ${expected.id}, actual ${actual.id}" }
        assert(expected.name == actual.name) { "Names don't match: expected ${expected.name}, actual ${actual.name}" }
        assert(expected.description == actual.description) { "Descriptions don't match" }
        assert(expected.costAmount == actual.costAmount) { "Cost amounts don't match" }
        assert(expected.costCurrency == actual.costCurrency) { "Cost currencies don't match" }
        assert(expected.billingCycle == actual.billingCycle) { "Billing cycles don't match" }
        assert(expected.nextRenewalDate == actual.nextRenewalDate) { "Renewal dates don't match" }
        assert(expected.categoryId == actual.categoryId) { "Category IDs don't match" }
        assert(expected.isActive == actual.isActive) { "Active status don't match" }
        assert(expected.isTrialPeriod == actual.isTrialPeriod) { "Trial status don't match" }
        assert(expected.trialEndDate == actual.trialEndDate) { "Trial end dates don't match" }
        
        if (!ignoreTimestamps) {
            assert(expected.createdAt == actual.createdAt) { "Created timestamps don't match" }
            assert(expected.updatedAt == actual.updatedAt) { "Updated timestamps don't match" }
        }
    }

    /**
     * Asserts that two CategoryEntity objects are equal
     */
    fun assertCategoryEntitiesEqual(expected: CategoryEntity, actual: CategoryEntity) {
        assert(expected.id == actual.id) { "IDs don't match: expected ${expected.id}, actual ${actual.id}" }
        assert(expected.name == actual.name) { "Names don't match: expected ${expected.name}, actual ${actual.name}" }
        assert(expected.colorHex == actual.colorHex) { "Colors don't match: expected ${expected.colorHex}, actual ${actual.colorHex}" }
        assert(expected.icon == actual.icon) { "Icons don't match: expected ${expected.icon}, actual ${actual.icon}" }
    }

    /**
     * Creates test subscription entities with different billing cycles for testing calculations
     */
    fun createSubscriptionEntitiesForCalculationTests(): List<SubscriptionEntity> {
        return listOf(
            SubscriptionEntityBuilder()
                .name("Daily Subscription")
                .costAmount("1.00")
                .billingCycle("DAILY")
                .build(),
            SubscriptionEntityBuilder()
                .name("Weekly Subscription")
                .costAmount("7.00")
                .billingCycle("WEEKLY")
                .build(),
            SubscriptionEntityBuilder()
                .name("Monthly Subscription")
                .costAmount("10.00")
                .billingCycle("MONTHLY")
                .build(),
            SubscriptionEntityBuilder()
                .name("Yearly Subscription")
                .costAmount("120.00")
                .billingCycle("YEARLY")
                .build()
        )
    }

    /**
     * Creates test subscription entities for analytics testing
     */
    fun createSubscriptionEntitiesForAnalytics(): List<SubscriptionEntity> {
        return listOf(
            SubscriptionEntityBuilder()
                .name("Netflix")
                .costAmount("15.99")
                .billingCycle("MONTHLY")
                .categoryId("entertainment")
                .build(),
            SubscriptionEntityBuilder()
                .name("Spotify")
                .costAmount("9.99")
                .billingCycle("MONTHLY")
                .categoryId("entertainment")
                .build(),
            SubscriptionEntityBuilder()
                .name("Office 365")
                .costAmount("99.99")
                .billingCycle("YEARLY")
                .categoryId("productivity")
                .build(),
            SubscriptionEntityBuilder()
                .name("Fitness App")
                .costAmount("4.99")
                .billingCycle("WEEKLY")
                .categoryId("health_fitness")
                .build()
        )
    }
}