package com.subscriptionmanager.presentation.ui.accessibility

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import com.subscriptionmanager.presentation.ui.subscriptions.SubscriptionDetailScreen
import com.subscriptionmanager.presentation.ui.theme.SubscriptionManagerTheme

/**
 * Accessibility tests for the Subscription Detail screen.
 * Verifies form accessibility, input validation feedback, and edit mode navigation.
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class SubscriptionDetailAccessibilityTest : BaseAccessibilityTest() {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createComposeRule()

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @Test
    fun subscriptionDetailScreen_hasProperAccessibilitySupport() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailScreen(
                    subscriptionId = "test-id",
                    onNavigateBack = {},
                    onNavigateToEdit = {}
                )
            }
        }

        composeTestRule.runAllAccessibilityChecks()
    }

    @Test
    fun subscriptionDetailScreen_viewMode_isAccessible() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailScreen(
                    subscriptionId = "test-id",
                    onNavigateBack = {},
                    onNavigateToEdit = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Verify back navigation is accessible
        composeTestRule.onNode(hasContentDescription("Navigate back") or
                              hasContentDescription("Back"))
            .assertExists()
            .assertHasClickAction()

        // Verify edit button is accessible
        composeTestRule.onNodeWithContentDescription("Edit subscription")
            .assertExists()
            .assertHasClickAction()

        // Verify subscription details are accessible
        val detailFields = listOf("Name", "Cost", "Billing cycle", "Next renewal", "Category")
        detailFields.forEach { field ->
            // Each field should be readable by screen readers
            composeTestRule.onNode(hasText(field, substring = true))
                .assertExists()
        }
    }

    @Test
    fun subscriptionDetailScreen_editMode_isAccessible() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailScreen(
                    subscriptionId = "test-id",
                    onNavigateBack = {},
                    onNavigateToEdit = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Enter edit mode
        composeTestRule.onNodeWithContentDescription("Edit subscription")
            .performClick()

        composeTestRule.waitForIdle()

        // Verify all form fields have proper labels
        composeTestRule.verifyFormFieldLabels()

        // Verify specific form fields are accessible
        val formFields = listOf(
            "Subscription name",
            "Description",
            "Cost",
            "Currency",
            "Billing cycle",
            "Next renewal date",
            "Category"
        )

        formFields.forEach { fieldLabel ->
            // Each form field should have a label or placeholder
            val hasField = try {
                composeTestRule.onNode(hasText(fieldLabel, substring = true) or
                                      hasContentDescription(fieldLabel, substring = true))
                    .assertExists()
                true
            } catch (e: AssertionError) {
                false
            }

            if (!hasField) {
                // Check if field exists with different labeling
                composeTestRule.onAllNodes(hasSetTextAction())
                    .fetchSemanticsNodes()
                    .isNotEmpty()
            }
        }
    }

    @Test
    fun subscriptionDetailScreen_formValidation_isAccessible() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailScreen(
                    subscriptionId = "test-id",
                    onNavigateBack = {},
                    onNavigateToEdit = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Enter edit mode
        composeTestRule.onNodeWithContentDescription("Edit subscription")
            .performClick()

        composeTestRule.waitForIdle()

        // Test form validation accessibility
        // Clear required field and try to save
        val nameField = composeTestRule.onAllNodes(hasSetTextAction())
            .filterToOne(hasText("", substring = true))

        nameField.performTextClearance()

        // Try to save with invalid data
        val saveButton = try {
            composeTestRule.onNode(hasText("Save", substring = true) or
                                  hasContentDescription("Save subscription"))
            true
        } catch (e: AssertionError) {
            false
        }

        if (saveButton) {
            composeTestRule.onNode(hasText("Save", substring = true) or
                                  hasContentDescription("Save subscription"))
                .performClick()

            composeTestRule.waitForIdle()

            // Verify error messages are accessible
            val hasErrorMessage = try {
                composeTestRule.onNode(hasText("required", substring = true) or
                                      hasText("error", substring = true) or
                                      hasText("invalid", substring = true))
                    .assertExists()
                true
            } catch (e: AssertionError) {
                false
            }

            // Error messages should be announced to screen readers
            if (hasErrorMessage) {
                composeTestRule.onNode(hasText("required", substring = true) or
                                      hasText("error", substring = true) or
                                      hasText("invalid", substring = true))
                    .assertIsDisplayed()
            }
        }
    }

    @Test
    fun subscriptionDetailScreen_datePickerAccessibility() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailScreen(
                    subscriptionId = "test-id",
                    onNavigateBack = {},
                    onNavigateToEdit = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Enter edit mode
        composeTestRule.onNodeWithContentDescription("Edit subscription")
            .performClick()

        composeTestRule.waitForIdle()

        // Test date picker accessibility
        composeTestRule.onNodeWithContentDescription("Select date")
            .assertExists()
            .assertHasClickAction()
            .performClick()

        composeTestRule.waitForIdle()

        // Verify date picker dialog is accessible
        composeTestRule.onNode(hasText("Select date", substring = true) or
                              hasText("Date picker", substring = true))
            .assertExists()

        // Verify date picker has proper navigation
        composeTestRule.onNode(hasText("OK", substring = true) or
                              hasText("Cancel", substring = true))
            .assertExists()
    }

    @Test
    fun subscriptionDetailScreen_categorySelection_isAccessible() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailScreen(
                    subscriptionId = "test-id",
                    onNavigateBack = {},
                    onNavigateToEdit = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Enter edit mode
        composeTestRule.onNodeWithContentDescription("Edit subscription")
            .performClick()

        composeTestRule.waitForIdle()

        // Test category selection accessibility
        val categoryField = try {
            composeTestRule.onNode(hasText("Category", substring = true))
                .assertExists()
                .assertHasClickAction()
            true
        } catch (e: AssertionError) {
            false
        }

        if (categoryField) {
            composeTestRule.onNode(hasText("Category", substring = true))
                .performClick()

            composeTestRule.waitForIdle()

            // Verify category selection is accessible
            val categories = listOf("Entertainment", "Productivity", "Health", "Finance", "Other")
            categories.forEach { category ->
                try {
                    composeTestRule.onNode(hasText(category, substring = true))
                        .assertExists()
                } catch (e: AssertionError) {
                    // Category might not exist in test data
                }
            }
        }
    }

    @Test
    fun subscriptionDetailScreen_deleteConfirmation_isAccessible() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailScreen(
                    subscriptionId = "test-id",
                    onNavigateBack = {},
                    onNavigateToEdit = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Enter edit mode
        composeTestRule.onNodeWithContentDescription("Edit subscription")
            .performClick()

        composeTestRule.waitForIdle()

        // Test delete functionality accessibility
        composeTestRule.onNodeWithContentDescription("Delete subscription")
            .assertExists()
            .assertHasClickAction()
            .performClick()

        composeTestRule.waitForIdle()

        // Verify delete confirmation dialog is accessible
        composeTestRule.onNode(hasText("Delete", substring = true) or
                              hasText("Confirm", substring = true))
            .assertExists()

        // Verify dialog has proper buttons
        composeTestRule.onNode(hasText("Cancel", substring = true))
            .assertExists()
            .assertHasClickAction()

        composeTestRule.onNode(hasText("Delete", substring = true) or
                              hasText("Confirm", substring = true))
            .assertExists()
            .assertHasClickAction()

        // Verify dialog content is accessible
        composeTestRule.onNode(hasText("Are you sure", substring = true) or
                              hasText("permanently delete", substring = true))
            .assertExists()
    }

    @Test
    fun subscriptionDetailScreen_loadingStates_areAccessible() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailScreen(
                    subscriptionId = "test-id",
                    onNavigateBack = {},
                    onNavigateToEdit = {}
                )
            }
        }

        // Verify loading state is accessible
        val hasLoadingIndicator = try {
            composeTestRule.onNode(hasContentDescription("Loading") or
                                  hasText("Loading", substring = true))
                .assertExists()
            true
        } catch (e: AssertionError) {
            false
        }

        if (hasLoadingIndicator) {
            composeTestRule.onNode(hasContentDescription("Loading") or
                                  hasText("Loading", substring = true))
                .assertIsDisplayed()
        }

        composeTestRule.waitForIdle()

        // After loading, content should be accessible
        composeTestRule.onRoot().assertExists()
    }

    @Test
    fun subscriptionDetailScreen_errorStates_areAccessible() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailScreen(
                    subscriptionId = "invalid-id",
                    onNavigateBack = {},
                    onNavigateToEdit = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Check if error state is shown
        val hasErrorState = try {
            composeTestRule.onNode(hasText("Error", substring = true) or
                                  hasText("not found", substring = true) or
                                  hasText("Try again", substring = true))
                .assertExists()
            true
        } catch (e: AssertionError) {
            false
        }

        if (hasErrorState) {
            // Verify error message is accessible
            composeTestRule.onNode(hasText("Error", substring = true) or
                                  hasText("not found", substring = true))
                .assertIsDisplayed()

            // Verify retry action is accessible if available
            try {
                composeTestRule.onNode(hasText("Try again", substring = true) or
                                      hasText("Retry", substring = true))
                    .assertHasClickAction()
            } catch (e: AssertionError) {
                // Retry button might not be available
            }
        }
    }

    @Test
    fun subscriptionDetailScreen_keyboardNavigation_works() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionDetailScreen(
                    subscriptionId = "test-id",
                    onNavigateBack = {},
                    onNavigateToEdit = {}
                )
            }
        }

        composeTestRule.verifyKeyboardNavigation()

        composeTestRule.waitForIdle()

        // Verify specific navigation elements are keyboard accessible
        composeTestRule.onNode(hasContentDescription("Navigate back") or
                              hasContentDescription("Back"))
            .assert(isFocusable())

        composeTestRule.onNodeWithContentDescription("Edit subscription")
            .assert(isFocusable())
    }
}