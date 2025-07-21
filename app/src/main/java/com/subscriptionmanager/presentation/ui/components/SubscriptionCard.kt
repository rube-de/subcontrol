package com.subscriptionmanager.presentation.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.subscriptionmanager.domain.model.BillingCycle
import com.subscriptionmanager.domain.model.Category
import com.subscriptionmanager.domain.model.Money
import com.subscriptionmanager.domain.model.Subscription
import com.subscriptionmanager.presentation.ui.theme.SubscriptionActive
import com.subscriptionmanager.presentation.ui.theme.SubscriptionExpiring
import com.subscriptionmanager.presentation.ui.theme.SubscriptionManagerTheme
import com.subscriptionmanager.presentation.ui.theme.SubscriptionTrial
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

/**
 * A Material 3 card component for displaying subscription information
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionCard(
    subscription: Subscription,
    onClick: () -> Unit = {},
    onMenuClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp,
            pressedElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header row with title and menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = subscription.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subscription.description.isNullOrBlank()) {
                        Text(
                            text = subscription.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                
                IconButton(onClick = onMenuClick) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Cost and billing cycle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "${subscription.cost.currency.symbol}${String.format("%.2f", subscription.cost.amount)}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "per ${subscription.billingCycle.name.lowercase()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
                
                // Status indicator
                SubscriptionStatusChip(
                    subscription = subscription
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Next renewal date
            Text(
                text = "Next renewal: ${subscription.nextRenewalDate}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
        }
    }
}

/**
 * Status chip component for subscription status
 */
@Composable
private fun SubscriptionStatusChip(
    subscription: Subscription,
    modifier: Modifier = Modifier
) {
    val (text, color) = when {
        subscription.isTrialPeriod -> "Trial" to SubscriptionTrial
        !subscription.isActive -> "Inactive" to MaterialTheme.colorScheme.outline
        // Check if renewal is within 7 days (simplified logic)
        else -> "Active" to SubscriptionActive
    }
    
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.1f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Medium
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SubscriptionCardPreview() {
    SubscriptionManagerTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SubscriptionCard(
                    subscription = Subscription(
                        id = "1",
                        name = "Netflix",
                        description = "Streaming service",
                        cost = Money(15.99, Currency.getInstance("USD")),
                        billingCycle = BillingCycle.MONTHLY,
                        nextRenewalDate = LocalDate.of(2024, 2, 15),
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
                    )
                )
                
                SubscriptionCard(
                    subscription = Subscription(
                        id = "2",
                        name = "Spotify Premium",
                        description = "Music streaming with premium features",
                        cost = Money(9.99, Currency.getInstance("USD")),
                        billingCycle = BillingCycle.MONTHLY,
                        nextRenewalDate = LocalDate.of(2024, 2, 20),
                        category = Category(
                            id = "music",
                            name = "Music",
                            colorHex = "#4CAF50",
                            icon = "music"
                        ),
                        isActive = true,
                        isTrialPeriod = true,
                        trialEndDate = LocalDate.of(2024, 2, 10),
                        createdAt = LocalDateTime.of(2024, 1, 15, 0, 0),
                        updatedAt = LocalDateTime.of(2024, 1, 15, 0, 0)
                    )
                )
            }
        }
    }
}