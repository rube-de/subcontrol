package com.subscriptionmanager

import androidx.benchmark.junit4.BenchmarkRule
import androidx.benchmark.junit4.measureRepeated
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.subscriptionmanager.domain.model.*
import com.subscriptionmanager.domain.usecase.DashboardData
import com.subscriptionmanager.presentation.ui.dashboard.DashboardContent
import com.subscriptionmanager.presentation.ui.subscriptions.SubscriptionListContent
import com.subscriptionmanager.presentation.ui.theme.SubscriptionManagerTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

/**
 * UI performance benchmarks for Compose components
 * Requirements: 8.6 - Performance testing and optimization
 */
@RunWith(AndroidJUnit4::class)
class UIPerformanceBenchmark {

    @get:Rule(order = 0)
    val benchmarkRule = BenchmarkRule()

    @get:Rule(order = 1)
    val composeTestRule = createComposeRule()

    @Test
    fun benchmarkDashboardComposition() {
        val dashboardData = createLargeDashboardData()

        benchmarkRule.measureRepeated {
            composeTestRule.setContent {
                SubscriptionManagerTheme {
                    DashboardContent(
                        data = dashboardData,
                        onNavigateToSubscriptions = {},
                        onNavigateToAnalytics = {},
                        onNavigateToAddSubscription = {},
                        onSubscriptionClick = {},
                        onRefresh = {}
                    )
                }
            }
            
            composeTestRule.waitForIdle()
        }
    }

    @Test
    fun benchmarkSubscriptionListComposition() {
        val subscriptions = createLargeSubscriptionList(100)

        benchmarkRule.measureRepeated {
            composeTestRule.setContent {
                SubscriptionManagerTheme {
                    SubscriptionListContent(
                        subscriptions = subscriptions,
                        searchQuery = "",
                        onSearchQueryChange = {},
                        onSubscriptionClick = {},
                        onToggleSubscriptionStatus = {},
                        isLoading = false,
                        error = null,
                        onRetry = {}
                    )
                }
            }
            
            composeTestRule.waitForIdle()
        }
    }

    @Test
    fun benchmarkScrollingPerformance() {
        val subscriptions = createLargeSubscriptionList(200)

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionListContent(
                    subscriptions = subscriptions,
                    searchQuery = "",
                    onSearchQueryChange = {},
                    onSubscriptionClick = {},
                    onToggleSubscriptionStatus = {},
                    isLoading = false,
                    error = null,
                    onRetry = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        benchmarkRule.measureRepeated {
            // Perform scrolling operations
            repeat(10) {
                composeTestRule
                    .onRoot()
                    .performTouchInput {
                        swipeUp()
                    }
            }
            
            composeTestRule.waitForIdle()
            
            // Scroll back to top
            repeat(10) {
                composeTestRule
                    .onRoot()
                    .performTouchInput {
                        swipeDown()
                    }
            }
            
            composeTestRule.waitForIdle()
        }
    }

    @Test
    fun benchmarkSearchFiltering() {
        val subscriptions = createSearchableSubscriptionList(300)

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionListContent(
                    subscriptions = subscriptions,
                    searchQuery = "",
                    onSearchQueryChange = {},
                    onSubscriptionClick = {},
                    onToggleSubscriptionStatus = {},
                    isLoading = false,
                    error = null,
                    onRetry = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        benchmarkRule.measureRepeated {
            // Simulate typing in search
            val searchQueries = listOf("Net", "Netflix", "Spot", "Spotify", "Adobe", "")
            
            searchQueries.forEach { query ->
                composeTestRule.setContent {
                    SubscriptionManagerTheme {
                        SubscriptionListContent(
                            subscriptions = if (query.isEmpty()) subscriptions 
                                          else subscriptions.filter { it.name.contains(query, ignoreCase = true) },
                            searchQuery = query,
                            onSearchQueryChange = {},
                            onSubscriptionClick = {},
                            onToggleSubscriptionStatus = {},
                            isLoading = false,
                            error = null,
                            onRetry = {}
                        )
                    }
                }
                composeTestRule.waitForIdle()
            }
        }
    }

    @Test
    fun benchmarkRecomposition() {
        var subscriptions = createLargeSubscriptionList(50)

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionListContent(
                    subscriptions = subscriptions,
                    searchQuery = "",
                    onSearchQueryChange = {},
                    onSubscriptionClick = {},
                    onToggleSubscriptionStatus = {},
                    isLoading = false,
                    error = null,
                    onRetry = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        benchmarkRule.measureRepeated {
            // Trigger recomposition by updating data
            subscriptions = subscriptions.map { subscription ->
                subscription.copy(
                    cost = Money(
                        subscription.cost.amount.add(BigDecimal("0.01")),
                        subscription.cost.currency
                    ),
                    updatedAt = LocalDateTime.now()
                )
            }

            composeTestRule.setContent {
                SubscriptionManagerTheme {
                    SubscriptionListContent(
                        subscriptions = subscriptions,
                        searchQuery = "",
                        onSearchQueryChange = {},
                        onSubscriptionClick = {},
                        onToggleSubscriptionStatus = {},
                        isLoading = false,
                        error = null,
                        onRetry = {}
                    )
                }
            }
            
            composeTestRule.waitForIdle()
        }
    }

    @Test
    fun benchmarkComplexLayoutComposition() {
        val dashboardData = createComplexDashboardData()

        benchmarkRule.measureRepeated {
            composeTestRule.setContent {
                SubscriptionManagerTheme {
                    DashboardContent(
                        data = dashboardData,
                        onNavigateToSubscriptions = {},
                        onNavigateToAnalytics = {},
                        onNavigateToAddSubscription = {},
                        onSubscriptionClick = {},
                        onRefresh = {}
                    )
                }
            }
            
            composeTestRule.waitForIdle()
        }
    }

    @Test
    fun benchmarkAnimationPerformance() {
        val subscriptions = createLargeSubscriptionList(20)

        composeTestRule.setContent {
            SubscriptionManagerTheme {
                SubscriptionListContent(
                    subscriptions = subscriptions,
                    searchQuery = "",
                    onSearchQueryChange = {},
                    onSubscriptionClick = {},
                    onToggleSubscriptionStatus = {},
                    isLoading = false,
                    error = null,
                    onRetry = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        benchmarkRule.measureRepeated {
            // Trigger animations by clicking items
            subscriptions.take(5).forEach { subscription ->
                composeTestRule
                    .onNodeWithText(subscription.name)
                    .performClick()
                
                composeTestRule.waitForIdle()
            }
        }
    }

    @Test
    fun benchmarkMemoryIntensiveComposition() {
        // Create subscriptions with large descriptions to test memory usage
        val memoryIntensiveSubscriptions = (1..100).map { index ->
            createTestSubscription("Memory Test $index").copy(
                description = "This is a very long description that contains a lot of text to test memory usage during composition. ".repeat(20)
            )
        }

        benchmarkRule.measureRepeated {
            composeTestRule.setContent {
                SubscriptionManagerTheme {
                    SubscriptionListContent(
                        subscriptions = memoryIntensiveSubscriptions,
                        searchQuery = "",
                        onSearchQueryChange = {},
                        onSubscriptionClick = {},
                        onToggleSubscriptionStatus = {},
                        isLoading = false,
                        error = null,
                        onRetry = {}
                    )
                }
            }
            
            composeTestRule.waitForIdle()
        }
    }

    @Test
    fun benchmarkStateUpdates() {
        var isLoading = false
        var error: String? = null
        val subscriptions = createLargeSubscriptionList(50)

        benchmarkRule.measureRepeated {
            // Cycle through different states
            val states = listOf(
                Triple(true, null, "Loading"),
                Triple(false, "Network error", "Error"),
                Triple(false, null, "Success")
            )

            states.forEach { (loading, errorMsg, _) ->
                isLoading = loading
                error = errorMsg

                composeTestRule.setContent {
                    SubscriptionManagerTheme {
                        SubscriptionListContent(
                            subscriptions = if (loading || error != null) emptyList() else subscriptions,
                            searchQuery = "",
                            onSearchQueryChange = {},
                            onSubscriptionClick = {},
                            onToggleSubscriptionStatus = {},
                            isLoading = loading,
                            error = errorMsg,
                            onRetry = {}
                        )
                    }
                }
                
                composeTestRule.waitForIdle()
            }
        }
    }

    /**
     * Helper functions to create test data
     */
    private fun createLargeDashboardData(): DashboardData {
        val upcomingRenewals = (1..20).map { index ->
            createTestSubscription("Upcoming $index").copy(
                nextRenewalDate = LocalDate.now().plusDays(index)
            )
        }

        val trialsEndingSoon = (1..15).map { index ->
            createTestSubscription("Trial $index").copy(
                isTrialPeriod = true,
                trialEndDate = LocalDate.now().plusDays(index)
            )
        }

        return DashboardData(
            totalMonthlySpend = 1247.85,
            totalYearlySpend = 14974.20,
            activeSubscriptionsCount = 35,
            upcomingRenewals = upcomingRenewals,
            trialsEndingSoon = trialsEndingSoon,
            currency = Currency.getInstance("USD")
        )
    }

    private fun createComplexDashboardData(): DashboardData {
        val upcomingRenewals = (1..50).map { index ->
            createTestSubscription("Complex Upcoming $index").copy(
                nextRenewalDate = LocalDate.now().plusDays(index % 30),
                cost = Money(BigDecimal("${(index % 100) + 5}.99"), Currency.getInstance("USD"))
            )
        }

        val trialsEndingSoon = (1..30).map { index ->
            createTestSubscription("Complex Trial $index").copy(
                isTrialPeriod = true,
                trialEndDate = LocalDate.now().plusDays(index % 7),
                cost = Money(BigDecimal("${(index % 50) + 10}.99"), Currency.getInstance("USD"))
            )
        }

        return DashboardData(
            totalMonthlySpend = 2547.85,
            totalYearlySpend = 30574.20,
            activeSubscriptionsCount = 80,
            upcomingRenewals = upcomingRenewals,
            trialsEndingSoon = trialsEndingSoon,
            currency = Currency.getInstance("USD")
        )
    }

    private fun createLargeSubscriptionList(count: Int): List<Subscription> {
        val services = listOf("Netflix", "Spotify", "Adobe", "Microsoft", "Google", "Apple", "Amazon", "Dropbox")
        val billingCycles = BillingCycle.values()

        return (1..count).map { index ->
            val service = services[index % services.size]
            val billingCycle = billingCycles[index % billingCycles.size]
            val cost = BigDecimal("${(index % 100) + 5}.99")

            createTestSubscription("$service Premium $index").copy(
                cost = Money(cost, Currency.getInstance("USD")),
                billingCycle = billingCycle,
                nextRenewalDate = LocalDate.now().plusDays((index % 365) + 1)
            )
        }
    }

    private fun createSearchableSubscriptionList(count: Int): List<Subscription> {
        val searchableServices = listOf(
            "Netflix Premium", "Netflix Basic", "Netflix Family",
            "Spotify Premium", "Spotify Family", "Spotify Student",
            "Adobe Creative Cloud", "Adobe Photoshop", "Adobe Illustrator",
            "Microsoft 365", "Microsoft Teams", "Microsoft OneDrive",
            "Google Workspace", "Google Drive", "Google Photos",
            "Apple Music", "Apple iCloud", "Apple TV+",
            "Amazon Prime", "Amazon Music", "Amazon Photos"
        )

        return (1..count).map { index ->
            val service = searchableServices[index % searchableServices.size]
            val cost = BigDecimal("${(index % 50) + 5}.99")

            createTestSubscription("$service ${if (index > searchableServices.size) "($index)" else ""}".trim()).copy(
                cost = Money(cost, Currency.getInstance("USD"))
            )
        }
    }

    private fun createTestSubscription(name: String): Subscription {
        return Subscription(
            id = UUID.randomUUID().toString(),
            name = name,
            description = "Performance test subscription",
            cost = Money(BigDecimal("9.99"), Currency.getInstance("USD")),
            billingCycle = BillingCycle.MONTHLY,
            nextRenewalDate = LocalDate.now().plusDays(30),
            category = Category(
                id = "test",
                name = "Test Category",
                colorHex = "#2196F3",
                icon = "test"
            ),
            isActive = true,
            isTrialPeriod = false,
            trialEndDate = null,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
    }
}