package com.subscriptionmanager.presentation.ui.analytics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.subscriptionmanager.presentation.ui.components.ChartDataPoint
import com.subscriptionmanager.presentation.ui.components.LineChart
import com.subscriptionmanager.presentation.ui.components.PieChart
import com.subscriptionmanager.presentation.ui.theme.ChartColors
import com.subscriptionmanager.presentation.ui.theme.SubscriptionManagerTheme
import java.text.NumberFormat
import java.util.Currency

/**
 * Analytics screen showing spending trends and category breakdowns
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    modifier: Modifier = Modifier,
    viewModel: AnalyticsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedTimePeriod by viewModel.selectedTimePeriod.collectAsState()
    
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Top App Bar
        TopAppBar(
            title = {
                Text(
                    text = "Analytics",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            },
            actions = {
                IconButton(onClick = { viewModel.refresh() }) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh analytics"
                    )
                }
            }
        )
        
        when (val currentState = uiState) {
            is AnalyticsUiState.Loading -> {
                AnalyticsLoadingContent()
            }
            is AnalyticsUiState.Success -> {
                AnalyticsContent(
                    data = currentState.data,
                    selectedTimePeriod = selectedTimePeriod,
                    onTimePeriodChanged = viewModel::updateTimePeriod,
                    modifier = Modifier.fillMaxSize()
                )
            }
            is AnalyticsUiState.Error -> {
                AnalyticsErrorContent(
                    message = currentState.message,
                    onRetry = { viewModel.refresh() }
                )
            }
        }
    }
}

@Composable
private fun AnalyticsLoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator()
            Text(
                text = "Loading analytics...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun AnalyticsErrorContent(
    message: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Error loading analytics",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Button(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}

@Composable
private fun AnalyticsContent(
    data: AnalyticsData,
    selectedTimePeriod: TimePeriod,
    onTimePeriodChanged: (TimePeriod) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Time period selector
        item {
            TimePeriodSelector(
                selectedPeriod = selectedTimePeriod,
                onPeriodSelected = onTimePeriodChanged
            )
        }
        
        // Summary cards
        item {
            AnalyticsSummaryCards(data = data, timePeriod = selectedTimePeriod)
        }
        
        // Spending trends chart
        item {
            SpendingTrendsChart(data = data, timePeriod = selectedTimePeriod)
        }
        
        // Category breakdown chart
        item {
            CategoryBreakdownChart(data = data)
        }
        
        // Additional insights
        item {
            AnalyticsInsights(data = data)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePeriodSelector(
    selectedPeriod: TimePeriod,
    onPeriodSelected: (TimePeriod) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TimePeriod.values().forEach { period ->
                FilterChip(
                    onClick = { onPeriodSelected(period) },
                    label = {
                        Text(
                            text = when (period) {
                                TimePeriod.MONTHLY -> "Monthly"
                                TimePeriod.YEARLY -> "Yearly"
                            }
                        )
                    },
                    selected = selectedPeriod == period,
                    leadingIcon = if (selectedPeriod == period) {
                        {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else null
                )
            }
        }
    }
}

@Composable
private fun AnalyticsSummaryCards(
    data: AnalyticsData,
    timePeriod: TimePeriod
) {
    val currencyFormat = NumberFormat.getCurrencyInstance().apply {
        currency = data.currency
    }
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Current period spending
        SummaryCard(
            title = when (timePeriod) {
                TimePeriod.MONTHLY -> "This Month"
                TimePeriod.YEARLY -> "This Year"
            },
            value = currencyFormat.format(
                when (timePeriod) {
                    TimePeriod.MONTHLY -> data.spendingAnalytics.currentMonthSpending.toDouble()
                    TimePeriod.YEARLY -> data.spendingAnalytics.currentYearSpending.toDouble()
                }
            ),
            modifier = Modifier.weight(1f)
        )
        
        // Average spending
        SummaryCard(
            title = "Average",
            value = currencyFormat.format(
                when (timePeriod) {
                    TimePeriod.MONTHLY -> {
                        val history = data.spendingAnalytics.monthlySpendingHistory.values
                        if (history.isNotEmpty()) history.map { it.toDouble() }.average() else 0.0
                    }
                    TimePeriod.YEARLY -> {
                        val history = data.spendingAnalytics.yearlySpendingHistory.values
                        if (history.isNotEmpty()) history.map { it.toDouble() }.average() else 0.0
                    }
                }
            ),
            modifier = Modifier.weight(1f)
        )
        
        // Growth rate
        SummaryCard(
            title = "Growth",
            value = "${String.format("%.1f", data.spendingTrends.growthRate)}%",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun SpendingTrendsChart(
    data: AnalyticsData,
    timePeriod: TimePeriod
) {
    val trendData = when (timePeriod) {
        TimePeriod.MONTHLY -> data.spendingTrends.monthlyTrends
        TimePeriod.YEARLY -> data.spendingTrends.yearlyTrends
    }
    
    val chartDataPoints = trendData.map { trendPoint ->
        ChartDataPoint(
            label = trendPoint.period,
            value = trendPoint.spending.toDouble(),
            color = ChartColors[0]
        )
    }
    
    LineChart(
        title = when (timePeriod) {
            TimePeriod.MONTHLY -> "Monthly Spending Trends"
            TimePeriod.YEARLY -> "Yearly Spending Trends"
        },
        dataPoints = chartDataPoints
    )
}

@Composable
private fun CategoryBreakdownChart(data: AnalyticsData) {
    val chartDataPoints = data.categoryAnalytics.categoryBreakdown.entries
        .mapIndexed { index, (category, money) ->
            ChartDataPoint(
                label = category.name,
                value = money.toDouble(),
                color = ChartColors[index % ChartColors.size]
            )
        }
        .sortedByDescending { it.value }
        .take(8) // Show top 8 categories
    
    PieChart(
        title = "Spending by Category",
        dataPoints = chartDataPoints
    )
}

@Composable
private fun AnalyticsInsights(data: AnalyticsData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Insights",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            // Active categories count
            InsightItem(
                title = "Active Categories",
                value = "${data.categoryAnalytics.activeCategoriesCount}",
                description = "categories with active subscriptions"
            )
            
            // Peak spending month
            data.spendingTrends.peakSpendingMonth?.let { peak ->
                InsightItem(
                    title = "Peak Spending",
                    value = NumberFormat.getCurrencyInstance().apply { 
                        currency = data.currency 
                    }.format(peak.spending.toDouble()),
                    description = "in ${peak.period}"
                )
            }
            
            // Subscription count trend
            val latestTrend = data.spendingTrends.subscriptionCountTrends.lastOrNull()
            latestTrend?.let { trend ->
                InsightItem(
                    title = "Active Subscriptions",
                    value = "${trend.activeSubscriptions}",
                    description = "${trend.trialSubscriptions} trial subscriptions"
                )
            }
        }
    }
}

@Composable
private fun InsightItem(
    title: String,
    value: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
        
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun AnalyticsScreenPreview() {
    SubscriptionManagerTheme {
        Surface {
            // Preview with mock data would go here
            // For now, showing loading state
            Column(modifier = Modifier.fillMaxSize()) {
                TopAppBar(
                    title = {
                        Text(
                            text = "Analytics",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    actions = {
                        IconButton(onClick = { }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh analytics"
                            )
                        }
                    }
                )
                AnalyticsLoadingContent()
            }
        }
    }
}