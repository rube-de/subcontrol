package com.subscriptionmanager.domain.usecase

import com.subscriptionmanager.domain.model.Subscription
import com.subscriptionmanager.domain.repository.SubscriptionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/**
 * Use case to get detailed subscription information with calculated fields
 */
class GetSubscriptionDetailsUseCase @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository
) {
    
    /**
     * Gets detailed subscription information by ID
     * 
     * @param subscriptionId The ID of the subscription
     * @return Flow of SubscriptionDetails or null if not found
     */
    operator fun invoke(subscriptionId: String): Flow<SubscriptionDetails?> {
        return subscriptionRepository.getSubscriptionById(subscriptionId)
            .map { subscription ->
                subscription?.let { createSubscriptionDetails(it) }
            }
    }
    
    /**
     * Creates detailed subscription information with calculated fields
     */
    private fun createSubscriptionDetails(subscription: Subscription): SubscriptionDetails {
        val now = LocalDate.now()
        
        return SubscriptionDetails(
            subscription = subscription,
            daysUntilRenewal = ChronoUnit.DAYS.between(now, subscription.nextRenewalDate).toInt(),
            daysUntilTrialEnd = subscription.trialEndDate?.let { 
                ChronoUnit.DAYS.between(now, it).toInt() 
            },
            isRenewalDueSoon = subscription.isDueForRenewal(7),
            isTrialEndingSoon = subscription.isTrialEndingSoon(3),
            totalPaidToDate = calculateTotalPaidToDate(subscription),
            projectedYearlyCost = subscription.yearlyEquivalent.amount.toDouble(),
            costPerDay = calculateCostPerDay(subscription)
        )
    }
    
    /**
     * Calculates total amount paid to date based on subscription history
     * Note: This is a simplified calculation. In a real app, you might track payment history
     */
    private fun calculateTotalPaidToDate(subscription: Subscription): Double {
        val daysSinceCreation = ChronoUnit.DAYS.between(subscription.createdAt.toLocalDate(), LocalDate.now())
        val cyclesCompleted = when (subscription.billingCycle) {
            com.subscriptionmanager.domain.model.BillingCycle.DAILY -> daysSinceCreation
            com.subscriptionmanager.domain.model.BillingCycle.WEEKLY -> daysSinceCreation / 7
            com.subscriptionmanager.domain.model.BillingCycle.MONTHLY -> daysSinceCreation / 30
            com.subscriptionmanager.domain.model.BillingCycle.YEARLY -> daysSinceCreation / 365
        }
        
        return (cyclesCompleted * subscription.cost.amount.toDouble()).coerceAtLeast(0.0)
    }
    
    /**
     * Calculates the daily cost of the subscription
     */
    private fun calculateCostPerDay(subscription: Subscription): Double {
        return when (subscription.billingCycle) {
            com.subscriptionmanager.domain.model.BillingCycle.DAILY -> subscription.cost.amount.toDouble()
            com.subscriptionmanager.domain.model.BillingCycle.WEEKLY -> subscription.cost.amount.toDouble() / 7
            com.subscriptionmanager.domain.model.BillingCycle.MONTHLY -> subscription.cost.amount.toDouble() / 30
            com.subscriptionmanager.domain.model.BillingCycle.YEARLY -> subscription.cost.amount.toDouble() / 365
        }
    }
}

/**
 * Detailed subscription information with calculated fields
 */
data class SubscriptionDetails(
    val subscription: Subscription,
    val daysUntilRenewal: Int,
    val daysUntilTrialEnd: Int?,
    val isRenewalDueSoon: Boolean,
    val isTrialEndingSoon: Boolean,
    val totalPaidToDate: Double,
    val projectedYearlyCost: Double,
    val costPerDay: Double
)