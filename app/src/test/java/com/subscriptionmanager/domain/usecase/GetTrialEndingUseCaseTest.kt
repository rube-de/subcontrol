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

class GetTrialEndingUseCaseTest {

    @Mock
    private lateinit var subscriptionRepository: SubscriptionRepository
    private lateinit var getTrialEndingUseCase: GetTrialEndingUseCase
    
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
        getTrialEndingUseCase = GetTrialEndingUseCase(subscriptionRepository)
    }

    @Test
    fun `invoke should return trials ending with default 2 days`() = runTest {
        // Given
        val trialsEndingSoon = listOf(
            createTestTrialSubscription("Trial App 1", LocalDate.now().plusDays(1)),
            createTestTrialSubscription("Trial App 2", LocalDate.now().plusDays(2))
        )
        whenever(subscriptionRepository.getTrialsEndingSoon(2)).thenReturn(flowOf(trialsEndingSoon))

        // When
        val result = getTrialEndingUseCase().first()

        // Then
        assertEquals(2, result.size)
        assertEquals("Trial App 1", result[0].name)
        assertEquals("Trial App 2", result[1].name)
        assertTrue(result.all { it.isTrialPeriod })
        verify(subscriptionRepository).getTrialsEndingSoon(2)
    }

    @Test
    fun `invoke should return trials ending with custom days`() = runTest {
        // Given
        val customDays = 5
        val trialsEndingSoon = listOf(
            createTestTrialSubscription("Trial App", LocalDate.now().plusDays(4))
        )
        whenever(subscriptionRepository.getTrialsEndingSoon(customDays)).thenReturn(flowOf(trialsEndingSoon))

        // When
        val result = getTrialEndingUseCase(customDays).first()

        // Then
        assertEquals(1, result.size)
        assertEquals("Trial App", result[0].name)
        verify(subscriptionRepository).getTrialsEndingSoon(customDays)
    }

    @Test
    fun `getTodaysTrialEndings should return trials ending today`() = runTest {
        // Given
        val todaysTrialEndings = listOf(
            createTestTrialSubscription("Trial App", LocalDate.now())
        )
        whenever(subscriptionRepository.getTrialsEndingSoon(0)).thenReturn(flowOf(todaysTrialEndings))

        // When
        val result = getTrialEndingUseCase.getTodaysTrialEndings().first()

        // Then
        assertEquals(1, result.size)
        assertEquals("Trial App", result[0].name)
        assertTrue(result[0].isTrialPeriod)
        verify(subscriptionRepository).getTrialsEndingSoon(0)
    }

    @Test
    fun `getWeeklyTrialEndings should return trials ending within a week`() = runTest {
        // Given
        val weeklyTrialEndings = listOf(
            createTestTrialSubscription("Trial App 1", LocalDate.now().plusDays(3)),
            createTestTrialSubscription("Trial App 2", LocalDate.now().plusDays(6))
        )
        whenever(subscriptionRepository.getTrialsEndingSoon(7)).thenReturn(flowOf(weeklyTrialEndings))

        // When
        val result = getTrialEndingUseCase.getWeeklyTrialEndings().first()

        // Then
        assertEquals(2, result.size)
        assertTrue(result.all { it.isTrialPeriod })
        verify(subscriptionRepository).getTrialsEndingSoon(7)
    }

    @Test
    fun `getAllTrialSubscriptions should return all active trials`() = runTest {
        // Given
        val allTrials = listOf(
            createTestTrialSubscription("Trial App 1", LocalDate.now().plusDays(10)),
            createTestTrialSubscription("Trial App 2", LocalDate.now().plusDays(20))
        )
        whenever(subscriptionRepository.getTrialSubscriptions()).thenReturn(flowOf(allTrials))

        // When
        val result = getTrialEndingUseCase.getAllTrialSubscriptions().first()

        // Then
        assertEquals(2, result.size)
        assertTrue(result.all { it.isTrialPeriod })
        verify(subscriptionRepository).getTrialSubscriptions()
    }

    @Test
    fun `invoke should handle empty trial list`() = runTest {
        // Given
        whenever(subscriptionRepository.getTrialsEndingSoon(2)).thenReturn(flowOf(emptyList()))

        // When
        val result = getTrialEndingUseCase().first()

        // Then
        assertTrue(result.isEmpty())
    }

    private fun createTestTrialSubscription(name: String, trialEndDate: LocalDate): Subscription {
        return Subscription(
            id = "test-$name",
            name = name,
            description = "Test trial subscription",
            cost = Money(BigDecimal.valueOf(4.99), testCurrency),
            billingCycle = BillingCycle.MONTHLY,
            nextRenewalDate = trialEndDate.plusDays(1), // Renewal after trial ends
            category = testCategory,
            isActive = true,
            isTrialPeriod = true,
            trialEndDate = trialEndDate,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
    }
}