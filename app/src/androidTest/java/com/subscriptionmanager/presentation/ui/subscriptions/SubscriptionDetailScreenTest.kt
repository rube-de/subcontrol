package com.subscriptionmanager.presentation.ui.subscriptions

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.subscriptionmanager.domain.model.*
import com.subscriptionmanager.domain.usecase.SubscriptionDetails
import com.subscriptionmanager.presentation.ui.theme.SubscriptionManagerTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.util.*

/**
 * UI tests for SubscriptionDetailScreen
 */
@RunWith(AndroidJUnit4::class)
class SubscriptionDetailScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleSubscription = Subscription(
        id = "test-id",
        name = "Netflix",
        description = "Streaming service for movies and TV shows",
        cost = Money(15.99, Currency.getInstance("USD")),
        billingCycle = BillingCycle.MONTHLY,
        nextRenewalDate = LocalDate.now().plusDays(15),
        category = Category.DEFAULT_CATEGORIES[0], // Entertainment
        isActive = true,
        isTrialPeriod = false,
        trialEndDate = null
    )

    private val sampleTrialSubscription = sampleSubscription.copy(
        isTrialPeriod = true,
        trialEndDate = LocalDate.now().plusDays(7)
    )

    private val sampleDetails = SubscriptionDetails(
        subscription = sampleSubscription,
        upcomingRenewal = true,
        daysUntilRenewal = 15
    )

    @Test
    fun subscriptionDetailScreen_displaysLoadingState() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailContent(
                    uiState = SubscriptionDetailUiState.Loading,
                    isLoading = false,
                    onEvent = { },
                    onNavigateBack = { }
                )
            }
        }

        composeTestRule
            .onNodeWithText("Loading subscription details...")
            .assertIsDisplayed()
    }

    @Test
    fun subscriptionDetailScreen_displaysErrorState() {
        val errorMessage = "Failed to load subscription"
        
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailContent(
                    uiState = SubscriptionDetailUiState.Error(errorMessage),
                    isLoading = false,
                    onEvent = { },
                    onNavigateBack = { }
                )
            }
        }

        composeTestRule
            .onNodeWithText(errorMessage)
            .assertIsDisplayed()
    }

    @Test
    fun subscriptionDetailScreen_displaysSubscriptionDetails() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailContent(
                    uiState = SubscriptionDetailUiState.Success(sampleDetails),
                    isLoading = false,
                    onEvent = { },
                    onNavigateBack = { }
                )
            }
        }

        // Check subscription name and basic info
        composeTestRule
            .onNodeWithText("Netflix")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Streaming service for movies and TV shows")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("15.99 USD / monthly")
            .assertIsDisplayed()

        // Check status chip
        composeTestRule
            .onNodeWithText("Active")
            .assertIsDisplayed()

        // Check billing information
        composeTestRule
            .onNodeWithText("Billing Information")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("15.99 USD")
            .assertIsDisplayed()

        // Check category
        composeTestRule
            .onNodeWithText("Category")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Entertainment")
            .assertIsDisplayed()
    }

    @Test
    fun subscriptionDetailScreen_displaysTrialInformation() {
        val trialDetails = SubscriptionDetails(
            subscription = sampleTrialSubscription,
            upcomingRenewal = true,
            daysUntilRenewal = 7
        )

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailContent(
                    uiState = SubscriptionDetailUiState.Success(trialDetails),
                    isLoading = false,
                    onEvent = { },
                    onNavigateBack = { }
                )
            }
        }

        // Check trial status chip
        composeTestRule
            .onNodeWithText("Trial")
            .assertIsDisplayed()

        // Check trial information section
        composeTestRule
            .onNodeWithText("Trial Information")
            .assertIsDisplayed()
    }

    @Test
    fun subscriptionDetailScreen_enterEditMode() {
        var editButtonClicked = false

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailContent(
                    uiState = SubscriptionDetailUiState.Success(sampleDetails),
                    isLoading = false,
                    onEvent = { event ->
                        if (event is SubscriptionDetailEvent.StartEditing) {
                            editButtonClicked = true
                        }
                    },
                    onNavigateBack = { }
                )
            }
        }

        // Click edit button
        composeTestRule
            .onNodeWithContentDescription("Edit subscription")
            .performClick()

        assert(editButtonClicked)
    }

    @Test
    fun subscriptionDetailScreen_editMode_displaysFormFields() {
        val editingState = SubscriptionDetailUiState.Success(
            subscriptionDetails = sampleDetails,
            isEditing = true,
            formState = SubscriptionFormState.fromSubscription(sampleSubscription)
        )

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailContent(
                    uiState = editingState,
                    isLoading = false,
                    onEvent = { },
                    onNavigateBack = { }
                )
            }
        }

        // Check that form fields are displayed
        composeTestRule
            .onNodeWithText("Subscription Name")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Description (Optional)")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Amount")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Currency")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Billing Cycle")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Next Renewal Date")
            .assertIsDisplayed()

        // Check action buttons
        composeTestRule
            .onNodeWithText("Cancel")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Save")
            .assertIsDisplayed()
    }

    @Test
    fun subscriptionDetailScreen_editMode_nameFieldValidation() {
        val editingState = SubscriptionDetailUiState.Success(
            subscriptionDetails = sampleDetails,
            isEditing = true,
            formState = SubscriptionFormState.fromSubscription(sampleSubscription).copy(
                name = "",
                validationErrors = mapOf("name" to "Subscription name is required")
            )
        )

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailContent(
                    uiState = editingState,
                    isLoading = false,
                    onEvent = { },
                    onNavigateBack = { }
                )
            }
        }

        // Check validation error is displayed
        composeTestRule
            .onNodeWithText("Subscription name is required")
            .assertIsDisplayed()
    }

    @Test
    fun subscriptionDetailScreen_editMode_amountFieldValidation() {
        val editingState = SubscriptionDetailUiState.Success(
            subscriptionDetails = sampleDetails,
            isEditing = true,
            formState = SubscriptionFormState.fromSubscription(sampleSubscription).copy(
                amount = "invalid",
                validationErrors = mapOf("amount" to "Invalid amount format")
            )
        )

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailContent(
                    uiState = editingState,
                    isLoading = false,
                    onEvent = { },
                    onNavigateBack = { }
                )
            }
        }

        // Check validation error is displayed
        composeTestRule
            .onNodeWithText("Invalid amount format")
            .assertIsDisplayed()
    }

    @Test
    fun subscriptionDetailScreen_editMode_updateNameField() {
        val editingState = SubscriptionDetailUiState.Success(
            subscriptionDetails = sampleDetails,
            isEditing = true,
            formState = SubscriptionFormState.fromSubscription(sampleSubscription)
        )

        var nameUpdateEvent: SubscriptionDetailEvent.UpdateName? = null

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailContent(
                    uiState = editingState,
                    isLoading = false,
                    onEvent = { event ->
                        if (event is SubscriptionDetailEvent.UpdateName) {
                            nameUpdateEvent = event
                        }
                    },
                    onNavigateBack = { }
                )
            }
        }

        // Find and update name field
        composeTestRule
            .onNodeWithText("Netflix")
            .performTextClearance()
        
        composeTestRule
            .onNodeWithText("Netflix")
            .performTextInput("Disney+")

        // Verify event was triggered
        assert(nameUpdateEvent?.name == "Disney+")
    }

    @Test
    fun subscriptionDetailScreen_editMode_categorySelection() {
        val editingState = SubscriptionDetailUiState.Success(
            subscriptionDetails = sampleDetails,
            isEditing = true,
            formState = SubscriptionFormState.fromSubscription(sampleSubscription)
        )

        var categoryUpdateEvent: SubscriptionDetailEvent.UpdateCategory? = null

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailContent(
                    uiState = editingState,
                    isLoading = false,
                    onEvent = { event ->
                        if (event is SubscriptionDetailEvent.UpdateCategory) {
                            categoryUpdateEvent = event
                        }
                    },
                    onNavigateBack = { }
                )
            }
        }

        // Click on a different category
        composeTestRule
            .onNodeWithText("Productivity")
            .performClick()

        // Verify event was triggered
        assert(categoryUpdateEvent?.category?.name == "Productivity")
    }

    @Test
    fun subscriptionDetailScreen_editMode_billingCycleDropdown() {
        val editingState = SubscriptionDetailUiState.Success(
            subscriptionDetails = sampleDetails,
            isEditing = true,
            formState = SubscriptionFormState.fromSubscription(sampleSubscription)
        )

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailContent(
                    uiState = editingState,
                    isLoading = false,
                    onEvent = { },
                    onNavigateBack = { }
                )
            }
        }

        // Click on billing cycle dropdown
        composeTestRule
            .onNodeWithText("Monthly")
            .performClick()

        // Check that dropdown options are displayed
        composeTestRule
            .onNodeWithText("Yearly")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Weekly")
            .assertIsDisplayed()
    }

    @Test
    fun subscriptionDetailScreen_editMode_currencyDropdown() {
        val editingState = SubscriptionDetailUiState.Success(
            subscriptionDetails = sampleDetails,
            isEditing = true,
            formState = SubscriptionFormState.fromSubscription(sampleSubscription)
        )

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailContent(
                    uiState = editingState,
                    isLoading = false,
                    onEvent = { },
                    onNavigateBack = { }
                )
            }
        }

        // Click on currency dropdown
        composeTestRule
            .onNodeWithText("USD")
            .performClick()

        // Check that dropdown options are displayed
        composeTestRule
            .onNodeWithText("EUR")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("GBP")
            .assertIsDisplayed()
    }

    @Test
    fun subscriptionDetailScreen_editMode_datePickerInteraction() {
        val editingState = SubscriptionDetailUiState.Success(
            subscriptionDetails = sampleDetails,
            isEditing = true,
            formState = SubscriptionFormState.fromSubscription(sampleSubscription)
        )

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailContent(
                    uiState = editingState,
                    isLoading = false,
                    onEvent = { },
                    onNavigateBack = { }
                )
            }
        }

        // Click on date picker field
        composeTestRule
            .onNodeWithContentDescription("Select date")
            .performClick()

        // Check that date picker dialog appears
        composeTestRule
            .onNodeWithText("OK")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Cancel")
            .assertIsDisplayed()
    }

    @Test
    fun subscriptionDetailScreen_editMode_trialPeriodToggle() {
        val editingState = SubscriptionDetailUiState.Success(
            subscriptionDetails = sampleDetails,
            isEditing = true,
            formState = SubscriptionFormState.fromSubscription(sampleSubscription)
        )

        var trialStatusEvent: SubscriptionDetailEvent.UpdateTrialStatus? = null

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailContent(
                    uiState = editingState,
                    isLoading = false,
                    onEvent = { event ->
                        if (event is SubscriptionDetailEvent.UpdateTrialStatus) {
                            trialStatusEvent = event
                        }
                    },
                    onNavigateBack = { }
                )
            }
        }

        // Toggle trial period switch
        composeTestRule
            .onNodeWithText("Trial Period")
            .performClick()

        // Verify event was triggered
        assert(trialStatusEvent?.isTrialPeriod == true)
    }

    @Test
    fun subscriptionDetailScreen_editMode_activeStatusToggle() {
        val editingState = SubscriptionDetailUiState.Success(
            subscriptionDetails = sampleDetails,
            isEditing = true,
            formState = SubscriptionFormState.fromSubscription(sampleSubscription)
        )

        var activeStatusEvent: SubscriptionDetailEvent.UpdateActiveStatus? = null

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailContent(
                    uiState = editingState,
                    isLoading = false,
                    onEvent = { event ->
                        if (event is SubscriptionDetailEvent.UpdateActiveStatus) {
                            activeStatusEvent = event
                        }
                    },
                    onNavigateBack = { }
                )
            }
        }

        // Toggle active status switch
        composeTestRule
            .onNodeWithText("Active Subscription")
            .performClick()

        // Verify event was triggered
        assert(activeStatusEvent?.isActive == false)
    }

    @Test
    fun subscriptionDetailScreen_editMode_cancelEditing() {
        val editingState = SubscriptionDetailUiState.Success(
            subscriptionDetails = sampleDetails,
            isEditing = true,
            formState = SubscriptionFormState.fromSubscription(sampleSubscription)
        )

        var cancelEvent = false

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailContent(
                    uiState = editingState,
                    isLoading = false,
                    onEvent = { event ->
                        if (event is SubscriptionDetailEvent.CancelEditing) {
                            cancelEvent = true
                        }
                    },
                    onNavigateBack = { }
                )
            }
        }

        // Click cancel button
        composeTestRule
            .onNodeWithText("Cancel")
            .performClick()

        assert(cancelEvent)
    }

    @Test
    fun subscriptionDetailScreen_editMode_saveChanges() {
        val editingState = SubscriptionDetailUiState.Success(
            subscriptionDetails = sampleDetails,
            isEditing = true,
            formState = SubscriptionFormState.fromSubscription(sampleSubscription)
        )

        var saveEvent = false

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailContent(
                    uiState = editingState,
                    isLoading = false,
                    onEvent = { event ->
                        if (event is SubscriptionDetailEvent.SaveChanges) {
                            saveEvent = true
                        }
                    },
                    onNavigateBack = { }
                )
            }
        }

        // Click save button
        composeTestRule
            .onNodeWithText("Save")
            .performClick()

        assert(saveEvent)
    }

    @Test
    fun subscriptionDetailScreen_deleteSubscription() {
        var deleteEvent = false

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailContent(
                    uiState = SubscriptionDetailUiState.Success(sampleDetails),
                    isLoading = false,
                    onEvent = { event ->
                        if (event is SubscriptionDetailEvent.DeleteSubscription) {
                            deleteEvent = true
                        }
                    },
                    onNavigateBack = { }
                )
            }
        }

        // Click delete button
        composeTestRule
            .onNodeWithContentDescription("Delete subscription")
            .performClick()

        assert(deleteEvent)
    }

    @Test
    fun subscriptionDetailScreen_deleteConfirmationDialog() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DeleteConfirmationDialog(
                    onConfirm = { },
                    onDismiss = { }
                )
            }
        }

        // Check dialog content
        composeTestRule
            .onNodeWithText("Delete Subscription")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Are you sure you want to delete this subscription? This action cannot be undone.")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Delete")
            .assertIsDisplayed()
        
        composeTestRule
            .onNodeWithText("Cancel")
            .assertIsDisplayed()
    }

    @Test
    fun subscriptionDetailScreen_deleteConfirmationDialog_confirmDelete() {
        var confirmClicked = false

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DeleteConfirmationDialog(
                    onConfirm = { confirmClicked = true },
                    onDismiss = { }
                )
            }
        }

        // Click confirm delete
        composeTestRule
            .onNodeWithText("Delete")
            .performClick()

        assert(confirmClicked)
    }

    @Test
    fun subscriptionDetailScreen_deleteConfirmationDialog_cancelDelete() {
        var cancelClicked = false

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DeleteConfirmationDialog(
                    onConfirm = { },
                    onDismiss = { cancelClicked = true }
                )
            }
        }

        // Click cancel
        composeTestRule
            .onNodeWithText("Cancel")
            .performClick()

        assert(cancelClicked)
    }

    @Test
    fun subscriptionDetailScreen_editMode_saveButtonDisabledWhenInvalid() {
        val editingState = SubscriptionDetailUiState.Success(
            subscriptionDetails = sampleDetails,
            isEditing = true,
            formState = SubscriptionFormState.fromSubscription(sampleSubscription).copy(
                name = "", // Invalid name
                validationErrors = mapOf("name" to "Subscription name is required")
            )
        )

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailContent(
                    uiState = editingState,
                    isLoading = false,
                    onEvent = { },
                    onNavigateBack = { }
                )
            }
        }

        // Check that save button is disabled
        composeTestRule
            .onNodeWithText("Save")
            .assertIsNotEnabled()
    }

    @Test
    fun subscriptionDetailScreen_editMode_loadingState() {
        val editingState = SubscriptionDetailUiState.Success(
            subscriptionDetails = sampleDetails,
            isEditing = true,
            formState = SubscriptionFormState.fromSubscription(sampleSubscription)
        )

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailContent(
                    uiState = editingState,
                    isLoading = true, // Loading state
                    onEvent = { },
                    onNavigateBack = { }
                )
            }
        }

        // Check that loading indicator is shown in save button
        composeTestRule
            .onNode(hasContentDescription("Loading"))
            .assertExists()
    }
}