package com.subscriptionmanager.domain.model

import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Currency

class SubscriptionTest {

    private val testCategory = Category(
        id = "test",
        name = "Test Category",
        colorHex = "#0000FF",
        icon = "test_icon"
    )

    private val testSubscription = Subscription(
        id = "test-id",
        name = "Netflix",
        description = "Streaming service",
        cost = Money.usd(15.99),
        billingCycle = BillingCycle.MONTHLY,
        nextRenewalDate = LocalDate.now().plusDays(15),
        category = testCategory,
        isActive = true,
        isTrialPeriod = false,
        trialEndDate = null
    )

    @Test
    fun `monthlyEquivalent calculates correctly for monthly subscription`() {
        val subscription = testSubscription.copy(
            cost = Money.usd(15.99),
            billingCycle = BillingCycle.MONTHLY
        )
        
        assertEquals(Money.usd(15.99), subscription.monthlyEquivalent)
    }

    @Test
    fun `monthlyEquivalent calculates correctly for yearly subscription`() {
        val subscription = testSubscription.copy(
            cost = Money.usd(120.00),
            billingCycle = BillingCycle.YEARLY
        )
        
        assertEquals(Money.usd(10.00), subscription.monthlyEquivalent)
    }

    @Test
    fun `monthlyEquivalent calculates correctly for weekly subscription`() {
        val subscription = testSubscription.copy(
            cost = Money.usd(4.33),
            billingCycle = BillingCycle.WEEKLY
        )
        
        assertEquals(Money.usd(18.75), subscription.monthlyEquivalent)
    }

    @Test
    fun `monthlyEquivalent calculates correctly for daily subscription`() {
        val subscription = testSubscription.copy(
            cost = Money.usd(1.00),
            billingCycle = BillingCycle.DAILY
        )
        
        assertEquals(Money.usd(30.00), subscription.monthlyEquivalent)
    }

    @Test
    fun `yearlyEquivalent calculates correctly for monthly subscription`() {
        val subscription = testSubscription.copy(
            cost = Money.usd(10.00),
            billingCycle = BillingCycle.MONTHLY
        )
        
        assertEquals(Money.usd(120.00), subscription.yearlyEquivalent)
    }

    @Test
    fun `yearlyEquivalent calculates correctly for yearly subscription`() {
        val subscription = testSubscription.copy(
            cost = Money.usd(100.00),
            billingCycle = BillingCycle.YEARLY
        )
        
        assertEquals(Money.usd(100.00), subscription.yearlyEquivalent)
    }

    @Test
    fun `isDueForRenewal returns true when renewal is within specified days`() {
        val subscription = testSubscription.copy(
            nextRenewalDate = LocalDate.now().plusDays(5)
        )
        
        assertTrue(subscription.isDueForRenewal(7))
        assertTrue(subscription.isDueForRenewal(5))
        assertFalse(subscription.isDueForRenewal(3))
    }

    @Test
    fun `isDueForRenewal returns true when renewal is today`() {
        val subscription = testSubscription.copy(
            nextRenewalDate = LocalDate.now()
        )
        
        assertTrue(subscription.isDueForRenewal(0))
        assertTrue(subscription.isDueForRenewal(1))
    }

    @Test
    fun `isTrialEndingSoon returns false for non-trial subscription`() {
        val subscription = testSubscription.copy(
            isTrialPeriod = false,
            trialEndDate = null
        )
        
        assertFalse(subscription.isTrialEndingSoon(7))
    }

    @Test
    fun `isTrialEndingSoon returns true when trial ends within specified days`() {
        val subscription = testSubscription.copy(
            isTrialPeriod = true,
            trialEndDate = LocalDate.now().plusDays(3)
        )
        
        assertTrue(subscription.isTrialEndingSoon(5))
        assertTrue(subscription.isTrialEndingSoon(3))
        assertFalse(subscription.isTrialEndingSoon(1))
    }

    @Test
    fun `calculateNextRenewalDate works correctly for all billing cycles`() {
        val baseDate = LocalDate.of(2024, 1, 15)
        
        val dailySubscription = testSubscription.copy(
            billingCycle = BillingCycle.DAILY,
            nextRenewalDate = baseDate
        )
        assertEquals(LocalDate.of(2024, 1, 16), dailySubscription.calculateNextRenewalDate())
        
        val weeklySubscription = testSubscription.copy(
            billingCycle = BillingCycle.WEEKLY,
            nextRenewalDate = baseDate
        )
        assertEquals(LocalDate.of(2024, 1, 22), weeklySubscription.calculateNextRenewalDate())
        
        val monthlySubscription = testSubscription.copy(
            billingCycle = BillingCycle.MONTHLY,
            nextRenewalDate = baseDate
        )
        assertEquals(LocalDate.of(2024, 2, 15), monthlySubscription.calculateNextRenewalDate())
        
        val yearlySubscription = testSubscription.copy(
            billingCycle = BillingCycle.YEARLY,
            nextRenewalDate = baseDate
        )
        assertEquals(LocalDate.of(2025, 1, 15), yearlySubscription.calculateNextRenewalDate())
    }

    @Test
    fun `withNextRenewalDate updates renewal date and timestamp`() {
        val originalDate = testSubscription.nextRenewalDate
        val originalTimestamp = testSubscription.updatedAt
        
        val updated = testSubscription.withNextRenewalDate()
        
        assertTrue(updated.nextRenewalDate.isAfter(originalDate))
        assertTrue(updated.updatedAt.isAfter(originalTimestamp))
    }

    @Test
    fun `withActiveStatus updates active status and timestamp`() {
        val originalTimestamp = testSubscription.updatedAt
        
        val updated = testSubscription.withActiveStatus(false)
        
        assertFalse(updated.isActive)
        assertTrue(updated.updatedAt.isAfter(originalTimestamp))
    }

    @Test
    fun `withTrialEnded removes trial status and timestamp`() {
        val trialSubscription = testSubscription.copy(
            isTrialPeriod = true,
            trialEndDate = LocalDate.now().plusDays(7)
        )
        val originalTimestamp = trialSubscription.updatedAt
        
        val updated = trialSubscription.withTrialEnded()
        
        assertFalse(updated.isTrialPeriod)
        assertEquals(null, updated.trialEndDate)
        assertTrue(updated.updatedAt.isAfter(originalTimestamp))
    }

    @Test
    fun `validate returns empty list for valid subscription`() {
        val errors = testSubscription.validate()
        assertTrue(errors.isEmpty())
    }

    @Test
    fun `validate returns error for empty name`() {
        val subscription = testSubscription.copy(name = "")
        val errors = subscription.validate()
        
        assertTrue(errors.contains("Subscription name cannot be empty"))
    }

    @Test
    fun `validate returns error for negative cost`() {
        val subscription = testSubscription.copy(cost = Money.usd(-10.00))
        val errors = subscription.validate()
        
        assertTrue(errors.contains("Subscription cost cannot be negative"))
    }

    @Test
    fun `validate returns error for trial without end date`() {
        val subscription = testSubscription.copy(
            isTrialPeriod = true,
            trialEndDate = null
        )
        val errors = subscription.validate()
        
        assertTrue(errors.contains("Trial subscriptions must have a trial end date"))
    }

    @Test
    fun `validate returns error for past trial end date`() {
        val subscription = testSubscription.copy(
            isTrialPeriod = true,
            trialEndDate = LocalDate.now().minusDays(1)
        )
        val errors = subscription.validate()
        
        assertTrue(errors.contains("Trial end date cannot be in the past"))
    }

    @Test
    fun `validate returns error for past renewal date`() {
        val subscription = testSubscription.copy(
            nextRenewalDate = LocalDate.now().minusDays(1)
        )
        val errors = subscription.validate()
        
        assertTrue(errors.contains("Next renewal date cannot be in the past"))
    }

    @Test
    fun `isValid returns true for valid subscription`() {
        assertTrue(testSubscription.isValid())
    }

    @Test
    fun `isValid returns false for invalid subscription`() {
        val invalidSubscription = testSubscription.copy(name = "")
        assertFalse(invalidSubscription.isValid())
    }
}