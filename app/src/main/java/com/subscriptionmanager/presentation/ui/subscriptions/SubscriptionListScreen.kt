package com.subscriptionmanager.presentation.ui.subscriptions

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.collectAsState
import com.subscriptionmanager.presentation.ui.components.SubscriptionCard
import com.subscriptionmanager.presentation.ui.theme.SubscriptionManagerTheme
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

/**
 * Screen displaying the list of subscriptions with search and filtering capabilities
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionListScreen(
    onSubscriptionClick: (String) -> Unit,
    onAddSubscriptionClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SubscriptionListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    var showSortDialog by remember { mutableStateOf(false) }
    
    Scaffold(
        modifier = modifier,
        topBar = {
            SubscriptionListTopBar(
                isSearchActive = viewModel.isSearchActive(),
                searchQuery = viewModel.getCurrentSearchQuery(),
                onSearchActiveChange = { isActive ->
                    viewModel.setSearchActive(isActive)
                },
                onSearchQueryChange = viewModel::updateSearchQuery,
                onSortClick = { showSortDialog = true }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddSubscriptionClick,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add subscription"
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val currentState = uiState) {
                is SubscriptionListUiState.Loading -> {
                    LoadingContent()
                }
                is SubscriptionListUiState.Success -> {
                    SuccessContent(
                        uiState = currentState,
                        onSubscriptionClick = onSubscriptionClick,
                        onRefresh = viewModel::refresh
                    )
                }
                is SubscriptionListUiState.Error -> {
                    ErrorContent(
                        message = currentState.message,
                        onRetry = viewModel::refresh
                    )
                }
            }
        }
    }
    
    // Sort dialog
    if (showSortDialog) {
        SortDialog(
            currentSortOption = viewModel.getCurrentSortOption(),
            onSortOptionSelected = { sortOption ->
                viewModel.updateSortOption(sortOption)
                showSortDialog = false
            },
            onDismiss = { showSortDialog = false }
        )
    }
}

/**
 * Top app bar with search functionality
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubscriptionListTopBar(
    isSearchActive: Boolean,
    searchQuery: String,
    onSearchActiveChange: (Boolean) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSortClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = {
            AnimatedVisibility(
                visible = !isSearchActive,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut() + slideOutVertically()
            ) {
                Text(
                    text = "Subscriptions",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            
            AnimatedVisibility(
                visible = isSearchActive,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut() + slideOutVertically()
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search subscriptions...") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        actions = {
            IconButton(
                onClick = {
                    if (isSearchActive) {
                        onSearchActiveChange(false)
                    } else {
                        onSearchActiveChange(true)
                    }
                }
            ) {
                Icon(
                    imageVector = if (isSearchActive) Icons.Default.Clear else Icons.Default.Search,
                    contentDescription = if (isSearchActive) "Close search" else "Search"
                )
            }
            
            if (!isSearchActive) {
                IconButton(onClick = onSortClick) {
                    Icon(
                        imageVector = Icons.Default.List,
                        contentDescription = "Sort subscriptions"
                    )
                }
            }
        },
        modifier = modifier
    )
}

/**
 * Loading state content
 */
@Composable
private fun LoadingContent(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator()
            Text(
                text = "Loading subscriptions...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Success state content with subscription list
 */
@Composable
private fun SuccessContent(
    uiState: SubscriptionListUiState.Success,
    onSubscriptionClick: (String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.filteredSubscriptions.isEmpty()) {
        EmptyContent(
            isSearchActive = uiState.isSearchActive,
            searchQuery = uiState.searchQuery
        )
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = uiState.filteredSubscriptions,
                key = { subscription -> subscription.id }
            ) { subscription ->
                SubscriptionCard(
                    subscription = subscription,
                    onClick = { onSubscriptionClick(subscription.id) },
                    onMenuClick = { /* TODO: Handle menu click */ }
                )
            }
        }
    }
}

/**
 * Empty state content
 */
@Composable
private fun EmptyContent(
    isSearchActive: Boolean,
    searchQuery: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = if (isSearchActive && searchQuery.isNotBlank()) {
                    "No subscriptions found"
                } else if (isSearchActive) {
                    "Start typing to search"
                } else {
                    "No subscriptions yet"
                },
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            
            Text(
                text = if (isSearchActive && searchQuery.isNotBlank()) {
                    "Try adjusting your search terms"
                } else if (isSearchActive) {
                    "Search by name, description, or category"
                } else {
                    "Add your first subscription to get started"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Error state content
 */
@Composable
private fun ErrorContent(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = "Something went wrong",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
            
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("Try Again")
            }
        }
    }
}

/**
 * Sort dialog for selecting sort options
 */
@Composable
private fun SortDialog(
    currentSortOption: SortOption,
    onSortOptionSelected: (SortOption) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Sort by",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column {
                SortOption.values().forEach { sortOption ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = currentSortOption == sortOption,
                            onClick = { onSortOptionSelected(sortOption) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = sortOption.displayName,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        },
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
private fun SubscriptionListScreenPreview() {
    SubscriptionManagerTheme {
        Surface {
            // Preview with mock data would go here
            // For now, showing empty state
            EmptyContent(
                isSearchActive = false,
                searchQuery = ""
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SubscriptionListScreenSearchPreview() {
    SubscriptionManagerTheme {
        Surface {
            EmptyContent(
                isSearchActive = true,
                searchQuery = "Netflix"
            )
        }
    }
}