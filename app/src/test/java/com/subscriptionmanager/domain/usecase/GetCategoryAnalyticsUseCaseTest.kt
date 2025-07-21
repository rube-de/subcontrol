package com.subscriptionmanager.domain.usecase

import com.subscriptionmanager.domain.model.BillingCycle
import com.subscriptionmanager.domain.model.Category
import com.subscriptionmanager.domain.model.Money
import com.subscriptionmanager.domain.model.Subscription
import com.subscriptionmanager.domain.repository.SubscriptionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.whenever
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.util.Currency

class GetCategoryAnalyticsUseCaseTest {

    @Mock
    private lateinit var subscriptionRepository: SubscriptionRepository
    private lateinit var getCategoryAnalyticsUseCase: GetCategoryAnalyticsUseCase
    private val usdCurrency = Currency.getInstance("USD")
    private val entertainmentCategory = Category.DEFAULT_CATEGORIES.first { it.id == "entertainment" }
    private val productivityCategory = Category.DEFAULT_CATEGORIES.first { it.id == "productivity" }

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        getCategoryAnalyticsUseCase = GetCategoryAnalyticsUseCase(subscriptionRepository)
    }

    @Test
    fun `when getting category analytics, should return correct category breakdown`() = runTest {
        // Given
        val subscriptions = listOf(
            createSubscription(
                name = "Netflix",
                cost = Money.usd(15.99),
                category = entertainmentCategory,
                isActive = true
            ),
            createSubscription(
                name = "Spotify",
                cost = Money.usd(9.99),
                category = entertainmentCategory,
                isActive = true
            ),
            createSubscription(
                name = "Office 365",
                cost = Money.usd(12.99),
                category = productivityCategory,
                isActive = true
            )
        )
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(subscriptions))

        // When
        val result = getCategoryAnalyticsUseCase(usdCurrency).first()

        // Then
        assertEquals(25.98, result.categoryBreakdown[entertainmentCategory]!!.toDouble(), 0.01)
        assertEquals(12.99, result.categoryBreakdown[productivityCategory]!!.toDouble(), 0.01)
        assertEquals(2, result.activeCategoriesCount)
    }

    @Test
    fun `when getting category analytics, should exclude inactive subscriptions`() = runTest {
        // Given
        val subscriptions = listOf(
            createSubscription(
                name = "Netflix",
                cost = Money.usd(15.99),
                category = entertainmentCategory,
                isActive = true
            ),
            createSubscription(
                name = "Cancelled Service",
                cost = Money.usd(19.99),
                category = entertainmentCategory,
                isActive = false
            )
        )
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(subscriptions))

        // When
        val result = getCategoryAnalyticsUseCase(usdCurrency).first()

        // Then
        assertEquals(15.99, result.categoryBreakdown[entertainmentCategory]!!.toDouble(), 0.01)
        assertEquals(1, result.activeCategoriesCount)
    }

    @Test
    fun `when getting category analytics, should calculate monthly and yearly spending correctly`() = runTest {
        // Given
        val subscriptions = listOf(
            createSubscription(
                name = "Monthly Service",
                cost = Money.usd(10.0),
                billingCycle = BillingCycle.MONTHLY,
                category = entertainmentCategory,
                isActive = true
            ),
            createSubscription(
                name = "Yearly Service",
                cost = Money.usd(120.0),
                billingCycle = BillingCycle.YEARLY,
                category = entertainmentCategory,
                isActive = true
            )
        )
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(subscriptions))

        // When
        val result = getCategoryAnalyticsUseCase(usdCurrency).first()

        // Then
        val expectedMonthly = 10.0 + (120.0 / 12) // Monthly + Yearly converted to monthly
        val expectedYearly = (10.0 * 12) + 120.0 // Monthly converted to yearly + Yearly
        
        assertEquals(expectedMonthly, result.categoryMonthlySpending[entertainmentCategory]!!.toDouble(), 0.01)
        assertEquals(expectedYearly, result.categoryYearlySpending[entertainmentCategory]!!.toDouble(), 0.01)
    }

    @Test
    fun `when getting category analytics, should return trends for 12 months`() = runTest {
        // Given
        val currentDate = LocalDateTime.now()
        val subscriptions = listOf(
            createSubscription(
                name = "Netflix",
                cost = Money.usd(15.99),
                category = entertainmentCategory,
                isActive = true,
                createdAt = currentDate.minusMonths(6)
            )
        )
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(subscriptions))

        // When
        val result = getCategoryAnalyticsUseCase(usdCurrency).first()

        // Then
        val trends = result.categoryTrends[entertainmentCategory]!!
        assertEquals(12, trends.size)
        
        // Check that recent months have spending
        val recentTrend = trends.find { it.month == YearMonth.now() }
        assertNotNull(recentTrend)
        assertTrue(recentTrend!!.spending.toDouble() > 0)
        assertEquals(1, recentTrend.subscriptionCount)
        
        // Check that months before subscription creation have zero spending
        val oldTrend = trends.find { it.month == YearMonth.now().minusMonths(7) }
        assertNotNull(oldTrend)
        assertEquals(0.0, oldTrend!!.spending.toDouble(), 0.01)
        assertEquals(0, oldTrend.subscriptionCount)
    }

    @Test
    fun `when getting category specific analytics, should return correct data`() = runTest {
        // Given
        val subscriptions = listOf(
            createSubscription(
                name = "Netflix",
                cost = Money.usd(15.99),
                category = entertainmentCategory,
                isActive = true
            ),
            createSubscription(
                name = "Spotify",
                cost = Money.usd(9.99),
                category = entertainmentCategory,
                isActive = true
            )
        )
        whenever(subscriptionRepository.getSubscriptionsByCategory("entertainment")).thenReturn(flowOf(subscriptions))

        // When
        val result = getCategoryAnalyticsUseCase.getCategorySpecificAnalytics("entertainment", usdCurrency).first()

        // Then
        assertEquals(entertainmentCategory, result.category)
        assertEquals(25.98, result.totalMonthlySpending.toDouble(), 0.01)
        assertEquals(25.98 * 12, result.totalYearlySpending.toDouble(), 0.01)
        assertEquals(2, result.subscriptionCount)
        assertEquals(12.99, result.averageSubscriptionCost.toDouble(), 0.01) // (15.99 + 9.99) / 2
        assertEquals(12, result.monthlyHistory.size)
    }

    @Test
    fun `when getting category specific analytics with no subscriptions, should return zero values`() = runTest {
        // Given
        whenever(subscriptionRepository.getSubscriptionsByCategory("entertainment")).thenReturn(flowOf(emptyList()))

        // When
        val result = getCategoryAnalyticsUseCase.getCategorySpecificAnalytics("entertainment", usdCurrency).first()

        // Then
        assertNull(result.category)
        assertEquals(0.0, result.totalMonthlySpending.toDouble(), 0.01)
        assertEquals(0.0, result.totalYearlySpending.toDouble(), 0.01)
        assertEquals(0, result.subscriptionCount)
        assertEquals(0.0, result.averageSubscriptionCost.toDouble(), 0.01)
    }

    @Test
    fun `when getting category analytics, should filter by currency`() = runTest {
        // Given
        val eurCurrency = Currency.getInstance("EUR")
        val subscriptions = listOf(
            createSubscription(
                name = "Netflix USD",
                cost = Money.usd(15.99),
                category = entertainmentCategory,
                isActive = true
            ),
            createSubscription(
                name = "Netflix EUR",
                cost = Money.eur(13.99),
                category = entertainmentCategory,
                isActive = true
            )
        )
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(subscriptions))

        // When
        val usdResult = getCategoryAnalyticsUseCase(usdCurrency).first()
        val eurResult = getCategoryAnalyticsUseCase(eurCurrency).first()

        // Then
        assertEquals(15.99, usdResult.categoryBreakdown[entertainmentCategory]!!.toDouble(), 0.01)
        assertEquals(13.99, eurResult.categoryBreakdown[entertainmentCategory]!!.toDouble(), 0.01)
    }

    @Test
    fun `when no subscriptions exist, should return empty analytics`() = runTest {
        // Given
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(emptyList()))

        // When
        val result = getCategoryAnalyticsUseCase(usdCurrency).first()

        // Then
        assertTrue(result.categoryBreakdown.isEmpty())
        assertTrue(result.categoryMonthlySpending.isEmpty())
        assertTrue(result.categoryYearlySpending.isEmpty())
        assertTrue(result.categoryTrends.isEmpty())
        assertEquals(0, result.activeCategoriesCount)
        assertEquals(usdCurrency, result.currency)
    }

    @Test
    fun `when getting category analytics with mixed billing cycles, should calculate correctly`() = runTest {
        // Given
        val subscriptions = listOf(
            createSubscription(
                name = "Daily Service",
                cost = Money.usd(1.0),
                billingCycle = BillingCycle.DAILY,
                category = entertainmentCategory,
                isActive = true
            ),
            createSubscription(
                name = "Weekly Service",
                cost = Money.usd(5.0),
                billingCycle = BillingCycle.WEEKLY,
                category = entertainmentCategory,
                isActive = true
            )
        )
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(subscriptions))

        // When
        val result = getCategoryAnalyticsUseCase(usdCurrency).first()

        // Then
        val expectedMonthly = (1.0 * 30.0) + (5.0 * 4.33) // Daily + Weekly converted to monthly
        assertEquals(expectedMonthly, result.categoryMonthlySpending[entertainmentCategory]!!.toDouble(), 1.0)
        
        val expectedYearly = expectedMonthly * 12
        assertEquals(expectedYearly, result.categoryYearlySpending[entertainmentCategory]!!.toDouble(), 10.0)
    }

    private fun createSubscription(
        id: String = "test-id",
        name: String = "Test Subscription",
        cost: Money = Money.usd(9.99),
        billingCycle: BillingCycle = BillingCycle.MONTHLY,
        category: Category = Category.getOtherCategory(),
        isActive: Boolean = true,
        createdAt: LocalDateTime = LocalDateTime.now(),
        updatedAt: LocalDateTime = LocalDateTime.now()
    ): Subscription {
        return Subscription(
            id = id,
            name = name,
            cost = cost,
            billingCycle = billingCycle,
            nextRenewalDate = LocalDate.now().plusMonths(1),
            category = category,
            isActive = isActive,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}