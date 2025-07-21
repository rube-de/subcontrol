package com.subscriptionmanager.domain.usecase

import com.subscriptionmanager.domain.model.Subscription
import com.subscriptionmanager.domain.repository.SubscriptionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.Currency
import javax.inject.Inject

/**
 * Use case to aggregate subscription data for the dashboard
 */
class GetDashboardDataUseCase @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository
) {
    
    /**
     * Gets aggregated dashboard data
     */
    operator fun invoke(currency: Currency = Currency.getInstance("USD")): Flow<DashboardData> {
        return combine(
            subscriptionRepository.getActiveSubscriptions(),
            subscriptionRepository.getUpcomingRenewals(30),
            subscriptionRepository.getTrialsEndingSoon(7),
            subscriptionRepository.getTotalMonthlyCost(currency),
            subscriptionRepository.getTotalYearlyCost(currency)
        ) { activeSubscriptions, upcomingRenewals, trialsEndingSoon, monthlyTotal, yearlyTotal ->
            DashboardData(
                totalMonthlySpend = monthlyTotal,
                totalYearlySpend = yearlyTotal,
                activeSubscriptionsCount = activeSubscriptions.size,
                upcomingRenewals = upcomingRenewals,
                trialsEndingSoon = trialsEndingSoon,
                currency = currency
            )
        }
    }
}

/**
 * Data class representing dashboard information
 */
data class DashboardData(
    val totalMonthlySpend: Double,
    val totalYearlySpend: Double,
    val activeSubscriptionsCount: Int,
    val upcomingRenewals: List<Subscription>,
    val trialsEndingSoon: List<Subscription>,
    val currency: Currency
)