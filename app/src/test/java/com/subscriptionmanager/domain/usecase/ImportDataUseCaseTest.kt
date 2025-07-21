package com.subscriptionmanager.domain.usecase

import com.subscriptionmanager.domain.model.*
import com.subscriptionmanager.domain.repository.CategoryRepository
import com.subscriptionmanager.domain.repository.SubscriptionRepository
import com.subscriptionmanager.domain.security.SecurityManager
import io.mockk.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

class ImportDataUseCaseTest {
    
    private lateinit var subscriptionRepository: SubscriptionRepository
    private lateinit var categoryRepository: CategoryRepository
    private lateinit var securityManager: SecurityManager
    private lateinit var importDataUseCase: ImportDataUseCase
    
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
    
    private val testExportData = ExportData(
        subscriptions = listOf(testSubscription),
        categories = listOf(testCategory),
        exportTimestamp = LocalDateTime.now(),
        appVersion = "1.0.0",
        formatVersion = 1
    )
    
    @Before
    fun setUp() {
        subscriptionRepository = mockk()
        categoryRepository = mockk()
        securityManager = mockk()
        importDataUseCase = ImportDataUseCase(subscriptionRepository, categoryRepository, securityManager)
        
        // Default mocks
        coEvery { categoryRepository.getCategoryByName(any()) } returns null
        coEvery { categoryRepository.insertCategory(any()) } just Runs
        coEvery { subscriptionRepository.getAllSubscriptions() } returns flowOf(emptyList())
        coEvery { subscriptionRepository.insertSubscription(any()) } just Runs
        coEvery { subscriptionRepository.deleteAllSubscriptions() } just Runs
        coEvery { categoryRepository.deleteAllCategories() } just Runs
    }
    
    @Test
    fun `import data with valid encrypted data should succeed`() = runTest {
        // Given
        val encryptedData = "valid-encrypted-data"
        val password = "testPassword123"
        val jsonData = Json.encodeToString(testExportData)
        
        every { securityManager.isValidEncryptedData(encryptedData) } returns true
        every { securityManager.decryptBackupData(encryptedData, password) } returns jsonData
        
        // When
        val result = importDataUseCase(encryptedData, password, false)
        
        // Then
        assertTrue(result.isSuccess)
        val importResult = result.getOrNull()!!
        assertEquals(1, importResult.totalSubscriptions)
        assertEquals(1, importResult.importedSubscriptions)
        assertEquals(0, importResult.skippedSubscriptions)
        assertEquals(1, importResult.totalCategories)
        assertEquals(1, importResult.importedCategories)
        assertEquals(0, importResult.skippedCategories)
        
        verify { securityManager.isValidEncryptedData(encryptedData) }
        verify { securityManager.decryptBackupData(encryptedData, password) }
        coVerify { categoryRepository.insertCategory(testCategory) }
        coVerify { subscriptionRepository.insertSubscription(testSubscription) }
        coVerify(exactly = 0) { subscriptionRepository.deleteAllSubscriptions() }
        coVerify(exactly = 0) { categoryRepository.deleteAllCategories() }
    }
    
    @Test
    fun `import data with replaceExisting true should clear existing data`() = runTest {
        // Given
        val encryptedData = "valid-encrypted-data"
        val password = "testPassword123"
        val jsonData = Json.encodeToString(testExportData)
        
        every { securityManager.isValidEncryptedData(encryptedData) } returns true
        every { securityManager.decryptBackupData(encryptedData, password) } returns jsonData
        
        // When
        val result = importDataUseCase(encryptedData, password, true)
        
        // Then
        assertTrue(result.isSuccess)
        
        verify { securityManager.isValidEncryptedData(encryptedData) }
        verify { securityManager.decryptBackupData(encryptedData, password) }
        coVerify { subscriptionRepository.deleteAllSubscriptions() }
        coVerify { categoryRepository.deleteAllCategories() }
        coVerify { categoryRepository.insertCategory(testCategory) }
        coVerify { subscriptionRepository.insertSubscription(testSubscription) }
    }
    
    @Test
    fun `import data with empty encrypted data should return failure`() = runTest {
        // Given
        val encryptedData = ""
        val password = "testPassword123"
        
        // When
        val result = importDataUseCase(encryptedData, password, false)
        
        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
        assertEquals("Encrypted data cannot be empty", result.exceptionOrNull()?.message)
        
        verify(exactly = 0) { securityManager.isValidEncryptedData(any()) }
        verify(exactly = 0) { securityManager.decryptBackupData(any(), any()) }
    }
    
    @Test
    fun `import data with empty password should return failure`() = runTest {
        // Given
        val encryptedData = "valid-encrypted-data"
        val password = ""
        
        // When
        val result = importDataUseCase(encryptedData, password, false)
        
        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
        assertEquals("Password cannot be empty", result.exceptionOrNull()?.message)
        
        verify(exactly = 0) { securityManager.isValidEncryptedData(any()) }
        verify(exactly = 0) { securityManager.decryptBackupData(any(), any()) }
    }
    
    @Test
    fun `import data with invalid encrypted data format should return failure`() = runTest {
        // Given
        val encryptedData = "invalid-encrypted-data"
        val password = "testPassword123"
        
        every { securityManager.isValidEncryptedData(encryptedData) } returns false
        
        // When
        val result = importDataUseCase(encryptedData, password, false)
        
        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
        assertEquals("Invalid encrypted data format", result.exceptionOrNull()?.message)
        
        verify { securityManager.isValidEncryptedData(encryptedData) }
        verify(exactly = 0) { securityManager.decryptBackupData(any(), any()) }
    }
    
    @Test
    fun `import data with wrong password should return failure`() = runTest {
        // Given
        val encryptedData = "valid-encrypted-data"
        val password = "wrongPassword"
        val securityException = SecurityException("Invalid password")
        
        every { securityManager.isValidEncryptedData(encryptedData) } returns true
        every { securityManager.decryptBackupData(encryptedData, password) } throws securityException
        
        // When
        val result = importDataUseCase(encryptedData, password, false)
        
        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
        assertTrue(result.exceptionOrNull()?.message?.contains("Invalid password or corrupted data") == true)
        
        verify { securityManager.isValidEncryptedData(encryptedData) }
        verify { securityManager.decryptBackupData(encryptedData, password) }
    }
    
    @Test
    fun `import data with invalid JSON should return failure`() = runTest {
        // Given
        val encryptedData = "valid-encrypted-data"
        val password = "testPassword123"
        val invalidJson = "{ invalid json }"
        
        every { securityManager.isValidEncryptedData(encryptedData) } returns true
        every { securityManager.decryptBackupData(encryptedData, password) } returns invalidJson
        
        // When
        val result = importDataUseCase(encryptedData, password, false)
        
        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
        assertTrue(result.exceptionOrNull()?.message?.contains("Invalid backup data format") == true)
        
        verify { securityManager.isValidEncryptedData(encryptedData) }
        verify { securityManager.decryptBackupData(encryptedData, password) }
    }
    
    @Test
    fun `import data with invalid subscription should skip invalid items`() = runTest {
        // Given
        val invalidSubscription = testSubscription.copy(
            name = "", // Invalid: empty name
            nextRenewalDate = LocalDate.now().minusDays(1) // Invalid: past date
        )
        val exportDataWithInvalid = testExportData.copy(
            subscriptions = listOf(testSubscription, invalidSubscription)
        )
        val encryptedData = "valid-encrypted-data"
        val password = "testPassword123"
        val jsonData = Json.encodeToString(exportDataWithInvalid)
        
        every { securityManager.isValidEncryptedData(encryptedData) } returns true
        every { securityManager.decryptBackupData(encryptedData, password) } returns jsonData
        
        // When
        val result = importDataUseCase(encryptedData, password, false)
        
        // Then
        assertTrue(result.isSuccess)
        val importResult = result.getOrNull()!!
        assertEquals(2, importResult.totalSubscriptions)
        assertEquals(1, importResult.importedSubscriptions)
        assertEquals(1, importResult.skippedSubscriptions)
        assertTrue(importResult.hasSkippedItems)
        
        verify { securityManager.isValidEncryptedData(encryptedData) }
        verify { securityManager.decryptBackupData(encryptedData, password) }
        coVerify { subscriptionRepository.insertSubscription(testSubscription) }
        coVerify(exactly = 1) { subscriptionRepository.insertSubscription(any()) }
    }
    
    @Test
    fun `import data with existing category should skip duplicate`() = runTest {
        // Given
        val encryptedData = "valid-encrypted-data"
        val password = "testPassword123"
        val jsonData = Json.encodeToString(testExportData)
        
        every { securityManager.isValidEncryptedData(encryptedData) } returns true
        every { securityManager.decryptBackupData(encryptedData, password) } returns jsonData
        coEvery { categoryRepository.getCategoryByName(testCategory.name) } returns testCategory
        
        // When
        val result = importDataUseCase(encryptedData, password, false)
        
        // Then
        assertTrue(result.isSuccess)
        val importResult = result.getOrNull()!!
        assertEquals(1, importResult.totalCategories)
        assertEquals(0, importResult.importedCategories)
        assertEquals(1, importResult.skippedCategories)
        assertTrue(importResult.hasSkippedItems)
        
        verify { securityManager.isValidEncryptedData(encryptedData) }
        verify { securityManager.decryptBackupData(encryptedData, password) }
        coVerify { categoryRepository.getCategoryByName(testCategory.name) }
        coVerify(exactly = 0) { categoryRepository.insertCategory(any()) }
    }
    
    @Test
    fun `import data with newer format version should return failure`() = runTest {
        // Given
        val futureExportData = testExportData.copy(formatVersion = 999)
        val encryptedData = "valid-encrypted-data"
        val password = "testPassword123"
        val jsonData = Json.encodeToString(futureExportData)
        
        every { securityManager.isValidEncryptedData(encryptedData) } returns true
        every { securityManager.decryptBackupData(encryptedData, password) } returns jsonData
        
        // When
        val result = importDataUseCase(encryptedData, password, false)
        
        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
        assertTrue(result.exceptionOrNull()?.message?.contains("Backup was created with a newer version") == true)
        
        verify { securityManager.isValidEncryptedData(encryptedData) }
        verify { securityManager.decryptBackupData(encryptedData, password) }
    }
}