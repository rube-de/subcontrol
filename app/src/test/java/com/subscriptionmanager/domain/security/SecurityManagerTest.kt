package com.subscriptionmanager.domain.security

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class SecurityManagerTest {
    
    private lateinit var securityManager: SecurityManager
    
    @Before
    fun setUp() {
        securityManager = SecurityManager()
    }
    
    @Test
    fun `encrypt and decrypt data with valid password should return original data`() {
        // Given
        val originalData = "This is test data for encryption"
        val password = "testPassword123"
        
        // When
        val encryptedData = securityManager.encryptBackupData(originalData, password)
        val decryptedData = securityManager.decryptBackupData(encryptedData, password)
        
        // Then
        assertEquals(originalData, decryptedData)
    }
    
    @Test
    fun `encrypt data with different passwords should produce different results`() {
        // Given
        val originalData = "This is test data for encryption"
        val password1 = "testPassword123"
        val password2 = "differentPassword456"
        
        // When
        val encryptedData1 = securityManager.encryptBackupData(originalData, password1)
        val encryptedData2 = securityManager.encryptBackupData(originalData, password2)
        
        // Then
        assertNotEquals(encryptedData1, encryptedData2)
    }
    
    @Test
    fun `encrypt same data multiple times should produce different results`() {
        // Given
        val originalData = "This is test data for encryption"
        val password = "testPassword123"
        
        // When
        val encryptedData1 = securityManager.encryptBackupData(originalData, password)
        val encryptedData2 = securityManager.encryptBackupData(originalData, password)
        
        // Then
        assertNotEquals("Encryption should use random IV/salt", encryptedData1, encryptedData2)
        
        // But both should decrypt to the same original data
        val decryptedData1 = securityManager.decryptBackupData(encryptedData1, password)
        val decryptedData2 = securityManager.decryptBackupData(encryptedData2, password)
        assertEquals(originalData, decryptedData1)
        assertEquals(originalData, decryptedData2)
    }
    
    @Test(expected = SecurityException::class)
    fun `decrypt with wrong password should throw SecurityException`() {
        // Given
        val originalData = "This is test data for encryption"
        val correctPassword = "testPassword123"
        val wrongPassword = "wrongPassword456"
        
        // When
        val encryptedData = securityManager.encryptBackupData(originalData, correctPassword)
        
        // Then - should throw exception
        securityManager.decryptBackupData(encryptedData, wrongPassword)
    }
    
    @Test(expected = SecurityException::class)
    fun `decrypt corrupted data should throw SecurityException`() {
        // Given
        val corruptedData = "This is not valid encrypted data"
        val password = "testPassword123"
        
        // When & Then - should throw exception
        securityManager.decryptBackupData(corruptedData, password)
    }
    
    @Test
    fun `encrypt large data should work correctly`() {
        // Given
        val largeData = "A".repeat(10000) // 10KB of data
        val password = "testPassword123"
        
        // When
        val encryptedData = securityManager.encryptBackupData(largeData, password)
        val decryptedData = securityManager.decryptBackupData(encryptedData, password)
        
        // Then
        assertEquals(largeData, decryptedData)
    }
    
    @Test
    fun `encrypt data with special characters should work correctly`() {
        // Given
        val specialData = "Test data with special chars: !@#$%^&*()_+-=[]{}|;':\",./<>?`~"
        val password = "testPassword123"
        
        // When
        val encryptedData = securityManager.encryptBackupData(specialData, password)
        val decryptedData = securityManager.decryptBackupData(encryptedData, password)
        
        // Then
        assertEquals(specialData, decryptedData)
    }
    
    @Test
    fun `encrypt data with unicode characters should work correctly`() {
        // Given
        val unicodeData = "Test data with unicode: 你好世界 🌍 émojis 🎉"
        val password = "testPassword123"
        
        // When
        val encryptedData = securityManager.encryptBackupData(unicodeData, password)
        val decryptedData = securityManager.decryptBackupData(encryptedData, password)
        
        // Then
        assertEquals(unicodeData, decryptedData)
    }
    
    @Test
    fun `isValidEncryptedData should return true for valid encrypted data`() {
        // Given
        val originalData = "This is test data for encryption"
        val password = "testPassword123"
        val encryptedData = securityManager.encryptBackupData(originalData, password)
        
        // When
        val isValid = securityManager.isValidEncryptedData(encryptedData)
        
        // Then
        assertTrue(isValid)
    }
    
    @Test
    fun `isValidEncryptedData should return false for invalid data`() {
        // Given
        val invalidData = "This is not encrypted data"
        
        // When
        val isValid = securityManager.isValidEncryptedData(invalidData)
        
        // Then
        assertFalse(isValid)
    }
    
    @Test
    fun `isValidEncryptedData should return false for empty data`() {
        // Given
        val emptyData = ""
        
        // When
        val isValid = securityManager.isValidEncryptedData(emptyData)
        
        // Then
        assertFalse(isValid)
    }
    
    @Test
    fun `isValidEncryptedData should return false for too short data`() {
        // Given
        val shortData = "abc" // Too short to be valid encrypted data
        
        // When
        val isValid = securityManager.isValidEncryptedData(shortData)
        
        // Then
        assertFalse(isValid)
    }
}