package com.subscriptionmanager.presentation.ui.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.subscriptionmanager.domain.usecase.GetCategoryAnalyticsUseCase
import com.subscriptionmanager.domain.usecase.GetSpendingAnalyticsUseCase
import com.subscriptionmanager.domain.usecase.GetSpendingTrendsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.Currency
import javax.inject.Inject

/**
 * ViewModel for the analytics screen
 */
@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val getSpendingAnalyticsUseCase: GetSpendingAnalyticsUseCase,
    private val getCategoryAnalyticsUseCase: GetCategoryAnalyticsUseCase,
    private val getSpendingTrendsUseCase: GetSpendingTrendsUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<AnalyticsUiState>(AnalyticsUiState.Loading)
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()
    
    private val _selectedTimePeriod = MutableStateFlow(TimePeriod.MONTHLY)
    val selectedTimePeriod: StateFlow<TimePeriod> = _selectedTimePeriod.asStateFlow()
    
    private var currentCurrency = Currency.getInstance("USD")
    
    init {
        loadAnalyticsData()
    }
    
    /**
     * Loads comprehensive analytics data
     */
    fun loadAnalyticsData() {
        _uiState.value = AnalyticsUiState.Loading
        
        viewModelScope.launch {
            combine(
                getSpendingAnalyticsUseCase(currentCurrency),
                getCategoryAnalyticsUseCase(currentCurrency),
                getSpendingTrendsUseCase(currentCurrency)
            ) { spendingAnalytics, categoryAnalytics, spendingTrends ->
                AnalyticsData(
                    spendingAnalytics = spendingAnalytics,
                    categoryAnalytics = categoryAnalytics,
                    spendingTrends = spendingTrends,
                    selectedTimePeriod = _selectedTimePeriod.value,
                    currency = currentCurrency
                )
            }
                .catch { throwable ->
                    _uiState.value = AnalyticsUiState.Error(
                        throwable.message ?: "An unexpected error occurred while loading analytics"
                    )
                }
                .collect { analyticsData ->
                    _uiState.value = AnalyticsUiState.Success(analyticsData)
                }
        }
    }
    
    /**
     * Updates the time period filter and reloads data
     */
    fun updateTimePeriod(timePeriod: TimePeriod) {
        if (_selectedTimePeriod.value != timePeriod) {
            _selectedTimePeriod.value = timePeriod
            // Update the current success state with new time period
            val currentState = _uiState.value
            if (currentState is AnalyticsUiState.Success) {
                _uiState.value = AnalyticsUiState.Success(
                    currentState.data.copy(selectedTimePeriod = timePeriod)
                )
            }
        }
    }
    
    /**
     * Updates the currency and reloads data
     */
    fun updateCurrency(currency: Currency) {
        if (currentCurrency != currency) {
            currentCurrency = currency
            loadAnalyticsData()
        }
    }
    
    /**
     * Refreshes analytics data (for pull-to-refresh)
     */
    fun refresh() {
        loadAnalyticsData()
    }
    
    /**
     * Gets the current currency
     */
    fun getCurrentCurrency(): Currency = currentCurrency
    
    /**
     * Gets spending data based on selected time period
     */
    fun getSpendingDataForPeriod(): Map<String, Double> {
        val currentState = _uiState.value
        if (currentState is AnalyticsUiState.Success) {
            return when (_selectedTimePeriod.value) {
                TimePeriod.MONTHLY -> {
                    currentState.data.spendingAnalytics.monthlySpendingHistory
                        .mapKeys { it.key.toString() }
                        .mapValues { it.value.toDouble() }
                }
                TimePeriod.YEARLY -> {
                    currentState.data.spendingAnalytics.yearlySpendingHistory
                        .mapKeys { it.key.toString() }
                        .mapValues { it.value.toDouble() }
                }
            }
        }
        return emptyMap()
    }
    
    /**
     * Gets category breakdown data for pie chart
     */
    fun getCategoryBreakdownData(): Map<String, Double> {
        val currentState = _uiState.value
        if (currentState is AnalyticsUiState.Success) {
            return currentState.data.categoryAnalytics.categoryBreakdown
                .mapKeys { it.key.name }
                .mapValues { it.value.toDouble() }
        }
        return emptyMap()
    }
    
    /**
     * Gets trend data for line chart
     */
    fun getTrendData(): List<Pair<String, Double>> {
        val currentState = _uiState.value
        if (currentState is AnalyticsUiState.Success) {
            return when (_selectedTimePeriod.value) {
                TimePeriod.MONTHLY -> {
                    currentState.data.spendingTrends.monthlyTrends.map { trendPoint ->
                        trendPoint.period to trendPoint.spending.toDouble()
                    }
                }
                TimePeriod.YEARLY -> {
                    currentState.data.spendingTrends.yearlyTrends.map { trendPoint ->
                        trendPoint.period to trendPoint.spending.toDouble()
                    }
                }
            }
        }
        return emptyList()
    }
}