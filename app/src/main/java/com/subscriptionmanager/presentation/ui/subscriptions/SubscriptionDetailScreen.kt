package com.subscriptionmanager.presentation.ui.subscriptions

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.subscriptionmanager.domain.model.BillingCycle
import com.subscriptionmanager.domain.model.Category
import com.subscriptionmanager.domain.model.Money
import com.subscriptionmanager.domain.model.Subscription
import com.subscriptionmanager.domain.usecase.SubscriptionDetails
import com.subscriptionmanager.presentation.ui.components.ErrorState
import com.subscriptionmanager.presentation.ui.components.LoadingState
import com.subscriptionmanager.presentation.ui.theme.SubscriptionManagerTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

/**
 * Screen for viewing and editing subscription details
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionDetailScreen(
    subscriptionId: String?,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SubscriptionDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val showDeleteDialog by viewModel.showDeleteDialog.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val shouldNavigateBack by viewModel.shouldNavigateBack.collectAsStateWithLifecycle()
    
    // Load subscription when screen is first displayed
    LaunchedEffect(subscriptionId) {
        if (subscriptionId != null) {
            viewModel.loadSubscription(subscriptionId)
        } else {
            viewModel.initializeNewSubscription()
        }
    }
    
    // Handle navigation after successful save
    LaunchedEffect(shouldNavigateBack) {
        if (shouldNavigateBack) {
            viewModel.onNavigationHandled()
            onNavigateBack()
        }
    }
    
    // Handle delete confirmation dialog
    if (showDeleteDialog) {
        DeleteConfirmationDialog(
            onConfirm = { viewModel.onEvent(SubscriptionDetailEvent.ConfirmDelete) },
            onDismiss = { viewModel.onEvent(SubscriptionDetailEvent.CancelDelete) }
        )
    }
    
    when (uiState) {
        is SubscriptionDetailUiState.Loading -> {
            LoadingState(
                message = "Loading subscription details...",
                modifier = modifier
            )
        }
        
        is SubscriptionDetailUiState.Error -> {
            ErrorState(
                message = (uiState as SubscriptionDetailUiState.Error).message,
                onRetry = { 
                    subscriptionId?.let { id ->
                        viewModel.loadSubscription(id)
                    }
                },
                modifier = modifier.padding(16.dp)
            )
        }
        
        is SubscriptionDetailUiState.NotFound -> {
            ErrorState(
                message = "Subscription not found",
                modifier = modifier.padding(16.dp)
            )
        }
        
        is SubscriptionDetailUiState.Success -> {
            SubscriptionDetailContent(
                uiState = uiState as SubscriptionDetailUiState.Success,
                isLoading = isLoading,
                onEvent = viewModel::onEvent,
                onNavigateBack = onNavigateBack,
                modifier = modifier
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubscriptionDetailContent(
    uiState: SubscriptionDetailUiState.Success,
    isLoading: Boolean,
    onEvent: (SubscriptionDetailEvent) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when {
                            uiState.subscriptionDetails.subscription.id.isEmpty() -> "Add Subscription"
                            uiState.isEditing -> "Edit Subscription"
                            else -> "Subscription Details"
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Navigate back"
                        )
                    }
                },
                actions = {
                    if (uiState.isEditing) {
                        TextButton(
                            onClick = { onEvent(SubscriptionDetailEvent.CancelEditing) },
                            enabled = !isLoading
                        ) {
                            Text("Cancel")
                        }
                        TextButton(
                            onClick = { onEvent(SubscriptionDetailEvent.SaveChanges) },
                            enabled = !isLoading && uiState.formState.isValid()
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("Save")
                            }
                        }
                    } else {
                        IconButton(
                            onClick = { onEvent(SubscriptionDetailEvent.StartEditing) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit subscription"
                            )
                        }
                        IconButton(
                            onClick = { onEvent(SubscriptionDetailEvent.DeleteSubscription) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete subscription",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        },
        modifier = modifier
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (uiState.isEditing) {
                item {
                    SubscriptionEditForm(
                        formState = uiState.formState,
                        onEvent = onEvent
                    )
                }
            } else {
                item {
                    SubscriptionDetailView(
                        subscriptionDetails = uiState.subscriptionDetails
                    )
                }
            }
        }
    }
}

@Composable
private fun SubscriptionDetailView(
    subscriptionDetails: SubscriptionDetails,
    modifier: Modifier = Modifier
) {
    val subscription = subscriptionDetails.subscription
    
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = subscription.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    
                    StatusChip(
                        isActive = subscription.isActive,
                        isTrialPeriod = subscription.isTrialPeriod
                    )
                }
                
                if (!subscription.description.isNullOrBlank()) {
                    Text(
                        text = subscription.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
                
                Text(
                    text = "${subscription.cost.amount} ${subscription.cost.currency.currencyCode} / ${subscription.billingCycle.name.lowercase()}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        
        // Details Cards
        DetailCard(
            title = "Billing Information",
            icon = Icons.Default.Info
        ) {
            DetailRow("Amount", "${subscription.cost.amount} ${subscription.cost.currency.currencyCode}")
            DetailRow("Billing Cycle", subscription.billingCycle.name.lowercase().replaceFirstChar { it.uppercase() })
            DetailRow("Next Renewal", subscription.nextRenewalDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")))
            DetailRow("Monthly Equivalent", String.format("%.2f %s", subscription.monthlyEquivalent, subscription.cost.currency.currencyCode))
            DetailRow("Yearly Equivalent", String.format("%.2f %s", subscription.yearlyEquivalent, subscription.cost.currency.currencyCode))
        }
        
        DetailCard(
            title = "Category",
            icon = Icons.Default.Info
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color(android.graphics.Color.parseColor(subscription.category.colorHex)))
                )
                Text(
                    text = subscription.category.name,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
        
        if (subscription.isTrialPeriod && subscription.trialEndDate != null) {
            DetailCard(
                title = "Trial Information",
                icon = Icons.Default.Info
            ) {
                DetailRow("Trial End Date", subscription.trialEndDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")))
                val daysLeft = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), subscription.trialEndDate)
                DetailRow("Days Remaining", "$daysLeft days")
            }
        }
        
        DetailCard(
            title = "Subscription Status",
            icon = Icons.Default.Info
        ) {
            DetailRow("Status", if (subscription.isActive) "Active" else "Inactive")
            DetailRow("Created", subscription.createdAt.format(DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' HH:mm")))
            DetailRow("Last Updated", subscription.updatedAt.format(DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' HH:mm")))
        }
    }
}

@Composable
private fun SubscriptionEditForm(
    formState: SubscriptionFormState,
    onEvent: (SubscriptionDetailEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Basic Information Card
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Basic Information",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                
                // Name Field
                OutlinedTextField(
                    value = formState.name,
                    onValueChange = { onEvent(SubscriptionDetailEvent.UpdateName(it)) },
                    label = { Text("Subscription Name") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = formState.validationErrors.containsKey("name"),
                    supportingText = formState.validationErrors["name"]?.let { { Text(it) } }
                )
                
                // Description Field
                OutlinedTextField(
                    value = formState.description,
                    onValueChange = { onEvent(SubscriptionDetailEvent.UpdateDescription(it)) },
                    label = { Text("Description (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4
                )
            }
        }
        
        // Billing Information Card
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Billing Information",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Amount Field
                    OutlinedTextField(
                        value = formState.amount,
                        onValueChange = { onEvent(SubscriptionDetailEvent.UpdateAmount(it)) },
                        label = { Text("Amount") },
                        modifier = Modifier.weight(2f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        isError = formState.validationErrors.containsKey("amount"),
                        supportingText = formState.validationErrors["amount"]?.let { { Text(it) } }
                    )
                    
                    // Currency Dropdown
                    CurrencyDropdown(
                        selectedCurrency = formState.currency,
                        onCurrencySelected = { onEvent(SubscriptionDetailEvent.UpdateCurrency(it)) },
                        modifier = Modifier.weight(1f)
                    )
                }
                
                // Billing Cycle Dropdown
                BillingCycleDropdown(
                    selectedCycle = formState.billingCycle,
                    onCycleSelected = { onEvent(SubscriptionDetailEvent.UpdateBillingCycle(it)) },
                    modifier = Modifier.fillMaxWidth()
                )
                
                // Next Renewal Date Picker
                DatePickerField(
                    label = "Next Renewal Date",
                    selectedDate = formState.nextRenewalDate,
                    onDateSelected = { onEvent(SubscriptionDetailEvent.UpdateNextRenewalDate(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    isError = formState.validationErrors.containsKey("nextRenewalDate"),
                    errorMessage = formState.validationErrors["nextRenewalDate"]
                )
            }
        }
        
        // Category Selection Card
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                
                CategorySelector(
                    selectedCategory = formState.category,
                    onCategorySelected = { onEvent(SubscriptionDetailEvent.UpdateCategory(it)) }
                )
            }
        }
        
        // Status and Trial Information Card
        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Status & Trial",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                
                // Active Status Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Active Subscription",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Switch(
                        checked = formState.isActive,
                        onCheckedChange = { onEvent(SubscriptionDetailEvent.UpdateActiveStatus(it)) }
                    )
                }
                
                // Trial Period Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Trial Period",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Switch(
                        checked = formState.isTrialPeriod,
                        onCheckedChange = { onEvent(SubscriptionDetailEvent.UpdateTrialStatus(it)) }
                    )
                }
                
                // Trial End Date (only shown if trial period is enabled)
                if (formState.isTrialPeriod) {
                    DatePickerField(
                        label = "Trial End Date",
                        selectedDate = formState.trialEndDate ?: LocalDate.now().plusDays(7),
                        onDateSelected = { onEvent(SubscriptionDetailEvent.UpdateTrialEndDate(it)) },
                        modifier = Modifier.fillMaxWidth(),
                        isError = formState.validationErrors.containsKey("trialEndDate"),
                        errorMessage = formState.validationErrors["trialEndDate"]
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CurrencyDropdown(
    selectedCurrency: Currency,
    onCurrencySelected: (Currency) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    
    // Common currencies
    val currencies = remember {
        listOf("USD", "EUR", "GBP", "JPY", "CAD", "AUD", "CHF", "CNY", "INR", "BRL")
            .map { Currency.getInstance(it) }
    }
    
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedCurrency.currencyCode,
            onValueChange = { },
            readOnly = true,
            label = { Text("Currency") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            currencies.forEach { currency ->
                DropdownMenuItem(
                    text = { Text("${currency.currencyCode} (${currency.displayName})") },
                    onClick = {
                        onCurrencySelected(currency)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BillingCycleDropdown(
    selectedCycle: BillingCycle,
    onCycleSelected: (BillingCycle) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedCycle.name.lowercase().replaceFirstChar { it.uppercase() },
            onValueChange = { },
            readOnly = true,
            label = { Text("Billing Cycle") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            BillingCycle.values().forEach { cycle ->
                DropdownMenuItem(
                    text = { Text(cycle.name.lowercase().replaceFirstChar { it.uppercase() }) },
                    onClick = {
                        onCycleSelected(cycle)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerField(
    label: String,
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorMessage: String? = null
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = selectedDate.toEpochDay() * 24 * 60 * 60 * 1000
    )
    
    OutlinedTextField(
        value = selectedDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")),
        onValueChange = { },
        readOnly = true,
        label = { Text(label) },
        trailingIcon = {
            IconButton(onClick = { showDatePicker = true }) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = "Select date"
                )
            }
        },
        modifier = modifier.clickable { showDatePicker = true },
        isError = isError,
        supportingText = errorMessage?.let { { Text(it) } }
    )
    
    if (showDatePicker) {
        DatePickerDialog(
            onDateSelected = { dateMillis ->
                dateMillis?.let {
                    val localDate = LocalDate.ofEpochDay(it / (24 * 60 * 60 * 1000))
                    onDateSelected(localDate)
                }
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false },
            datePickerState = datePickerState
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerDialog(
    onDateSelected: (Long?) -> Unit,
    onDismiss: () -> Unit,
    datePickerState: DatePickerState
) {
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onDateSelected(datePickerState.selectedDateMillis) }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

@Composable
private fun CategorySelector(
    selectedCategory: Category,
    onCategorySelected: (Category) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        items(Category.DEFAULT_CATEGORIES) { category ->
            CategoryChip(
                category = category,
                isSelected = category.id == selectedCategory.id,
                onClick = { onCategorySelected(category) }
            )
        }
    }
}

@Composable
private fun CategoryChip(
    category: Category,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isSelected) {
        Color(android.graphics.Color.parseColor(category.colorHex))
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    
    val contentColor = if (isSelected) {
        Color.White
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = backgroundColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) Color.White.copy(alpha = 0.8f)
                        else Color(android.graphics.Color.parseColor(category.colorHex))
                    )
            )
            
            Text(
                text = category.name,
                style = MaterialTheme.typography.bodyMedium,
                color = contentColor,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun StatusChip(
    isActive: Boolean,
    isTrialPeriod: Boolean,
    modifier: Modifier = Modifier
) {
    val (text, backgroundColor, contentColor) = when {
        !isActive -> Triple("Inactive", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
        isTrialPeriod -> Triple("Trial", Color(0xFFFF9800), Color.White)
        else -> Triple("Active", Color(0xFF4CAF50), Color.White)
    }
    
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = backgroundColor
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun DetailCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            
            content()
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun DeleteConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Delete Subscription",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Text(
                text = "Are you sure you want to delete this subscription? This action cannot be undone.",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// Preview composables
@Preview(showBackground = true)
@Composable
private fun SubscriptionDetailScreenPreview() {
    SubscriptionManagerTheme {
        val sampleSubscription = Subscription(
            id = "1",
            name = "Netflix",
            description = "Streaming service for movies and TV shows",
            cost = Money(15.99, Currency.getInstance("USD")),
            billingCycle = BillingCycle.MONTHLY,
            nextRenewalDate = LocalDate.now().plusDays(15),
            category = Category.DEFAULT_CATEGORIES[0],
            isActive = true,
            isTrialPeriod = false,
            trialEndDate = null
        )
        
        val sampleDetails = SubscriptionDetails(
            subscription = sampleSubscription,
            daysUntilRenewal = 15,
            daysUntilTrialEnd = null,
            isRenewalDueSoon = true,
            isTrialEndingSoon = false,
            totalPaidToDate = 47.97,
            projectedYearlyCost = 191.88,
            costPerDay = 0.53
        )
        
        SubscriptionDetailContent(
            uiState = SubscriptionDetailUiState.Success(sampleDetails),
            isLoading = false,
            onEvent = { },
            onNavigateBack = { }
        )
    }
}