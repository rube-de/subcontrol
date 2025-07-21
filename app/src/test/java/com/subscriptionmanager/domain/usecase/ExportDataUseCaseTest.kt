package com.subscriptionmanager.domain.usecase

import com.subscriptionmanager.domain.model.*
import com.subscriptionmanager.domain.repository.CategoryRepository
import com.subscriptionmanager.domain.repository.SubscriptionRepository
import com.subscriptionmanager.domain.security.SecurityManager
import io.mockk.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

class ExportDataUseCaseTest {
    
    private lateinit var subscriptionRepository: SubscriptionRepository
    private lateinit var categoryRepository: CategoryRepository
    private lateinit var securityManager: SecurityManager
    private lateinit var exportDataUseCase: ExportDataUseCase
    
    private val testCategory = Category(
        id = "test-category",
        name = "Test Category",
        colorHex = "#FF0000",
        icon = "test_icon"
    )
    
    private val testSubscription = Subscription(
        id = "test-subscription",
        name = "Test Subscription",
        description = "Test Description",
        cost = Money(BigDecimal("9.99"), Currency.getInstance("USD")),
        billingCycle = BillingCycle.MONTHLY,
        nextRenewalDate = LocalDate.now().plusDays(30),
        category = testCategory,
        isActive = true,
        isTrialPeriod = false,
        trialEndDate = null,
        createdAt = LocalDateTime.now().minusDays(1),
        updatedAt = LocalDateTime.now()
    )
    
    @Before
    fun setUp() {
        subscriptionRepository = mockk()
        categoryRepository = mockk()
        securityManager = mockk()
        exportDataUseCase = ExportDataUseCase(subscriptionRepository, categoryRepository, securityManager)
    }
    
    @Test
    fun `export data with valid password should return encrypted data`() = runTest {
        // Given
        val password = "testPassword123"
        val subscriptions = listOf(testSubscription)
        val categories = listOf(testCategory)
        val encryptedData = "encrypted-data-string"
        
        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(subscriptions)
        every { categoryRepository.getAllCategories() } returns flowOf(categories)
        every { securityManager.encryptBackupData(any(), password) } returns encryptedData
        
        // When
        val result = exportDataUseCase(password)
        
        // Then
        assertTrue(result.isSuccess)
        assertEquals(encryptedData, result.getOrNull())
        
        verify { subscriptionRepository.getAllSubscriptions() }
        verify { categoryRepository.getAllCategories() }
        verify { securityManager.encryptBackupData(any(), password) }
    }
    
    @Test
    fun `export data with empty password should return failure`() = runTest {
        // Given
        val password = ""
        
        // When
        val result = exportDataUseCase(password)
        
        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
        assertEquals("Password cannot be empty", result.exceptionOrNull()?.message)
        
        verify(exactly = 0) { subscriptionRepository.getAllSubscriptions() }
        verify(exactly = 0) { categoryRepository.getAllCategories() }
        verify(exactly = 0) { securityManager.encryptBackupData(any(), any()) }
    }
    
    @Test
    fun `export data with short password should return failure`() = runTest {
        // Given
        val password = "short"
        
        // When
        val result = exportDataUseCase(password)
        
        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
        assertEquals("Password must be at least 8 characters long", result.exceptionOrNull()?.message)
        
        verify(exactly = 0) { subscriptionRepository.getAllSubscriptions() }
        verify(exactly = 0) { categoryRepository.getAllCategories() }
        verify(exactly = 0) { securityManager.encryptBackupData(any(), any()) }
    }
    
    @Test
    fun `export data when repository throws exception should return failure`() = runTest {
        // Given
        val password = "testPassword123"
        val exception = RuntimeException("Database error")
        
        every { subscriptionRepository.getAllSubscriptions() } throws exception
        
        // When
        val result = exportDataUseCase(password)
        
        // Then
        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
        
        verify { subscriptionRepository.getAllSubscriptions() }
        verify(exactly = 0) { categoryRepository.getAllCategories() }
        verify(exactly = 0) { securityManager.encryptBackupData(any(), any()) }
    }
    
    @Test
    fun `export data when encryption fails should return failure`() = runTest {
        // Given
        val password = "testPassword123"
        val subscriptions = listOf(testSubscription)
        val categories = listOf(testCategory)
        val encryptionException = SecurityException("Encryption failed")
        
        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(subscriptions)
        every { categoryRepository.getAllCategories() } returns flowOf(categories)
        every { securityManager.encryptBackupData(any(), password) } throws encryptionException
        
        // When
        val result = exportDataUseCase(password)
        
        // Then
        assertTrue(result.isFailure)
        assertEquals(encryptionException, result.exceptionOrNull())
        
        verify { subscriptionRepository.getAllSubscriptions() }
        verify { categoryRepository.getAllCategories() }
        verify { securityManager.encryptBackupData(any(), password) }
    }
    
    @Test
    fun `export data with empty subscriptions and categories should work`() = runTest {
        // Given
        val password = "testPassword123"
        val subscriptions = emptyList<Subscription>()
        val categories = emptyList<Category>()
        val encryptedData = "encrypted-empty-data"
        
        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(subscriptions)
        every { categoryRepository.getAllCategories() } returns flowOf(categories)
        every { securityManager.encryptBackupData(any(), password) } returns encryptedData
        
        // When
        val result = exportDataUseCase(password)
        
        // Then
        assertTrue(result.isSuccess)
        assertEquals(encryptedData, result.getOrNull())
        
        verify { subscriptionRepository.getAllSubscriptions() }
        verify { categoryRepository.getAllCategories() }
        verify { securityManager.encryptBackupData(any(), password) }
    }
    
    @Test
    fun `getExportPreview should return correct statistics`() = runTest {
        // Given
        val activeSubscription = testSubscription.copy(isActive = true, isTrialPeriod = false)
        val inactiveSubscription = testSubscription.copy(id = "inactive", isActive = false, isTrialPeriod = false)
        val trialSubscription = testSubscription.copy(id = "trial", isActive = true, isTrialPeriod = true)
        val subscriptions = listOf(activeSubscription, inactiveSubscription, trialSubscription)
        val categories = listOf(testCategory, testCategory.copy(id = "category2", name = "Category 2"))
        
        every { subscriptionRepository.getAllSubscriptions() } returns flowOf(subscriptions)
        every { categoryRepository.getAllCategories() } returns flowOf(categories)
        
        // When
        val result = exportDataUseCase.getExportPreview()
        
        // Then
        assertTrue(result.isSuccess)
        val preview = result.getOrNull()!!
        assertEquals(3, preview.subscriptionCount)
        assertEquals(2, preview.categoryCount)
        assertEquals(2, preview.activeSubscriptionCount)
        assertEquals(1, preview.trialSubscriptionCount)
        
        verify { subscriptionRepository.getAllSubscriptions() }
        verify { categoryRepository.getAllCategories() }
    }
    
    @Test
    fun `getExportPreview when repository throws exception should return failure`() = runTest {
        // Given
        val exception = RuntimeException("Database error")
        
        every { subscriptionRepository.getAllSubscriptions() } throws exception
        
        // When
        val result = exportDataUseCase.getExportPreview()
        
        // Then
        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
        
        verify { subscriptionRepository.getAllSubscriptions() }
        verify(exactly = 0) { categoryRepository.getAllCategories() }
    }
}