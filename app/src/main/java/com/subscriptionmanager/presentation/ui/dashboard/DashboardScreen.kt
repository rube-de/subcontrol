package com.subscriptionmanager.presentation.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.subscriptionmanager.domain.model.*
import com.subscriptionmanager.domain.usecase.DashboardData
import com.subscriptionmanager.presentation.ui.components.*
import com.subscriptionmanager.presentation.ui.theme.SubscriptionManagerTheme
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

/**
 * Dashboard screen showing subscription overview and key metrics
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToSubscriptions: () -> Unit = {},
    onNavigateToAnalytics: () -> Unit = {},
    onNavigateToAddSubscription: () -> Unit = {},
    onSubscriptionClick: (String) -> Unit = {},
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    when (val currentState = uiState) {
        is DashboardUiState.Loading -> {
            LoadingState(
                message = "Loading your dashboard...",
                modifier = Modifier.fillMaxSize()
            )
        }
        
        is DashboardUiState.Success -> {
            DashboardContent(
                data = currentState.data,
                onNavigateToSubscriptions = onNavigateToSubscriptions,
                onNavigateToAnalytics = onNavigateToAnalytics,
                onNavigateToAddSubscription = onNavigateToAddSubscription,
                onSubscriptionClick = onSubscriptionClick,
                onRefresh = { viewModel.refresh() },
                modifier = Modifier.fillMaxSize()
            )
        }
        
        is DashboardUiState.Error -> {
            ErrorState(
                message = currentState.message,
                onRetry = { viewModel.refresh() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            )
        }
    }
}

/**
 * Dashboard content when data is successfully loaded
 */
@OptIn(ExperimentalMaterialApi::class)
@Composable
internal fun DashboardContent(
    data: DashboardData,
    onNavigateToSubscriptions: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToAddSubscription: () -> Unit,
    onSubscriptionClick: (String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isRefreshing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    
    val pullRefreshState = rememberPullRefreshState(
        refreshing = isRefreshing,
        onRefresh = {
            isRefreshing = true
            onRefresh()
            // Reset refreshing state after a short delay to show the animation
            coroutineScope.launch {
                delay(1000)
                isRefreshing = false
            }
        }
    )
    
    Box(
        modifier = modifier.pullRefresh(pullRefreshState)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
        // Welcome header
        item {
            WelcomeHeader()
        }
        
        // Spending overview cards
        item {
            SpendingOverviewSection(
                data = data,
                onNavigateToAnalytics = onNavigateToAnalytics
            )
        }
        
        // Quick stats
        item {
            QuickStatsSection(
                data = data,
                onNavigateToSubscriptions = onNavigateToSubscriptions,
                onNavigateToAddSubscription = onNavigateToAddSubscription
            )
        }
        
        // Upcoming renewals
        if (data.upcomingRenewals.isNotEmpty()) {
            item {
                UpcomingRenewalsSection(
                    renewals = data.upcomingRenewals,
                    onSubscriptionClick = onSubscriptionClick,
                    onViewAll = onNavigateToSubscriptions
                )
            }
        }
        
        // Trials ending soon
        if (data.trialsEndingSoon.isNotEmpty()) {
            item {
                TrialsEndingSection(
                    trials = data.trialsEndingSoon,
                    onSubscriptionClick = onSubscriptionClick
                )
            }
        }
        
        // Empty state for no subscriptions
        if (data.activeSubscriptionsCount == 0) {
            item {
                EmptyDashboardState(
                    onNavigateToAddSubscription = onNavigateToAddSubscription
                )
            }
        }
    }
        
        PullRefreshIndicator(
            refreshing = isRefreshing,
            state = pullRefreshState,
            modifier = Modifier.align(Alignment.TopCenter),
            backgroundColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        )
    }
}

/**
 * Welcome header section
 */
@Composable
private fun WelcomeHeader() {
    Column {
        Text(
            text = "Welcome back!",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Here's your subscription overview",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
    }
}

/**
 * Spending overview section with monthly and yearly totals
 */
@Composable
private fun SpendingOverviewSection(
    data: DashboardData,
    onNavigateToAnalytics: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            title = "Spending Overview",
            action = {
                TextButton(onClick = onNavigateToAnalytics) {
                    Text("View Analytics")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DashboardCard(
                title = "Monthly",
                value = formatCurrency(data.totalMonthlySpend, data.currency),
                subtitle = "Current spending",
                icon = Icons.Default.DateRange,
                onClick = onNavigateToAnalytics,
                modifier = Modifier.weight(1f)
            )
            
            DashboardCard(
                title = "Yearly",
                value = formatCurrency(data.totalYearlySpend, data.currency),
                subtitle = "Projected annual",
                icon = Icons.Default.DateRange,
                onClick = onNavigateToAnalytics,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Quick stats section
 */
@Composable
private fun QuickStatsSection(
    data: DashboardData,
    onNavigateToSubscriptions: () -> Unit,
    onNavigateToAddSubscription: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            title = "Quick Stats"
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DashboardCard(
                title = "Active",
                value = data.activeSubscriptionsCount.toString(),
                subtitle = "subscriptions",
                icon = Icons.Default.List,
                onClick = onNavigateToSubscriptions,
                modifier = Modifier.weight(1f)
            )
            
            DashboardCard(
                title = "Renewals",
                value = data.upcomingRenewals.size.toString(),
                subtitle = "next 30 days",
                icon = Icons.Default.Notifications,
                onClick = onNavigateToSubscriptions,
                modifier = Modifier.weight(1f)
            )
        }
        
        // Add subscription button
        Button(
            onClick = onNavigateToAddSubscription,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add New Subscription")
        }
    }
}

/**
 * Upcoming renewals section
 */
@Composable
private fun UpcomingRenewalsSection(
    renewals: List<Subscription>,
    onSubscriptionClick: (String) -> Unit,
    onViewAll: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            title = "Upcoming Renewals",
            subtitle = "${renewals.size} renewals in the next 30 days",
            action = {
                TextButton(onClick = onViewAll) {
                    Text("View All")
                }
            }
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(renewals.take(5)) { subscription ->
                SubscriptionCard(
                    subscription = subscription,
                    onClick = { onSubscriptionClick(subscription.id) },
                    modifier = Modifier.width(280.dp)
                )
            }
        }
    }
}

/**
 * Trials ending soon section
 */
@Composable
private fun TrialsEndingSection(
    trials: List<Subscription>,
    onSubscriptionClick: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            title = "Trials Ending Soon",
            subtitle = "${trials.size} trials ending in the next 7 days"
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(trials) { subscription ->
                SubscriptionCard(
                    subscription = subscription,
                    onClick = { onSubscriptionClick(subscription.id) },
                    modifier = Modifier.width(280.dp)
                )
            }
        }
    }
}

/**
 * Empty state when user has no subscriptions
 */
@Composable
private fun EmptyDashboardState(
    onNavigateToAddSubscription: () -> Unit
) {
    EmptyState(
        title = "No subscriptions yet",
        description = "Start tracking your subscriptions to see your spending overview and get renewal reminders.",
        actionText = "Add Your First Subscription",
        onAction = onNavigateToAddSubscription
    )
}

/**
 * Helper function to format currency
 */
private fun formatCurrency(amount: Double, currency: Currency): String {
    return "${currency.symbol}${String.format("%.2f", amount)}"
}

@Preview(showBackground = true)
@Composable
private fun DashboardScreenPreview() {
    SubscriptionManagerTheme {
        Surface {
            val sampleData = DashboardData(
                totalMonthlySpend = 127.45,
                totalYearlySpend = 1529.40,
                activeSubscriptionsCount = 8,
                upcomingRenewals = listOf(
                    Subscription(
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
                ),
                trialsEndingSoon = listOf(),
                currency = Currency.getInstance("USD")
            )
            
            DashboardContent(
                data = sampleData,
                onNavigateToSubscriptions = {},
                onNavigateToAnalytics = {},
                onNavigateToAddSubscription = {},
                onSubscriptionClick = {},
                onRefresh = {}
            )
        }
    }
}