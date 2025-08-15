package com.subscriptionmanager.data.repository

import com.subscriptionmanager.data.local.database.dao.CategoryDao
import com.subscriptionmanager.data.local.database.dao.SubscriptionDao
import com.subscriptionmanager.data.mapper.toDomainModel
import com.subscriptionmanager.data.mapper.toDomainModelMap
import com.subscriptionmanager.data.mapper.toDomainModels
import com.subscriptionmanager.data.mapper.toDomainModelSafe
import com.subscriptionmanager.data.mapper.toEntity
import com.subscriptionmanager.domain.model.Subscription
import com.subscriptionmanager.domain.repository.SubscriptionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Currency
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of SubscriptionRepository using Room database
 */
@Singleton
class SubscriptionRepositoryImpl @Inject constructor(
    private val subscriptionDao: SubscriptionDao,
    private val categoryDao: CategoryDao
) : SubscriptionRepository {

    // Basic CRUD operations

    override fun getAllSubscriptions(): Flow<List<Subscription>> {
        return combine(
            subscriptionDao.getAllSubscriptions(),
            categoryDao.getAllCategories()
        ) { subscriptions, categories ->
            println("SubscriptionRepository: Found ${subscriptions.size} subscriptions and ${categories.size} categories")
            val categoryMap = categories.toDomainModelMap()
            subscriptions.toDomainModels(categoryMap)
        }
    }

    override fun getSubscriptionById(id: String): Flow<Subscription?> {
        return combine(
            subscriptionDao.getSubscriptionById(id),
            categoryDao.getAllCategories()
        ) { subscription, categories ->
            if (subscription != null) {
                val categoryMap = categories.toDomainModelMap()
                val category = categoryMap[subscription.categoryId]
                subscription.toDomainModelSafe(category)
            } else {
                null
            }
        }
    }

    override suspend fun getSubscriptionByIdSync(id: String): Subscription? {
        val subscriptionEntity = subscriptionDao.getSubscriptionByIdSync(id) ?: return null
        val categoryEntity = categoryDao.getCategoryByIdSync(subscriptionEntity.categoryId) ?: return null
        return subscriptionEntity.toDomainModelSafe(categoryEntity.toDomainModel())
    }

    override suspend fun insertSubscription(subscription: Subscription) {
        subscriptionDao.insertSubscription(subscription.toEntity())
    }

    override suspend fun insertSubscriptions(subscriptions: List<Subscription>) {
        subscriptionDao.insertSubscriptions(subscriptions.map { it.toEntity() })
    }

    override suspend fun updateSubscription(subscription: Subscription) {
        subscriptionDao.updateSubscription(subscription.toEntity())
    }

    override suspend fun deleteSubscription(subscription: Subscription) {
        subscriptionDao.deleteSubscription(subscription.toEntity())
    }

    override suspend fun deleteSubscriptionById(id: String) {
        subscriptionDao.deleteSubscriptionById(id)
    }

    override suspend fun deleteAllSubscriptions() {
        subscriptionDao.deleteAllSubscriptions()
    }

    // Business logic queries

    override fun getActiveSubscriptions(): Flow<List<Subscription>> {
        return combine(
            subscriptionDao.getActiveSubscriptions(),
            categoryDao.getAllCategories()
        ) { subscriptions, categories ->
            val categoryMap = categories.toDomainModelMap()
            subscriptions.toDomainModels(categoryMap)
        }
    }

    override fun getInactiveSubscriptions(): Flow<List<Subscription>> {
        return combine(
            subscriptionDao.getInactiveSubscriptions(),
            categoryDao.getAllCategories()
        ) { subscriptions, categories ->
            val categoryMap = categories.toDomainModelMap()
            subscriptions.toDomainModels(categoryMap)
        }
    }

    override fun getSubscriptionsByCategory(categoryId: String): Flow<List<Subscription>> {
        return combine(
            subscriptionDao.getSubscriptionsByCategory(categoryId),
            categoryDao.getAllCategories()
        ) { subscriptions, categories ->
            val categoryMap = categories.toDomainModelMap()
            subscriptions.toDomainModels(categoryMap)
        }
    }

    override fun getTrialSubscriptions(): Flow<List<Subscription>> {
        return combine(
            subscriptionDao.getTrialSubscriptions(),
            categoryDao.getAllCategories()
        ) { subscriptions, categories ->
            val categoryMap = categories.toDomainModelMap()
            subscriptions.toDomainModels(categoryMap)
        }
    }

    override fun getUpcomingRenewals(withinDays: Int): Flow<List<Subscription>> {
        val startDate = LocalDate.now()
        val endDate = startDate.plusDays(withinDays.toLong())
        
        return combine(
            subscriptionDao.getUpcomingRenewals(startDate, endDate),
            categoryDao.getAllCategories()
        ) { subscriptions, categories ->
            val categoryMap = categories.toDomainModelMap()
            subscriptions.toDomainModels(categoryMap)
        }
    }

    override fun getTrialsEndingSoon(withinDays: Int): Flow<List<Subscription>> {
        val startDate = LocalDate.now()
        val endDate = startDate.plusDays(withinDays.toLong())
        
        return combine(
            subscriptionDao.getTrialsEndingSoon(startDate, endDate),
            categoryDao.getAllCategories()
        ) { subscriptions, categories ->
            val categoryMap = categories.toDomainModelMap()
            subscriptions.toDomainModels(categoryMap)
        }
    }

    override fun searchSubscriptions(searchQuery: String): Flow<List<Subscription>> {
        return combine(
            subscriptionDao.searchSubscriptions(searchQuery),
            categoryDao.getAllCategories()
        ) { subscriptions, categories ->
            val categoryMap = categories.toDomainModelMap()
            subscriptions.toDomainModels(categoryMap)
        }
    }

    override fun getSubscriptionsSorted(sortBy: String): Flow<List<Subscription>> {
        return combine(
            subscriptionDao.getSubscriptionsSorted(sortBy),
            categoryDao.getAllCategories()
        ) { subscriptions, categories ->
            val categoryMap = categories.toDomainModelMap()
            subscriptions.toDomainModels(categoryMap)
        }
    }

    // Analytics queries

    override fun getActiveSubscriptionCount(): Flow<Int> {
        return subscriptionDao.getActiveSubscriptionCount()
    }

    override fun getTrialSubscriptionCount(): Flow<Int> {
        return subscriptionDao.getTrialSubscriptionCount()
    }

    override fun getTotalMonthlyCost(currency: Currency): Flow<Double> {
        return subscriptionDao.getTotalMonthlyCostByCurrency(currency.currencyCode)
            .map { it ?: 0.0 }
    }

    override fun getTotalYearlyCost(currency: Currency): Flow<Double> {
        return subscriptionDao.getTotalYearlyCostByCurrency(currency.currencyCode)
            .map { it ?: 0.0 }
    }

    override fun getMonthlyCostByCategory(currency: Currency): Flow<Map<String, Double>> {
        return subscriptionDao.getMonthlyCostByCategory(currency.currencyCode)
            .map { results ->
                results.associate { it.categoryId to it.totalCost }
            }
    }

    // Subscription management operations

    override suspend fun updateSubscriptionActiveStatus(id: String, isActive: Boolean) {
        subscriptionDao.updateSubscriptionActiveStatus(id, isActive, LocalDateTime.now())
    }

    override suspend fun updateSubscriptionRenewalDate(id: String, nextRenewalDate: LocalDate) {
        subscriptionDao.updateSubscriptionRenewalDate(id, nextRenewalDate, LocalDateTime.now())
    }

    override suspend fun endTrialPeriod(id: String) {
        subscriptionDao.endTrialPeriod(id, LocalDateTime.now())
    }
}