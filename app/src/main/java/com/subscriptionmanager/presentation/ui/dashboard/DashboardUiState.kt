package com.subscriptionmanager.presentation.ui.dashboard

import com.subscriptionmanager.domain.usecase.DashboardData

/**
 * UI state for the dashboard screen
 */
sealed class DashboardUiState {
    /**
     * Loading state while data is being fetched
     */
    object Loading : DashboardUiState()
    
    /**
     * Success state with dashboard data
     */
    data class Success(val data: DashboardData) : DashboardUiState()
    
    /**
     * Error state with error message
     */
    data class Error(val message: String) : DashboardUiState()
}