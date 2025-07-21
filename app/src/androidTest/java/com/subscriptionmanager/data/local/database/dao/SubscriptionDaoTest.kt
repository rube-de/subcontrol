package com.subscriptionmanager.data.local.database.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.subscriptionmanager.data.local.database.AppDatabase
import com.subscriptionmanager.data.local.database.entity.SubscriptionEntity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.LocalDateTime

@RunWith(AndroidJUnit4::class)
class SubscriptionDaoTest {
    
    private lateinit var database: AppDatabase
    private lateinit var subscriptionDao: SubscriptionDao
    
    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        
        subscriptionDao = database.subscriptionDao()
    }
    
    @After
    fun teardown() {
        database.close()
    }
    
    @Test
    fun insertAndGetSubscription() = runTest {
        // Given
        val subscription = createTestSubscription()
        
        // When
        subscriptionDao.insertSubscription(subscription)
        
        // Then
        subscriptionDao.getSubscriptionById(subscription.id).test {
            val result = awaitItem()
            assertNotNull(result)
            assertEquals(subscription.id, result!!.id)
            assertEquals(subscription.name, result.name)
            assertEquals(subscription.costAmount, result.costAmount)
            assertEquals(subscription.costCurrency, result.costCurrency)
        }
    }
    
    @Test
    fun updateSubscription() = runTest {
        // Given
        val subscription = createTestSubscription()
        subscriptionDao.insertSubscription(subscription)
        
        // When
        val updatedSubscription = subscription.copy(
            name = "Updated Netflix",
            costAmount = "15.99",
            updatedAt = LocalDateTime.now()
        )
        subscriptionDao.updateSubscription(updatedSubscription)
        
        // Then
        subscriptionDao.getSubscriptionById(subscription.id).test {
            val result = awaitItem()
            assertNotNull(result)
            assertEquals("Updated Netflix", result!!.name)
            assertEquals("15.99", result.costAmount)
        }
    }
    
    @Test
    fun deleteSubscription() = runTest {
        // Given
        val subscription = createTestSubscription()
        subscriptionDao.insertSubscription(subscription)
        
        // When
        subscriptionDao.deleteSubscriptionById(subscription.id)
        
        // Then
        subscriptionDao.getSubscriptionById(subscription.id).test {
            val result = awaitItem()
            assertNull(result)
        }
    }
    
    @Test
    fun getAllSubscriptions() = runTest {
        // Given
        val subscriptions = listOf(
            createTestSubscription(id = "1", name = "Netflix"),
            createTestSubscription(id = "2", name = "Spotify"),
            createTestSubscription(id = "3", name = "YouTube Premium")
        )
        subscriptionDao.insertSubscriptions(subscriptions)
        
        // When & Then
        subscriptionDao.getAllSubscriptions().test {
            val result = awaitItem()
            assertEquals(3, result.size)
            assertTrue(result.any { it.name == "Netflix" })
            assertTrue(result.any { it.name == "Spotify" })
            assertTrue(result.any { it.name == "YouTube Premium" })
        }
    }
    
    @Test
    fun getActiveSubscriptions() = runTest {
        // Given
        val activeSubscription = createTestSubscription(id = "1", name = "Netflix", isActive = true)
        val inactiveSubscription = createTestSubscription(id = "2", name = "Spotify", isActive = false)
        subscriptionDao.insertSubscriptions(listOf(activeSubscription, inactiveSubscription))
        
        // When & Then
        subscriptionDao.getActiveSubscriptions().test {
            val result = awaitItem()
            assertEquals(1, result.size)
            assertEquals("Netflix", result.first().name)
            assertTrue(result.first().isActive)
        }
    }
    
    @Test
    fun getSubscriptionsByCategory() = runTest {
        // Given
        val entertainmentSub = createTestSubscription(id = "1", name = "Netflix", categoryId = "entertainment")
        val productivitySub = createTestSubscription(id = "2", name = "Notion", categoryId = "productivity")
        subscriptionDao.insertSubscriptions(listOf(entertainmentSub, productivitySub))
        
        // When & Then
        subscriptionDao.getSubscriptionsByCategory("entertainment").test {
            val result = awaitItem()
            assertEquals(1, result.size)
            assertEquals("Netflix", result.first().name)
            assertEquals("entertainment", result.first().categoryId)
        }
    }
    
    @Test
    fun getUpcomingRenewals() = runTest {
        // Given
        val today = LocalDate.now()
        val tomorrow = today.plusDays(1)
        val nextWeek = today.plusDays(7)
        val nextMonth = today.plusMonths(1)
        
        val subscriptions = listOf(
            createTestSubscription(id = "1", name = "Netflix", nextRenewalDate = tomorrow),
            createTestSubscription(id = "2", name = "Spotify", nextRenewalDate = nextWeek),
            createTestSubscription(id = "3", name = "YouTube", nextRenewalDate = nextMonth)
        )
        subscriptionDao.insertSubscriptions(subscriptions)
        
        // When & Then - Get renewals in next 10 days
        val startDate = today
        val endDate = today.plusDays(10)
        
        subscriptionDao.getUpcomingRenewals(startDate, endDate).test {
            val result = awaitItem()
            assertEquals(2, result.size) // Netflix and Spotify should be included
            assertTrue(result.any { it.name == "Netflix" })
            assertTrue(result.any { it.name == "Spotify" })
        }
    }
    
    @Test
    fun searchSubscriptions() = runTest {
        // Given
        val subscriptions = listOf(
            createTestSubscription(id = "1", name = "Netflix", description = "Streaming service"),
            createTestSubscription(id = "2", name = "Spotify", description = "Music streaming"),
            createTestSubscription(id = "3", name = "YouTube Premium", description = "Video platform")
        )
        subscriptionDao.insertSubscriptions(subscriptions)
        
        // When & Then
        subscriptionDao.searchSubscriptions("stream").test {
            val result = awaitItem()
            assertEquals(2, result.size) // Netflix and Spotify should match
            assertTrue(result.any { it.name == "Netflix" })
            assertTrue(result.any { it.name == "Spotify" })
        }
    }
    
    @Test
    fun getActiveSubscriptionCount() = runTest {
        // Given
        val subscriptions = listOf(
            createTestSubscription(id = "1", name = "Netflix", isActive = true),
            createTestSubscription(id = "2", name = "Spotify", isActive = true),
            createTestSubscription(id = "3", name = "YouTube", isActive = false)
        )
        subscriptionDao.insertSubscriptions(subscriptions)
        
        // When & Then
        subscriptionDao.getActiveSubscriptionCount().test {
            val result = awaitItem()
            assertEquals(2, result)
        }
    }
    
    @Test
    fun getTotalMonthlyCostByCurrency() = runTest {
        // Given
        val subscriptions = listOf(
            createTestSubscription(id = "1", costAmount = "10.00", costCurrency = "USD", billingCycle = "MONTHLY"),
            createTestSubscription(id = "2", costAmount = "5.00", costCurrency = "USD", billingCycle = "MONTHLY"),
            createTestSubscription(id = "3", costAmount = "120.00", costCurrency = "USD", billingCycle = "YEARLY") // 10/month
        )
        subscriptionDao.insertSubscriptions(subscriptions)
        
        // When & Then
        subscriptionDao.getTotalMonthlyCostByCurrency("USD").test {
            val result = awaitItem()
            assertNotNull(result)
            assertEquals(25.0, result!!, 0.01) // 10 + 5 + 10 = 25
        }
    }
    
    @Test
    fun updateSubscriptionActiveStatus() = runTest {
        // Given
        val subscription = createTestSubscription(isActive = true)
        subscriptionDao.insertSubscription(subscription)
        
        // When
        val updatedAt = LocalDateTime.now()
        subscriptionDao.updateSubscriptionActiveStatus(subscription.id, false, updatedAt)
        
        // Then
        subscriptionDao.getSubscriptionById(subscription.id).test {
            val result = awaitItem()
            assertNotNull(result)
            assertEquals(false, result!!.isActive)
        }
    }
    
    private fun createTestSubscription(
        id: String = "test-id",
        name: String = "Test Subscription",
        description: String? = "Test description",
        costAmount: String = "9.99",
        costCurrency: String = "USD",
        billingCycle: String = "MONTHLY",
        nextRenewalDate: LocalDate = LocalDate.now().plusDays(30),
        categoryId: String = "entertainment",
        isActive: Boolean = true,
        isTrialPeriod: Boolean = false,
        trialEndDate: LocalDate? = null,
        createdAt: LocalDateTime = LocalDateTime.now(),
        updatedAt: LocalDateTime = LocalDateTime.now()
    ): SubscriptionEntity {
        return SubscriptionEntity(
            id = id,
            name = name,
            description = description,
            costAmount = costAmount,
            costCurrency = costCurrency,
            billingCycle = billingCycle,
            nextRenewalDate = nextRenewalDate,
            categoryId = categoryId,
            isActive = isActive,
            isTrialPeriod = isTrialPeriod,
            trialEndDate = trialEndDate,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}