package com.subscriptionmanager.presentation.ui.subscriptions

import com.subscriptionmanager.domain.model.Subscription

/**
 * UI state for the subscription list screen
 */
sealed class SubscriptionListUiState {
    /**
     * Loading state while data is being fetched
     */
    object Loading : SubscriptionListUiState()
    
    /**
     * Success state with subscription list data
     */
    data class Success(
        val subscriptions: List<Subscription>,
        val filteredSubscriptions: List<Subscription>,
        val searchQuery: String,
        val sortOption: SortOption,
        val isSearchActive: Boolean
    ) : SubscriptionListUiState()
    
    /**
     * Error state with error message
     */
    data class Error(val message: String) : SubscriptionListUiState()
}

/**
 * Available sorting options for subscription list
 */
enum class SortOption(val displayName: String) {
    NAME_ASC("Name (A-Z)"),
    NAME_DESC("Name (Z-A)"),
    COST_ASC("Cost (Low to High)"),
    COST_DESC("Cost (High to Low)"),
    RENEWAL_DATE_ASC("Renewal Date (Earliest)"),
    RENEWAL_DATE_DESC("Renewal Date (Latest)"),
    CREATED_DATE_ASC("Date Added (Oldest)"),
    CREATED_DATE_DESC("Date Added (Newest)")
}