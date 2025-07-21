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

class GetSpendingAnalyticsUseCaseTest {

    @Mock
    private lateinit var subscriptionRepository: SubscriptionRepository
    private lateinit var getSpendingAnalyticsUseCase: GetSpendingAnalyticsUseCase
    private val usdCurrency = Currency.getInstance("USD")
    private val eurCurrency = Currency.getInstance("EUR")

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        getSpendingAnalyticsUseCase = GetSpendingAnalyticsUseCase(subscriptionRepository)
    }

    @Test
    fun `when getting spending analytics, should return correct current month spending`() = runTest {
        // Given
        val currentDate = LocalDateTime.now()
        val subscriptions = listOf(
            createSubscription(
                name = "Netflix",
                cost = Money.usd(15.99),
                billingCycle = BillingCycle.MONTHLY,
                isActive = true,
                createdAt = currentDate.minusMonths(1)
            ),
            createSubscription(
                name = "Spotify",
                cost = Money.usd(9.99),
                billingCycle = BillingCycle.MONTHLY,
                isActive = true,
                createdAt = currentDate.minusMonths(2)
            )
        )
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(subscriptions))

        // When
        val result = getSpendingAnalyticsUseCase(usdCurrency).first()

        // Then
        assertEquals(25.98, result.currentMonthSpending.toDouble(), 0.01)
        assertEquals(usdCurrency, result.currency)
    }

    @Test
    fun `when getting spending analytics, should return correct yearly spending`() = runTest {
        // Given
        val currentDate = LocalDateTime.now()
        val subscriptions = listOf(
            createSubscription(
                name = "Netflix",
                cost = Money.usd(15.99),
                billingCycle = BillingCycle.MONTHLY,
                isActive = true,
                createdAt = currentDate.minusMonths(6)
            ),
            createSubscription(
                name = "Adobe",
                cost = Money.usd(239.88),
                billingCycle = BillingCycle.YEARLY,
                isActive = true,
                createdAt = currentDate.minusMonths(3)
            )
        )
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(subscriptions))

        // When
        val result = getSpendingAnalyticsUseCase(usdCurrency).first()

        // Then
        val expectedYearly = (15.99 * 12) + 239.88 // Netflix monthly + Adobe yearly
        assertEquals(expectedYearly, result.currentYearSpending.toDouble(), 0.01)
    }

    @Test
    fun `when getting spending analytics, should filter by currency`() = runTest {
        // Given
        val currentDate = LocalDateTime.now()
        val subscriptions = listOf(
            createSubscription(
                name = "Netflix",
                cost = Money.usd(15.99),
                billingCycle = BillingCycle.MONTHLY,
                isActive = true,
                createdAt = currentDate.minusMonths(1)
            ),
            createSubscription(
                name = "Spotify",
                cost = Money.eur(9.99),
                billingCycle = BillingCycle.MONTHLY,
                isActive = true,
                createdAt = currentDate.minusMonths(1)
            )
        )
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(subscriptions))

        // When
        val usdResult = getSpendingAnalyticsUseCase(usdCurrency).first()
        val eurResult = getSpendingAnalyticsUseCase(eurCurrency).first()

        // Then
        assertEquals(15.99, usdResult.currentMonthSpending.toDouble(), 0.01)
        assertEquals(9.99, eurResult.currentMonthSpending.toDouble(), 0.01)
    }

    @Test
    fun `when getting spending analytics, should exclude inactive subscriptions from current totals`() = runTest {
        // Given
        val currentDate = LocalDateTime.now()
        val subscriptions = listOf(
            createSubscription(
                name = "Netflix",
                cost = Money.usd(15.99),
                billingCycle = BillingCycle.MONTHLY,
                isActive = true,
                createdAt = currentDate.minusMonths(1)
            ),
            createSubscription(
                name = "Cancelled Service",
                cost = Money.usd(19.99),
                billingCycle = BillingCycle.MONTHLY,
                isActive = false,
                createdAt = currentDate.minusMonths(2),
                updatedAt = currentDate.minusMonths(1)
            )
        )
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(subscriptions))

        // When
        val result = getSpendingAnalyticsUseCase(usdCurrency).first()

        // Then
        assertEquals(15.99, result.totalActiveMonthlySpending.toDouble(), 0.01)
        assertEquals(15.99 * 12, result.totalActiveYearlySpending.toDouble(), 0.01)
    }

    @Test
    fun `when getting spending analytics, should return monthly history for 12 months`() = runTest {
        // Given
        val currentDate = LocalDateTime.now()
        val subscriptions = listOf(
            createSubscription(
                name = "Netflix",
                cost = Money.usd(15.99),
                billingCycle = BillingCycle.MONTHLY,
                isActive = true,
                createdAt = currentDate.minusMonths(6)
            )
        )
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(subscriptions))

        // When
        val result = getSpendingAnalyticsUseCase(usdCurrency).first()

        // Then
        assertEquals(12, result.monthlySpendingHistory.size)
        
        // Check that recent months have spending
        val currentMonth = YearMonth.now()
        assertTrue(result.monthlySpendingHistory[currentMonth]!!.toDouble() > 0)
        
        // Check that months before subscription creation have zero spending
        val beforeSubscription = currentMonth.minusMonths(7)
        assertEquals(0.0, result.monthlySpendingHistory[beforeSubscription]!!.toDouble(), 0.01)
    }

    @Test
    fun `when getting spending analytics, should return yearly history for 3 years`() = runTest {
        // Given
        val currentDate = LocalDateTime.now()
        val subscriptions = listOf(
            createSubscription(
                name = "Netflix",
                cost = Money.usd(15.99),
                billingCycle = BillingCycle.MONTHLY,
                isActive = true,
                createdAt = currentDate.minusYears(1)
            )
        )
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(subscriptions))

        // When
        val result = getSpendingAnalyticsUseCase(usdCurrency).first()

        // Then
        assertEquals(3, result.yearlySpendingHistory.size)
        
        val currentYear = LocalDate.now().year
        assertTrue(result.yearlySpendingHistory[currentYear]!!.toDouble() > 0)
        assertTrue(result.yearlySpendingHistory[currentYear - 1]!!.toDouble() > 0)
        assertEquals(0.0, result.yearlySpendingHistory[currentYear - 2]!!.toDouble(), 0.01)
    }

    @Test
    fun `when no subscriptions exist, should return zero values`() = runTest {
        // Given
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(emptyList()))

        // When
        val result = getSpendingAnalyticsUseCase(usdCurrency).first()

        // Then
        assertEquals(0.0, result.currentMonthSpending.toDouble(), 0.01)
        assertEquals(0.0, result.currentYearSpending.toDouble(), 0.01)
        assertEquals(0.0, result.totalActiveMonthlySpending.toDouble(), 0.01)
        assertEquals(0.0, result.totalActiveYearlySpending.toDouble(), 0.01)
        assertEquals(12, result.monthlySpendingHistory.size)
        assertEquals(3, result.yearlySpendingHistory.size)
    }

    @Test
    fun `when getting spending analytics with different billing cycles, should calculate correctly`() = runTest {
        // Given
        val currentDate = LocalDateTime.now()
        val subscriptions = listOf(
            createSubscription(
                name = "Daily Service",
                cost = Money.usd(1.0),
                billingCycle = BillingCycle.DAILY,
                isActive = true,
                createdAt = currentDate.minusMonths(1)
            ),
            createSubscription(
                name = "Weekly Service",
                cost = Money.usd(5.0),
                billingCycle = BillingCycle.WEEKLY,
                isActive = true,
                createdAt = currentDate.minusMonths(1)
            ),
            createSubscription(
                name = "Monthly Service",
                cost = Money.usd(10.0),
                billingCycle = BillingCycle.MONTHLY,
                isActive = true,
                createdAt = currentDate.minusMonths(1)
            ),
            createSubscription(
                name = "Yearly Service",
                cost = Money.usd(120.0),
                billingCycle = BillingCycle.YEARLY,
                isActive = true,
                createdAt = currentDate.minusMonths(1)
            )
        )
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(subscriptions))

        // When
        val result = getSpendingAnalyticsUseCase(usdCurrency).first()

        // Then
        // Calculate expected values based on actual BillingCycle.cyclesPerMonth() values
        val expectedMonthly = (1.0 * 30.0) + (5.0 * 4.33) + 10.0 + (120.0 / 12.0)
        assertEquals(expectedMonthly, result.totalActiveMonthlySpending.toDouble(), 1.0)
        
        val expectedYearly = expectedMonthly * 12
        assertEquals(expectedYearly, result.totalActiveYearlySpending.toDouble(), 10.0)
    }

    private fun createSubscription(
        id: String = "test-id",
        name: String = "Test Subscription",
        cost: Money = Money.usd(9.99),
        billingCycle: BillingCycle = BillingCycle.MONTHLY,
        isActive: Boolean = true,
        createdAt: LocalDateTime = LocalDateTime.now(),
        updatedAt: LocalDateTime = LocalDateTime.now(),
        category: Category = Category.getOtherCategory()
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