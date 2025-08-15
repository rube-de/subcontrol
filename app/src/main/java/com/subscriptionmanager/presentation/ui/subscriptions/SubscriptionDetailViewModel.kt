package com.subscriptionmanager.presentation.ui.subscriptions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.subscriptionmanager.domain.model.BillingCycle
import com.subscriptionmanager.domain.model.Category
import com.subscriptionmanager.domain.model.Money
import com.subscriptionmanager.domain.model.Subscription
import com.subscriptionmanager.domain.usecase.AddSubscriptionUseCase
import com.subscriptionmanager.domain.usecase.DeleteSubscriptionUseCase
import com.subscriptionmanager.domain.usecase.GetSubscriptionDetailsUseCase
import com.subscriptionmanager.domain.usecase.SubscriptionDetails
import com.subscriptionmanager.domain.usecase.UpdateSubscriptionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Currency
import javax.inject.Inject

/**
 * ViewModel for the subscription detail screen
 */
@HiltViewModel
class SubscriptionDetailViewModel @Inject constructor(
    private val getSubscriptionDetailsUseCase: GetSubscriptionDetailsUseCase,
    private val addSubscriptionUseCase: AddSubscriptionUseCase,
    private val updateSubscriptionUseCase: UpdateSubscriptionUseCase,
    private val deleteSubscriptionUseCase: DeleteSubscriptionUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<SubscriptionDetailUiState>(SubscriptionDetailUiState.Loading)
    val uiState: StateFlow<SubscriptionDetailUiState> = _uiState.asStateFlow()
    
    private val _showDeleteDialog = MutableStateFlow(false)
    val showDeleteDialog: StateFlow<Boolean> = _showDeleteDialog.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _shouldNavigateBack = MutableStateFlow(false)
    val shouldNavigateBack: StateFlow<Boolean> = _shouldNavigateBack.asStateFlow()
    
    private var currentSubscriptionId: String? = null
    
    /**
     * Loads subscription details by ID
     */
    fun loadSubscription(subscriptionId: String) {
        currentSubscriptionId = subscriptionId
        _uiState.value = SubscriptionDetailUiState.Loading
        
        viewModelScope.launch {
            getSubscriptionDetailsUseCase(subscriptionId)
                .catch { exception ->
                    _uiState.value = SubscriptionDetailUiState.Error(
                        exception.message ?: "Failed to load subscription details"
                    )
                }
                .collect { subscriptionDetails ->
                    if (subscriptionDetails != null) {
                        _uiState.value = SubscriptionDetailUiState.Success(subscriptionDetails)
                    } else {
                        _uiState.value = SubscriptionDetailUiState.NotFound
                    }
                }
        }
    }
    
    /**
     * Initializes the screen for adding a new subscription
     */
    fun initializeNewSubscription() {
        currentSubscriptionId = null
        
        // Create a dummy subscription details for the form
        val defaultSubscription = Subscription(
            id = "", // Will be generated when saving
            name = "",
            description = null,
            cost = Money(0.0, Currency.getInstance("USD")),
            billingCycle = BillingCycle.MONTHLY,
            nextRenewalDate = LocalDate.now().plusMonths(1),
            category = Category.getOtherCategory(),
            isActive = true,
            isTrialPeriod = false,
            trialEndDate = null
        )
        
        val subscriptionDetails = SubscriptionDetails(
            subscription = defaultSubscription,
            daysUntilRenewal = 30,
            daysUntilTrialEnd = null,
            isRenewalDueSoon = false,
            isTrialEndingSoon = false,
            totalPaidToDate = 0.0,
            projectedYearlyCost = 0.0,
            costPerDay = 0.0
        )
        
        _uiState.value = SubscriptionDetailUiState.Success(
            subscriptionDetails = subscriptionDetails,
            isEditing = true, // Start in editing mode for new subscriptions
            formState = SubscriptionFormState() // Use default form state
        )
    }
    
    /**
     * Handles events from the UI
     */
    fun onEvent(event: SubscriptionDetailEvent) {
        when (event) {
            is SubscriptionDetailEvent.StartEditing -> startEditing()
            is SubscriptionDetailEvent.CancelEditing -> cancelEditing()
            is SubscriptionDetailEvent.SaveChanges -> saveChanges()
            is SubscriptionDetailEvent.DeleteSubscription -> showDeleteDialog()
            is SubscriptionDetailEvent.ConfirmDelete -> confirmDelete()
            is SubscriptionDetailEvent.CancelDelete -> hideDeleteDialog()
            
            // Form field updates
            is SubscriptionDetailEvent.UpdateName -> updateFormField { it.copy(name = event.name) }
            is SubscriptionDetailEvent.UpdateDescription -> updateFormField { it.copy(description = event.description) }
            is SubscriptionDetailEvent.UpdateAmount -> updateFormField { it.copy(amount = event.amount) }
            is SubscriptionDetailEvent.UpdateCurrency -> updateFormField { it.copy(currency = event.currency) }
            is SubscriptionDetailEvent.UpdateBillingCycle -> updateFormField { it.copy(billingCycle = event.billingCycle) }
            is SubscriptionDetailEvent.UpdateNextRenewalDate -> updateFormField { it.copy(nextRenewalDate = event.date) }
            is SubscriptionDetailEvent.UpdateCategory -> updateFormField { it.copy(category = event.category) }
            is SubscriptionDetailEvent.UpdateActiveStatus -> updateFormField { it.copy(isActive = event.isActive) }
            is SubscriptionDetailEvent.UpdateTrialStatus -> updateFormField { 
                it.copy(
                    isTrialPeriod = event.isTrialPeriod,
                    trialEndDate = if (!event.isTrialPeriod) null else it.trialEndDate
                )
            }
            is SubscriptionDetailEvent.UpdateTrialEndDate -> updateFormField { it.copy(trialEndDate = event.date) }
        }
    }
    
    /**
     * Starts editing mode
     */
    private fun startEditing() {
        val currentState = _uiState.value
        if (currentState is SubscriptionDetailUiState.Success) {
            _uiState.value = currentState.copy(isEditing = true)
        }
    }
    
    /**
     * Cancels editing and reverts to original data
     */
    private fun cancelEditing() {
        val currentState = _uiState.value
        if (currentState is SubscriptionDetailUiState.Success) {
            _uiState.value = currentState.copy(
                isEditing = false,
                formState = SubscriptionFormState.fromSubscription(currentState.subscriptionDetails.subscription)
            )
        }
    }
    
    /**
     * Saves the changes made in the form
     */
    private fun saveChanges() {
        val currentState = _uiState.value
        if (currentState is SubscriptionDetailUiState.Success) {
            val formState = currentState.formState
            val validationErrors = formState.validate()
            
            if (validationErrors.isNotEmpty()) {
                _uiState.value = currentState.copy(
                    formState = formState.copy(validationErrors = validationErrors)
                )
                return
            }
            
            _isLoading.value = true
            
            viewModelScope.launch {
                try {
                    if (currentSubscriptionId == null) {
                        // Creating a new subscription
                        val subscriptionId = java.util.UUID.randomUUID().toString()
                        val newSubscription = formState.toSubscription(subscriptionId)
                        val result = addSubscriptionUseCase(newSubscription)
                        
                        result.fold(
                            onSuccess = {
                                // For new subscriptions, indicate success and let UI handle navigation
                                currentSubscriptionId = subscriptionId
                                
                                // Create a simple success state - the UI should navigate back
                                val savedSubscription = formState.toSubscription(subscriptionId)
                                val costPerDay = when (savedSubscription.billingCycle) {
                                    BillingCycle.DAILY -> savedSubscription.cost.amount.toDouble()
                                    BillingCycle.WEEKLY -> savedSubscription.cost.amount.toDouble() / 7
                                    BillingCycle.MONTHLY -> savedSubscription.cost.amount.toDouble() / 30
                                    BillingCycle.YEARLY -> savedSubscription.cost.amount.toDouble() / 365
                                }
                                
                                val subscriptionDetails = SubscriptionDetails(
                                    subscription = savedSubscription,
                                    daysUntilRenewal = ChronoUnit.DAYS.between(LocalDate.now(), savedSubscription.nextRenewalDate).toInt(),
                                    daysUntilTrialEnd = savedSubscription.trialEndDate?.let { 
                                        ChronoUnit.DAYS.between(LocalDate.now(), it).toInt() 
                                    },
                                    isRenewalDueSoon = false,
                                    isTrialEndingSoon = false,
                                    totalPaidToDate = 0.0,
                                    projectedYearlyCost = costPerDay * 365,
                                    costPerDay = costPerDay
                                )
                                
                                // Signal that we should navigate back after successful save
                                _shouldNavigateBack.value = true
                            },
                            onFailure = { exception ->
                                _uiState.value = SubscriptionDetailUiState.Error(
                                    exception.message ?: "Failed to create subscription"
                                )
                            }
                        )
                    } else {
                        // Updating existing subscription
                        val updatedSubscription = formState.toSubscription(currentState.subscriptionDetails.subscription.id)
                        val result = updateSubscriptionUseCase(updatedSubscription)
                        
                        result.fold(
                            onSuccess = {
                                // Reload the subscription to get updated details
                                currentSubscriptionId?.let { loadSubscription(it) }
                            },
                            onFailure = { exception ->
                                _uiState.value = SubscriptionDetailUiState.Error(
                                    exception.message ?: "Failed to update subscription"
                                )
                            }
                        )
                    }
                } catch (e: Exception) {
                    _uiState.value = SubscriptionDetailUiState.Error(
                        e.message ?: "Failed to save subscription"
                    )
                } finally {
                    _isLoading.value = false
                }
            }
        }
    }
    
    /**
     * Shows the delete confirmation dialog
     */
    private fun showDeleteDialog() {
        _showDeleteDialog.value = true
    }
    
    /**
     * Hides the delete confirmation dialog
     */
    private fun hideDeleteDialog() {
        _showDeleteDialog.value = false
    }
    
    /**
     * Confirms deletion of the subscription
     */
    private fun confirmDelete() {
        val currentState = _uiState.value
        if (currentState is SubscriptionDetailUiState.Success) {
            _isLoading.value = true
            _showDeleteDialog.value = false
            
            viewModelScope.launch {
                try {
                    val result = deleteSubscriptionUseCase(currentState.subscriptionDetails.subscription.id)
                    
                    result.fold(
                        onSuccess = {
                            // Navigation back should be handled by the UI
                            // For now, we'll set a success state that the UI can observe
                            _uiState.value = SubscriptionDetailUiState.Success(
                                currentState.subscriptionDetails,
                                isEditing = false
                            )
                        },
                        onFailure = { exception ->
                            _uiState.value = SubscriptionDetailUiState.Error(
                                exception.message ?: "Failed to delete subscription"
                            )
                        }
                    )
                } catch (e: Exception) {
                    _uiState.value = SubscriptionDetailUiState.Error(
                        e.message ?: "Failed to delete subscription"
                    )
                } finally {
                    _isLoading.value = false
                }
            }
        }
    }
    
    /**
     * Updates a form field with validation
     */
    private fun updateFormField(update: (SubscriptionFormState) -> SubscriptionFormState) {
        val currentState = _uiState.value
        if (currentState is SubscriptionDetailUiState.Success && currentState.isEditing) {
            val updatedFormState = update(currentState.formState)
            val validationErrors = updatedFormState.validate()
            
            _uiState.value = currentState.copy(
                formState = updatedFormState.copy(validationErrors = validationErrors)
            )
        }
    }
    
    /**
     * Resets the navigation flag after navigation is handled
     */
    fun onNavigationHandled() {
        _shouldNavigateBack.value = false
    }
    
    /**
     * Checks if there are unsaved changes
     */
    fun hasUnsavedChanges(): Boolean {
        val currentState = _uiState.value
        if (currentState is SubscriptionDetailUiState.Success && currentState.isEditing) {
            val originalSubscription = currentState.subscriptionDetails.subscription
            val formSubscription = currentState.formState.toSubscription(originalSubscription.id)
            
            return originalSubscription.copy(
                createdAt = formSubscription.createdAt,
                updatedAt = formSubscription.updatedAt
            ) != formSubscription.copy(
                createdAt = originalSubscription.createdAt,
                updatedAt = originalSubscription.updatedAt
            )
        }
        return false
    }
}