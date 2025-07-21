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
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Currency

class GetUpcomingRenewalsUseCaseTest {

    @Mock
    private lateinit var subscriptionRepository: SubscriptionRepository
    private lateinit var getUpcomingRenewalsUseCase: GetUpcomingRenewalsUseCase
    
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
        getUpcomingRenewalsUseCase = GetUpcomingRenewalsUseCase(subscriptionRepository)
    }

    @Test
    fun `invoke should return upcoming renewals with default 3 days`() = runTest {
        // Given
        val upcomingRenewals = listOf(
            createTestSubscription("Netflix", LocalDate.now().plusDays(2)),
            createTestSubscription("Spotify", LocalDate.now().plusDays(3))
        )
        whenever(subscriptionRepository.getUpcomingRenewals(3)).thenReturn(flowOf(upcomingRenewals))

        // When
        val result = getUpcomingRenewalsUseCase().first()

        // Then
        assertEquals(2, result.size)
        assertEquals("Netflix", result[0].name)
        assertEquals("Spotify", result[1].name)
        verify(subscriptionRepository).getUpcomingRenewals(3)
    }

    @Test
    fun `invoke should return upcoming renewals with custom days`() = runTest {
        // Given
        val customDays = 7
        val upcomingRenewals = listOf(
            createTestSubscription("Netflix", LocalDate.now().plusDays(5))
        )
        whenever(subscriptionRepository.getUpcomingRenewals(customDays)).thenReturn(flowOf(upcomingRenewals))

        // When
        val result = getUpcomingRenewalsUseCase(customDays).first()

        // Then
        assertEquals(1, result.size)
        assertEquals("Netflix", result[0].name)
        verify(subscriptionRepository).getUpcomingRenewals(customDays)
    }

    @Test
    fun `getTodaysRenewals should return renewals due today`() = runTest {
        // Given
        val todaysRenewals = listOf(
            createTestSubscription("Netflix", LocalDate.now())
        )
        whenever(subscriptionRepository.getUpcomingRenewals(0)).thenReturn(flowOf(todaysRenewals))

        // When
        val result = getUpcomingRenewalsUseCase.getTodaysRenewals().first()

        // Then
        assertEquals(1, result.size)
        assertEquals("Netflix", result[0].name)
        verify(subscriptionRepository).getUpcomingRenewals(0)
    }

    @Test
    fun `getWeeklyRenewals should return renewals due within a week`() = runTest {
        // Given
        val weeklyRenewals = listOf(
            createTestSubscription("Netflix", LocalDate.now().plusDays(3)),
            createTestSubscription("Spotify", LocalDate.now().plusDays(6))
        )
        whenever(subscriptionRepository.getUpcomingRenewals(7)).thenReturn(flowOf(weeklyRenewals))

        // When
        val result = getUpcomingRenewalsUseCase.getWeeklyRenewals().first()

        // Then
        assertEquals(2, result.size)
        verify(subscriptionRepository).getUpcomingRenewals(7)
    }

    @Test
    fun `invoke should handle empty renewal list`() = runTest {
        // Given
        whenever(subscriptionRepository.getUpcomingRenewals(3)).thenReturn(flowOf(emptyList()))

        // When
        val result = getUpcomingRenewalsUseCase().first()

        // Then
        assertTrue(result.isEmpty())
    }

    private fun createTestSubscription(name: String, renewalDate: LocalDate): Subscription {
        return Subscription(
            id = "test-$name",
            name = name,
            description = "Test subscription",
            cost = Money(BigDecimal.valueOf(9.99), testCurrency),
            billingCycle = BillingCycle.MONTHLY,
            nextRenewalDate = renewalDate,
            category = testCategory,
            isActive = true,
            isTrialPeriod = false,
            trialEndDate = null,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
    }
}