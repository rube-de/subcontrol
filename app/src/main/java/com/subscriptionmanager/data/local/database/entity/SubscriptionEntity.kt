package com.subscriptionmanager.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Room entity representing a subscription in the database
 */
@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String?,
    val costAmount: String, // Store as string to preserve precision
    val costCurrency: String, // Store currency code
    val billingCycle: String, // Store enum as string
    val nextRenewalDate: LocalDate,
    val categoryId: String,
    val isActive: Boolean,
    val isTrialPeriod: Boolean,
    val trialEndDate: LocalDate?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)