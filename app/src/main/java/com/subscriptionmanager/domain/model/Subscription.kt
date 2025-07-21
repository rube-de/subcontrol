package com.subscriptionmanager.domain.model

import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

/**
 * Represents a subscription with all its properties and business logic
 */
@Serializable
data class Subscription(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String? = null,
    val cost: Money,
    val billingCycle: BillingCycle,
    @Serializable(with = LocalDateSerializer::class)
    val nextRenewalDate: LocalDate,
    val category: Category,
    val isActive: Boolean = true,
    val isTrialPeriod: Boolean = false,
    @Serializable(with = LocalDateSerializer::class)
    val trialEndDate: LocalDate? = null,
    @Serializable(with = LocalDateTimeSerializer::class)
    val createdAt: LocalDateTime = LocalDateTime.now(),
    @Serializable(with = LocalDateTimeSerializer::class)
    val updatedAt: LocalDateTime = LocalDateTime.now()
) {
    /**
     * Calculates the monthly equivalent cost of this subscription
     */
    val monthlyEquivalent: Money
        get() = cost * billingCycle.cyclesPerMonth()

    /**
     * Calculates the yearly equivalent cost of this subscription
     */
    val yearlyEquivalent: Money
        get() = cost * billingCycle.cyclesPerYear()

    /**
     * Checks if the subscription is due for renewal within the specified number of days
     */
    fun isDueForRenewal(withinDays: Int): Boolean {
        val targetDate = LocalDate.now().plusDays(withinDays.toLong())
        return nextRenewalDate.isBefore(targetDate) || nextRenewalDate.isEqual(targetDate)
    }

    /**
     * Checks if the trial period is ending within the specified number of days
     */
    fun isTrialEndingSoon(withinDays: Int): Boolean {
        if (!isTrialPeriod || trialEndDate == null) return false
        val targetDate = LocalDate.now().plusDays(withinDays.toLong())
        return trialEndDate.isBefore(targetDate) || trialEndDate.isEqual(targetDate)
    }

    /**
     * Calculates the next renewal date based on the current renewal date and billing cycle
     */
    fun calculateNextRenewalDate(): LocalDate {
        return when (billingCycle) {
            BillingCycle.DAILY -> nextRenewalDate.plusDays(1)
            BillingCycle.WEEKLY -> nextRenewalDate.plusWeeks(1)
            BillingCycle.MONTHLY -> nextRenewalDate.plusMonths(1)
            BillingCycle.YEARLY -> nextRenewalDate.plusYears(1)
        }
    }

    /**
     * Returns a copy of the subscription with updated renewal date
     */
    fun withNextRenewalDate(): Subscription {
        return copy(
            nextRenewalDate = calculateNextRenewalDate(),
            updatedAt = LocalDateTime.now()
        )
    }

    /**
     * Returns a copy of the subscription with updated active status
     */
    fun withActiveStatus(active: Boolean): Subscription {
        return copy(
            isActive = active,
            updatedAt = LocalDateTime.now()
        )
    }

    /**
     * Returns a copy of the subscription with trial period ended
     */
    fun withTrialEnded(): Subscription {
        return copy(
            isTrialPeriod = false,
            trialEndDate = null,
            updatedAt = LocalDateTime.now()
        )
    }

    /**
     * Validates the subscription data
     */
    fun validate(): List<String> {
        val errors = mutableListOf<String>()
        
        if (name.isBlank()) {
            errors.add("Subscription name cannot be empty")
        }
        
        if (cost.amount.toDouble() < 0) {
            errors.add("Subscription cost cannot be negative")
        }
        
        if (isTrialPeriod && trialEndDate == null) {
            errors.add("Trial subscriptions must have a trial end date")
        }
        
        if (trialEndDate != null && trialEndDate.isBefore(LocalDate.now())) {
            errors.add("Trial end date cannot be in the past")
        }
        
        if (nextRenewalDate.isBefore(LocalDate.now())) {
            errors.add("Next renewal date cannot be in the past")
        }
        
        return errors
    }

    /**
     * Checks if the subscription is valid
     */
    fun isValid(): Boolean = validate().isEmpty()
}