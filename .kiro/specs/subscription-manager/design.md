# Design Document

## Overview

The Subscription Manager is a privacy-focused Android application built using modern Android development practices and Material Design 3 principles. The app follows a clean architecture pattern with MVVM (Model-View-ViewModel) to ensure maintainability, testability, and separation of concerns. All data is stored locally using Room database with no network dependencies for core functionality.

## Architecture

### High-Level Architecture

```mermaid
graph TB
    UI[UI Layer - Jetpack Compose] --> VM[ViewModel Layer]
    VM --> UC[Use Cases / Interactors]
    UC --> REPO[Repository Layer]
    REPO --> LOCAL[Local Data Source - Room DB]
    REPO --> PREF[Preferences - DataStore]
    
    NOTIF[Notification Manager] --> UC
    WORK[WorkManager] --> UC
    
    subgraph "Presentation Layer"
        UI
        VM
    end
    
    subgraph "Domain Layer"
        UC
    end
    
    subgraph "Data Layer"
        REPO
        LOCAL
        PREF
    end
```

### Architecture Principles

- **Clean Architecture**: Clear separation between presentation, domain, and data layers
- **MVVM Pattern**: ViewModels manage UI state and business logic
- **Single Source of Truth**: Repository pattern centralizes data access
- **Reactive Programming**: Flow and LiveData for reactive UI updates
- **Dependency Injection**: Hilt for dependency management

## Components and Interfaces

### Core Components

#### 1. Data Layer

**Room Database Schema:**
```kotlin
@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String?,
    val cost: Double,
    val currency: String,
    val billingCycle: BillingCycle,
    val nextRenewalDate: LocalDate,
    val category: String,
    val isActive: Boolean = true,
    val isTrialPeriod: Boolean = false,
    val trialEndDate: LocalDate?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val color: String,
    val icon: String
)
```

**Repository Interface:**
```kotlin
interface SubscriptionRepository {
    fun getAllSubscriptions(): Flow<List<Subscription>>
    fun getActiveSubscriptions(): Flow<List<Subscription>>
    fun getSubscriptionById(id: String): Flow<Subscription?>
    suspend fun insertSubscription(subscription: Subscription)
    suspend fun updateSubscription(subscription: Subscription)
    suspend fun deleteSubscription(id: String)
    fun getUpcomingRenewals(days: Int): Flow<List<Subscription>>
    fun getSubscriptionsByCategory(category: String): Flow<List<Subscription>>
}
```

#### 2. Domain Layer

**Use Cases:**
```kotlin
class GetDashboardDataUseCase(
    private val repository: SubscriptionRepository
) {
    operator fun invoke(): Flow<DashboardData> = combine(
        repository.getActiveSubscriptions(),
        repository.getUpcomingRenewals(30)
    ) { subscriptions, upcoming ->
        DashboardData(
            totalMonthlySpend = subscriptions.sumOf { it.monthlyEquivalent },
            totalYearlySpend = subscriptions.sumOf { it.yearlyEquivalent },
            activeSubscriptionsCount = subscriptions.size,
            upcomingRenewals = upcoming
        )
    }
}

class ScheduleNotificationUseCase(
    private val notificationManager: NotificationManager,
    private val repository: SubscriptionRepository
) {
    suspend operator fun invoke(subscription: Subscription) {
        // Schedule renewal and trial end notifications
    }
}
```

#### 3. Presentation Layer

**ViewModels:**
```kotlin
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getDashboardDataUseCase: GetDashboardDataUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(DashboardUiState.Loading)
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
    
    init {
        loadDashboardData()
    }
    
    private fun loadDashboardData() {
        viewModelScope.launch {
            getDashboardDataUseCase()
                .catch { _uiState.value = DashboardUiState.Error(it.message) }
                .collect { _uiState.value = DashboardUiState.Success(it) }
        }
    }
}
```

**Compose UI Structure:**
```kotlin
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    when (uiState) {
        is DashboardUiState.Loading -> LoadingScreen()
        is DashboardUiState.Success -> DashboardContent(uiState.data)
        is DashboardUiState.Error -> ErrorScreen(uiState.message)
    }
}
```

### Navigation Structure

```mermaid
graph TD
    MAIN[MainActivity] --> NAV[Navigation Host]
    NAV --> DASH[Dashboard Screen]
    NAV --> LIST[Subscription List Screen]
    NAV --> DETAIL[Subscription Detail Screen]
    NAV --> ANALYTICS[Analytics Screen]
    NAV --> SETTINGS[Settings Screen]
    NAV --> ADD[Add Subscription Screen]
    
    DASH --> DETAIL
    LIST --> DETAIL
    LIST --> ADD
    DETAIL --> ADD
```

## Data Models

### Core Domain Models

```kotlin
data class Subscription(
    val id: String,
    val name: String,
    val description: String?,
    val cost: Money,
    val billingCycle: BillingCycle,
    val nextRenewalDate: LocalDate,
    val category: Category,
    val isActive: Boolean,
    val isTrialPeriod: Boolean,
    val trialEndDate: LocalDate?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
) {
    val monthlyEquivalent: Double
        get() = when (billingCycle) {
            BillingCycle.MONTHLY -> cost.amount
            BillingCycle.YEARLY -> cost.amount / 12
            BillingCycle.WEEKLY -> cost.amount * 4.33
            BillingCycle.DAILY -> cost.amount * 30
        }
    
    val yearlyEquivalent: Double
        get() = monthlyEquivalent * 12
}

data class Money(
    val amount: Double,
    val currency: Currency
)

enum class BillingCycle {
    DAILY, WEEKLY, MONTHLY, YEARLY
}

data class Category(
    val id: String,
    val name: String,
    val color: Color,
    val icon: String
)
```

### UI State Models

```kotlin
sealed class DashboardUiState {
    object Loading : DashboardUiState()
    data class Success(val data: DashboardData) : DashboardUiState()
    data class Error(val message: String) : DashboardUiState()
}

data class DashboardData(
    val totalMonthlySpend: Double,
    val totalYearlySpend: Double,
    val activeSubscriptionsCount: Int,
    val upcomingRenewals: List<Subscription>,
    val trialEndingSoon: List<Subscription>
)
```

## Error Handling

### Error Handling Strategy

1. **Database Errors**: Wrapped in custom exceptions with user-friendly messages
2. **Validation Errors**: Input validation with immediate feedback
3. **System Errors**: Graceful degradation with retry mechanisms
4. **UI Errors**: Error states in UI with recovery actions

```kotlin
sealed class AppError : Exception() {
    data class DatabaseError(override val message: String) : AppError()
    data class ValidationError(val field: String, override val message: String) : AppError()
    data class NotificationError(override val message: String) : AppError()
}

class ErrorHandler {
    fun handleError(error: Throwable): UserFriendlyError {
        return when (error) {
            is AppError.DatabaseError -> UserFriendlyError(
                title = "Data Error",
                message = "Unable to save your subscription. Please try again.",
                action = "Retry"
            )
            is AppError.ValidationError -> UserFriendlyError(
                title = "Invalid Input",
                message = error.message,
                action = "Fix"
            )
            else -> UserFriendlyError(
                title = "Something went wrong",
                message = "Please try again later.",
                action = "Retry"
            )
        }
    }
}
```

## Testing Strategy

### Testing Pyramid

1. **Unit Tests (70%)**
   - Repository implementations
   - Use cases/business logic
   - ViewModels
   - Utility functions
   - Data transformations

2. **Integration Tests (20%)**
   - Database operations
   - Repository with Room database
   - WorkManager integration
   - Notification scheduling

3. **UI Tests (10%)**
   - Critical user flows
   - Navigation testing
   - Accessibility testing
   - Screenshot testing

### Testing Tools and Frameworks

- **Unit Testing**: JUnit 5, MockK, Turbine (for Flow testing)
- **Database Testing**: Room testing utilities, in-memory database
- **UI Testing**: Compose Testing, Espresso
- **Test Coverage**: JaCoCo for coverage reporting
- **CI Integration**: GitHub Actions with test result reporting

### Test Structure Example

```kotlin
@RunWith(AndroidJUnit4::class)
class SubscriptionRepositoryTest {
    
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()
    
    private lateinit var database: AppDatabase
    private lateinit var repository: SubscriptionRepository
    
    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        
        repository = SubscriptionRepositoryImpl(database.subscriptionDao())
    }
    
    @Test
    fun `when subscription is inserted, it should be retrievable`() = runTest {
        // Given
        val subscription = createTestSubscription()
        
        // When
        repository.insertSubscription(subscription)
        
        // Then
        val result = repository.getSubscriptionById(subscription.id).first()
        assertThat(result).isEqualTo(subscription)
    }
}
```

## Material Design 3 Implementation

### Design System Components

1. **Color System**: Dynamic color theming based on Android 12+ wallpaper
2. **Typography**: Material 3 type scale with custom font support
3. **Components**: Material 3 components (Cards, Buttons, FAB, etc.)
4. **Motion**: Material motion system for transitions and animations

### Theme Configuration

```kotlin
@Composable
fun SubscriptionManagerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
```

## Internationalization (i18n)

### Multi-language Support Architecture

1. **String Resources**: All user-facing strings in string.xml files
2. **Locale-specific Resources**: Separate resource folders for each supported language
3. **RTL Support**: Layout mirroring for right-to-left languages
4. **Currency Formatting**: Locale-aware currency and number formatting
5. **Date Formatting**: Locale-aware date and time formatting

### Supported Languages (Initial)

- English (default)
- Spanish
- French
- German
- Japanese
- Arabic (RTL support)

## Notification System

### Notification Architecture

```kotlin
class NotificationManager @Inject constructor(
    private val context: Context,
    private val workManager: WorkManager
) {
    
    fun scheduleRenewalNotification(subscription: Subscription) {
        val workRequest = OneTimeWorkRequestBuilder<RenewalNotificationWorker>()
            .setInputData(workDataOf("subscription_id" to subscription.id))
            .setInitialDelay(calculateDelayUntilNotification(subscription.nextRenewalDate), TimeUnit.MILLISECONDS)
            .build()
            
        workManager.enqueue(workRequest)
    }
    
    fun scheduleTrialEndNotification(subscription: Subscription) {
        subscription.trialEndDate?.let { trialEndDate ->
            val workRequest = OneTimeWorkRequestBuilder<TrialEndNotificationWorker>()
                .setInputData(workDataOf("subscription_id" to subscription.id))
                .setInitialDelay(calculateDelayUntilNotification(trialEndDate), TimeUnit.MILLISECONDS)
                .build()
                
            workManager.enqueue(workRequest)
        }
    }
}
```

## Analytics and Reporting

### Analytics Data Structure

```kotlin
data class SpendingAnalytics(
    val monthlySpending: Map<YearMonth, Double>,
    val yearlySpending: Map<Year, Double>,
    val categoryBreakdown: Map<Category, Double>,
    val subscriptionTrends: List<SubscriptionTrend>
)

data class SubscriptionTrend(
    val subscription: Subscription,
    val spendingHistory: List<SpendingDataPoint>
)
```

### Chart Implementation

Using Compose Charts library for analytics visualization:
- Line charts for spending trends
- Pie charts for category breakdown
- Bar charts for monthly/yearly comparisons

## Security and Privacy

### Privacy-First Design

1. **Local-Only Storage**: No data transmission to external servers
2. **Encryption**: Sensitive data encrypted at rest using Android Keystore
3. **Permissions**: Minimal permission requests (only notifications)
4. **Data Export**: User-controlled data export with password encryption
5. **Secure Deletion**: Proper data wiping on uninstall
6. **Backup Security**: All exported data encrypted with user-provided passwords

### Security Measures

```kotlin
class SecurityManager @Inject constructor(
    private val keystore: AndroidKeystore
) {
    
    fun encryptSensitiveData(data: String): String {
        return keystore.encrypt(data, SUBSCRIPTION_DATA_KEY)
    }
    
    fun decryptSensitiveData(encryptedData: String): String {
        return keystore.decrypt(encryptedData, SUBSCRIPTION_DATA_KEY)
    }
    
    fun encryptBackupData(data: String, userPassword: String): String {
        // Use AES-256 encryption with user-provided password
        val salt = generateRandomSalt()
        val key = deriveKeyFromPassword(userPassword, salt)
        val encryptedData = encryptWithAES(data, key)
        return combineWithSalt(encryptedData, salt)
    }
    
    fun decryptBackupData(encryptedData: String, userPassword: String): String {
        val (data, salt) = separateDataAndSalt(encryptedData)
        val key = deriveKeyFromPassword(userPassword, salt)
        return decryptWithAES(data, key)
    }
}
```

### Data Export/Import Architecture

```kotlin
data class ExportData(
    val subscriptions: List<Subscription>,
    val categories: List<Category>,
    val exportTimestamp: LocalDateTime,
    val appVersion: String
)

class DataExportUseCase @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository,
    private val categoryRepository: CategoryRepository,
    private val securityManager: SecurityManager
) {
    suspend fun exportData(password: String): String {
        val exportData = ExportData(
            subscriptions = subscriptionRepository.getAllSubscriptions().first(),
            categories = categoryRepository.getAllCategories().first(),
            exportTimestamp = LocalDateTime.now(),
            appVersion = BuildConfig.VERSION_NAME
        )
        
        val jsonData = Json.encodeToString(exportData)
        return securityManager.encryptBackupData(jsonData, password)
    }
}

class DataImportUseCase @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository,
    private val categoryRepository: CategoryRepository,
    private val securityManager: SecurityManager
) {
    suspend fun importData(encryptedData: String, password: String): Result<Unit> {
        return try {
            val jsonData = securityManager.decryptBackupData(encryptedData, password)
            val exportData = Json.decodeFromString<ExportData>(jsonData)
            
            // Import categories first, then subscriptions
            exportData.categories.forEach { categoryRepository.insertCategory(it) }
            exportData.subscriptions.forEach { subscriptionRepository.insertSubscription(it) }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```