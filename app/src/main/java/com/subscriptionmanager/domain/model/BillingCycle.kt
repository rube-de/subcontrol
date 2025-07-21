package com.subscriptionmanager.domain.model

import kotlinx.serialization.Serializable

/**
 * Represents the billing frequency for a subscription
 */
@Serializable
enum class BillingCycle {
    DAILY,
    WEEKLY,
    MONTHLY,
    YEARLY;

    /**
     * Returns the number of billing cycles per year
     */
    fun cyclesPerYear(): Double = when (this) {
        DAILY -> 365.0
        WEEKLY -> 52.0
        MONTHLY -> 12.0
        YEARLY -> 1.0
    }

    /**
     * Returns the number of billing cycles per month
     */
    fun cyclesPerMonth(): Double = when (this) {
        DAILY -> 30.0
        WEEKLY -> 4.33 // Average weeks per month
        MONTHLY -> 1.0
        YEARLY -> 1.0 / 12.0
    }
}