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
import com.subscriptionmanager.presentation.ui.dashboard.DashboardScreen
import com.subscriptionmanager.presentation.ui.theme.SubscriptionManagerTheme

/**
 * Accessibility tests for the Dashboard screen.
 * Verifies screen reader compatibility, touch targets, and semantic structure.
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class DashboardAccessibilityTest : BaseAccessibilityTest() {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createComposeRule()

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @Test
    fun dashboardScreen_hasProperAccessibilitySupport() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DashboardScreen()
            }
        }

        composeTestRule.runAllAccessibilityChecks()
    }

    @Test
    fun dashboardScreen_hasProperScreenReaderSupport() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DashboardScreen()
            }
        }

        // Verify main dashboard elements are accessible
        composeTestRule.onNodeWithText("Dashboard", substring = true)
            .assertIsDisplayed()

        // Verify spending overview cards have proper descriptions
        composeTestRule.onAllNodes(hasText("$", substring = true))
            .assertCountEquals(2) // Monthly and yearly spending cards

        // Verify upcoming renewals section is accessible
        composeTestRule.onNode(hasText("Upcoming Renewals", substring = true) or 
                              hasText("No upcoming renewals", substring = true))
            .assertExists()
    }

    @Test
    fun dashboardScreen_touchTargetsAreSufficient() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DashboardScreen()
            }
        }

        composeTestRule.verifyTouchTargetSizes()
    }

    @Test
    fun dashboardScreen_hasProperSemanticStructure() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DashboardScreen()
            }
        }

        // Verify the screen has a clear structure
        composeTestRule.onNodeWithText("Dashboard", substring = true)
            .assertIsDisplayed()

        // Verify spending cards are properly structured
        composeTestRule.onAllNodes(hasText("Monthly", substring = true) or 
                                  hasText("Yearly", substring = true))
            .assertCountEquals(2)

        // Verify navigation elements are accessible
        composeTestRule.onNode(hasText("View All", substring = true) or 
                              hasContentDescription("View all subscriptions"))
            .assertExists()
    }

    @Test
    fun dashboardScreen_supportsKeyboardNavigation() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DashboardScreen()
            }
        }

        composeTestRule.verifyKeyboardNavigation()
    }

    @Test
    fun dashboardScreen_hasProperContentDescriptions() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DashboardScreen()
            }
        }

        // Verify that interactive elements have content descriptions
        composeTestRule.onAllNodes(hasClickAction())
            .fetchSemanticsNodes()
            .forEach { node ->
                val hasDescription = node.config.contains(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription) ||
                                   node.config.contains(androidx.compose.ui.semantics.SemanticsProperties.Text)
                
                assert(hasDescription) {
                    "Interactive element should have content description or text for screen readers"
                }
            }
    }

    @Test
    fun dashboardScreen_handlesEmptyState() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DashboardScreen()
            }
        }

        // Wait for content to load
        composeTestRule.waitForIdle()

        // Verify empty state is accessible if no subscriptions exist
        val hasEmptyState = try {
            composeTestRule.onNode(hasText("No subscriptions", substring = true) or
                                  hasText("Add your first subscription", substring = true))
                .assertExists()
            true
        } catch (e: AssertionError) {
            false
        }

        val hasContent = try {
            composeTestRule.onNode(hasText("$", substring = true))
                .assertExists()
            true
        } catch (e: AssertionError) {
            false
        }

        // Either empty state or content should be present and accessible
        assert(hasEmptyState || hasContent) {
            "Dashboard should show either empty state or content, both accessible to screen readers"
        }
    }

    @Test
    fun dashboardScreen_refreshFunctionality_isAccessible() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DashboardScreen()
            }
        }

        // Verify pull-to-refresh is accessible (if implemented)
        // This would typically involve testing swipe gestures and refresh indicators
        composeTestRule.onRoot().assertExists()
        
        // Verify any refresh buttons have proper accessibility
        val refreshButton = try {
            composeTestRule.onNode(hasContentDescription("Refresh") or 
                                  hasText("Refresh", substring = true))
            true
        } catch (e: AssertionError) {
            false
        }

        // If refresh functionality exists, it should be accessible
        if (refreshButton) {
            composeTestRule.onNode(hasContentDescription("Refresh") or 
                                  hasText("Refresh", substring = true))
                .assertHasClickAction()
        }
    }
}