package com.subscriptionmanager.domain.usecase

import com.subscriptionmanager.domain.repository.SubscriptionRepository
import javax.inject.Inject

/**
 * Use case to delete a subscription with cleanup logic
 */
class DeleteSubscriptionUseCase @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository
) {
    
    /**
     * Deletes a subscription after performing necessary cleanup
     * 
     * @param subscriptionId The ID of the subscription to delete
     * @return Result indicating success or failure
     */
    suspend operator fun invoke(subscriptionId: String): Result<Unit> {
        return try {
            // Check if subscription exists
            val existingSubscription = subscriptionRepository.getSubscriptionByIdSync(subscriptionId)
            if (existingSubscription == null) {
                return Result.failure(SubscriptionNotFoundException("Subscription with ID $subscriptionId not found"))
            }
            
            // Perform cleanup operations
            performCleanup(subscriptionId)
            
            // Delete the subscription
            subscriptionRepository.deleteSubscriptionById(subscriptionId)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Soft delete - marks subscription as inactive instead of hard delete
     * This preserves historical data for analytics
     */
    suspend fun softDelete(subscriptionId: String): Result<Unit> {
        return try {
            val existingSubscription = subscriptionRepository.getSubscriptionByIdSync(subscriptionId)
            if (existingSubscription == null) {
                return Result.failure(SubscriptionNotFoundException("Subscription with ID $subscriptionId not found"))
            }
            
            // Mark as inactive instead of deleting
            val inactiveSubscription = existingSubscription.withActiveStatus(false)
            subscriptionRepository.updateSubscription(inactiveSubscription)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Performs cleanup operations before deletion
     * This could include:
     * - Canceling scheduled notifications
     * - Cleaning up related data
     * - Logging the deletion for audit purposes
     */
    private suspend fun performCleanup(subscriptionId: String) {
        // TODO: Cancel any scheduled notifications for this subscription
        // This would typically involve WorkManager cleanup
        
        // TODO: Log the deletion for audit purposes
        // This could be implemented with a separate audit log system
        
        // For now, we'll just ensure any related cleanup is noted
        // Future implementations might include:
        // - notificationScheduler.cancelNotifications(subscriptionId)
        // - auditLogger.logDeletion(subscriptionId, userId)
    }
}