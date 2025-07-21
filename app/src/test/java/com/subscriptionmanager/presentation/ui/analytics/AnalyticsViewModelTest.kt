package com.subscriptionmanager.presentation.ui.analytics

import com.subscriptionmanager.domain.model.BillingCycle
import com.subscriptionmanager.domain.model.Category
import com.subscriptionmanager.domain.model.Money
import com.subscriptionmanager.domain.model.Subscription
import com.subscriptionmanager.domain.usecase.CategoryAnalytics
import com.subscriptionmanager.domain.usecase.CategoryTrendPoint
import com.subscriptionmanager.domain.usecase.GetCategoryAnalyticsUseCase
import com.subscriptionmanager.domain.usecase.GetSpendingAnalyticsUseCase
import com.subscriptionmanager.domain.usecase.GetSpendingTrendsUseCase
import com.subscriptionmanager.domain.usecase.SpendingAnalytics
import com.subscriptionmanager.domain.usecase.SpendingTrends
import com.subscriptionmanager.domain.usecase.SubscriptionCountTrend
import com.subscriptionmanager.domain.usecase.TrendPoint
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.util.Currency

@OptIn(ExperimentalCoroutinesApi::class)
class AnalyticsViewModelTest {
    
    private val testDispatcher = StandardTestDispatcher()
    
    private lateinit var getSpendingAnalyticsUseCase: GetSpendingAnalyticsUseCase
    private lateinit var getCategoryAnalyticsUseCase: GetCategoryAnalyticsUseCase
    private lateinit var getSpendingTrendsUseCase: GetSpendingTrendsUseCase
    private lateinit var viewModel: AnalyticsViewModel
    
    private val testCurrency = Currency.getInstance("USD")
    private val testCategory = Category(
        id = "1",
        name = "Entertainment", 
        colorHex = "#FF0000", 
        icon = "movie"
    )
    
    private val testSubscription = Subscription(
        id = "1",
        name = "Netflix",
        description = "Streaming service",
        cost = Money(9.99, testCurrency),
        billingCycle = BillingCycle.MONTHLY,
        nextRenewalDate = LocalDate.now().plusDays(5),
        category = testCategory,
        isActive = true,
        isTrialPeriod = false,
        trialEndDate = null,
        createdAt = LocalDateTime.now(),
        updatedAt = LocalDateTime.now()
    )
    
    private val testSpendingAnalytics = SpendingAnalytics(
        currentMonthSpending = Money(29.97, testCurrency),
        monthlySpendingHistory = mapOf(
            YearMonth.now() to Money(29.97, testCurrency),
            YearMonth.now().minusMonths(1) to Money(19.98, testCurrency)
        ),
        currentYearSpending = Money(359.64, testCurrency),
        yearlySpendingHistory = mapOf(
            2024 to Money(359.64, testCurrency),
            2023 to Money(239.76, testCurrency)
        ),
        totalActiveMonthlySpending = Money(29.97, testCurrency),
        totalActiveYearlySpending = Money(359.64, testCurrency),
        currency = testCurrency
    )
    
    private val testCategoryAnalytics = CategoryAnalytics(
        categoryBreakdown = mapOf(testCategory to Money(29.97, testCurrency)),
        categoryMonthlySpending = mapOf(testCategory to Money(29.97, testCurrency)),
        categoryYearlySpending = mapOf(testCategory to Money(359.64, testCurrency)),
        categoryTrends = mapOf(
            testCategory to listOf(
                CategoryTrendPoint(
                    month = YearMonth.now(),
                    spending = Money(29.97, testCurrency),
                    subscriptionCount = 3
                )
            )
        ),
        activeCategoriesCount = 1,
        currency = testCurrency
    )
    
    private val testSpendingTrends = SpendingTrends(
        monthlyTrends = listOf(
            TrendPoint(
                period = YearMonth.now().toString(),
                spending = Money(29.97, testCurrency),
                subscriptionCount = 3,
                date = LocalDate.now()
            )
        ),
        yearlyTrends = listOf(
            TrendPoint(
                period = "2024",
                spending = Money(359.64, testCurrency),
                subscriptionCount = 3,
                date = LocalDate.of(2024, 1, 1)
            )
        ),
        growthRate = 5.0,
        subscriptionCountTrends = listOf(
            SubscriptionCountTrend(
                month = YearMonth.now(),
                activeSubscriptions = 3,
                trialSubscriptions = 0,
                totalSubscriptions = 3
            )
        ),
        averageMonthlySpending = Money(24.975, testCurrency),
        peakSpendingMonth = TrendPoint(
            period = YearMonth.now().toString(),
            spending = Money(29.97, testCurrency),
            subscriptionCount = 3,
            date = LocalDate.now()
        ),
        lowestSpendingMonth = TrendPoint(
            period = YearMonth.now().minusMonths(1).toString(),
            spending = Money(19.98, testCurrency),
            subscriptionCount = 2,
            date = LocalDate.now().minusMonths(1)
        ),
        currency = testCurrency
    )
    
    @Before
    fun setup() {
        getSpendingAnalyticsUseCase = mockk()
        getCategoryAnalyticsUseCase = mockk()
        getSpendingTrendsUseCase = mockk()
        Dispatchers.setMain(testDispatcher)
    }
    
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
    
    @Test
    fun `when analytics data loads successfully, should emit success state`() = runTest {
        // Given
        every { getSpendingAnalyticsUseCase(testCurrency) } returns flowOf(testSpendingAnalytics)
        every { getCategoryAnalyticsUseCase(testCurrency) } returns flowOf(testCategoryAnalytics)
        every { getSpendingTrendsUseCase(testCurrency) } returns flowOf(testSpendingTrends)
        
        // When
        viewModel = AnalyticsViewModel(
            getSpendingAnalyticsUseCase,
            getCategoryAnalyticsUseCase,
            getSpendingTrendsUseCase
        )
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is AnalyticsUiState.Success)
        val successState = uiState as AnalyticsUiState.Success
        assertEquals(testSpendingAnalytics, successState.data.spendingAnalytics)
        assertEquals(testCategoryAnalytics, successState.data.categoryAnalytics)
        assertEquals(testSpendingTrends, successState.data.spendingTrends)
        assertEquals(TimePeriod.MONTHLY, successState.data.selectedTimePeriod)
        assertEquals(testCurrency, successState.data.currency)
    }
    
    @Test
    fun `when analytics data loading fails, should emit error state`() = runTest {
        // Given
        val errorMessage = "Network error"
        every { getSpendingAnalyticsUseCase(testCurrency) } returns flow {
            throw RuntimeException(errorMessage)
        }
        every { getCategoryAnalyticsUseCase(testCurrency) } returns flowOf(testCategoryAnalytics)
        every { getSpendingTrendsUseCase(testCurrency) } returns flowOf(testSpendingTrends)
        
        // When
        viewModel = AnalyticsViewModel(
            getSpendingAnalyticsUseCase,
            getCategoryAnalyticsUseCase,
            getSpendingTrendsUseCase
        )
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is AnalyticsUiState.Error)
        assertEquals(errorMessage, (uiState as AnalyticsUiState.Error).message)
    }
    
    @Test
    fun `when error occurs without message, should show default error message`() = runTest {
        // Given
        every { getSpendingAnalyticsUseCase(testCurrency) } returns flow {
            throw RuntimeException()
        }
        every { getCategoryAnalyticsUseCase(testCurrency) } returns flowOf(testCategoryAnalytics)
        every { getSpendingTrendsUseCase(testCurrency) } returns flowOf(testSpendingTrends)
        
        // When
        viewModel = AnalyticsViewModel(
            getSpendingAnalyticsUseCase,
            getCategoryAnalyticsUseCase,
            getSpendingTrendsUseCase
        )
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is AnalyticsUiState.Error)
        assertEquals(
            "An unexpected error occurred while loading analytics", 
            (uiState as AnalyticsUiState.Error).message
        )
    }
    
    @Test
    fun `when time period is updated, should update state with new period`() = runTest {
        // Given
        every { getSpendingAnalyticsUseCase(testCurrency) } returns flowOf(testSpendingAnalytics)
        every { getCategoryAnalyticsUseCase(testCurrency) } returns flowOf(testCategoryAnalytics)
        every { getSpendingTrendsUseCase(testCurrency) } returns flowOf(testSpendingTrends)
        
        viewModel = AnalyticsViewModel(
            getSpendingAnalyticsUseCase,
            getCategoryAnalyticsUseCase,
            getSpendingTrendsUseCase
        )
        advanceUntilIdle()
        
        // When
        viewModel.updateTimePeriod(TimePeriod.YEARLY)
        
        // Then
        assertEquals(TimePeriod.YEARLY, viewModel.selectedTimePeriod.value)
        val uiState = viewModel.uiState.value
        assertTrue(uiState is AnalyticsUiState.Success)
        assertEquals(TimePeriod.YEARLY, (uiState as AnalyticsUiState.Success).data.selectedTimePeriod)
    }
    
    @Test
    fun `when same time period is set, should not change state`() = runTest {
        // Given
        every { getSpendingAnalyticsUseCase(testCurrency) } returns flowOf(testSpendingAnalytics)
        every { getCategoryAnalyticsUseCase(testCurrency) } returns flowOf(testCategoryAnalytics)
        every { getSpendingTrendsUseCase(testCurrency) } returns flowOf(testSpendingTrends)
        
        viewModel = AnalyticsViewModel(
            getSpendingAnalyticsUseCase,
            getCategoryAnalyticsUseCase,
            getSpendingTrendsUseCase
        )
        advanceUntilIdle()
        
        val initialState = viewModel.uiState.value
        
        // When
        viewModel.updateTimePeriod(TimePeriod.MONTHLY) // Same as initial
        
        // Then
        assertEquals(TimePeriod.MONTHLY, viewModel.selectedTimePeriod.value)
        assertEquals(initialState, viewModel.uiState.value)
    }
    
    @Test
    fun `when currency is updated, should reload data with new currency`() = runTest {
        // Given
        val eurCurrency = Currency.getInstance("EUR")
        val eurSpendingAnalytics = testSpendingAnalytics.copy(currency = eurCurrency)
        val eurCategoryAnalytics = testCategoryAnalytics.copy(currency = eurCurrency)
        val eurSpendingTrends = testSpendingTrends.copy(currency = eurCurrency)
        
        every { getSpendingAnalyticsUseCase(testCurrency) } returns flowOf(testSpendingAnalytics)
        every { getCategoryAnalyticsUseCase(testCurrency) } returns flowOf(testCategoryAnalytics)
        every { getSpendingTrendsUseCase(testCurrency) } returns flowOf(testSpendingTrends)
        
        every { getSpendingAnalyticsUseCase(eurCurrency) } returns flowOf(eurSpendingAnalytics)
        every { getCategoryAnalyticsUseCase(eurCurrency) } returns flowOf(eurCategoryAnalytics)
        every { getSpendingTrendsUseCase(eurCurrency) } returns flowOf(eurSpendingTrends)
        
        viewModel = AnalyticsViewModel(
            getSpendingAnalyticsUseCase,
            getCategoryAnalyticsUseCase,
            getSpendingTrendsUseCase
        )
        advanceUntilIdle()
        
        // When
        viewModel.updateCurrency(eurCurrency)
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is AnalyticsUiState.Success)
        assertEquals(eurCurrency, (uiState as AnalyticsUiState.Success).data.currency)
        assertEquals(eurCurrency, viewModel.getCurrentCurrency())
    }
    
    @Test
    fun `when refresh is called, should reload analytics data`() = runTest {
        // Given
        every { getSpendingAnalyticsUseCase(testCurrency) } returns flowOf(testSpendingAnalytics)
        every { getCategoryAnalyticsUseCase(testCurrency) } returns flowOf(testCategoryAnalytics)
        every { getSpendingTrendsUseCase(testCurrency) } returns flowOf(testSpendingTrends)
        
        viewModel = AnalyticsViewModel(
            getSpendingAnalyticsUseCase,
            getCategoryAnalyticsUseCase,
            getSpendingTrendsUseCase
        )
        advanceUntilIdle()
        
        // When
        viewModel.refresh()
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is AnalyticsUiState.Success)
    }
    
    @Test
    fun `getSpendingDataForPeriod should return monthly data when MONTHLY period selected`() = runTest {
        // Given
        every { getSpendingAnalyticsUseCase(testCurrency) } returns flowOf(testSpendingAnalytics)
        every { getCategoryAnalyticsUseCase(testCurrency) } returns flowOf(testCategoryAnalytics)
        every { getSpendingTrendsUseCase(testCurrency) } returns flowOf(testSpendingTrends)
        
        viewModel = AnalyticsViewModel(
            getSpendingAnalyticsUseCase,
            getCategoryAnalyticsUseCase,
            getSpendingTrendsUseCase
        )
        advanceUntilIdle()
        
        // When
        val spendingData = viewModel.getSpendingDataForPeriod()
        
        // Then
        assertEquals(2, spendingData.size)
        assertTrue(spendingData.containsValue(29.97))
        assertTrue(spendingData.containsValue(19.98))
    }
    
    @Test
    fun `getSpendingDataForPeriod should return yearly data when YEARLY period selected`() = runTest {
        // Given
        every { getSpendingAnalyticsUseCase(testCurrency) } returns flowOf(testSpendingAnalytics)
        every { getCategoryAnalyticsUseCase(testCurrency) } returns flowOf(testCategoryAnalytics)
        every { getSpendingTrendsUseCase(testCurrency) } returns flowOf(testSpendingTrends)
        
        viewModel = AnalyticsViewModel(
            getSpendingAnalyticsUseCase,
            getCategoryAnalyticsUseCase,
            getSpendingTrendsUseCase
        )
        advanceUntilIdle()
        
        // When
        viewModel.updateTimePeriod(TimePeriod.YEARLY)
        val spendingData = viewModel.getSpendingDataForPeriod()
        
        // Then
        assertEquals(2, spendingData.size)
        assertTrue(spendingData.containsValue(359.64))
        assertTrue(spendingData.containsValue(239.76))
    }
    
    @Test
    fun `getCategoryBreakdownData should return category breakdown`() = runTest {
        // Given
        every { getSpendingAnalyticsUseCase(testCurrency) } returns flowOf(testSpendingAnalytics)
        every { getCategoryAnalyticsUseCase(testCurrency) } returns flowOf(testCategoryAnalytics)
        every { getSpendingTrendsUseCase(testCurrency) } returns flowOf(testSpendingTrends)
        
        viewModel = AnalyticsViewModel(
            getSpendingAnalyticsUseCase,
            getCategoryAnalyticsUseCase,
            getSpendingTrendsUseCase
        )
        advanceUntilIdle()
        
        // When
        val categoryData = viewModel.getCategoryBreakdownData()
        
        // Then
        assertEquals(1, categoryData.size)
        assertEquals(29.97, categoryData["Entertainment"])
    }
    
    @Test
    fun `getTrendData should return monthly trends when MONTHLY period selected`() = runTest {
        // Given
        every { getSpendingAnalyticsUseCase(testCurrency) } returns flowOf(testSpendingAnalytics)
        every { getCategoryAnalyticsUseCase(testCurrency) } returns flowOf(testCategoryAnalytics)
        every { getSpendingTrendsUseCase(testCurrency) } returns flowOf(testSpendingTrends)
        
        viewModel = AnalyticsViewModel(
            getSpendingAnalyticsUseCase,
            getCategoryAnalyticsUseCase,
            getSpendingTrendsUseCase
        )
        advanceUntilIdle()
        
        // When
        val trendData = viewModel.getTrendData()
        
        // Then
        assertEquals(1, trendData.size)
        assertEquals(29.97, trendData.first().second, 0.01)
    }
    
    @Test
    fun `getTrendData should return yearly trends when YEARLY period selected`() = runTest {
        // Given
        every { getSpendingAnalyticsUseCase(testCurrency) } returns flowOf(testSpendingAnalytics)
        every { getCategoryAnalyticsUseCase(testCurrency) } returns flowOf(testCategoryAnalytics)
        every { getSpendingTrendsUseCase(testCurrency) } returns flowOf(testSpendingTrends)
        
        viewModel = AnalyticsViewModel(
            getSpendingAnalyticsUseCase,
            getCategoryAnalyticsUseCase,
            getSpendingTrendsUseCase
        )
        advanceUntilIdle()
        
        // When
        viewModel.updateTimePeriod(TimePeriod.YEARLY)
        val trendData = viewModel.getTrendData()
        
        // Then
        assertEquals(1, trendData.size)
        assertEquals("2024", trendData.first().first)
        assertEquals(359.64, trendData.first().second, 0.01)
    }
    
    @Test
    fun `when viewModel is initialized, should start with loading state`() = runTest {
        // Given
        every { getSpendingAnalyticsUseCase(testCurrency) } returns flowOf(testSpendingAnalytics)
        every { getCategoryAnalyticsUseCase(testCurrency) } returns flowOf(testCategoryAnalytics)
        every { getSpendingTrendsUseCase(testCurrency) } returns flowOf(testSpendingTrends)
        
        // When
        viewModel = AnalyticsViewModel(
            getSpendingAnalyticsUseCase,
            getCategoryAnalyticsUseCase,
            getSpendingTrendsUseCase
        )
        
        // Then - before advancing time, should be loading
        val initialState = viewModel.uiState.value
        assertTrue(initialState is AnalyticsUiState.Loading)
        
        // After advancing time, should be success
        advanceUntilIdle()
        val finalState = viewModel.uiState.value
        assertTrue(finalState is AnalyticsUiState.Success)
    }
    
    @Test
    fun `data helper methods should return empty when state is not success`() = runTest {
        // Given
        every { getSpendingAnalyticsUseCase(testCurrency) } returns flow {
            throw RuntimeException("Error")
        }
        every { getCategoryAnalyticsUseCase(testCurrency) } returns flowOf(testCategoryAnalytics)
        every { getSpendingTrendsUseCase(testCurrency) } returns flowOf(testSpendingTrends)
        
        viewModel = AnalyticsViewModel(
            getSpendingAnalyticsUseCase,
            getCategoryAnalyticsUseCase,
            getSpendingTrendsUseCase
        )
        advanceUntilIdle()
        
        // When & Then
        assertTrue(viewModel.getSpendingDataForPeriod().isEmpty())
        assertTrue(viewModel.getCategoryBreakdownData().isEmpty())
        assertTrue(viewModel.getTrendData().isEmpty())
    }
}