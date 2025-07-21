package com.subscriptionmanager.data.mapper

import com.subscriptionmanager.data.local.database.entity.SubscriptionEntity
import com.subscriptionmanager.domain.model.BillingCycle
import com.subscriptionmanager.domain.model.Category
import com.subscriptionmanager.domain.model.Money
import com.subscriptionmanager.domain.model.Subscription
import java.math.BigDecimal
import java.util.Currency

/**
 * Mapper functions to convert between SubscriptionEntity and Subscription domain model
 */

/**
 * Converts SubscriptionEntity to Subscription domain model
 * @param entity The database entity to convert
 * @param category The category associated with this subscription
 * @return Subscription domain model
 * @throws IllegalArgumentException if entity data is invalid
 */
fun SubscriptionEntity.toDomainModel(category: Category): Subscription {
    return try {
        Subscription(
            id = id,
            name = name,
            description = description,
            cost = Money(
                amount = BigDecimal(costAmount),
                currency = Currency.getInstance(costCurrency)
            ),
            billingCycle = BillingCycle.valueOf(billingCycle),
            nextRenewalDate = nextRenewalDate,
            category = category,
            isActive = isActive,
            isTrialPeriod = isTrialPeriod,
            trialEndDate = trialEndDate,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    } catch (e: Exception) {
        throw IllegalArgumentException("Invalid subscription entity data: ${e.message}", e)
    }
}

/**
 * Converts Subscription domain model to SubscriptionEntity
 * @param subscription The domain model to convert
 * @return SubscriptionEntity for database storage
 */
fun Subscription.toEntity(): SubscriptionEntity {
    return SubscriptionEntity(
        id = id,
        name = name,
        description = description,
        costAmount = cost.amount.toPlainString(),
        costCurrency = cost.currency.currencyCode,
        billingCycle = billingCycle.name,
        nextRenewalDate = nextRenewalDate,
        categoryId = category.id,
        isActive = isActive,
        isTrialPeriod = isTrialPeriod,
        trialEndDate = trialEndDate,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

/**
 * Converts a list of SubscriptionEntity to a list of Subscription domain models
 * @param entities The list of database entities to convert
 * @param categoryMap Map of category IDs to Category objects
 * @return List of Subscription domain models
 * @throws IllegalArgumentException if any entity data is invalid or category is missing
 */
fun List<SubscriptionEntity>.toDomainModels(categoryMap: Map<String, Category>): List<Subscription> {
    return map { entity ->
        val category = categoryMap[entity.categoryId]
            ?: throw IllegalArgumentException("Category not found for subscription ${entity.id}: ${entity.categoryId}")
        entity.toDomainModel(category)
    }
}

/**
 * Converts a list of Subscription domain models to a list of SubscriptionEntity
 * @param subscriptions The list of domain models to convert
 * @return List of SubscriptionEntity for database storage
 */
fun List<Subscription>.toEntities(): List<SubscriptionEntity> {
    return map { it.toEntity() }
}

/**
 * Safely converts SubscriptionEntity to Subscription domain model with null safety
 * @param entity The database entity to convert (nullable)
 * @param category The category associated with this subscription (nullable)
 * @return Subscription domain model or null if inputs are null or invalid
 */
fun SubscriptionEntity?.toDomainModelSafe(category: Category?): Subscription? {
    return if (this != null && category != null) {
        try {
            toDomainModel(category)
        } catch (e: IllegalArgumentException) {
            null // Return null for invalid data instead of throwing
        }
    } else {
        null
    }
}