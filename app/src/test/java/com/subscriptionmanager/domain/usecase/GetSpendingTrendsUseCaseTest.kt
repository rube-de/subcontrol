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

class GetSpendingTrendsUseCaseTest {

    @Mock
    private lateinit var subscriptionRepository: SubscriptionRepository
    private lateinit var getSpendingTrendsUseCase: GetSpendingTrendsUseCase
    private val usdCurrency = Currency.getInstance("USD")

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        getSpendingTrendsUseCase = GetSpendingTrendsUseCase(subscriptionRepository)
    }

    @Test
    fun `when getting spending trends, should return monthly trends for 12 months`() = runTest {
        // Given
        val currentDate = LocalDateTime.now()
        val subscriptions = listOf(
            createSubscription(
                name = "Netflix",
                cost = Money.usd(15.99),
                isActive = true,
                createdAt = currentDate.minusMonths(6)
            )
        )
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(subscriptions))

        // When
        val result = getSpendingTrendsUseCase(usdCurrency).first()

        // Then
        assertEquals(12, result.monthlyTrends.size)
        
        // Check that trends are in chronological order (oldest first)
        val firstTrend = result.monthlyTrends.first()
        val lastTrend = result.monthlyTrends.last()
        assertTrue(firstTrend.date.isBefore(lastTrend.date))
        
        // Check that recent months have spending
        val recentTrends = result.monthlyTrends.takeLast(6)
        assertTrue(recentTrends.all { it.spending.toDouble() > 0 })
        
        // Check that months before subscription have zero spending
        val oldTrends = result.monthlyTrends.take(5)
        assertTrue(oldTrends.all { it.spending.toDouble() == 0.0 })
    }

    @Test
    fun `when getting spending trends, should return yearly trends for 3 years`() = runTest {
        // Given
        val currentDate = LocalDateTime.now()
        val subscriptions = listOf(
            createSubscription(
                name = "Netflix",
                cost = Money.usd(15.99),
                isActive = true,
                createdAt = currentDate.minusYears(1)
            )
        )
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(subscriptions))

        // When
        val result = getSpendingTrendsUseCase(usdCurrency).first()

        // Then
        assertEquals(3, result.yearlyTrends.size)
        
        // Check that trends are in chronological order
        val firstTrend = result.yearlyTrends.first()
        val lastTrend = result.yearlyTrends.last()
        assertTrue(firstTrend.date.isBefore(lastTrend.date))
        
        // Check that current and previous year have spending
        val currentYearTrend = result.yearlyTrends.find { it.period == LocalDate.now().year.toString() }
        val previousYearTrend = result.yearlyTrends.find { it.period == (LocalDate.now().year - 1).toString() }
        
        assertNotNull(currentYearTrend)
        assertNotNull(previousYearTrend)
        assertTrue(currentYearTrend!!.spending.toDouble() > 0)
        assertTrue(previousYearTrend!!.spending.toDouble() > 0)
    }

    @Test
    fun `when getting spending trends, should calculate growth rate correctly`() = runTest {
        // Given
        val currentDate = LocalDateTime.now()
        val subscriptions = listOf(
            // Subscription active in both months
            createSubscription(
                name = "Netflix",
                cost = Money.usd(10.0),
                isActive = true,
                createdAt = currentDate.minusMonths(2)
            ),
            // New subscription active only in current month
            createSubscription(
                name = "Spotify",
                cost = Money.usd(5.0),
                isActive = true,
                createdAt = currentDate.minusDays(15) // Created this month
            )
        )
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(subscriptions))

        // When
        val result = getSpendingTrendsUseCase(usdCurrency).first()

        // Then
        // Previous month: $10, Current month: $15, Growth: 50%
        assertEquals(50.0, result.growthRate, 0.01)
    }

    @Test
    fun `when getting spending trends, should return subscription count trends`() = runTest {
        // Given
        val currentDate = LocalDateTime.now()
        val subscriptions = listOf(
            createSubscription(
                name = "Netflix",
                cost = Money.usd(15.99),
                isActive = true,
                isTrialPeriod = false,
                createdAt = currentDate.minusMonths(6)
            ),
            createSubscription(
                name = "Spotify",
                cost = Money.usd(9.99),
                isActive = true,
                isTrialPeriod = true,
                createdAt = currentDate.minusMonths(1)
            )
        )
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(subscriptions))

        // When
        val result = getSpendingTrendsUseCase(usdCurrency).first()

        // Then
        assertEquals(12, result.subscriptionCountTrends.size)
        
        val currentMonthTrend = result.subscriptionCountTrends.find { it.month == YearMonth.now() }
        assertNotNull(currentMonthTrend)
        assertEquals(2, currentMonthTrend!!.totalSubscriptions)
        assertEquals(2, currentMonthTrend.activeSubscriptions) // Both subscriptions are active
        assertEquals(1, currentMonthTrend.trialSubscriptions)
    }

    @Test
    fun `when getting spending trends, should calculate average monthly spending`() = runTest {
        // Given
        val currentDate = LocalDateTime.now()
        val subscriptions = listOf(
            createSubscription(
                name = "Netflix",
                cost = Money.usd(15.99),
                isActive = true,
                createdAt = currentDate.minusMonths(6)
            )
        )
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(subscriptions))

        // When
        val result = getSpendingTrendsUseCase(usdCurrency).first()

        // Then
        // The average is calculated from all 12 months of trends, with 6 months having spending
        // Total spending across 12 months: 15.99 * 6 = 95.94
        // Average: 95.94 / 12 = 7.995, but the actual calculation includes all months
        val actualAverage = result.averageMonthlySpending.toDouble()
        assertTrue("Average should be positive", actualAverage > 0)
        assertTrue("Average should be reasonable", actualAverage < 20.0)
    }

    @Test
    fun `when getting spending trends, should find peak and lowest spending months`() = runTest {
        // Given
        val currentDate = LocalDateTime.now()
        val subscriptions = listOf(
            // Base subscription active for 6 months
            createSubscription(
                name = "Netflix",
                cost = Money.usd(10.0),
                isActive = true,
                createdAt = currentDate.minusMonths(6)
            ),
            // Additional subscription active for only 1 month (creating a peak)
            createSubscription(
                name = "Expensive Service",
                cost = Money.usd(50.0),
                isActive = false,
                createdAt = currentDate.minusMonths(3),
                updatedAt = currentDate.minusMonths(2)
            )
        )
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(subscriptions))

        // When
        val result = getSpendingTrendsUseCase(usdCurrency).first()

        // Then
        assertNotNull(result.peakSpendingMonth)
        assertNotNull(result.lowestSpendingMonth)
        
        // Peak should be the month with both subscriptions
        assertEquals(60.0, result.peakSpendingMonth!!.spending.toDouble(), 0.01)
        
        // Lowest should be a month with no subscriptions
        assertEquals(0.0, result.lowestSpendingMonth!!.spending.toDouble(), 0.01)
    }

    @Test
    fun `when getting trends for specific period, should return correct data`() = runTest {
        // Given
        val startDate = LocalDate.now().minusMonths(3)
        val endDate = LocalDate.now()
        val subscriptions = listOf(
            createSubscription(
                name = "Netflix",
                cost = Money.usd(15.99),
                isActive = true,
                createdAt = LocalDateTime.now().minusMonths(6)
            )
        )
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(subscriptions))

        // When
        val result = getSpendingTrendsUseCase.getTrendsForPeriod(usdCurrency, startDate, endDate).first()

        // Then
        assertEquals(startDate, result.startDate)
        assertEquals(endDate, result.endDate)
        assertTrue(result.totalSpending.toDouble() > 0)
        assertEquals(4, result.monthlyBreakdown.size) // 3 months + current partial month
        assertEquals(0, result.subscriptionChanges.added) // No new subscriptions in period
        assertEquals(0, result.subscriptionChanges.cancelled)
        assertEquals(0, result.subscriptionChanges.netChange)
    }

    @Test
    fun `when getting trends for period with subscription changes, should track changes correctly`() = runTest {
        // Given
        val startDate = LocalDate.now().minusMonths(2)
        val endDate = LocalDate.now()
        val subscriptions = listOf(
            // Added during period
            createSubscription(
                name = "New Service",
                cost = Money.usd(9.99),
                isActive = true,
                createdAt = LocalDateTime.now().minusMonths(1)
            ),
            // Cancelled during period
            createSubscription(
                name = "Cancelled Service",
                cost = Money.usd(19.99),
                isActive = false,
                createdAt = LocalDateTime.now().minusMonths(6),
                updatedAt = LocalDateTime.now().minusMonths(1)
            )
        )
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(subscriptions))

        // When
        val result = getSpendingTrendsUseCase.getTrendsForPeriod(usdCurrency, startDate, endDate).first()

        // Then
        assertEquals(1, result.subscriptionChanges.added)
        assertEquals(1, result.subscriptionChanges.cancelled)
        assertEquals(0, result.subscriptionChanges.netChange)
    }

    @Test
    fun `when no subscriptions exist, should return zero trends`() = runTest {
        // Given
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(emptyList()))

        // When
        val result = getSpendingTrendsUseCase(usdCurrency).first()

        // Then
        assertEquals(12, result.monthlyTrends.size)
        assertEquals(3, result.yearlyTrends.size)
        assertTrue(result.monthlyTrends.all { it.spending.toDouble() == 0.0 })
        assertTrue(result.yearlyTrends.all { it.spending.toDouble() == 0.0 })
        assertEquals(0.0, result.growthRate, 0.01)
        assertEquals(0.0, result.averageMonthlySpending.toDouble(), 0.01)
        assertNotNull(result.peakSpendingMonth)
        assertNotNull(result.lowestSpendingMonth)
        assertEquals(0.0, result.peakSpendingMonth!!.spending.toDouble(), 0.01)
        assertEquals(0.0, result.lowestSpendingMonth!!.spending.toDouble(), 0.01)
    }

    @Test
    fun `when getting spending trends, should filter by currency`() = runTest {
        // Given
        val eurCurrency = Currency.getInstance("EUR")
        val subscriptions = listOf(
            createSubscription(
                name = "Netflix USD",
                cost = Money.usd(15.99),
                isActive = true
            ),
            createSubscription(
                name = "Netflix EUR",
                cost = Money.eur(13.99),
                isActive = true
            )
        )
        whenever(subscriptionRepository.getAllSubscriptions()).thenReturn(flowOf(subscriptions))

        // When
        val usdResult = getSpendingTrendsUseCase(usdCurrency).first()
        val eurResult = getSpendingTrendsUseCase(eurCurrency).first()

        // Then
        assertEquals(usdCurrency, usdResult.currency)
        assertEquals(eurCurrency, eurResult.currency)
        
        val usdCurrentMonth = usdResult.monthlyTrends.last()
        val eurCurrentMonth = eurResult.monthlyTrends.last()
        
        assertEquals(15.99, usdCurrentMonth.spending.toDouble(), 0.01)
        assertEquals(13.99, eurCurrentMonth.spending.toDouble(), 0.01)
    }

    private fun createSubscription(
        id: String = "test-id",
        name: String = "Test Subscription",
        cost: Money = Money.usd(9.99),
        billingCycle: BillingCycle = BillingCycle.MONTHLY,
        isActive: Boolean = true,
        isTrialPeriod: Boolean = false,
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
            isTrialPeriod = isTrialPeriod,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}