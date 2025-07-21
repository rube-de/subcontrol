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

class GetSubscriptionDetailsUseCaseTest {

    @Mock
    private lateinit var subscriptionRepository: SubscriptionRepository
    private lateinit var getSubscriptionDetailsUseCase: GetSubscriptionDetailsUseCase
    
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
        getSubscriptionDetailsUseCase = GetSubscriptionDetailsUseCase(subscriptionRepository)
    }

    @Test
    fun `invoke should return subscription details for existing subscription`() = runTest {
        // Given
        val subscriptionId = "test-subscription"
        val subscription = createValidSubscription().copy(
            nextRenewalDate = LocalDate.now().plusDays(5)
        )
        whenever(subscriptionRepository.getSubscriptionById(subscriptionId))
            .thenReturn(flowOf(subscription))

        // When
        val result = getSubscriptionDetailsUseCase(subscriptionId).first()

        // Then
        assertNotNull(result)
        assertEquals(subscription, result!!.subscription)
        assertEquals(5, result.daysUntilRenewal)
        assertNull(result.daysUntilTrialEnd)
        assertFalse(result.isTrialEndingSoon)
        assertTrue(result.costPerDay > 0)
        assertTrue(result.projectedYearlyCost > 0)
    }

    @Test
    fun `invoke should return null for non-existent subscription`() = runTest {
        // Given
        val subscriptionId = "non-existent-id"
        whenever(subscriptionRepository.getSubscriptionById(subscriptionId))
            .thenReturn(flowOf(null))

        // When
        val result = getSubscriptionDetailsUseCase(subscriptionId).first()

        // Then
        assertNull(result)
    }

    @Test
    fun `invoke should calculate trial details for trial subscription`() = runTest {
        // Given
        val subscriptionId = "trial-subscription"
        val trialSubscription = createValidSubscription().copy(
            isTrialPeriod = true,
            trialEndDate = LocalDate.now().plusDays(2),
            nextRenewalDate = LocalDate.now().plusDays(30)
        )
        whenever(subscriptionRepository.getSubscriptionById(subscriptionId))
            .thenReturn(flowOf(trialSubscription))

        // When
        val result = getSubscriptionDetailsUseCase(subscriptionId).first()

        // Then
        assertNotNull(result)
        assertEquals(2, result!!.daysUntilTrialEnd)
        assertTrue(result.isTrialEndingSoon)
        assertEquals(30, result.daysUntilRenewal)
    }

    @Test
    fun `invoke should calculate correct cost per day for different billing cycles`() = runTest {
        // Test monthly subscription
        val monthlySubscription = createValidSubscription().copy(
            billingCycle = BillingCycle.MONTHLY,
            cost = Money(BigDecimal.valueOf(30.0), testCurrency)
        )
        whenever(subscriptionRepository.getSubscriptionById("monthly"))
            .thenReturn(flowOf(monthlySubscription))

        val monthlyResult = getSubscriptionDetailsUseCase("monthly").first()
        assertEquals(1.0, monthlyResult!!.costPerDay, 0.01)

        // Test yearly subscription
        val yearlySubscription = createValidSubscription().copy(
            billingCycle = BillingCycle.YEARLY,
            cost = Money(BigDecimal.valueOf(365.0), testCurrency)
        )
        whenever(subscriptionRepository.getSubscriptionById("yearly"))
            .thenReturn(flowOf(yearlySubscription))

        val yearlyResult = getSubscriptionDetailsUseCase("yearly").first()
        assertEquals(1.0, yearlyResult!!.costPerDay, 0.01)
    }

    @Test
    fun `invoke should identify renewal due soon`() = runTest {
        // Given
        val subscriptionId = "renewal-soon"
        val subscription = createValidSubscription().copy(
            nextRenewalDate = LocalDate.now().plusDays(3) // Within 7 days
        )
        whenever(subscriptionRepository.getSubscriptionById(subscriptionId))
            .thenReturn(flowOf(subscription))

        // When
        val result = getSubscriptionDetailsUseCase(subscriptionId).first()

        // Then
        assertNotNull(result)
        assertTrue(result!!.isRenewalDueSoon)
        assertEquals(3, result.daysUntilRenewal)
    }

    @Test
    fun `invoke should calculate projected yearly cost correctly`() = runTest {
        // Given
        val subscriptionId = "monthly-sub"
        val monthlySubscription = createValidSubscription().copy(
            billingCycle = BillingCycle.MONTHLY,
            cost = Money(BigDecimal.valueOf(10.0), testCurrency)
        )
        whenever(subscriptionRepository.getSubscriptionById(subscriptionId))
            .thenReturn(flowOf(monthlySubscription))

        // When
        val result = getSubscriptionDetailsUseCase(subscriptionId).first()

        // Then
        assertNotNull(result)
        assertEquals(120.0, result!!.projectedYearlyCost, 0.01) // 10 * 12 months
    }

    private fun createValidSubscription(): Subscription {
        return Subscription(
            id = "test-subscription",
            name = "Netflix",
            description = "Streaming service",
            cost = Money(BigDecimal.valueOf(15.99), testCurrency),
            billingCycle = BillingCycle.MONTHLY,
            nextRenewalDate = LocalDate.now().plusDays(30),
            category = testCategory,
            isActive = true,
            isTrialPeriod = false,
            trialEndDate = null,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
    }
}