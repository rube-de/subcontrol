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
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Currency

class GetDashboardDataUseCaseTest {

    @Mock
    private lateinit var subscriptionRepository: SubscriptionRepository
    private lateinit var getDashboardDataUseCase: GetDashboardDataUseCase
    
    private val testCurrency = Currency.getInstance("USD")
    private val testCategory = Category(
        id = "entertainment",
        name = "Entertainment",
        colorHex = "#E91E63",
        icon = "play_circle"
    )

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        getDashboardDataUseCase = GetDashboardDataUseCase(subscriptionRepository)
    }

    @Test
    fun `invoke should return dashboard data with correct aggregations`() = runTest {
        // Given
        val activeSubscriptions = listOf(
            createTestSubscription("Netflix", 15.99),
            createTestSubscription("Spotify", 9.99)
        )
        val upcomingRenewals = listOf(activeSubscriptions[0])
        val trialsEndingSoon = listOf(
            createTestSubscription("Trial App", 4.99, isTrialPeriod = true)
        )
        val monthlyTotal = 25.98
        val yearlyTotal = 311.76

        whenever(subscriptionRepository.getActiveSubscriptions()).thenReturn(flowOf(activeSubscriptions))
        whenever(subscriptionRepository.getUpcomingRenewals(30)).thenReturn(flowOf(upcomingRenewals))
        whenever(subscriptionRepository.getTrialsEndingSoon(7)).thenReturn(flowOf(trialsEndingSoon))
        whenever(subscriptionRepository.getTotalMonthlyCost(testCurrency)).thenReturn(flowOf(monthlyTotal))
        whenever(subscriptionRepository.getTotalYearlyCost(testCurrency)).thenReturn(flowOf(yearlyTotal))

        // When
        val result = getDashboardDataUseCase(testCurrency).first()

        // Then
        assertEquals(monthlyTotal, result.totalMonthlySpend, 0.01)
        assertEquals(yearlyTotal, result.totalYearlySpend, 0.01)
        assertEquals(2, result.activeSubscriptionsCount)
        assertEquals(1, result.upcomingRenewals.size)
        assertEquals("Netflix", result.upcomingRenewals[0].name)
        assertEquals(1, result.trialsEndingSoon.size)
        assertEquals("Trial App", result.trialsEndingSoon[0].name)
        assertEquals(testCurrency, result.currency)
    }

    @Test
    fun `invoke should handle empty subscription lists`() = runTest {
        // Given
        whenever(subscriptionRepository.getActiveSubscriptions()).thenReturn(flowOf(emptyList()))
        whenever(subscriptionRepository.getUpcomingRenewals(30)).thenReturn(flowOf(emptyList()))
        whenever(subscriptionRepository.getTrialsEndingSoon(7)).thenReturn(flowOf(emptyList()))
        whenever(subscriptionRepository.getTotalMonthlyCost(testCurrency)).thenReturn(flowOf(0.0))
        whenever(subscriptionRepository.getTotalYearlyCost(testCurrency)).thenReturn(flowOf(0.0))

        // When
        val result = getDashboardDataUseCase(testCurrency).first()

        // Then
        assertEquals(0.0, result.totalMonthlySpend, 0.01)
        assertEquals(0.0, result.totalYearlySpend, 0.01)
        assertEquals(0, result.activeSubscriptionsCount)
        assertTrue(result.upcomingRenewals.isEmpty())
        assertTrue(result.trialsEndingSoon.isEmpty())
    }

    @Test
    fun `invoke should use default USD currency when not specified`() = runTest {
        // Given
        val defaultCurrency = Currency.getInstance("USD")
        whenever(subscriptionRepository.getActiveSubscriptions()).thenReturn(flowOf(emptyList()))
        whenever(subscriptionRepository.getUpcomingRenewals(30)).thenReturn(flowOf(emptyList()))
        whenever(subscriptionRepository.getTrialsEndingSoon(7)).thenReturn(flowOf(emptyList()))
        whenever(subscriptionRepository.getTotalMonthlyCost(defaultCurrency)).thenReturn(flowOf(0.0))
        whenever(subscriptionRepository.getTotalYearlyCost(defaultCurrency)).thenReturn(flowOf(0.0))

        // When
        val result = getDashboardDataUseCase().first()

        // Then
        assertEquals(defaultCurrency, result.currency)
    }

    private fun createTestSubscription(
        name: String,
        cost: Double,
        isTrialPeriod: Boolean = false
    ): Subscription {
        return Subscription(
            id = "test-$name",
            name = name,
            description = "Test subscription",
            cost = Money(BigDecimal.valueOf(cost), testCurrency),
            billingCycle = BillingCycle.MONTHLY,
            nextRenewalDate = LocalDate.now().plusDays(5),
            category = testCategory,
            isActive = true,
            isTrialPeriod = isTrialPeriod,
            trialEndDate = if (isTrialPeriod) LocalDate.now().plusDays(3) else null,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
    }
}