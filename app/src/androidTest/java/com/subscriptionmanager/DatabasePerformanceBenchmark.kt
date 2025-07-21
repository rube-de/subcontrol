package com.subscriptionmanager

import androidx.benchmark.junit4.BenchmarkRule
import androidx.benchmark.junit4.measureRepeated
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.subscriptionmanager.data.local.database.AppDatabase
import com.subscriptionmanager.data.local.database.entity.SubscriptionEntity
import com.subscriptionmanager.domain.model.BillingCycle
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

/**
 * Dedicated database performance benchmarks
 * Requirements: 8.6 - Performance testing and optimization
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class DatabasePerformanceBenchmark {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val benchmarkRule = BenchmarkRule()

    @Inject
    lateinit var database: AppDatabase

    @Before
    fun setup() {
        hiltRule.inject()
        
        runBlocking {
            database.clearAllTables()
        }
    }

    @Test
    fun benchmarkSingleInsert() {
        benchmarkRule.measureRepeated {
            runBlocking {
                val subscription = createTestSubscriptionEntity("Benchmark Test ${System.nanoTime()}")
                database.subscriptionDao().insertSubscription(subscription)
            }
        }
    }

    @Test
    fun benchmarkBulkInsert() {
        val subscriptions = (1..100).map { index ->
            createTestSubscriptionEntity("Bulk Test $index")
        }

        benchmarkRule.measureRepeated {
            runBlocking {
                database.subscriptionDao().insertSubscriptions(subscriptions)
                // Clean up for next iteration
                database.clearAllTables()
            }
        }
    }

    @Test
    fun benchmarkQueryAll() {
        // Setup: Insert test data
        runBlocking {
            val subscriptions = (1..1000).map { index ->
                createTestSubscriptionEntity("Query Test $index")
            }
            database.subscriptionDao().insertSubscriptions(subscriptions)
        }

        benchmarkRule.measureRepeated {
            runBlocking {
                database.subscriptionDao().getAllSubscriptions().first()
            }
        }
    }

    @Test
    fun benchmarkQueryWithFilter() {
        // Setup: Insert test data with mix of active/inactive
        runBlocking {
            val subscriptions = (1..1000).map { index ->
                createTestSubscriptionEntity("Filter Test $index").copy(
                    isActive = index % 2 == 0
                )
            }
            database.subscriptionDao().insertSubscriptions(subscriptions)
        }

        benchmarkRule.measureRepeated {
            runBlocking {
                database.subscriptionDao().getActiveSubscriptions().first()
            }
        }
    }

    @Test
    fun benchmarkSearchQuery() {
        // Setup: Insert searchable data
        runBlocking {
            val services = listOf("Netflix", "Spotify", "Adobe", "Microsoft", "Google")
            val subscriptions = (1..1000).map { index ->
                val service = services[index % services.size]
                createTestSubscriptionEntity("$service Premium $index")
            }
            database.subscriptionDao().insertSubscriptions(subscriptions)
        }

        benchmarkRule.measureRepeated {
            runBlocking {
                database.subscriptionDao().searchSubscriptions("Netflix").first()
            }
        }
    }

    @Test
    fun benchmarkComplexQuery() {
        // Setup: Insert complex data
        runBlocking {
            val subscriptions = (1..1000).map { index ->
                createTestSubscriptionEntity("Complex Test $index").copy(
                    isActive = index % 3 != 0,
                    isTrialPeriod = index % 5 == 0,
                    nextRenewalDate = LocalDate.now().plusDays((index % 30) + 1),
                    cost = BigDecimal("${(index % 100) + 5}.99")
                )
            }
            database.subscriptionDao().insertSubscriptions(subscriptions)
        }

        benchmarkRule.measureRepeated {
            runBlocking {
                // Complex query: active subscriptions with renewals in next 7 days
                database.subscriptionDao().getUpcomingRenewals(
                    startDate = LocalDate.now(),
                    endDate = LocalDate.now().plusDays(7)
                ).first()
            }
        }
    }

    @Test
    fun benchmarkUpdate() {
        // Setup: Insert data to update
        val subscriptions = (1..100).map { index ->
            createTestSubscriptionEntity("Update Test $index")
        }
        
        runBlocking {
            database.subscriptionDao().insertSubscriptions(subscriptions)
        }

        benchmarkRule.measureRepeated {
            runBlocking {
                val toUpdate = subscriptions.first().copy(
                    cost = BigDecimal("99.99"),
                    updatedAt = LocalDateTime.now()
                )
                database.subscriptionDao().updateSubscription(toUpdate)
            }
        }
    }

    @Test
    fun benchmarkDelete() {
        benchmarkRule.measureRepeated {
            runBlocking {
                // Setup for each iteration
                val subscription = createTestSubscriptionEntity("Delete Test ${System.nanoTime()}")
                val id = database.subscriptionDao().insertSubscription(subscription)
                
                // Benchmark the delete operation
                database.subscriptionDao().deleteSubscription(id)
            }
        }
    }

    @Test
    fun benchmarkAggregateQueries() {
        // Setup: Insert data for aggregation
        runBlocking {
            val subscriptions = (1..1000).map { index ->
                createTestSubscriptionEntity("Aggregate Test $index").copy(
                    cost = BigDecimal("${(index % 50) + 5}.99"),
                    billingCycle = if (index % 2 == 0) "MONTHLY" else "YEARLY",
                    isActive = index % 4 != 0
                )
            }
            database.subscriptionDao().insertSubscriptions(subscriptions)
        }

        benchmarkRule.measureRepeated {
            runBlocking {
                // Benchmark aggregate calculations
                database.subscriptionDao().getTotalMonthlyCost().first()
            }
        }
    }

    @Test
    fun benchmarkConcurrentAccess() {
        benchmarkRule.measureRepeated {
            runBlocking {
                // Simulate concurrent read/write operations
                val subscription1 = createTestSubscriptionEntity("Concurrent 1")
                val subscription2 = createTestSubscriptionEntity("Concurrent 2")
                
                // Concurrent operations
                database.subscriptionDao().insertSubscription(subscription1)
                database.subscriptionDao().getAllSubscriptions().first()
                database.subscriptionDao().insertSubscription(subscription2)
                database.subscriptionDao().getActiveSubscriptions().first()
                
                // Cleanup
                database.clearAllTables()
            }
        }
    }

    @Test
    fun benchmarkDatabaseTransaction() {
        val subscriptions = (1..50).map { index ->
            createTestSubscriptionEntity("Transaction Test $index")
        }

        benchmarkRule.measureRepeated {
            runBlocking {
                database.runInTransaction {
                    subscriptions.forEach { subscription ->
                        database.subscriptionDao().insertSubscription(subscription)
                    }
                }
                
                // Cleanup
                database.clearAllTables()
            }
        }
    }

    @Test
    fun benchmarkIndexedQuery() {
        // Setup: Insert data that will benefit from indexing
        runBlocking {
            val subscriptions = (1..1000).map { index ->
                createTestSubscriptionEntity("Index Test $index").copy(
                    nextRenewalDate = LocalDate.now().plusDays(index % 365),
                    categoryId = "category_${index % 10}"
                )
            }
            database.subscriptionDao().insertSubscriptions(subscriptions)
        }

        benchmarkRule.measureRepeated {
            runBlocking {
                // Query that should benefit from indexing
                database.subscriptionDao().getSubscriptionsByCategory("category_1").first()
            }
        }
    }

    @Test
    fun benchmarkMemoryUsageDuringQueries() {
        // Setup large dataset
        runBlocking {
            val subscriptions = (1..2000).map { index ->
                createTestSubscriptionEntity("Memory Test $index").copy(
                    description = "This is a longer description for subscription $index to test memory usage with larger text fields. ".repeat(5)
                )
            }
            database.subscriptionDao().insertSubscriptions(subscriptions)
        }

        benchmarkRule.measureRepeated {
            runBlocking {
                // Query that loads large amounts of data
                val results = database.subscriptionDao().getAllSubscriptions().first()
                
                // Force processing of results to measure memory impact
                results.forEach { subscription ->
                    subscription.name.length + subscription.description.length
                }
            }
        }
    }

    /**
     * Helper function to create test subscription entity
     */
    private fun createTestSubscriptionEntity(name: String): SubscriptionEntity {
        return SubscriptionEntity(
            id = UUID.randomUUID().toString(),
            name = name,
            description = "Benchmark test subscription",
            cost = BigDecimal("9.99"),
            currency = "USD",
            billingCycle = BillingCycle.MONTHLY.name,
            nextRenewalDate = LocalDate.now().plusDays(30),
            categoryId = "test",
            isActive = true,
            isTrialPeriod = false,
            trialEndDate = null,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
    }
}