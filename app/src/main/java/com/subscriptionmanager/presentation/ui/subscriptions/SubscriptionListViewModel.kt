package com.subscriptionmanager.presentation.ui.subscriptions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.subscriptionmanager.domain.model.Subscription
import com.subscriptionmanager.domain.repository.SubscriptionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the subscription list screen
 */
@HiltViewModel
class SubscriptionListViewModel @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<SubscriptionListUiState>(SubscriptionListUiState.Loading)
    val uiState: StateFlow<SubscriptionListUiState> = _uiState.asStateFlow()
    
    private val _searchQuery = MutableStateFlow("")
    private val _sortOption = MutableStateFlow(SortOption.NAME_ASC)
    private val _isSearchActive = MutableStateFlow(false)
    
    init {
        loadSubscriptions()
    }
    
    /**
     * Loads subscription data and applies current filters/sorting
     */
    private fun loadSubscriptions() {
        _uiState.value = SubscriptionListUiState.Loading
        
        viewModelScope.launch {
            try {
                combine(
                    subscriptionRepository.getAllSubscriptions(),
                    _searchQuery,
                    _sortOption,
                    _isSearchActive
                ) { subscriptions, query, sortOption, isSearchActive ->
                    println("SubscriptionListViewModel: Loaded ${subscriptions.size} subscriptions")
                    
                    val filteredSubscriptions = if (query.isBlank()) {
                        subscriptions
                    } else {
                        filterSubscriptions(subscriptions, query)
                    }
                    
                    val sortedSubscriptions = sortSubscriptions(filteredSubscriptions, sortOption)
                    
                    SubscriptionListUiState.Success(
                        subscriptions = subscriptions,
                        filteredSubscriptions = sortedSubscriptions,
                        searchQuery = query,
                        sortOption = sortOption,
                        isSearchActive = isSearchActive
                    )
                }
                    .catch { throwable ->
                        println("SubscriptionListViewModel: Error loading subscriptions: ${throwable.message}")
                        _uiState.value = SubscriptionListUiState.Error(
                            throwable.message ?: "An unexpected error occurred"
                        )
                    }
                    .collect { state ->
                        println("SubscriptionListViewModel: State updated to ${state::class.simpleName}")
                        _uiState.value = state
                    }
            } catch (e: Exception) {
                println("SubscriptionListViewModel: Exception in loadSubscriptions: ${e.message}")
                _uiState.value = SubscriptionListUiState.Error(
                    e.message ?: "Failed to load subscriptions"
                )
            }
        }
    }
    
    /**
     * Updates the search query and filters subscriptions
     */
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }
    
    /**
     * Activates or deactivates search mode
     */
    fun setSearchActive(isActive: Boolean) {
        _isSearchActive.value = isActive
        if (!isActive) {
            _searchQuery.value = ""
        }
    }
    
    /**
     * Updates the sort option
     */
    fun updateSortOption(sortOption: SortOption) {
        _sortOption.value = sortOption
    }
    
    /**
     * Refreshes the subscription list
     */
    fun refresh() {
        loadSubscriptions()
    }
    
    /**
     * Filters subscriptions based on search query
     */
    private fun filterSubscriptions(subscriptions: List<Subscription>, query: String): List<Subscription> {
        val lowercaseQuery = query.lowercase()
        return subscriptions.filter { subscription ->
            subscription.name.lowercase().contains(lowercaseQuery) ||
            subscription.description?.lowercase()?.contains(lowercaseQuery) == true ||
            subscription.category.name.lowercase().contains(lowercaseQuery)
        }
    }
    
    /**
     * Sorts subscriptions based on the selected sort option
     */
    private fun sortSubscriptions(subscriptions: List<Subscription>, sortOption: SortOption): List<Subscription> {
        return when (sortOption) {
            SortOption.NAME_ASC -> subscriptions.sortedBy { it.name.lowercase() }
            SortOption.NAME_DESC -> subscriptions.sortedByDescending { it.name.lowercase() }
            SortOption.COST_ASC -> subscriptions.sortedBy { it.cost.amount }
            SortOption.COST_DESC -> subscriptions.sortedByDescending { it.cost.amount }
            SortOption.RENEWAL_DATE_ASC -> subscriptions.sortedBy { it.nextRenewalDate }
            SortOption.RENEWAL_DATE_DESC -> subscriptions.sortedByDescending { it.nextRenewalDate }
            SortOption.CREATED_DATE_ASC -> subscriptions.sortedBy { it.createdAt }
            SortOption.CREATED_DATE_DESC -> subscriptions.sortedByDescending { it.createdAt }
        }
    }
    
    /**
     * Gets the current search query
     */
    fun getCurrentSearchQuery(): String = _searchQuery.value
    
    /**
     * Gets the current sort option
     */
    fun getCurrentSortOption(): SortOption = _sortOption.value
    
    /**
     * Checks if search is currently active
     */
    fun isSearchActive(): Boolean = _isSearchActive.value
}