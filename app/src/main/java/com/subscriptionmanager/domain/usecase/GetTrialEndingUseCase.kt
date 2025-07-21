package com.subscriptionmanager.domain.usecase

import com.subscriptionmanager.domain.model.Subscription
import com.subscriptionmanager.domain.repository.SubscriptionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case to get trial subscriptions that are ending soon for tracking and notifications
 */
class GetTrialEndingUseCase @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository
) {
    
    /**
     * Gets trial subscriptions that are ending within the specified number of days
     * 
     * @param withinDays Number of days to look ahead for trial endings (default: 2 days)
     * @return Flow of trial subscriptions ending soon
     */
    operator fun invoke(withinDays: Int = 2): Flow<List<Subscription>> {
        return subscriptionRepository.getTrialsEndingSoon(withinDays)
    }
    
    /**
     * Gets trial subscriptions that are ending today
     */
    fun getTodaysTrialEndings(): Flow<List<Subscription>> {
        return subscriptionRepository.getTrialsEndingSoon(0)
    }
    
    /**
     * Gets trial subscriptions that are ending this week
     */
    fun getWeeklyTrialEndings(): Flow<List<Subscription>> {
        return subscriptionRepository.getTrialsEndingSoon(7)
    }
    
    /**
     * Gets all active trial subscriptions
     */
    fun getAllTrialSubscriptions(): Flow<List<Subscription>> {
        return subscriptionRepository.getTrialSubscriptions()
    }
}