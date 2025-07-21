package com.subscriptionmanager.domain.usecase

import com.subscriptionmanager.domain.model.Subscription
import com.subscriptionmanager.domain.repository.SubscriptionRepository
import javax.inject.Inject

/**
 * Use case to update an existing subscription with business rules
 */
class UpdateSubscriptionUseCase @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository
) {
    
    /**
     * Updates an existing subscription after validation and business rule checks
     * 
     * @param subscription The updated subscription data
     * @return Result indicating success or validation errors
     */
    suspend operator fun invoke(subscription: Subscription): Result<Unit> {
        return try {
            // Validate subscription data
            val validationErrors = subscription.validate()
            if (validationErrors.isNotEmpty()) {
                return Result.failure(ValidationException(validationErrors))
            }
            
            // Check if subscription exists
            val existingSubscription = subscriptionRepository.getSubscriptionByIdSync(subscription.id)
            if (existingSubscription == null) {
                return Result.failure(SubscriptionNotFoundException("Subscription with ID ${subscription.id} not found"))
            }
            
            // Apply business rules for updates
            val updatedSubscription = applyUpdateBusinessRules(existingSubscription, subscription)
            
            // Update the subscription
            subscriptionRepository.updateSubscription(updatedSubscription)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Applies business rules when updating a subscription
     */
    private fun applyUpdateBusinessRules(
        existing: Subscription, 
        updated: Subscription
    ): Subscription {
        // Preserve creation date
        var result = updated.copy(createdAt = existing.createdAt)
        
        // If changing from trial to paid, ensure trial end date is cleared
        if (existing.isTrialPeriod && !updated.isTrialPeriod) {
            result = result.copy(trialEndDate = null)
        }
        
        // If making subscription inactive, we might want to preserve some data
        if (existing.isActive && !updated.isActive) {
            // Business rule: when deactivating, keep the current renewal date
            // This helps with reactivation scenarios
        }
        
        // Update the timestamp
        result = result.copy(updatedAt = java.time.LocalDateTime.now())
        
        return result
    }
}

/**
 * Exception thrown when trying to update a non-existent subscription
 */
class SubscriptionNotFoundException(message: String) : Exception(message)