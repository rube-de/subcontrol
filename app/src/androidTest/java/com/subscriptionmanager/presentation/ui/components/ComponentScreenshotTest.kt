package com.subscriptionmanager.presentation.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit4.runners.AndroidJUnit4
import com.subscriptionmanager.domain.model.BillingCycle
import com.subscriptionmanager.domain.model.Category
import com.subscriptionmanager.domain.model.Money
import com.subscriptionmanager.domain.model.Subscription
import com.subscriptionmanager.presentation.ui.theme.SubscriptionManagerTheme
import java.time.LocalDate
import java.time.LocalDateTime
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.*

@RunWith(AndroidJUnit4::class)
class ComponentScreenshotTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun subscriptionCard_lightTheme_screenshot() {
        composeTestRule.setContent {
            SubscriptionManagerTheme(darkTheme = false) {
                Surface {
                    TestSubscriptionCard()
                }
            }
        }

        composeTestRule.onNodeWithTag("subscription_card").assertIsDisplayed()
        // In a real app, you would capture screenshots here using a screenshot testing library
    }

    @Test
    fun subscriptionCard_darkTheme_screenshot() {
        composeTestRule.setContent {
            SubscriptionManagerTheme(darkTheme = true) {
                Surface {
                    TestSubscriptionCard()
                }
            }
        }

        composeTestRule.onNodeWithTag("subscription_card").assertIsDisplayed()
    }

    @Test
    fun dashboardCard_lightTheme_screenshot() {
        composeTestRule.setContent {
            SubscriptionManagerTheme(darkTheme = false) {
                Surface {
                    TestDashboardCard()
                }
            }
        }

        composeTestRule.onNodeWithTag("dashboard_card").assertIsDisplayed()
    }

    @Test
    fun dashboardCard_darkTheme_screenshot() {
        composeTestRule.setContent {
            SubscriptionManagerTheme(darkTheme = true) {
                Surface {
                    TestDashboardCard()
                }
            }
        }

        composeTestRule.onNodeWithTag("dashboard_card").assertIsDisplayed()
    }

    @Test
    fun emptyState_lightTheme_screenshot() {
        composeTestRule.setContent {
            SubscriptionManagerTheme(darkTheme = false) {
                Surface {
                    TestEmptyStateComponent()
                }
            }
        }

        composeTestRule.onNodeWithTag("empty_state").assertIsDisplayed()
    }

    @Test
    fun emptyState_darkTheme_screenshot() {
        composeTestRule.setContent {
            SubscriptionManagerTheme(darkTheme = true) {
                Surface {
                    TestEmptyStateComponent()
                }
            }
        }

        composeTestRule.onNodeWithTag("empty_state").assertIsDisplayed()
    }

    @Test
    fun commonComponents_lightTheme_screenshot() {
        composeTestRule.setContent {
            SubscriptionManagerTheme(darkTheme = false) {
                Surface {
                    TestCommonComponents()
                }
            }
        }

        composeTestRule.onNodeWithTag("loading_state").assertIsDisplayed()
        composeTestRule.onNodeWithTag("error_state").assertIsDisplayed()
        composeTestRule.onNodeWithTag("section_header").assertIsDisplayed()
    }

    @Test
    fun commonComponents_darkTheme_screenshot() {
        composeTestRule.setContent {
            SubscriptionManagerTheme(darkTheme = true) {
                Surface {
                    TestCommonComponents()
                }
            }
        }

        composeTestRule.onNodeWithTag("loading_state").assertIsDisplayed()
        composeTestRule.onNodeWithTag("error_state").assertIsDisplayed()
        composeTestRule.onNodeWithTag("section_header").assertIsDisplayed()
    }

    @Composable
    private fun TestSubscriptionCard() {
        SubscriptionCard(
            subscription = Subscription(
                id = "test",
                name = "Netflix Premium",
                description = "4K streaming service",
                cost = Money(15.99, Currency.getInstance("USD")),
                billingCycle = BillingCycle.MONTHLY,
                nextRenewalDate = LocalDate.of(2024, 3, 15),
                category = Category(
                    id = "entertainment",
                    name = "Entertainment",
                    colorHex = "#E91E63",
                    icon = "movie"
                ),
                isActive = true,
                isTrialPeriod = false,
                trialEndDate = null,
                createdAt = LocalDateTime.of(2024, 1, 1, 0, 0),
                updatedAt = LocalDateTime.of(2024, 1, 1, 0, 0)
            ),
            modifier = Modifier
                .testTag("subscription_card")
                .padding(16.dp)
        )
    }

    @Composable
    private fun TestDashboardCard() {
        DashboardCard(
            title = "Monthly Spending",
            value = "$127.45",
            subtitle = "Across 8 subscriptions",
            icon = Icons.Default.Info,
            modifier = Modifier
                .testTag("dashboard_card")
                .padding(16.dp)
        )
    }

    @Composable
    private fun TestEmptyStateComponent() {
        EmptyState(
            title = "No subscriptions yet",
            description = "Start tracking your subscriptions to see your spending overview and get renewal reminders.",
            actionText = "Add Your First Subscription",
            onAction = { },
            modifier = Modifier
                .testTag("empty_state")
                .padding(16.dp)
        )
    }

    @Composable
    private fun TestCommonComponents() {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SectionHeader(
                title = "Your Subscriptions",
                subtitle = "8 active subscriptions",
                modifier = Modifier.testTag("section_header")
            )
            
            Box(
                modifier = Modifier
                    .height(100.dp)
                    .testTag("loading_state")
            ) {
                LoadingState(message = "Loading subscriptions...")
            }
            
            ErrorState(
                message = "Unable to load subscriptions",
                onRetry = { },
                modifier = Modifier.testTag("error_state")
            )
        }
    }
}