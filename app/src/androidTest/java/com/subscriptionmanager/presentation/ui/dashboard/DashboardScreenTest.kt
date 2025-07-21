package com.subscriptionmanager.presentation.ui.dashboard

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.subscriptionmanager.domain.model.*
import com.subscriptionmanager.domain.usecase.DashboardData
import com.subscriptionmanager.presentation.ui.theme.SubscriptionManagerTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@RunWith(AndroidJUnit4::class)
class DashboardScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleSubscription = Subscription(
        id = "1",
        name = "Netflix",
        description = "Streaming service",
        cost = Money(15.99, Currency.getInstance("USD")),
        billingCycle = BillingCycle.MONTHLY,
        nextRenewalDate = LocalDate.now().plusDays(3),
        category = Category(
            id = "entertainment",
            name = "Entertainment",
            colorHex = "#E91E63",
            icon = "movie"
        ),
        isActive = true,
        isTrialPeriod = false,
        trialEndDate = null,
        createdAt = LocalDateTime.now(),
        updatedAt = LocalDateTime.now()
    )

    private val sampleTrialSubscription = Subscription(
        id = "2",
        name = "Spotify Premium",
        description = "Music streaming",
        cost = Money(9.99, Currency.getInstance("USD")),
        billingCycle = BillingCycle.MONTHLY,
        nextRenewalDate = LocalDate.now().plusDays(10),
        category = Category(
            id = "music",
            name = "Music",
            colorHex = "#4CAF50",
            icon = "music"
        ),
        isActive = true,
        isTrialPeriod = true,
        trialEndDate = LocalDate.now().plusDays(2),
        createdAt = LocalDateTime.now(),
        updatedAt = LocalDateTime.now()
    )

    private val sampleDashboardData = DashboardData(
        totalMonthlySpend = 127.45,
        totalYearlySpend = 1529.40,
        activeSubscriptionsCount = 8,
        upcomingRenewals = listOf(sampleSubscription),
        trialsEndingSoon = listOf(sampleTrialSubscription),
        currency = Currency.getInstance("USD")
    )

    @Test
    fun dashboardContent_displaysWelcomeHeader() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DashboardContent(
                    data = sampleDashboardData,
                    onNavigateToSubscriptions = {},
                    onNavigateToAnalytics = {},
                    onNavigateToAddSubscription = {},
                    onSubscriptionClick = {},
                    onRefresh = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("Welcome back!")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Here's your subscription overview")
            .assertIsDisplayed()
    }

    @Test
    fun dashboardContent_displaysSpendingOverview() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DashboardContent(
                    data = sampleDashboardData,
                    onNavigateToSubscriptions = {},
                    onNavigateToAnalytics = {},
                    onNavigateToAddSubscription = {},
                    onSubscriptionClick = {},
                    onRefresh = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("Spending Overview")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Monthly")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("$127.45")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Yearly")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("$1529.40")
            .assertIsDisplayed()
    }

    @Test
    fun dashboardContent_displaysQuickStats() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DashboardContent(
                    data = sampleDashboardData,
                    onNavigateToSubscriptions = {},
                    onNavigateToAnalytics = {},
                    onNavigateToAddSubscription = {},
                    onSubscriptionClick = {},
                    onRefresh = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("Quick Stats")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Active")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("8")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Renewals")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("1")
            .assertIsDisplayed()
    }

    @Test
    fun dashboardContent_displaysUpcomingRenewals() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DashboardContent(
                    data = sampleDashboardData,
                    onNavigateToSubscriptions = {},
                    onNavigateToAnalytics = {},
                    onNavigateToAddSubscription = {},
                    onSubscriptionClick = {},
                    onRefresh = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("Upcoming Renewals")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("1 renewals in the next 30 days")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Netflix")
            .assertIsDisplayed()
    }

    @Test
    fun dashboardContent_displaysTrialsEndingSoon() {
        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DashboardContent(
                    data = sampleDashboardData,
                    onNavigateToSubscriptions = {},
                    onNavigateToAnalytics = {},
                    onNavigateToAddSubscription = {},
                    onSubscriptionClick = {},
                    onRefresh = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("Trials Ending Soon")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("1 trials ending in the next 7 days")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Spotify Premium")
            .assertIsDisplayed()
    }

    @Test
    fun dashboardContent_clickAnalyticsButton_triggersNavigation() {
        var analyticsClicked = false

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DashboardContent(
                    data = sampleDashboardData,
                    onNavigateToSubscriptions = {},
                    onNavigateToAnalytics = { analyticsClicked = true },
                    onNavigateToAddSubscription = {},
                    onSubscriptionClick = {},
                    onRefresh = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("View Analytics")
            .performClick()

        assert(analyticsClicked)
    }

    @Test
    fun dashboardContent_clickAddSubscriptionButton_triggersNavigation() {
        var addSubscriptionClicked = false

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DashboardContent(
                    data = sampleDashboardData,
                    onNavigateToSubscriptions = {},
                    onNavigateToAnalytics = {},
                    onNavigateToAddSubscription = { addSubscriptionClicked = true },
                    onSubscriptionClick = {},
                    onRefresh = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("Add New Subscription")
            .performClick()

        assert(addSubscriptionClicked)
    }

    @Test
    fun dashboardContent_clickSubscriptionCard_triggersNavigation() {
        var clickedSubscriptionId = ""

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DashboardContent(
                    data = sampleDashboardData,
                    onNavigateToSubscriptions = {},
                    onNavigateToAnalytics = {},
                    onNavigateToAddSubscription = {},
                    onSubscriptionClick = { clickedSubscriptionId = it },
                    onRefresh = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("Netflix")
            .performClick()

        assert(clickedSubscriptionId == "1")
    }

    @Test
    fun dashboardContent_clickViewAllRenewals_triggersNavigation() {
        var subscriptionsClicked = false

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DashboardContent(
                    data = sampleDashboardData,
                    onNavigateToSubscriptions = { subscriptionsClicked = true },
                    onNavigateToAnalytics = {},
                    onNavigateToAddSubscription = {},
                    onSubscriptionClick = {},
                    onRefresh = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("View All")
            .performClick()

        assert(subscriptionsClicked)
    }

    @Test
    fun dashboardContent_emptyState_displaysWhenNoSubscriptions() {
        val emptyData = sampleDashboardData.copy(
            activeSubscriptionsCount = 0,
            upcomingRenewals = emptyList(),
            trialsEndingSoon = emptyList(),
            totalMonthlySpend = 0.0,
            totalYearlySpend = 0.0
        )

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DashboardContent(
                    data = emptyData,
                    onNavigateToSubscriptions = {},
                    onNavigateToAnalytics = {},
                    onNavigateToAddSubscription = {},
                    onSubscriptionClick = {},
                    onRefresh = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("No subscriptions yet")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Start tracking your subscriptions to see your spending overview and get renewal reminders.")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Add Your First Subscription")
            .assertIsDisplayed()
    }

    @Test
    fun dashboardContent_hidesRenewalsSection_whenNoUpcomingRenewals() {
        val dataWithoutRenewals = sampleDashboardData.copy(
            upcomingRenewals = emptyList()
        )

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DashboardContent(
                    data = dataWithoutRenewals,
                    onNavigateToSubscriptions = {},
                    onNavigateToAnalytics = {},
                    onNavigateToAddSubscription = {},
                    onSubscriptionClick = {},
                    onRefresh = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("Upcoming Renewals")
            .assertDoesNotExist()
    }

    @Test
    fun dashboardContent_hidesTrialsSection_whenNoTrialsEndingSoon() {
        val dataWithoutTrials = sampleDashboardData.copy(
            trialsEndingSoon = emptyList()
        )

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DashboardContent(
                    data = dataWithoutTrials,
                    onNavigateToSubscriptions = {},
                    onNavigateToAnalytics = {},
                    onNavigateToAddSubscription = {},
                    onSubscriptionClick = {},
                    onRefresh = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("Trials Ending Soon")
            .assertDoesNotExist()
    }

    @Test
    fun dashboardContent_displaysCorrectCurrencyFormatting() {
        val eurData = sampleDashboardData.copy(
            currency = Currency.getInstance("EUR"),
            totalMonthlySpend = 99.99,
            totalYearlySpend = 1199.88
        )

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DashboardContent(
                    data = eurData,
                    onNavigateToSubscriptions = {},
                    onNavigateToAnalytics = {},
                    onNavigateToAddSubscription = {},
                    onSubscriptionClick = {},
                    onRefresh = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("€99.99")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("€1199.88")
            .assertIsDisplayed()
    }

    @Test
    fun dashboardContent_pullToRefresh_triggersRefreshCallback() {
        var refreshCalled = false

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                DashboardContent(
                    data = sampleDashboardData,
                    onNavigateToSubscriptions = {},
                    onNavigateToAnalytics = {},
                    onNavigateToAddSubscription = {},
                    onSubscriptionClick = {},
                    onRefresh = { refreshCalled = true }
                )
            }
        }

        // Perform pull-to-refresh gesture
        composeTestRule
            .onRoot()
            .performTouchInput {
                swipeDown(
                    startY = 100f,
                    endY = 500f
                )
            }

        // Wait for the refresh animation
        composeTestRule.waitForIdle()

        assert(refreshCalled)
    }


}