package com.subscriptionmanager.presentation.ui.subscriptions

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.subscriptionmanager.domain.model.BillingCycle
import com.subscriptionmanager.domain.model.Category
import com.subscriptionmanager.domain.model.Money
import com.subscriptionmanager.domain.model.Subscription
import com.subscriptionmanager.presentation.ui.theme.SubscriptionManagerTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

/**
 * UI tests for SubscriptionListScreen
 */
@RunWith(AndroidJUnit4::class)
class SubscriptionListScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleSubscriptions = listOf(
        Subscription(
            id = "1",
            name = "Netflix",
            description = "Streaming service",
            cost = Money(15.99, Currency.getInstance("USD")),
            billingCycle = BillingCycle.MONTHLY,
            nextRenewalDate = LocalDate.now().plusDays(15),
            category = Category(
                id = "entertainment",
                name = "Entertainment",
                colorHex = "#E91E63",
                icon = "movie"
            ),
            isActive = true,
            isTrialPeriod = false,
            trialEndDate = null,
            createdAt = LocalDateTime.now().minusDays(30),
            updatedAt = LocalDateTime.now().minusDays(30)
        ),
        Subscription(
            id = "2",
            name = "Spotify Premium",
            description = "Music streaming",
            cost = Money(9.99, Currency.getInstance("USD")),
            billingCycle = BillingCycle.MONTHLY,
            nextRenewalDate = LocalDate.now().plusDays(5),
            category = Category(
                id = "music",
                name = "Music",
                colorHex = "#4CAF50",
                icon = "music"
            ),
            isActive = true,
            isTrialPeriod = true,
            trialEndDate = LocalDate.now().plusDays(3),
            createdAt = LocalDateTime.now().minusDays(15),
            updatedAt = LocalDateTime.now().minusDays(15)
        ),
        Subscription(
            id = "3",
            name = "Adobe Creative Cloud",
            description = "Design software suite",
            cost = Money(52.99, Currency.getInstance("USD")),
            billingCycle = BillingCycle.MONTHLY,
            nextRenewalDate = LocalDate.now().plusDays(20),
            category = Category(
                id = "productivity",
                name = "Productivity",
                colorHex = "#2196F3",
                icon = "work"
            ),
            isActive = true,
            isTrialPeriod = false,
            trialEndDate = null,
            createdAt = LocalDateTime.now().minusDays(60),
            updatedAt = LocalDateTime.now().minusDays(60)
        )
    )

    @Test
    fun subscriptionListScreen_displaysTitle() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionListScreen(
                    onSubscriptionClick = {},
                    onAddSubscriptionClick = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("Subscriptions")
            .assertIsDisplayed()
    }

    @Test
    fun subscriptionListScreen_displaysFloatingActionButton() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionListScreen(
                    onSubscriptionClick = {},
                    onAddSubscriptionClick = {}
                )
            }
        }

        composeTestRule
            .onNodeWithContentDescription("Add subscription")
            .assertIsDisplayed()
    }

    @Test
    fun subscriptionListScreen_displaysSearchIcon() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionListScreen(
                    onSubscriptionClick = {},
                    onAddSubscriptionClick = {}
                )
            }
        }

        composeTestRule
            .onNodeWithContentDescription("Search")
            .assertIsDisplayed()
    }

    @Test
    fun subscriptionListScreen_displaysSortIcon() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionListScreen(
                    onSubscriptionClick = {},
                    onAddSubscriptionClick = {}
                )
            }
        }

        composeTestRule
            .onNodeWithContentDescription("Sort subscriptions")
            .assertIsDisplayed()
    }

    @Test
    fun subscriptionListScreen_searchFunctionality_activatesSearchMode() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionListScreen(
                    onSubscriptionClick = {},
                    onAddSubscriptionClick = {}
                )
            }
        }

        // Click search icon
        composeTestRule
            .onNodeWithContentDescription("Search")
            .performClick()

        // Verify search field appears
        composeTestRule
            .onNodeWithText("Search subscriptions...")
            .assertIsDisplayed()

        // Verify close search icon appears
        composeTestRule
            .onNodeWithContentDescription("Close search")
            .assertIsDisplayed()

        // Verify sort icon is hidden in search mode
        composeTestRule
            .onNodeWithContentDescription("Sort subscriptions")
            .assertDoesNotExist()
    }

    @Test
    fun subscriptionListScreen_searchFunctionality_closesSearchMode() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionListScreen(
                    onSubscriptionClick = {},
                    onAddSubscriptionClick = {}
                )
            }
        }

        // Activate search mode
        composeTestRule
            .onNodeWithContentDescription("Search")
            .performClick()

        // Close search mode
        composeTestRule
            .onNodeWithContentDescription("Close search")
            .performClick()

        // Verify title is displayed again
        composeTestRule
            .onNodeWithText("Subscriptions")
            .assertIsDisplayed()

        // Verify search field is hidden
        composeTestRule
            .onNodeWithText("Search subscriptions...")
            .assertDoesNotExist()

        // Verify sort icon is visible again
        composeTestRule
            .onNodeWithContentDescription("Sort subscriptions")
            .assertIsDisplayed()
    }

    @Test
    fun subscriptionListScreen_searchFunctionality_allowsTextInput() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionListScreen(
                    onSubscriptionClick = {},
                    onAddSubscriptionClick = {}
                )
            }
        }

        // Activate search mode
        composeTestRule
            .onNodeWithContentDescription("Search")
            .performClick()

        // Type in search field
        composeTestRule
            .onNodeWithText("Search subscriptions...")
            .performTextInput("Netflix")

        // Verify text was entered
        composeTestRule
            .onNodeWithText("Netflix")
            .assertIsDisplayed()
    }

    @Test
    fun subscriptionListScreen_sortDialog_opensAndCloses() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionListScreen(
                    onSubscriptionClick = {},
                    onAddSubscriptionClick = {}
                )
            }
        }

        // Click sort icon
        composeTestRule
            .onNodeWithContentDescription("Sort subscriptions")
            .performClick()

        // Verify sort dialog appears
        composeTestRule
            .onNodeWithText("Sort by")
            .assertIsDisplayed()

        // Verify sort options are displayed
        composeTestRule
            .onNodeWithText("Name (A-Z)")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Cost (Low to High)")
            .assertIsDisplayed()

        // Close dialog
        composeTestRule
            .onNodeWithText("Done")
            .performClick()

        // Verify dialog is closed
        composeTestRule
            .onNodeWithText("Sort by")
            .assertDoesNotExist()
    }

    @Test
    fun subscriptionListScreen_sortDialog_allowsSortOptionSelection() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionListScreen(
                    onSubscriptionClick = {},
                    onAddSubscriptionClick = {}
                )
            }
        }

        // Open sort dialog
        composeTestRule
            .onNodeWithContentDescription("Sort subscriptions")
            .performClick()

        // Select a different sort option
        composeTestRule
            .onNodeWithText("Cost (Low to High)")
            .performClick()

        // Verify dialog closes after selection
        composeTestRule
            .onNodeWithText("Sort by")
            .assertDoesNotExist()
    }

    @Test
    fun subscriptionListScreen_emptyState_displaysCorrectMessage() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                EmptyContent(
                    isSearchActive = false,
                    searchQuery = ""
                )
            }
        }

        composeTestRule
            .onNodeWithText("No subscriptions yet")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Add your first subscription to get started")
            .assertIsDisplayed()
    }

    @Test
    fun subscriptionListScreen_emptySearchState_displaysCorrectMessage() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                EmptyContent(
                    isSearchActive = true,
                    searchQuery = ""
                )
            }
        }

        composeTestRule
            .onNodeWithText("Start typing to search")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Search by name, description, or category")
            .assertIsDisplayed()
    }

    @Test
    fun subscriptionListScreen_noSearchResults_displaysCorrectMessage() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                EmptyContent(
                    isSearchActive = true,
                    searchQuery = "NonExistentService"
                )
            }
        }

        composeTestRule
            .onNodeWithText("No subscriptions found")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Try adjusting your search terms")
            .assertIsDisplayed()
    }

    @Test
    fun subscriptionListScreen_errorState_displaysErrorMessage() {
        val errorMessage = "Failed to load subscriptions"
        
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                ErrorContent(
                    message = errorMessage,
                    onRetry = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("Something went wrong")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText(errorMessage)
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Try Again")
            .assertIsDisplayed()
    }

    @Test
    fun subscriptionListScreen_errorState_retryButtonWorks() {
        var retryClicked = false
        
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                ErrorContent(
                    message = "Error message",
                    onRetry = { retryClicked = true }
                )
            }
        }

        composeTestRule
            .onNodeWithText("Try Again")
            .performClick()

        assert(retryClicked)
    }

    @Test
    fun subscriptionListScreen_loadingState_displaysLoadingIndicator() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                LoadingContent()
            }
        }

        composeTestRule
            .onNodeWithText("Loading subscriptions...")
            .assertIsDisplayed()
    }

    @Test
    fun subscriptionListScreen_floatingActionButton_triggersCallback() {
        var addClicked = false
        
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionListScreen(
                    onSubscriptionClick = {},
                    onAddSubscriptionClick = { addClicked = true }
                )
            }
        }

        composeTestRule
            .onNodeWithContentDescription("Add subscription")
            .performClick()

        assert(addClicked)
    }
}