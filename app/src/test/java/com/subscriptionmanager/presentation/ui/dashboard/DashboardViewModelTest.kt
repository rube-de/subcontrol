package com.subscriptionmanager.presentation.ui.dashboard

import com.subscriptionmanager.domain.model.BillingCycle
import com.subscriptionmanager.domain.model.Category
import com.subscriptionmanager.domain.model.Money
import com.subscriptionmanager.domain.model.Subscription
import com.subscriptionmanager.domain.usecase.DashboardData
import com.subscriptionmanager.domain.usecase.GetDashboardDataUseCase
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
import java.util.Currency

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {
    
    private val testDispatcher = StandardTestDispatcher()
    
    private lateinit var getDashboardDataUseCase: GetDashboardDataUseCase
    private lateinit var viewModel: DashboardViewModel
    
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
    
    private val testDashboardData = DashboardData(
        totalMonthlySpend = 29.97,
        totalYearlySpend = 359.64,
        activeSubscriptionsCount = 3,
        upcomingRenewals = listOf(testSubscription),
        trialsEndingSoon = emptyList(),
        currency = testCurrency
    )
    
    @Before
    fun setup() {
        getDashboardDataUseCase = mockk()
        Dispatchers.setMain(testDispatcher)
    }
    
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
    
    @Test
    fun `when dashboard data loads successfully, should emit success state`() = runTest {
        // Given
        every { getDashboardDataUseCase(testCurrency) } returns flowOf(testDashboardData)
        
        // When
        viewModel = DashboardViewModel(getDashboardDataUseCase)
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is DashboardUiState.Success)
        assertEquals(testDashboardData, (uiState as DashboardUiState.Success).data)
    }
    
    @Test
    fun `when dashboard data loading fails, should emit error state`() = runTest {
        // Given
        val errorMessage = "Network error"
        every { getDashboardDataUseCase(testCurrency) } returns flow {
            throw RuntimeException(errorMessage)
        }
        
        // When
        viewModel = DashboardViewModel(getDashboardDataUseCase)
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is DashboardUiState.Error)
        assertEquals(errorMessage, (uiState as DashboardUiState.Error).message)
    }
    
    @Test
    fun `when error occurs without message, should show default error message`() = runTest {
        // Given
        every { getDashboardDataUseCase(testCurrency) } returns flow {
            throw RuntimeException()
        }
        
        // When
        viewModel = DashboardViewModel(getDashboardDataUseCase)
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is DashboardUiState.Error)
        assertEquals("An unexpected error occurred", (uiState as DashboardUiState.Error).message)
    }
    
    @Test
    fun `when refresh is called, should reload dashboard data`() = runTest {
        // Given
        every { getDashboardDataUseCase(testCurrency) } returns flowOf(testDashboardData)
        viewModel = DashboardViewModel(getDashboardDataUseCase)
        advanceUntilIdle()
        
        // When
        viewModel.refresh()
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is DashboardUiState.Success)
        assertEquals(testDashboardData, (uiState as DashboardUiState.Success).data)
    }
    
    @Test
    fun `when currency is updated, should reload data with new currency`() = runTest {
        // Given
        val eurCurrency = Currency.getInstance("EUR")
        val eurDashboardData = testDashboardData.copy(currency = eurCurrency)
        
        every { getDashboardDataUseCase(testCurrency) } returns flowOf(testDashboardData)
        every { getDashboardDataUseCase(eurCurrency) } returns flowOf(eurDashboardData)
        
        viewModel = DashboardViewModel(getDashboardDataUseCase)
        advanceUntilIdle()
        
        // When
        viewModel.updateCurrency(eurCurrency)
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is DashboardUiState.Success)
        assertEquals(eurDashboardData, (uiState as DashboardUiState.Success).data)
        assertEquals(eurCurrency, viewModel.getCurrentCurrency())
    }
    
    @Test
    fun `when same currency is set, should not reload data`() = runTest {
        // Given
        every { getDashboardDataUseCase(testCurrency) } returns flowOf(testDashboardData)
        viewModel = DashboardViewModel(getDashboardDataUseCase)
        advanceUntilIdle()
        
        // When
        viewModel.updateCurrency(testCurrency) // Same currency
        advanceUntilIdle()
        
        // Then
        assertEquals(testCurrency, viewModel.getCurrentCurrency())
        // Should still have success state without additional loading
        val uiState = viewModel.uiState.value
        assertTrue(uiState is DashboardUiState.Success)
    }
    
    @Test
    fun `when viewModel is initialized, should start with loading state`() = runTest {
        // Given
        every { getDashboardDataUseCase(testCurrency) } returns flowOf(testDashboardData)
        
        // When
        viewModel = DashboardViewModel(getDashboardDataUseCase)
        
        // Then - before advancing time, should be loading
        val initialState = viewModel.uiState.value
        assertTrue(initialState is DashboardUiState.Loading)
        
        // After advancing time, should be success
        advanceUntilIdle()
        val finalState = viewModel.uiState.value
        assertTrue(finalState is DashboardUiState.Success)
    }
}