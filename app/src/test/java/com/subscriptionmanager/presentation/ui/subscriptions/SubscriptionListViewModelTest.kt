package com.subscriptionmanager.presentation.ui.subscriptions

import com.subscriptionmanager.domain.model.BillingCycle
import com.subscriptionmanager.domain.model.Category
import com.subscriptionmanager.domain.model.Money
import com.subscriptionmanager.domain.model.Subscription
import com.subscriptionmanager.domain.repository.SubscriptionRepository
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Currency

@OptIn(ExperimentalCoroutinesApi::class)
class SubscriptionListViewModelTest {
    
    private val testDispatcher = StandardTestDispatcher()
    
    private lateinit var subscriptionRepository: SubscriptionRepository
    private lateinit var viewModel: SubscriptionListViewModel
    
    private val testCurrency = Currency.getInstance("USD")
    private val testCategory1 = Category(
        id = "1",
        name = "Entertainment", 
        colorHex = "#FF0000", 
        icon = "movie"
    )
    private val testCategory2 = Category(
        id = "2",
        name = "Productivity", 
        colorHex = "#00FF00", 
        icon = "work"
    )
    
    private val testSubscription1 = Subscription(
        id = "1",
        name = "Netflix",
        description = "Streaming service",
        cost = Money(9.99, testCurrency),
        billingCycle = BillingCycle.MONTHLY,
        nextRenewalDate = LocalDate.now().plusDays(5),
        category = testCategory1,
        isActive = true,
        isTrialPeriod = false,
        trialEndDate = null,
        createdAt = LocalDateTime.now().minusDays(10),
        updatedAt = LocalDateTime.now()
    )
    
    private val testSubscription2 = Subscription(
        id = "2",
        name = "Adobe Creative Suite",
        description = "Design software",
        cost = Money(19.99, testCurrency),
        billingCycle = BillingCycle.MONTHLY,
        nextRenewalDate = LocalDate.now().plusDays(15),
        category = testCategory2,
        isActive = true,
        isTrialPeriod = false,
        trialEndDate = null,
        createdAt = LocalDateTime.now().minusDays(5),
        updatedAt = LocalDateTime.now()
    )
    
    private val testSubscription3 = Subscription(
        id = "3",
        name = "Spotify",
        description = "Music streaming",
        cost = Money(4.99, testCurrency),
        billingCycle = BillingCycle.MONTHLY,
        nextRenewalDate = LocalDate.now().plusDays(25),
        category = testCategory1,
        isActive = true,
        isTrialPeriod = false,
        trialEndDate = null,
        createdAt = LocalDateTime.now().minusDays(20),
        updatedAt = LocalDateTime.now()
    )
    
    private val testSubscriptions = listOf(testSubscription1, testSubscription2, testSubscription3)
    
    @Before
    fun setup() {
        subscriptionRepository = mockk()
        Dispatchers.setMain(testDispatcher)
    }
    
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
    
    @Test
    fun `when subscriptions load successfully, should emit success state`() = runTest {
        // Given
        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(testSubscriptions)
        
        // When
        viewModel = SubscriptionListViewModel(subscriptionRepository)
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionListUiState.Success)
        val successState = uiState as SubscriptionListUiState.Success
        assertEquals(testSubscriptions, successState.subscriptions)
        assertEquals(testSubscriptions.sortedBy { it.name.lowercase() }, successState.filteredSubscriptions)
        assertEquals("", successState.searchQuery)
        assertEquals(SortOption.NAME_ASC, successState.sortOption)
        assertFalse(successState.isSearchActive)
    }
    
    @Test
    fun `when subscription loading fails, should emit error state`() = runTest {
        // Given
        val errorMessage = "Database error"
        every { subscriptionRepository.getAllSubscriptions() } returns flow {
            throw RuntimeException(errorMessage)
        }
        
        // When
        viewModel = SubscriptionListViewModel(subscriptionRepository)
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionListUiState.Error)
        assertEquals(errorMessage, (uiState as SubscriptionListUiState.Error).message)
    }
    
    @Test
    fun `when error occurs without message, should show default error message`() = runTest {
        // Given
        every { subscriptionRepository.getAllSubscriptions() } returns flow {
            throw RuntimeException()
        }
        
        // When
        viewModel = SubscriptionListViewModel(subscriptionRepository)
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionListUiState.Error)
        assertEquals("An unexpected error occurred", (uiState as SubscriptionListUiState.Error).message)
    }
    
    @Test
    fun `when search query is updated, should filter subscriptions by name`() = runTest {
        // Given
        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(testSubscriptions)
        viewModel = SubscriptionListViewModel(subscriptionRepository)
        advanceUntilIdle()
        
        // When
        viewModel.updateSearchQuery("Netflix")
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionListUiState.Success)
        val successState = uiState as SubscriptionListUiState.Success
        assertEquals(1, successState.filteredSubscriptions.size)
        assertEquals("Netflix", successState.filteredSubscriptions[0].name)
        assertEquals("Netflix", successState.searchQuery)
    }
    
    @Test
    fun `when search query is updated, should filter subscriptions by description`() = runTest {
        // Given
        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(testSubscriptions)
        viewModel = SubscriptionListViewModel(subscriptionRepository)
        advanceUntilIdle()
        
        // When
        viewModel.updateSearchQuery("streaming")
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionListUiState.Success)
        val successState = uiState as SubscriptionListUiState.Success
        assertEquals(2, successState.filteredSubscriptions.size)
        assertTrue(successState.filteredSubscriptions.any { it.name == "Netflix" })
        assertTrue(successState.filteredSubscriptions.any { it.name == "Spotify" })
    }
    
    @Test
    fun `when search query is updated, should filter subscriptions by category`() = runTest {
        // Given
        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(testSubscriptions)
        viewModel = SubscriptionListViewModel(subscriptionRepository)
        advanceUntilIdle()
        
        // When
        viewModel.updateSearchQuery("Entertainment")
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionListUiState.Success)
        val successState = uiState as SubscriptionListUiState.Success
        assertEquals(2, successState.filteredSubscriptions.size)
        assertTrue(successState.filteredSubscriptions.all { it.category.name == "Entertainment" })
    }
    
    @Test
    fun `when search query is case insensitive, should filter correctly`() = runTest {
        // Given
        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(testSubscriptions)
        viewModel = SubscriptionListViewModel(subscriptionRepository)
        advanceUntilIdle()
        
        // When
        viewModel.updateSearchQuery("NETFLIX")
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionListUiState.Success)
        val successState = uiState as SubscriptionListUiState.Success
        assertEquals(1, successState.filteredSubscriptions.size)
        assertEquals("Netflix", successState.filteredSubscriptions[0].name)
    }
    
    @Test
    fun `when search is activated, should update search active state`() = runTest {
        // Given
        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(testSubscriptions)
        viewModel = SubscriptionListViewModel(subscriptionRepository)
        advanceUntilIdle()
        
        // When
        viewModel.setSearchActive(true)
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionListUiState.Success)
        assertTrue((uiState as SubscriptionListUiState.Success).isSearchActive)
        assertTrue(viewModel.isSearchActive())
    }
    
    @Test
    fun `when search is deactivated, should clear search query and update state`() = runTest {
        // Given
        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(testSubscriptions)
        viewModel = SubscriptionListViewModel(subscriptionRepository)
        advanceUntilIdle()
        
        viewModel.setSearchActive(true)
        viewModel.updateSearchQuery("Netflix")
        advanceUntilIdle()
        
        // When
        viewModel.setSearchActive(false)
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionListUiState.Success)
        val successState = uiState as SubscriptionListUiState.Success
        assertFalse(successState.isSearchActive)
        assertEquals("", successState.searchQuery)
        assertEquals(testSubscriptions.size, successState.filteredSubscriptions.size)
        assertFalse(viewModel.isSearchActive())
        assertEquals("", viewModel.getCurrentSearchQuery())
    }
    
    @Test
    fun `when sort option is updated to NAME_DESC, should sort subscriptions descending by name`() = runTest {
        // Given
        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(testSubscriptions)
        viewModel = SubscriptionListViewModel(subscriptionRepository)
        advanceUntilIdle()
        
        // When
        viewModel.updateSortOption(SortOption.NAME_DESC)
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionListUiState.Success)
        val successState = uiState as SubscriptionListUiState.Success
        assertEquals(SortOption.NAME_DESC, successState.sortOption)
        assertEquals(SortOption.NAME_DESC, viewModel.getCurrentSortOption())
        
        val sortedNames = successState.filteredSubscriptions.map { it.name }
        assertEquals(listOf("Spotify", "Netflix", "Adobe Creative Suite"), sortedNames)
    }
    
    @Test
    fun `when sort option is updated to COST_ASC, should sort subscriptions ascending by cost`() = runTest {
        // Given
        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(testSubscriptions)
        viewModel = SubscriptionListViewModel(subscriptionRepository)
        advanceUntilIdle()
        
        // When
        viewModel.updateSortOption(SortOption.COST_ASC)
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionListUiState.Success)
        val successState = uiState as SubscriptionListUiState.Success
        assertEquals(SortOption.COST_ASC, successState.sortOption)
        
        val sortedCosts = successState.filteredSubscriptions.map { it.cost.toDouble() }
        val expectedCosts = listOf(4.99, 9.99, 19.99)
        assertEquals(expectedCosts.size, sortedCosts.size)
        for (i in expectedCosts.indices) {
            assertEquals("Cost at index $i", expectedCosts[i], sortedCosts[i], 0.01)
        }
    }
    
    @Test
    fun `when sort option is updated to COST_DESC, should sort subscriptions descending by cost`() = runTest {
        // Given
        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(testSubscriptions)
        viewModel = SubscriptionListViewModel(subscriptionRepository)
        advanceUntilIdle()
        
        // When
        viewModel.updateSortOption(SortOption.COST_DESC)
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionListUiState.Success)
        val successState = uiState as SubscriptionListUiState.Success
        assertEquals(SortOption.COST_DESC, successState.sortOption)
        
        val sortedCosts = successState.filteredSubscriptions.map { it.cost.toDouble() }
        val expectedCosts = listOf(19.99, 9.99, 4.99)
        assertEquals(expectedCosts.size, sortedCosts.size)
        for (i in expectedCosts.indices) {
            assertEquals("Cost at index $i", expectedCosts[i], sortedCosts[i], 0.01)
        }
    }
    
    @Test
    fun `when sort option is updated to RENEWAL_DATE_ASC, should sort subscriptions ascending by renewal date`() = runTest {
        // Given
        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(testSubscriptions)
        viewModel = SubscriptionListViewModel(subscriptionRepository)
        advanceUntilIdle()
        
        // When
        viewModel.updateSortOption(SortOption.RENEWAL_DATE_ASC)
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionListUiState.Success)
        val successState = uiState as SubscriptionListUiState.Success
        assertEquals(SortOption.RENEWAL_DATE_ASC, successState.sortOption)
        
        val sortedNames = successState.filteredSubscriptions.map { it.name }
        assertEquals(listOf("Netflix", "Adobe Creative Suite", "Spotify"), sortedNames)
    }
    
    @Test
    fun `when sort option is updated to RENEWAL_DATE_DESC, should sort subscriptions descending by renewal date`() = runTest {
        // Given
        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(testSubscriptions)
        viewModel = SubscriptionListViewModel(subscriptionRepository)
        advanceUntilIdle()
        
        // When
        viewModel.updateSortOption(SortOption.RENEWAL_DATE_DESC)
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionListUiState.Success)
        val successState = uiState as SubscriptionListUiState.Success
        assertEquals(SortOption.RENEWAL_DATE_DESC, successState.sortOption)
        
        val sortedNames = successState.filteredSubscriptions.map { it.name }
        assertEquals(listOf("Spotify", "Adobe Creative Suite", "Netflix"), sortedNames)
    }
    
    @Test
    fun `when sort option is updated to CREATED_DATE_ASC, should sort subscriptions ascending by created date`() = runTest {
        // Given
        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(testSubscriptions)
        viewModel = SubscriptionListViewModel(subscriptionRepository)
        advanceUntilIdle()
        
        // When
        viewModel.updateSortOption(SortOption.CREATED_DATE_ASC)
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionListUiState.Success)
        val successState = uiState as SubscriptionListUiState.Success
        assertEquals(SortOption.CREATED_DATE_ASC, successState.sortOption)
        
        val sortedNames = successState.filteredSubscriptions.map { it.name }
        assertEquals(listOf("Spotify", "Netflix", "Adobe Creative Suite"), sortedNames)
    }
    
    @Test
    fun `when sort option is updated to CREATED_DATE_DESC, should sort subscriptions descending by created date`() = runTest {
        // Given
        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(testSubscriptions)
        viewModel = SubscriptionListViewModel(subscriptionRepository)
        advanceUntilIdle()
        
        // When
        viewModel.updateSortOption(SortOption.CREATED_DATE_DESC)
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionListUiState.Success)
        val successState = uiState as SubscriptionListUiState.Success
        assertEquals(SortOption.CREATED_DATE_DESC, successState.sortOption)
        
        val sortedNames = successState.filteredSubscriptions.map { it.name }
        assertEquals(listOf("Adobe Creative Suite", "Netflix", "Spotify"), sortedNames)
    }
    
    @Test
    fun `when refresh is called, should reload subscriptions`() = runTest {
        // Given
        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(testSubscriptions)
        viewModel = SubscriptionListViewModel(subscriptionRepository)
        advanceUntilIdle()
        
        // When
        viewModel.refresh()
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionListUiState.Success)
        assertEquals(testSubscriptions, (uiState as SubscriptionListUiState.Success).subscriptions)
    }
    
    @Test
    fun `when search and sort are combined, should apply both filters correctly`() = runTest {
        // Given
        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(testSubscriptions)
        viewModel = SubscriptionListViewModel(subscriptionRepository)
        advanceUntilIdle()
        
        // When - search for entertainment subscriptions and sort by cost descending
        viewModel.updateSearchQuery("Entertainment")
        viewModel.updateSortOption(SortOption.COST_DESC)
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionListUiState.Success)
        val successState = uiState as SubscriptionListUiState.Success
        
        assertEquals(2, successState.filteredSubscriptions.size)
        assertEquals("Entertainment", successState.searchQuery)
        assertEquals(SortOption.COST_DESC, successState.sortOption)
        
        // Should be sorted by cost descending: Netflix (9.99), Spotify (4.99)
        val sortedNames = successState.filteredSubscriptions.map { it.name }
        assertEquals(listOf("Netflix", "Spotify"), sortedNames)
    }
    
    @Test
    fun `when viewModel is initialized, should start with loading state`() = runTest {
        // Given
        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(testSubscriptions)
        
        // When
        viewModel = SubscriptionListViewModel(subscriptionRepository)
        
        // Then - before advancing time, should be loading
        val initialState = viewModel.uiState.value
        assertTrue(initialState is SubscriptionListUiState.Loading)
        
        // After advancing time, should be success
        advanceUntilIdle()
        val finalState = viewModel.uiState.value
        assertTrue(finalState is SubscriptionListUiState.Success)
    }
    
    @Test
    fun `when empty search query is provided, should show all subscriptions`() = runTest {
        // Given
        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(testSubscriptions)
        viewModel = SubscriptionListViewModel(subscriptionRepository)
        advanceUntilIdle()
        
        // When
        viewModel.updateSearchQuery("")
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionListUiState.Success)
        val successState = uiState as SubscriptionListUiState.Success
        assertEquals(testSubscriptions.size, successState.filteredSubscriptions.size)
        assertEquals("", successState.searchQuery)
    }
    
    @Test
    fun `when search query has no matches, should return empty filtered list`() = runTest {
        // Given
        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(testSubscriptions)
        viewModel = SubscriptionListViewModel(subscriptionRepository)
        advanceUntilIdle()
        
        // When
        viewModel.updateSearchQuery("NonExistentService")
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionListUiState.Success)
        val successState = uiState as SubscriptionListUiState.Success
        assertEquals(0, successState.filteredSubscriptions.size)
        assertEquals("NonExistentService", successState.searchQuery)
        assertEquals(testSubscriptions.size, successState.subscriptions.size) // Original list unchanged
    }
}