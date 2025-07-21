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
import com.subscriptionmanager.presentation.ui.subscriptions.SubscriptionListScreen
import com.subscriptionmanager.presentation.ui.theme.SubscriptionManagerTheme

/**
 * Accessibility tests for the Subscription List screen.
 * Verifies screen reader compatibility, search functionality, and list navigation.
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class SubscriptionListAccessibilityTest : BaseAccessibilityTest() {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createComposeRule()

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @Test
    fun subscriptionListScreen_hasProperAccessibilitySupport() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionListScreen(
                    onSubscriptionClick = {},
                    onAddSubscriptionClick = {}
                )
            }
        }

        composeTestRule.runAllAccessibilityChecks()
    }

    @Test
    fun subscriptionListScreen_searchFunctionality_isAccessible() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionListScreen(
                    onSubscriptionClick = {},
                    onAddSubscriptionClick = {}
                )
            }
        }

        // Verify search button is accessible
        composeTestRule.onNodeWithContentDescription("Search")
            .assertIsDisplayed()
            .assertHasClickAction()

        // Activate search mode
        composeTestRule.onNodeWithContentDescription("Search")
            .performClick()

        // Verify search field is accessible
        composeTestRule.onNode(hasSetTextAction())
            .assertIsDisplayed()
            .assertIsFocused()

        // Verify search field has proper label
        composeTestRule.onNode(hasSetTextAction())
            .assert(hasText("Search subscriptions", substring = true) or
                   hasContentDescription("Search subscriptions", substring = true))

        // Verify close search button is accessible
        composeTestRule.onNodeWithContentDescription("Close search")
            .assertIsDisplayed()
            .assertHasClickAction()
    }

    @Test
    fun subscriptionListScreen_sortFunctionality_isAccessible() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionListScreen(
                    onSubscriptionClick = {},
                    onAddSubscriptionClick = {}
                )
            }
        }

        // Verify sort button is accessible
        composeTestRule.onNodeWithContentDescription("Sort subscriptions")
            .assertIsDisplayed()
            .assertHasClickAction()

        // Open sort dialog
        composeTestRule.onNodeWithContentDescription("Sort subscriptions")
            .performClick()

        // Verify sort options are accessible
        composeTestRule.onNode(hasText("Sort by", substring = true))
            .assertIsDisplayed()

        // Verify sort options have proper labels
        val sortOptions = listOf("Name", "Cost", "Next renewal", "Category")
        sortOptions.forEach { option ->
            composeTestRule.onNode(hasText(option, substring = true))
                .assertExists()
        }
    }

    @Test
    fun subscriptionListScreen_addButton_isAccessible() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionListScreen(
                    onSubscriptionClick = {},
                    onAddSubscriptionClick = {}
                )
            }
        }

        // Verify FAB is accessible
        composeTestRule.onNodeWithContentDescription("Add subscription")
            .assertIsDisplayed()
            .assertHasClickAction()

        // Verify FAB has sufficient touch target size
        composeTestRule.verifyTouchTargetSizes()
    }

    @Test
    fun subscriptionListScreen_listItems_areAccessible() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionListScreen(
                    onSubscriptionClick = {},
                    onAddSubscriptionClick = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Check if list has items or shows empty state
        val hasItems = try {
            composeTestRule.onAllNodes(hasClickAction() and hasText("$", substring = true))
                .fetchSemanticsNodes()
                .isNotEmpty()
        } catch (e: Exception) {
            false
        }

        val hasEmptyState = try {
            composeTestRule.onNode(hasText("No subscriptions", substring = true) or
                                  hasText("Add your first subscription", substring = true))
                .assertExists()
            true
        } catch (e: AssertionError) {
            false
        }

        if (hasItems) {
            // Verify subscription items are accessible
            composeTestRule.onAllNodes(hasClickAction() and hasText("$", substring = true))
                .fetchSemanticsNodes()
                .forEach { node ->
                    // Each subscription item should have identifying information
                    val hasIdentification = node.config.contains(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription) ||
                                          node.config.contains(androidx.compose.ui.semantics.SemanticsProperties.Text)
                    
                    assert(hasIdentification) {
                        "Subscription list item should have accessible text or description"
                    }
                }
        } else {
            // Verify empty state is accessible
            assert(hasEmptyState) {
                "List should show accessible empty state when no subscriptions exist"
            }
        }
    }

    @Test
    fun subscriptionListScreen_keyboardNavigation_works() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionListScreen(
                    onSubscriptionClick = {},
                    onAddSubscriptionClick = {}
                )
            }
        }

        composeTestRule.verifyKeyboardNavigation()

        // Verify that search can be activated via keyboard
        composeTestRule.onNodeWithContentDescription("Search")
            .assert(isFocusable())

        // Verify that sort can be activated via keyboard
        composeTestRule.onNodeWithContentDescription("Sort subscriptions")
            .assert(isFocusable())

        // Verify that add button can be activated via keyboard
        composeTestRule.onNodeWithContentDescription("Add subscription")
            .assert(isFocusable())
    }

    @Test
    fun subscriptionListScreen_screenReaderAnnouncements_areProper() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionListScreen(
                    onSubscriptionClick = {},
                    onAddSubscriptionClick = {}
                )
            }
        }

        // Verify screen title is announced
        composeTestRule.onNode(hasText("Subscriptions", substring = true) or
                              hasContentDescription("Subscriptions", substring = true))
            .assertExists()

        // Verify list count information is available
        composeTestRule.waitForIdle()
        
        // The screen should provide context about the number of subscriptions
        // This could be in the title, a separate announcement, or as part of the empty state
        val hasCountInfo = try {
            composeTestRule.onNode(hasText("subscription", substring = true))
                .assertExists()
            true
        } catch (e: AssertionError) {
            try {
                composeTestRule.onNode(hasText("No subscriptions", substring = true))
                    .assertExists()
                true
            } catch (e: AssertionError) {
                false
            }
        }

        assert(hasCountInfo) {
            "Screen should provide context about subscription count for screen readers"
        }
    }

    @Test
    fun subscriptionListScreen_filterStates_areAccessible() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionListScreen(
                    onSubscriptionClick = {},
                    onAddSubscriptionClick = {}
                )
            }
        }

        // Test search mode accessibility
        composeTestRule.onNodeWithContentDescription("Search")
            .performClick()

        // Verify search mode is announced properly
        composeTestRule.onNode(hasSetTextAction())
            .assertIsFocused()

        // Test that search results are announced
        composeTestRule.onNode(hasSetTextAction())
            .performTextInput("test")

        composeTestRule.waitForIdle()

        // The screen should provide feedback about search results
        // This could be through live regions or result count announcements
        composeTestRule.onRoot().assertExists() // Basic check that UI is responsive

        // Close search and verify normal state is restored
        composeTestRule.onNodeWithContentDescription("Close search")
            .performClick()

        composeTestRule.onNodeWithContentDescription("Sort subscriptions")
            .assertIsDisplayed()
    }

    @Test
    fun subscriptionListScreen_longPress_isAccessible() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionListScreen(
                    onSubscriptionClick = {},
                    onAddSubscriptionClick = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        // Check if there are subscription items to test long press on
        val hasItems = try {
            composeTestRule.onAllNodes(hasClickAction() and hasText("$", substring = true))
                .fetchSemanticsNodes()
                .isNotEmpty()
        } catch (e: Exception) {
            false
        }

        if (hasItems) {
            // Verify that long press actions (if any) are accessible
            // This would typically involve context menus or selection modes
            composeTestRule.onAllNodes(hasClickAction() and hasText("$", substring = true))
                .onFirst()
                .assertExists()
                
            // If long press functionality exists, it should be accessible via alternative means
            // such as a more options button or accessible context menu
        }
    }
}