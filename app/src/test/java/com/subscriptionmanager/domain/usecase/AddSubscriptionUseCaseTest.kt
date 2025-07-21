package com.subscriptionmanager.domain.usecase

import com.subscriptionmanager.domain.model.BillingCycle
import com.subscriptionmanager.domain.model.Category
import com.subscriptionmanager.domain.model.Money
import com.subscriptionmanager.domain.model.Subscription
import com.subscriptionmanager.domain.repository.SubscriptionRepository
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

class AddSubscriptionUseCaseTest {

    @Mock
    private lateinit var subscriptionRepository: SubscriptionRepository
    private lateinit var addSubscriptionUseCase: AddSubscriptionUseCase
    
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
        addSubscriptionUseCase = AddSubscriptionUseCase(subscriptionRepository)
    }

    @Test
    fun `invoke should successfully add valid subscription`() = runTest {
        // Given
        val validSubscription = createValidSubscription()
        whenever(subscriptionRepository.searchSubscriptions(validSubscription.name))
            .thenReturn(flowOf(emptyList()))

        // When
        val result = addSubscriptionUseCase(validSubscription)

        // Then
        assertTrue(result.isSuccess)
        verify(subscriptionRepository).insertSubscription(validSubscription)
    }

    @Test
    fun `invoke should fail with validation errors for invalid subscription`() = runTest {
        // Given
        val invalidSubscription = createValidSubscription().copy(
            name = "", // Invalid empty name
            cost = Money(BigDecimal.valueOf(-10.0), testCurrency) // Invalid negative cost
        )

        // When
        val result = addSubscriptionUseCase(invalidSubscription)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is ValidationException)
        val exception = result.exceptionOrNull() as ValidationException
        assertTrue(exception.errors.any { it.contains("name cannot be empty") })
        assertTrue(exception.errors.any { it.contains("cost cannot be negative") })
    }

    @Test
    fun `invoke should fail for subscription with short name`() = runTest {
        // Given
        val shortNameSubscription = createValidSubscription().copy(name = "A")

        // When
        val result = addSubscriptionUseCase(shortNameSubscription)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is ValidationException)
    }

    @Test
    fun `invoke should fail for trial subscription without trial end date`() = runTest {
        // Given
        val invalidTrialSubscription = createValidSubscription().copy(
            isTrialPeriod = true,
            trialEndDate = null
        )

        // When
        val result = addSubscriptionUseCase(invalidTrialSubscription)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is ValidationException)
        val exception = result.exceptionOrNull() as ValidationException
        assertTrue(exception.errors.any { it.contains("trial end date") })
    }

    @Test
    fun `invoke should handle repository exceptions`() = runTest {
        // Given
        val validSubscription = createValidSubscription()
        whenever(subscriptionRepository.searchSubscriptions(validSubscription.name))
            .thenReturn(flowOf(emptyList()))
        whenever(subscriptionRepository.insertSubscription(validSubscription))
            .thenThrow(RuntimeException("Database error"))

        // When
        val result = addSubscriptionUseCase(validSubscription)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is RuntimeException)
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