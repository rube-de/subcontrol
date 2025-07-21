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
 * Use case for calculating spending trends and historical data
 */
class GetSpendingTrendsUseCase @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository
) {
    
    /**
     * Gets comprehensive spending trends for the specified currency
     */
    operator fun invoke(currency: Currency): Flow<SpendingTrends> {
        return subscriptionRepository.getAllSubscriptions().map { subscriptions ->
            val filteredSubscriptions = subscriptions.filter { it.cost.currency == currency }
            
            SpendingTrends(
                monthlyTrends = calculateMonthlyTrends(filteredSubscriptions),
                yearlyTrends = calculateYearlyTrends(filteredSubscriptions),
                growthRate = calculateGrowthRate(filteredSubscriptions),
                subscriptionCountTrends = calculateSubscriptionCountTrends(filteredSubscriptions),
                averageMonthlySpending = calculateAverageMonthlySpending(filteredSubscriptions),
                peakSpendingMonth = findPeakSpendingMonth(filteredSubscriptions),
                lowestSpendingMonth = findLowestSpendingMonth(filteredSubscriptions),
                currency = currency
            )
        }
    }
    
    /**
     * Gets spending trends for a specific time period
     */
    fun getTrendsForPeriod(
        currency: Currency,
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<PeriodSpendingTrends> {
        return subscriptionRepository.getAllSubscriptions().map { subscriptions ->
            val filteredSubscriptions = subscriptions
                .filter { it.cost.currency == currency }
                .filter { isSubscriptionActiveInPeriod(it, startDate, endDate) }
            
            PeriodSpendingTrends(
                startDate = startDate,
                endDate = endDate,
                totalSpending = calculateTotalSpendingForPeriod(filteredSubscriptions, startDate, endDate),
                monthlyBreakdown = calculateMonthlyBreakdownForPeriod(filteredSubscriptions, startDate, endDate),
                subscriptionChanges = calculateSubscriptionChanges(filteredSubscriptions, startDate, endDate),
                averageMonthlySpending = calculateAverageForPeriod(filteredSubscriptions, startDate, endDate),
                currency = currency
            )
        }
    }
    
    private fun calculateMonthlyTrends(subscriptions: List<Subscription>): List<TrendPoint> {
        val currentMonth = YearMonth.now()
        val monthsToAnalyze = (0..11).map { currentMonth.minusMonths(it.toLong()) }.reversed()
        
        return monthsToAnalyze.map { month ->
            val monthlySpending = subscriptions
                .filter { isSubscriptionActiveInMonth(it, month) }
                .map { it.monthlyEquivalent }
                .fold(Money.zero(subscriptions.firstOrNull()?.cost?.currency ?: Currency.getInstance("USD"))) { acc, money ->
                    acc + money
                }
            
            val subscriptionCount = subscriptions.count { isSubscriptionActiveInMonth(it, month) }
            
            TrendPoint(
                period = month.toString(),
                spending = monthlySpending,
                subscriptionCount = subscriptionCount,
                date = month.atDay(1)
            )
        }
    }
    
    private fun calculateYearlyTrends(subscriptions: List<Subscription>): List<TrendPoint> {
        val currentYear = LocalDate.now().year
        val yearsToAnalyze = (0..2).map { currentYear - it }.reversed()
        
        return yearsToAnalyze.map { year ->
            val yearlySpending = subscriptions
                .filter { isSubscriptionActiveInYear(it, year) }
                .map { it.yearlyEquivalent }
                .fold(Money.zero(subscriptions.firstOrNull()?.cost?.currency ?: Currency.getInstance("USD"))) { acc, money ->
                    acc + money
                }
            
            val subscriptionCount = subscriptions.count { isSubscriptionActiveInYear(it, year) }
            
            TrendPoint(
                period = year.toString(),
                spending = yearlySpending,
                subscriptionCount = subscriptionCount,
                date = LocalDate.of(year, 1, 1)
            )
        }
    }
    
    private fun calculateGrowthRate(subscriptions: List<Subscription>): Double {
        val currentMonth = YearMonth.now()
        val previousMonth = currentMonth.minusMonths(1)
        
        val currentSpending = subscriptions
            .filter { isSubscriptionActiveInMonth(it, currentMonth) }
            .map { it.monthlyEquivalent }
            .fold(Money.zero(subscriptions.firstOrNull()?.cost?.currency ?: Currency.getInstance("USD"))) { acc, money ->
                acc + money
            }
        
        val previousSpending = subscriptions
            .filter { isSubscriptionActiveInMonth(it, previousMonth) }
            .map { it.monthlyEquivalent }
            .fold(Money.zero(subscriptions.firstOrNull()?.cost?.currency ?: Currency.getInstance("USD"))) { acc, money ->
                acc + money
            }
        
        return if (previousSpending.toDouble() > 0) {
            ((currentSpending.toDouble() - previousSpending.toDouble()) / previousSpending.toDouble()) * 100
        } else {
            0.0
        }
    }
    
    private fun calculateSubscriptionCountTrends(subscriptions: List<Subscription>): List<SubscriptionCountTrend> {
        val currentMonth = YearMonth.now()
        val monthsToAnalyze = (0..11).map { currentMonth.minusMonths(it.toLong()) }.reversed()
        
        return monthsToAnalyze.map { month ->
            val activeCount = subscriptions.count { 
                isSubscriptionActiveInMonth(it, month) && it.isActive 
            }
            val trialCount = subscriptions.count { 
                isSubscriptionActiveInMonth(it, month) && it.isTrialPeriod 
            }
            val totalCount = subscriptions.count { isSubscriptionActiveInMonth(it, month) }
            
            SubscriptionCountTrend(
                month = month,
                activeSubscriptions = activeCount,
                trialSubscriptions = trialCount,
                totalSubscriptions = totalCount
            )
        }
    }
    
    private fun calculateAverageMonthlySpending(subscriptions: List<Subscription>): Money {
        val monthlyTrends = calculateMonthlyTrends(subscriptions)
        val totalSpending = monthlyTrends
            .map { it.spending }
            .fold(Money.zero(subscriptions.firstOrNull()?.cost?.currency ?: Currency.getInstance("USD"))) { acc, money ->
                acc + money
            }
        
        return if (monthlyTrends.isNotEmpty()) {
            totalSpending / monthlyTrends.size.toDouble()
        } else {
            Money.zero(subscriptions.firstOrNull()?.cost?.currency ?: Currency.getInstance("USD"))
        }
    }
    
    private fun findPeakSpendingMonth(subscriptions: List<Subscription>): TrendPoint? {
        return calculateMonthlyTrends(subscriptions).maxByOrNull { it.spending.toDouble() }
    }
    
    private fun findLowestSpendingMonth(subscriptions: List<Subscription>): TrendPoint? {
        return calculateMonthlyTrends(subscriptions).minByOrNull { it.spending.toDouble() }
    }
    
    private fun calculateTotalSpendingForPeriod(
        subscriptions: List<Subscription>,
        startDate: LocalDate,
        endDate: LocalDate
    ): Money {
        return subscriptions
            .filter { isSubscriptionActiveInPeriod(it, startDate, endDate) }
            .map { calculateSpendingForPeriod(it, startDate, endDate) }
            .fold(Money.zero(subscriptions.firstOrNull()?.cost?.currency ?: Currency.getInstance("USD"))) { acc, money ->
                acc + money
            }
    }
    
    private fun calculateMonthlyBreakdownForPeriod(
        subscriptions: List<Subscription>,
        startDate: LocalDate,
        endDate: LocalDate
    ): Map<YearMonth, Money> {
        val startMonth = YearMonth.from(startDate)
        val endMonth = YearMonth.from(endDate)
        val months = generateSequence(startMonth) { it.plusMonths(1) }
            .takeWhile { !it.isAfter(endMonth) }
            .toList()
        
        return months.associateWith { month ->
            subscriptions
                .filter { isSubscriptionActiveInMonth(it, month) }
                .map { it.monthlyEquivalent }
                .fold(Money.zero(subscriptions.firstOrNull()?.cost?.currency ?: Currency.getInstance("USD"))) { acc, money ->
                    acc + money
                }
        }
    }
    
    private fun calculateSubscriptionChanges(
        subscriptions: List<Subscription>,
        startDate: LocalDate,
        endDate: LocalDate
    ): SubscriptionChanges {
        val addedSubscriptions = subscriptions.count { 
            it.createdAt.toLocalDate().let { createdDate ->
                !createdDate.isBefore(startDate) && !createdDate.isAfter(endDate)
            }
        }
        
        val cancelledSubscriptions = subscriptions.count { 
            !it.isActive && it.updatedAt.toLocalDate().let { updatedDate ->
                !updatedDate.isBefore(startDate) && !updatedDate.isAfter(endDate)
            }
        }
        
        return SubscriptionChanges(
            added = addedSubscriptions,
            cancelled = cancelledSubscriptions,
            netChange = addedSubscriptions - cancelledSubscriptions
        )
    }
    
    private fun calculateAverageForPeriod(
        subscriptions: List<Subscription>,
        startDate: LocalDate,
        endDate: LocalDate
    ): Money {
        val monthlyBreakdown = calculateMonthlyBreakdownForPeriod(subscriptions, startDate, endDate)
        val totalSpending = monthlyBreakdown.values
            .fold(Money.zero(subscriptions.firstOrNull()?.cost?.currency ?: Currency.getInstance("USD"))) { acc, money ->
                acc + money
            }
        
        return if (monthlyBreakdown.isNotEmpty()) {
            totalSpending / monthlyBreakdown.size.toDouble()
        } else {
            Money.zero(subscriptions.firstOrNull()?.cost?.currency ?: Currency.getInstance("USD"))
        }
    }
    
    private fun calculateSpendingForPeriod(
        subscription: Subscription,
        startDate: LocalDate,
        endDate: LocalDate
    ): Money {
        val startMonth = YearMonth.from(startDate)
        val endMonth = YearMonth.from(endDate)
        val monthsInPeriod = generateSequence(startMonth) { it.plusMonths(1) }
            .takeWhile { !it.isAfter(endMonth) }
            .count { isSubscriptionActiveInMonth(subscription, it) }
        
        return subscription.monthlyEquivalent * monthsInPeriod.toDouble()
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
    
    private fun isSubscriptionActiveInPeriod(
        subscription: Subscription,
        startDate: LocalDate,
        endDate: LocalDate
    ): Boolean {
        val subscriptionStart = subscription.createdAt.toLocalDate()
        val subscriptionEnd = if (subscription.isActive) {
            LocalDate.now()
        } else {
            subscription.updatedAt.toLocalDate()
        }
        
        return !(subscriptionEnd.isBefore(startDate) || subscriptionStart.isAfter(endDate))
    }
}

/**
 * Data class representing comprehensive spending trends
 */
data class SpendingTrends(
    val monthlyTrends: List<TrendPoint>,
    val yearlyTrends: List<TrendPoint>,
    val growthRate: Double,
    val subscriptionCountTrends: List<SubscriptionCountTrend>,
    val averageMonthlySpending: Money,
    val peakSpendingMonth: TrendPoint?,
    val lowestSpendingMonth: TrendPoint?,
    val currency: Currency
)

/**
 * Data class representing spending trends for a specific period
 */
data class PeriodSpendingTrends(
    val startDate: LocalDate,
    val endDate: LocalDate,
    val totalSpending: Money,
    val monthlyBreakdown: Map<YearMonth, Money>,
    val subscriptionChanges: SubscriptionChanges,
    val averageMonthlySpending: Money,
    val currency: Currency
)

/**
 * Data class representing a trend point in time
 */
data class TrendPoint(
    val period: String,
    val spending: Money,
    val subscriptionCount: Int,
    val date: LocalDate
)

/**
 * Data class representing subscription count trends
 */
data class SubscriptionCountTrend(
    val month: YearMonth,
    val activeSubscriptions: Int,
    val trialSubscriptions: Int,
    val totalSubscriptions: Int
)

/**
 * Data class representing subscription changes in a period
 */
data class SubscriptionChanges(
    val added: Int,
    val cancelled: Int,
    val netChange: Int
)