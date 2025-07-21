package com.subscriptionmanager.presentation.ui.analytics

import com.subscriptionmanager.domain.usecase.CategoryAnalytics
import com.subscriptionmanager.domain.usecase.SpendingAnalytics
import com.subscriptionmanager.domain.usecase.SpendingTrends
import java.util.Currency

/**
 * UI state for the analytics screen
 */
sealed class AnalyticsUiState {
    /**
     * Loading state while data is being fetched
     */
    object Loading : AnalyticsUiState()
    
    /**
     * Success state with analytics data
     */
    data class Success(val data: AnalyticsData) : AnalyticsUiState()
    
    /**
     * Error state with error message
     */
    data class Error(val message: String) : AnalyticsUiState()
}

/**
 * Comprehensive analytics data for the UI
 */
data class AnalyticsData(
    val spendingAnalytics: SpendingAnalytics,
    val categoryAnalytics: CategoryAnalytics,
    val spendingTrends: SpendingTrends,
    val selectedTimePeriod: TimePeriod,
    val currency: Currency
)

/**
 * Time period filter options for analytics
 */
enum class TimePeriod {
    MONTHLY,
    YEARLY
}