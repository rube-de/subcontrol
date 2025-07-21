package com.subscriptionmanager.presentation.ui.subscriptions

import com.subscriptionmanager.domain.model.BillingCycle
import com.subscriptionmanager.domain.model.Category
import com.subscriptionmanager.domain.model.Money
import com.subscriptionmanager.domain.model.Subscription
import com.subscriptionmanager.domain.usecase.SubscriptionDetails
import java.time.LocalDate
import java.util.Currency

/**
 * UI state for the subscription detail screen
 */
sealed class SubscriptionDetailUiState {
    object Loading : SubscriptionDetailUiState()
    data class Success(
        val subscriptionDetails: SubscriptionDetails,
        val isEditing: Boolean = false,
        val formState: SubscriptionFormState = SubscriptionFormState.fromSubscription(subscriptionDetails.subscription)
    ) : SubscriptionDetailUiState()
    data class Error(val message: String) : SubscriptionDetailUiState()
    object NotFound : SubscriptionDetailUiState()
}

/**
 * Form state for editing subscription details
 */
data class SubscriptionFormState(
    val name: String = "",
    val description: String = "",
    val amount: String = "",
    val currency: Currency = Currency.getInstance("USD"),
    val billingCycle: BillingCycle = BillingCycle.MONTHLY,
    val nextRenewalDate: LocalDate = LocalDate.now().plusMonths(1),
    val category: Category = Category.getOtherCategory(),
    val isActive: Boolean = true,
    val isTrialPeriod: Boolean = false,
    val trialEndDate: LocalDate? = null,
    val validationErrors: Map<String, String> = emptyMap()
) {
    
    /**
     * Validates the form state and returns validation errors
     */
    fun validate(): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        
        if (name.isBlank()) {
            errors["name"] = "Subscription name is required"
        }
        
        if (amount.isBlank()) {
            errors["amount"] = "Amount is required"
        } else {
            try {
                val amountValue = amount.toDouble()
                if (amountValue < 0) {
                    errors["amount"] = "Amount cannot be negative"
                }
            } catch (e: NumberFormatException) {
                errors["amount"] = "Invalid amount format"
            }
        }
        
        if (nextRenewalDate.isBefore(LocalDate.now())) {
            errors["nextRenewalDate"] = "Next renewal date cannot be in the past"
        }
        
        if (isTrialPeriod && trialEndDate == null) {
            errors["trialEndDate"] = "Trial end date is required for trial subscriptions"
        }
        
        if (trialEndDate != null && trialEndDate.isBefore(LocalDate.now())) {
            errors["trialEndDate"] = "Trial end date cannot be in the past"
        }
        
        return errors
    }
    
    /**
     * Checks if the form is valid
     */
    fun isValid(): Boolean = validate().isEmpty()
    
    /**
     * Converts the form state to a Subscription domain model
     */
    fun toSubscription(id: String): Subscription {
        return Subscription(
            id = id,
            name = name.trim(),
            description = description.trim().takeIf { it.isNotEmpty() },
            cost = Money(amount.toDouble(), currency),
            billingCycle = billingCycle,
            nextRenewalDate = nextRenewalDate,
            category = category,
            isActive = isActive,
            isTrialPeriod = isTrialPeriod,
            trialEndDate = trialEndDate
        )
    }
    
    companion object {
        /**
         * Creates a form state from an existing subscription
         */
        fun fromSubscription(subscription: Subscription): SubscriptionFormState {
            return SubscriptionFormState(
                name = subscription.name,
                description = subscription.description ?: "",
                amount = subscription.cost.amount.toString(),
                currency = subscription.cost.currency,
                billingCycle = subscription.billingCycle,
                nextRenewalDate = subscription.nextRenewalDate,
                category = subscription.category,
                isActive = subscription.isActive,
                isTrialPeriod = subscription.isTrialPeriod,
                trialEndDate = subscription.trialEndDate
            )
        }
    }
}

/**
 * Events that can be triggered from the subscription detail screen
 */
sealed class SubscriptionDetailEvent {
    object StartEditing : SubscriptionDetailEvent()
    object CancelEditing : SubscriptionDetailEvent()
    object SaveChanges : SubscriptionDetailEvent()
    object DeleteSubscription : SubscriptionDetailEvent()
    object ConfirmDelete : SubscriptionDetailEvent()
    object CancelDelete : SubscriptionDetailEvent()
    
    data class UpdateName(val name: String) : SubscriptionDetailEvent()
    data class UpdateDescription(val description: String) : SubscriptionDetailEvent()
    data class UpdateAmount(val amount: String) : SubscriptionDetailEvent()
    data class UpdateCurrency(val currency: Currency) : SubscriptionDetailEvent()
    data class UpdateBillingCycle(val billingCycle: BillingCycle) : SubscriptionDetailEvent()
    data class UpdateNextRenewalDate(val date: LocalDate) : SubscriptionDetailEvent()
    data class UpdateCategory(val category: Category) : SubscriptionDetailEvent()
    data class UpdateActiveStatus(val isActive: Boolean) : SubscriptionDetailEvent()
    data class UpdateTrialStatus(val isTrialPeriod: Boolean) : SubscriptionDetailEvent()
    data class UpdateTrialEndDate(val date: LocalDate?) : SubscriptionDetailEvent()
}