package com.subscriptionmanager.domain.usecase

import com.subscriptionmanager.domain.model.Category
import com.subscriptionmanager.domain.model.Money
import com.subscriptionmanager.domain.model.Subscription
import com.subscriptionmanager.domain.repository.SubscriptionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.YearMonth
import java.util.Currency
import javax.inject.Inject

/**
 * Use case for calculating category-based spending analytics
 */
class GetCategoryAnalyticsUseCase @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository
) {
    
    /**
     * Gets comprehensive category analytics for the specified currency
     */
    operator fun invoke(currency: Currency): Flow<CategoryAnalytics> {
        return subscriptionRepository.getAllSubscriptions().map { subscriptions ->
            val filteredSubscriptions = subscriptions.filter { it.cost.currency == currency }
            
            CategoryAnalytics(
                categoryBreakdown = calculateCategoryBreakdown(filteredSubscriptions),
                categoryMonthlySpending = calculateCategoryMonthlySpending(filteredSubscriptions),
                categoryYearlySpending = calculateCategoryYearlySpending(filteredSubscriptions),
                categoryTrends = calculateCategoryTrends(filteredSubscriptions),
                activeCategoriesCount = calculateActiveCategoriesCount(filteredSubscriptions),
                currency = currency
            )
        }
    }
    
    /**
     * Gets analytics for a specific category
     */
    fun getCategorySpecificAnalytics(categoryId: String, currency: Currency): Flow<CategorySpecificAnalytics> {
        return subscriptionRepository.getSubscriptionsByCategory(categoryId).map { subscriptions ->
            val filteredSubscriptions = subscriptions.filter { it.cost.currency == currency }
            
            CategorySpecificAnalytics(
                category = filteredSubscriptions.firstOrNull()?.category,
                totalMonthlySpending = calculateTotalMonthlySpending(filteredSubscriptions),
                totalYearlySpending = calculateTotalYearlySpending(filteredSubscriptions),
                monthlyHistory = calculateMonthlyHistory(filteredSubscriptions),
                subscriptionCount = filteredSubscriptions.count { it.isActive },
                averageSubscriptionCost = calculateAverageSubscriptionCost(filteredSubscriptions),
                currency = currency
            )
        }
    }
    
    private fun calculateCategoryBreakdown(subscriptions: List<Subscription>): Map<Category, Money> {
        return subscriptions
            .filter { it.isActive }
            .groupBy { it.category }
            .mapValues { (_, categorySubscriptions) ->
                categorySubscriptions
                    .map { it.monthlyEquivalent }
                    .fold(Money.zero(subscriptions.firstOrNull()?.cost?.currency ?: Currency.getInstance("USD"))) { acc, money ->
                        acc + money
                    }
            }
    }
    
    private fun calculateCategoryMonthlySpending(subscriptions: List<Subscription>): Map<Category, Money> {
        return subscriptions
            .filter { it.isActive }
            .groupBy { it.category }
            .mapValues { (_, categorySubscriptions) ->
                categorySubscriptions
                    .map { it.monthlyEquivalent }
                    .fold(Money.zero(subscriptions.firstOrNull()?.cost?.currency ?: Currency.getInstance("USD"))) { acc, money ->
                        acc + money
                    }
            }
    }
    
    private fun calculateCategoryYearlySpending(subscriptions: List<Subscription>): Map<Category, Money> {
        return subscriptions
            .filter { it.isActive }
            .groupBy { it.category }
            .mapValues { (_, categorySubscriptions) ->
                categorySubscriptions
                    .map { it.yearlyEquivalent }
                    .fold(Money.zero(subscriptions.firstOrNull()?.cost?.currency ?: Currency.getInstance("USD"))) { acc, money ->
                        acc + money
                    }
            }
    }
    
    private fun calculateCategoryTrends(subscriptions: List<Subscription>): Map<Category, List<CategoryTrendPoint>> {
        val currentMonth = YearMonth.now()
        val monthsToAnalyze = (0..11).map { currentMonth.minusMonths(it.toLong()) }
        
        return subscriptions
            .groupBy { it.category }
            .mapValues { (_, categorySubscriptions) ->
                monthsToAnalyze.map { month ->
                    val monthlySpending = categorySubscriptions
                        .filter { isSubscriptionActiveInMonth(it, month) }
                        .map { it.monthlyEquivalent }
                        .fold(Money.zero(subscriptions.firstOrNull()?.cost?.currency ?: Currency.getInstance("USD"))) { acc, money ->
                            acc + money
                        }
                    
                    CategoryTrendPoint(
                        month = month,
                        spending = monthlySpending,
                        subscriptionCount = categorySubscriptions.count { 
                            isSubscriptionActiveInMonth(it, month) 
                        }
                    )
                }
            }
    }
    
    private fun calculateActiveCategoriesCount(subscriptions: List<Subscription>): Int {
        return subscriptions
            .filter { it.isActive }
            .map { it.category }
            .distinct()
            .size
    }
    
    private fun calculateTotalMonthlySpending(subscriptions: List<Subscription>): Money {
        return subscriptions
            .filter { it.isActive }
            .map { it.monthlyEquivalent }
            .fold(Money.zero(subscriptions.firstOrNull()?.cost?.currency ?: Currency.getInstance("USD"))) { acc, money ->
                acc + money
            }
    }
    
    private fun calculateTotalYearlySpending(subscriptions: List<Subscription>): Money {
        return subscriptions
            .filter { it.isActive }
            .map { it.yearlyEquivalent }
            .fold(Money.zero(subscriptions.firstOrNull()?.cost?.currency ?: Currency.getInstance("USD"))) { acc, money ->
                acc + money
            }
    }
    
    private fun calculateMonthlyHistory(subscriptions: List<Subscription>): Map<YearMonth, Money> {
        val currentMonth = YearMonth.now()
        val monthsToAnalyze = (0..11).map { currentMonth.minusMonths(it.toLong()) }
        
        return monthsToAnalyze.associateWith { month ->
            subscriptions
                .filter { isSubscriptionActiveInMonth(it, month) }
                .map { it.monthlyEquivalent }
                .fold(Money.zero(subscriptions.firstOrNull()?.cost?.currency ?: Currency.getInstance("USD"))) { acc, money ->
                    acc + money
                }
        }
    }
    
    private fun calculateAverageSubscriptionCost(subscriptions: List<Subscription>): Money {
        val activeSubscriptions = subscriptions.filter { it.isActive }
        return if (activeSubscriptions.isEmpty()) {
            Money.zero(subscriptions.firstOrNull()?.cost?.currency ?: Currency.getInstance("USD"))
        } else {
            val total = activeSubscriptions
                .map { it.monthlyEquivalent }
                .fold(Money.zero(subscriptions.firstOrNull()?.cost?.currency ?: Currency.getInstance("USD"))) { acc, money ->
                    acc + money
                }
            total / activeSubscriptions.size.toDouble()
        }
    }
    
    private fun isSubscriptionActiveInMonth(subscription: Subscription, month: YearMonth): Boolean {
        val subscriptionStart = YearMonth.from(subscription.createdAt)
        val subscriptionEnd = if (subscription.isActive) {
            YearMonth.now()
        } else {
            YearMonth.from(subscription.updatedAt)
        }
        
        return !month.isBefore(subscriptionStart) && !month.isAfter(subscriptionEnd)
    }
}

/**
 * Data class representing comprehensive category analytics
 */
data class CategoryAnalytics(
    val categoryBreakdown: Map<Category, Money>,
    val categoryMonthlySpending: Map<Category, Money>,
    val categoryYearlySpending: Map<Category, Money>,
    val categoryTrends: Map<Category, List<CategoryTrendPoint>>,
    val activeCategoriesCount: Int,
    val currency: Currency
)

/**
 * Data class representing analytics for a specific category
 */
data class CategorySpecificAnalytics(
    val category: Category?,
    val totalMonthlySpending: Money,
    val totalYearlySpending: Money,
    val monthlyHistory: Map<YearMonth, Money>,
    val subscriptionCount: Int,
    val averageSubscriptionCost: Money,
    val currency: Currency
)

/**
 * Data class representing a trend point for category analytics
 */
data class CategoryTrendPoint(
    val month: YearMonth,
    val spending: Money,
    val subscriptionCount: Int
)