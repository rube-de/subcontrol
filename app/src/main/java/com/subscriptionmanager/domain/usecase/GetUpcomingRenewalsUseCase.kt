package com.subscriptionmanager.domain.usecase

import com.subscriptionmanager.domain.model.Subscription
import com.subscriptionmanager.domain.repository.SubscriptionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case to get upcoming subscription renewals for notification purposes
 */
class GetUpcomingRenewalsUseCase @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository
) {
    
    /**
     * Gets subscriptions that are due for renewal within the specified number of days
     * 
     * @param withinDays Number of days to look ahead for renewals (default: 3 days)
     * @return Flow of subscriptions due for renewal
     */
    operator fun invoke(withinDays: Int = 3): Flow<List<Subscription>> {
        return subscriptionRepository.getUpcomingRenewals(withinDays)
    }
    
    /**
     * Gets subscriptions that are due for renewal today
     */
    fun getTodaysRenewals(): Flow<List<Subscription>> {
        return subscriptionRepository.getUpcomingRenewals(0)
    }
    
    /**
     * Gets subscriptions that are due for renewal this week
     */
    fun getWeeklyRenewals(): Flow<List<Subscription>> {
        return subscriptionRepository.getUpcomingRenewals(7)
    }
}