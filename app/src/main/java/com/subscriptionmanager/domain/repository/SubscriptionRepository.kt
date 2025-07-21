package com.subscriptionmanager.domain.repository

import com.subscriptionmanager.domain.model.Subscription
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.util.Currency

/**
 * Repository interface for subscription data operations
 */
interface SubscriptionRepository {
    
    // Basic CRUD operations
    fun getAllSubscriptions(): Flow<List<Subscription>>
    fun getSubscriptionById(id: String): Flow<Subscription?>
    suspend fun getSubscriptionByIdSync(id: String): Subscription?
    suspend fun insertSubscription(subscription: Subscription)
    suspend fun insertSubscriptions(subscriptions: List<Subscription>)
    suspend fun updateSubscription(subscription: Subscription)
    suspend fun deleteSubscription(subscription: Subscription)
    suspend fun deleteSubscriptionById(id: String)
    suspend fun deleteAllSubscriptions()
    
    // Business logic queries
    fun getActiveSubscriptions(): Flow<List<Subscription>>
    fun getInactiveSubscriptions(): Flow<List<Subscription>>
    fun getSubscriptionsByCategory(categoryId: String): Flow<List<Subscription>>
    fun getTrialSubscriptions(): Flow<List<Subscription>>
    fun getUpcomingRenewals(withinDays: Int): Flow<List<Subscription>>
    fun getTrialsEndingSoon(withinDays: Int): Flow<List<Subscription>>
    fun searchSubscriptions(searchQuery: String): Flow<List<Subscription>>
    fun getSubscriptionsSorted(sortBy: String): Flow<List<Subscription>>
    
    // Analytics queries
    fun getActiveSubscriptionCount(): Flow<Int>
    fun getTrialSubscriptionCount(): Flow<Int>
    fun getTotalMonthlyCost(currency: Currency): Flow<Double>
    fun getTotalYearlyCost(currency: Currency): Flow<Double>
    fun getMonthlyCostByCategory(currency: Currency): Flow<Map<String, Double>>
    
    // Subscription management operations
    suspend fun updateSubscriptionActiveStatus(id: String, isActive: Boolean)
    suspend fun updateSubscriptionRenewalDate(id: String, nextRenewalDate: LocalDate)
    suspend fun endTrialPeriod(id: String)
}