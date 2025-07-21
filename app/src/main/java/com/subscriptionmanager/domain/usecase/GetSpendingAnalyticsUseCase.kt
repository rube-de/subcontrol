package com.subscriptionmanager.domain.usecase

import com.subscriptionmanager.domain.model.Money
import com.subscriptionmanager.domain.model.Subscription
import com.subscriptionmanager.domain.repository.SubscriptionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth
import java.util.Currency
import javax.inject.Inject

/**
 * Use case for calculating spending analytics including monthly and yearly totals
 */
class GetSpendingAnalyticsUseCase @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository
) {
    
    /**
     * Gets comprehensive spending analytics for the specified currency
     */
    operator fun invoke(currency: Currency): Flow<SpendingAnalytics> {
        return subscriptionRepository.getAllSubscriptions().map { subscriptions ->
            val filteredSubscriptions = subscriptions.filter { it.cost.currency == currency }
            
            SpendingAnalytics(
                currentMonthSpending = calculateCurrentMonthSpending(filteredSubscriptions),
                monthlySpendingHistory = calculateMonthlySpendingHistory(filteredSubscriptions),
                currentYearSpending = calculateCurrentYearSpending(filteredSubscriptions),
                yearlySpendingHistory = calculateYearlySpendingHistory(filteredSubscriptions),
                totalActiveMonthlySpending = calculateTotalActiveMonthlySpending(filteredSubscriptions),
                totalActiveYearlySpending = calculateTotalActiveYearlySpending(filteredSubscriptions),
                currency = currency
            )
        }
    }
    
    private fun calculateCurrentMonthSpending(subscriptions: List<Subscription>): Money {
        val currentMonth = YearMonth.now()
        return subscriptions
            .filter { it.isActive }
            .filter { isSubscriptionActiveInMonth(it, currentMonth) }
            .map { it.monthlyEquivalent }
            .fold(Money.zero(subscriptions.firstOrNull()?.cost?.currency ?: Currency.getInstance("USD"))) { acc, money ->
                acc + money
            }
    }
    
    private fun calculateMonthlySpendingHistory(subscriptions: List<Subscription>): Map<YearMonth, Money> {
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
    
    private fun calculateCurrentYearSpending(subscriptions: List<Subscription>): Money {
        val currentYear = LocalDate.now().year
        return subscriptions
            .filter { it.isActive }
            .filter { isSubscriptionActiveInYear(it, currentYear) }
            .map { it.yearlyEquivalent }
            .fold(Money.zero(subscriptions.firstOrNull()?.cost?.currency ?: Currency.getInstance("USD"))) { acc, money ->
                acc + money
            }
    }
    
    private fun calculateYearlySpendingHistory(subscriptions: List<Subscription>): Map<Int, Money> {
        val currentYear = LocalDate.now().year
        val yearsToAnalyze = (0..2).map { currentYear - it }
        
        return yearsToAnalyze.associateWith { year ->
            subscriptions
                .filter { isSubscriptionActiveInYear(it, year) }
                .map { it.yearlyEquivalent }
                .fold(Money.zero(subscriptions.firstOrNull()?.cost?.currency ?: Currency.getInstance("USD"))) { acc, money ->
                    acc + money
                }
        }
    }
    
    private fun calculateTotalActiveMonthlySpending(subscriptions: List<Subscription>): Money {
        return subscriptions
            .filter { it.isActive }
            .map { it.monthlyEquivalent }
            .fold(Money.zero(subscriptions.firstOrNull()?.cost?.currency ?: Currency.getInstance("USD"))) { acc, money ->
                acc + money
            }
    }
    
    private fun calculateTotalActiveYearlySpending(subscriptions: List<Subscription>): Money {
        return subscriptions
            .filter { it.isActive }
            .map { it.yearlyEquivalent }
            .fold(Money.zero(subscriptions.firstOrNull()?.cost?.currency ?: Currency.getInstance("USD"))) { acc, money ->
                acc + money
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
    
    private fun isSubscriptionActiveInYear(subscription: Subscription, year: Int): Boolean {
        val subscriptionStartYear = subscription.createdAt.year
        val subscriptionEndYear = if (subscription.isActive) {
            LocalDate.now().year
        } else {
            subscription.updatedAt.year
        }
        
        return year >= subscriptionStartYear && year <= subscriptionEndYear
    }
}

/**
 * Data class representing comprehensive spending analytics
 */
data class SpendingAnalytics(
    val currentMonthSpending: Money,
    val monthlySpendingHistory: Map<YearMonth, Money>,
    val currentYearSpending: Money,
    val yearlySpendingHistory: Map<Int, Money>,
    val totalActiveMonthlySpending: Money,
    val totalActiveYearlySpending: Money,
    val currency: Currency
)