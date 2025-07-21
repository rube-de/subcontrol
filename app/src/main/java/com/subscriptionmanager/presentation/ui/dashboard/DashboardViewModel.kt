package com.subscriptionmanager.presentation.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.subscriptionmanager.domain.usecase.GetDashboardDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.util.Currency
import javax.inject.Inject

/**
 * ViewModel for the dashboard screen
 */
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getDashboardDataUseCase: GetDashboardDataUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
    
    private var currentCurrency = Currency.getInstance("USD")
    
    init {
        loadDashboardData()
    }
    
    /**
     * Loads dashboard data
     */
    fun loadDashboardData() {
        _uiState.value = DashboardUiState.Loading
        
        viewModelScope.launch {
            getDashboardDataUseCase(currentCurrency)
                .catch { throwable ->
                    _uiState.value = DashboardUiState.Error(
                        throwable.message ?: "An unexpected error occurred"
                    )
                }
                .collect { dashboardData ->
                    _uiState.value = DashboardUiState.Success(dashboardData)
                }
        }
    }
    
    /**
     * Refreshes dashboard data (for pull-to-refresh)
     */
    fun refresh() {
        loadDashboardData()
    }
    
    /**
     * Updates the currency and reloads data
     */
    fun updateCurrency(currency: Currency) {
        if (currentCurrency != currency) {
            currentCurrency = currency
            loadDashboardData()
        }
    }
    
    /**
     * Gets the current currency
     */
    fun getCurrentCurrency(): Currency = currentCurrency
}