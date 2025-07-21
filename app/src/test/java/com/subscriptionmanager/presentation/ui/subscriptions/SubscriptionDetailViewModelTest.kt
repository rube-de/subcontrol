package com.subscriptionmanager.presentation.ui.subscriptions

import com.subscriptionmanager.domain.model.BillingCycle
import com.subscriptionmanager.domain.model.Category
import com.subscriptionmanager.domain.model.Money
import com.subscriptionmanager.domain.model.Subscription
import com.subscriptionmanager.domain.usecase.DeleteSubscriptionUseCase
import com.subscriptionmanager.domain.usecase.GetSubscriptionDetailsUseCase
import com.subscriptionmanager.domain.usecase.SubscriptionDetails
import com.subscriptionmanager.domain.usecase.UpdateSubscriptionUseCase
import com.subscriptionmanager.domain.usecase.ValidationException
import io.mockk.coEvery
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
class SubscriptionDetailViewModelTest {
    
    private val testDispatcher = StandardTestDispatcher()
    
    private lateinit var getSubscriptionDetailsUseCase: GetSubscriptionDetailsUseCase
    private lateinit var updateSubscriptionUseCase: UpdateSubscriptionUseCase
    private lateinit var deleteSubscriptionUseCase: DeleteSubscriptionUseCase
    private lateinit var viewModel: SubscriptionDetailViewModel
    
    private val testCurrency = Currency.getInstance("USD")
    private val testCategory = Category(
        id = "1",
        name = "Entertainment",
        colorHex = "#FF0000",
        icon = "movie"
    )
    
    private val testSubscription = Subscription(
        id = "test-id",
        name = "Netflix",
        description = "Streaming service",
        cost = Money(9.99, testCurrency),
        billingCycle = BillingCycle.MONTHLY,
        nextRenewalDate = LocalDate.now().plusDays(5),
        category = testCategory,
        isActive = true,
        isTrialPeriod = false,
        trialEndDate = null,
        createdAt = LocalDateTime.now().minusDays(10),
        updatedAt = LocalDateTime.now()
    )
    
    private val testSubscriptionDetails = SubscriptionDetails(
        subscription = testSubscription,
        daysUntilRenewal = 5,
        daysUntilTrialEnd = null,
        isRenewalDueSoon = true,
        isTrialEndingSoon = false,
        totalPaidToDate = 29.97,
        projectedYearlyCost = 119.88,
        costPerDay = 0.33
    )
    
    @Before
    fun setup() {
        getSubscriptionDetailsUseCase = mockk()
        updateSubscriptionUseCase = mockk()
        deleteSubscriptionUseCase = mockk()
        Dispatchers.setMain(testDispatcher)
        
        viewModel = SubscriptionDetailViewModel(
            getSubscriptionDetailsUseCase,
            updateSubscriptionUseCase,
            deleteSubscriptionUseCase
        )
    }
    
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
    
    @Test
    fun `when subscription loads successfully, should emit success state`() = runTest {
        // Given
        every { getSubscriptionDetailsUseCase("test-id") } returns flowOf(testSubscriptionDetails)
        
        // When
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionDetailUiState.Success)
        val successState = uiState as SubscriptionDetailUiState.Success
        assertEquals(testSubscriptionDetails, successState.subscriptionDetails)
        assertFalse(successState.isEditing)
    }
    
    @Test
    fun `when subscription loading fails, should emit error state`() = runTest {
        // Given
        val errorMessage = "Database error"
        every { getSubscriptionDetailsUseCase("test-id") } returns flow {
            throw RuntimeException(errorMessage)
        }
        
        // When
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionDetailUiState.Error)
        assertEquals(errorMessage, (uiState as SubscriptionDetailUiState.Error).message)
    }
    
    @Test
    fun `when subscription not found, should emit not found state`() = runTest {
        // Given
        every { getSubscriptionDetailsUseCase("test-id") } returns flowOf(null)
        
        // When
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionDetailUiState.NotFound)
    }
    
    @Test
    fun `when start editing event is triggered, should enter editing mode`() = runTest {
        // Given
        every { getSubscriptionDetailsUseCase("test-id") } returns flowOf(testSubscriptionDetails)
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        // When
        viewModel.onEvent(SubscriptionDetailEvent.StartEditing)
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionDetailUiState.Success)
        assertTrue((uiState as SubscriptionDetailUiState.Success).isEditing)
    }
    
    @Test
    fun `when cancel editing event is triggered, should exit editing mode and revert changes`() = runTest {
        // Given
        every { getSubscriptionDetailsUseCase("test-id") } returns flowOf(testSubscriptionDetails)
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        viewModel.onEvent(SubscriptionDetailEvent.StartEditing)
        viewModel.onEvent(SubscriptionDetailEvent.UpdateName("Modified Name"))
        
        // When
        viewModel.onEvent(SubscriptionDetailEvent.CancelEditing)
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionDetailUiState.Success)
        val successState = uiState as SubscriptionDetailUiState.Success
        assertFalse(successState.isEditing)
        assertEquals("Netflix", successState.formState.name) // Should revert to original
    }
    
    @Test
    fun `when form field is updated, should update form state with validation`() = runTest {
        // Given
        every { getSubscriptionDetailsUseCase("test-id") } returns flowOf(testSubscriptionDetails)
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        viewModel.onEvent(SubscriptionDetailEvent.StartEditing)
        
        // When
        viewModel.onEvent(SubscriptionDetailEvent.UpdateName("New Name"))
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionDetailUiState.Success)
        val successState = uiState as SubscriptionDetailUiState.Success
        assertEquals("New Name", successState.formState.name)
        assertTrue(successState.formState.validationErrors.isEmpty())
    }
    
    @Test
    fun `when invalid form field is updated, should show validation errors`() = runTest {
        // Given
        every { getSubscriptionDetailsUseCase("test-id") } returns flowOf(testSubscriptionDetails)
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        viewModel.onEvent(SubscriptionDetailEvent.StartEditing)
        
        // When
        viewModel.onEvent(SubscriptionDetailEvent.UpdateName(""))
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionDetailUiState.Success)
        val successState = uiState as SubscriptionDetailUiState.Success
        assertEquals("", successState.formState.name)
        assertTrue(successState.formState.validationErrors.containsKey("name"))
        assertEquals("Subscription name is required", successState.formState.validationErrors["name"])
    }
    
    @Test
    fun `when amount field is updated with invalid value, should show validation error`() = runTest {
        // Given
        every { getSubscriptionDetailsUseCase("test-id") } returns flowOf(testSubscriptionDetails)
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        viewModel.onEvent(SubscriptionDetailEvent.StartEditing)
        
        // When
        viewModel.onEvent(SubscriptionDetailEvent.UpdateAmount("invalid"))
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionDetailUiState.Success)
        val successState = uiState as SubscriptionDetailUiState.Success
        assertEquals("invalid", successState.formState.amount)
        assertTrue(successState.formState.validationErrors.containsKey("amount"))
        assertEquals("Invalid amount format", successState.formState.validationErrors["amount"])
    }
    
    @Test
    fun `when negative amount is entered, should show validation error`() = runTest {
        // Given
        every { getSubscriptionDetailsUseCase("test-id") } returns flowOf(testSubscriptionDetails)
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        viewModel.onEvent(SubscriptionDetailEvent.StartEditing)
        
        // When
        viewModel.onEvent(SubscriptionDetailEvent.UpdateAmount("-5.99"))
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionDetailUiState.Success)
        val successState = uiState as SubscriptionDetailUiState.Success
        assertEquals("-5.99", successState.formState.amount)
        assertTrue(successState.formState.validationErrors.containsKey("amount"))
        assertEquals("Amount cannot be negative", successState.formState.validationErrors["amount"])
    }
    
    @Test
    fun `when trial status is updated to false, should clear trial end date`() = runTest {
        // Given
        val trialSubscription = testSubscription.copy(
            isTrialPeriod = true,
            trialEndDate = LocalDate.now().plusDays(7)
        )
        val trialDetails = testSubscriptionDetails.copy(subscription = trialSubscription)
        
        every { getSubscriptionDetailsUseCase("test-id") } returns flowOf(trialDetails)
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        viewModel.onEvent(SubscriptionDetailEvent.StartEditing)
        
        // When
        viewModel.onEvent(SubscriptionDetailEvent.UpdateTrialStatus(false))
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionDetailUiState.Success)
        val successState = uiState as SubscriptionDetailUiState.Success
        assertFalse(successState.formState.isTrialPeriod)
        assertEquals(null, successState.formState.trialEndDate)
    }
    
    @Test
    fun `when save changes is called with valid data, should update subscription successfully`() = runTest {
        // Given
        every { getSubscriptionDetailsUseCase("test-id") } returns flowOf(testSubscriptionDetails)
        coEvery { updateSubscriptionUseCase(any()) } returns Result.success(Unit)
        
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        viewModel.onEvent(SubscriptionDetailEvent.StartEditing)
        viewModel.onEvent(SubscriptionDetailEvent.UpdateName("Updated Netflix"))
        
        // When
        viewModel.onEvent(SubscriptionDetailEvent.SaveChanges)
        advanceUntilIdle()
        
        // Then
        assertFalse(viewModel.isLoading.value)
        // Should reload subscription after successful update
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionDetailUiState.Success)
    }
    
    @Test
    fun `when save changes is called with invalid data, should show validation errors`() = runTest {
        // Given
        every { getSubscriptionDetailsUseCase("test-id") } returns flowOf(testSubscriptionDetails)
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        viewModel.onEvent(SubscriptionDetailEvent.StartEditing)
        viewModel.onEvent(SubscriptionDetailEvent.UpdateName(""))
        
        // When
        viewModel.onEvent(SubscriptionDetailEvent.SaveChanges)
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionDetailUiState.Success)
        val successState = uiState as SubscriptionDetailUiState.Success
        assertTrue(successState.formState.validationErrors.containsKey("name"))
        assertTrue(successState.isEditing) // Should remain in editing mode
    }
    
    @Test
    fun `when save changes fails, should show error state`() = runTest {
        // Given
        every { getSubscriptionDetailsUseCase("test-id") } returns flowOf(testSubscriptionDetails)
        coEvery { updateSubscriptionUseCase(any()) } returns Result.failure(RuntimeException("Update failed"))
        
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        viewModel.onEvent(SubscriptionDetailEvent.StartEditing)
        viewModel.onEvent(SubscriptionDetailEvent.UpdateName("Updated Netflix"))
        
        // When
        viewModel.onEvent(SubscriptionDetailEvent.SaveChanges)
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionDetailUiState.Error)
        assertEquals("Update failed", (uiState as SubscriptionDetailUiState.Error).message)
    }
    
    @Test
    fun `when delete subscription event is triggered, should show delete dialog`() = runTest {
        // Given
        every { getSubscriptionDetailsUseCase("test-id") } returns flowOf(testSubscriptionDetails)
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        // When
        viewModel.onEvent(SubscriptionDetailEvent.DeleteSubscription)
        
        // Then
        assertTrue(viewModel.showDeleteDialog.value)
    }
    
    @Test
    fun `when cancel delete event is triggered, should hide delete dialog`() = runTest {
        // Given
        every { getSubscriptionDetailsUseCase("test-id") } returns flowOf(testSubscriptionDetails)
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        viewModel.onEvent(SubscriptionDetailEvent.DeleteSubscription)
        
        // When
        viewModel.onEvent(SubscriptionDetailEvent.CancelDelete)
        
        // Then
        assertFalse(viewModel.showDeleteDialog.value)
    }
    
    @Test
    fun `when confirm delete is called, should delete subscription successfully`() = runTest {
        // Given
        every { getSubscriptionDetailsUseCase("test-id") } returns flowOf(testSubscriptionDetails)
        coEvery { deleteSubscriptionUseCase("test-id") } returns Result.success(Unit)
        
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        viewModel.onEvent(SubscriptionDetailEvent.DeleteSubscription)
        
        // When
        viewModel.onEvent(SubscriptionDetailEvent.ConfirmDelete)
        advanceUntilIdle()
        
        // Then
        assertFalse(viewModel.showDeleteDialog.value)
        assertFalse(viewModel.isLoading.value)
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionDetailUiState.Success)
    }
    
    @Test
    fun `when delete fails, should show error state`() = runTest {
        // Given
        every { getSubscriptionDetailsUseCase("test-id") } returns flowOf(testSubscriptionDetails)
        coEvery { deleteSubscriptionUseCase("test-id") } returns Result.failure(RuntimeException("Delete failed"))
        
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        viewModel.onEvent(SubscriptionDetailEvent.DeleteSubscription)
        
        // When
        viewModel.onEvent(SubscriptionDetailEvent.ConfirmDelete)
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionDetailUiState.Error)
        assertEquals("Delete failed", (uiState as SubscriptionDetailUiState.Error).message)
    }
    
    @Test
    fun `when hasUnsavedChanges is called with no changes, should return false`() = runTest {
        // Given
        every { getSubscriptionDetailsUseCase("test-id") } returns flowOf(testSubscriptionDetails)
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        // When (not in editing mode)
        val hasChanges = viewModel.hasUnsavedChanges()
        
        // Then
        assertFalse(hasChanges)
    }
    
    @Test
    fun `when hasUnsavedChanges is called with changes, should return true`() = runTest {
        // Given
        every { getSubscriptionDetailsUseCase("test-id") } returns flowOf(testSubscriptionDetails)
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        viewModel.onEvent(SubscriptionDetailEvent.StartEditing)
        viewModel.onEvent(SubscriptionDetailEvent.UpdateName("Modified Name"))
        
        // When
        val hasChanges = viewModel.hasUnsavedChanges()
        
        // Then
        assertTrue(hasChanges)
    }
    
    @Test
    fun `when hasUnsavedChanges is called in non-editing mode, should return false`() = runTest {
        // Given
        every { getSubscriptionDetailsUseCase("test-id") } returns flowOf(testSubscriptionDetails)
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        // When (not in editing mode)
        val hasChanges = viewModel.hasUnsavedChanges()
        
        // Then
        assertFalse(hasChanges)
    }
    
    @Test
    fun `when multiple form fields are updated, should validate all fields`() = runTest {
        // Given
        every { getSubscriptionDetailsUseCase("test-id") } returns flowOf(testSubscriptionDetails)
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        viewModel.onEvent(SubscriptionDetailEvent.StartEditing)
        
        // When
        viewModel.onEvent(SubscriptionDetailEvent.UpdateName(""))
        viewModel.onEvent(SubscriptionDetailEvent.UpdateAmount("invalid"))
        viewModel.onEvent(SubscriptionDetailEvent.UpdateNextRenewalDate(LocalDate.now().minusDays(1)))
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionDetailUiState.Success)
        val successState = uiState as SubscriptionDetailUiState.Success
        
        assertTrue(successState.formState.validationErrors.containsKey("name"))
        assertTrue(successState.formState.validationErrors.containsKey("amount"))
        assertTrue(successState.formState.validationErrors.containsKey("nextRenewalDate"))
        assertEquals(3, successState.formState.validationErrors.size)
    }
    
    @Test
    fun `when currency is updated, should update form state`() = runTest {
        // Given
        every { getSubscriptionDetailsUseCase("test-id") } returns flowOf(testSubscriptionDetails)
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        viewModel.onEvent(SubscriptionDetailEvent.StartEditing)
        
        val eurCurrency = Currency.getInstance("EUR")
        
        // When
        viewModel.onEvent(SubscriptionDetailEvent.UpdateCurrency(eurCurrency))
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionDetailUiState.Success)
        val successState = uiState as SubscriptionDetailUiState.Success
        assertEquals(eurCurrency, successState.formState.currency)
    }
    
    @Test
    fun `when billing cycle is updated, should update form state`() = runTest {
        // Given
        every { getSubscriptionDetailsUseCase("test-id") } returns flowOf(testSubscriptionDetails)
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        viewModel.onEvent(SubscriptionDetailEvent.StartEditing)
        
        // When
        viewModel.onEvent(SubscriptionDetailEvent.UpdateBillingCycle(BillingCycle.YEARLY))
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionDetailUiState.Success)
        val successState = uiState as SubscriptionDetailUiState.Success
        assertEquals(BillingCycle.YEARLY, successState.formState.billingCycle)
    }
    
    @Test
    fun `when category is updated, should update form state`() = runTest {
        // Given
        every { getSubscriptionDetailsUseCase("test-id") } returns flowOf(testSubscriptionDetails)
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        viewModel.onEvent(SubscriptionDetailEvent.StartEditing)
        
        val newCategory = Category(id = "2", name = "Productivity", colorHex = "#00FF00", icon = "work")
        
        // When
        viewModel.onEvent(SubscriptionDetailEvent.UpdateCategory(newCategory))
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionDetailUiState.Success)
        val successState = uiState as SubscriptionDetailUiState.Success
        assertEquals(newCategory, successState.formState.category)
    }
    
    @Test
    fun `when save changes is called with validation exception, should show error`() = runTest {
        // Given
        every { getSubscriptionDetailsUseCase("test-id") } returns flowOf(testSubscriptionDetails)
        coEvery { updateSubscriptionUseCase(any()) } returns Result.failure(
            ValidationException(listOf("Name is required", "Amount is invalid"))
        )
        
        viewModel.loadSubscription("test-id")
        advanceUntilIdle()
        
        viewModel.onEvent(SubscriptionDetailEvent.StartEditing)
        viewModel.onEvent(SubscriptionDetailEvent.UpdateName("Valid Name"))
        
        // When
        viewModel.onEvent(SubscriptionDetailEvent.SaveChanges)
        advanceUntilIdle()
        
        // Then
        val uiState = viewModel.uiState.value
        assertTrue(uiState is SubscriptionDetailUiState.Error)
        val errorMessage = (uiState as SubscriptionDetailUiState.Error).message
        assertTrue(errorMessage.contains("Name is required"))
        assertTrue(errorMessage.contains("Amount is invalid"))
    }
}