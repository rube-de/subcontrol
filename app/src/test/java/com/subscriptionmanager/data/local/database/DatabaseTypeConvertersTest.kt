package com.subscriptionmanager.data.local.database

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Currency

/**
 * Unit tests for DatabaseTypeConverters
 */
class DatabaseTypeConvertersTest {
    
    private lateinit var typeConverters: DatabaseTypeConverters
    
    @Before
    fun setup() {
        typeConverters = DatabaseTypeConverters()
    }
    
    @Test
    fun testLocalDateConversion() {
        // Given
        val originalDate = LocalDate.of(2024, 12, 25)
        
        // When
        val dateString = typeConverters.fromLocalDate(originalDate)
        val convertedDate = typeConverters.toLocalDate(dateString)
        
        // Then
        assertEquals("2024-12-25", dateString)
        assertEquals(originalDate, convertedDate)
    }
    
    @Test
    fun testLocalDateConversion_Null() {
        // When
        val dateString = typeConverters.fromLocalDate(null)
        val convertedDate = typeConverters.toLocalDate(null)
        
        // Then
        assertNull(dateString)
        assertNull(convertedDate)
    }
    
    @Test
    fun testLocalDateTimeConversion() {
        // Given
        val originalDateTime = LocalDateTime.of(2024, 12, 25, 14, 30, 45)
        
        // When
        val dateTimeString = typeConverters.fromLocalDateTime(originalDateTime)
        val convertedDateTime = typeConverters.toLocalDateTime(dateTimeString)
        
        // Then
        assertEquals("2024-12-25T14:30:45", dateTimeString)
        assertEquals(originalDateTime, convertedDateTime)
    }
    
    @Test
    fun testLocalDateTimeConversion_Null() {
        // When
        val dateTimeString = typeConverters.fromLocalDateTime(null)
        val convertedDateTime = typeConverters.toLocalDateTime(null)
        
        // Then
        assertNull(dateTimeString)
        assertNull(convertedDateTime)
    }
    
    @Test
    fun testCurrencyConversion() {
        // Given
        val originalCurrency = Currency.getInstance("USD")
        
        // When
        val currencyCode = typeConverters.fromCurrency(originalCurrency)
        val convertedCurrency = typeConverters.toCurrency(currencyCode)
        
        // Then
        assertEquals("USD", currencyCode)
        assertEquals(originalCurrency, convertedCurrency)
    }
    
    @Test
    fun testCurrencyConversion_Null() {
        // When
        val currencyCode = typeConverters.fromCurrency(null)
        val convertedCurrency = typeConverters.toCurrency(null)
        
        // Then
        assertNull(currencyCode)
        assertNull(convertedCurrency)
    }
    
    @Test
    fun testCurrencyConversion_DifferentCurrencies() {
        // Test various currencies
        val currencies = listOf("USD", "EUR", "GBP", "JPY", "CAD")
        
        currencies.forEach { currencyCode ->
            // Given
            val originalCurrency = Currency.getInstance(currencyCode)
            
            // When
            val convertedCode = typeConverters.fromCurrency(originalCurrency)
            val convertedCurrency = typeConverters.toCurrency(convertedCode)
            
            // Then
            assertEquals(currencyCode, convertedCode)
            assertEquals(originalCurrency, convertedCurrency)
        }
    }
    
    @Test
    fun testLocalDateConversion_EdgeCases() {
        // Test edge cases for LocalDate
        val edgeCases = listOf(
            LocalDate.of(1970, 1, 1), // Unix epoch
            LocalDate.of(2000, 2, 29), // Leap year
            LocalDate.of(2024, 12, 31), // End of year
            LocalDate.of(2025, 1, 1)   // Start of year
        )
        
        edgeCases.forEach { originalDate ->
            // When
            val dateString = typeConverters.fromLocalDate(originalDate)
            val convertedDate = typeConverters.toLocalDate(dateString)
            
            // Then
            assertEquals(originalDate, convertedDate)
        }
    }
    
    @Test
    fun testLocalDateTimeConversion_EdgeCases() {
        // Test edge cases for LocalDateTime
        val edgeCases = listOf(
            LocalDateTime.of(2024, 1, 1, 0, 0, 0), // Start of year
            LocalDateTime.of(2024, 12, 31, 23, 59, 59), // End of year
            LocalDateTime.of(2024, 6, 15, 12, 30, 45), // Mid-year
            LocalDateTime.of(2024, 2, 29, 6, 15, 30) // Leap year
        )
        
        edgeCases.forEach { originalDateTime ->
            // When
            val dateTimeString = typeConverters.fromLocalDateTime(originalDateTime)
            val convertedDateTime = typeConverters.toLocalDateTime(dateTimeString)
            
            // Then
            assertEquals(originalDateTime, convertedDateTime)
        }
    }
    
    @Test
    fun testCurrencyConversion_InvalidCurrencyCode() {
        // When - This should return null gracefully instead of throwing
        val result = typeConverters.toCurrency("INVALID")
        
        // Then
        assertNull(result)
    }
    
    @Test
    fun testRoundTripConversions() {
        // Test that multiple round-trip conversions maintain data integrity
        val originalDate = LocalDate.of(2024, 6, 15)
        val originalDateTime = LocalDateTime.of(2024, 6, 15, 10, 30, 45)
        val originalCurrency = Currency.getInstance("EUR")
        
        // Perform multiple round trips
        var currentDate = originalDate
        var currentDateTime = originalDateTime
        var currentCurrency = originalCurrency
        
        repeat(5) {
            currentDate = typeConverters.toLocalDate(typeConverters.fromLocalDate(currentDate))
            currentDateTime = typeConverters.toLocalDateTime(typeConverters.fromLocalDateTime(currentDateTime))
            currentCurrency = typeConverters.toCurrency(typeConverters.fromCurrency(currentCurrency))
        }
        
        // Then - Data should remain unchanged after multiple conversions
        assertEquals(originalDate, currentDate)
        assertEquals(originalDateTime, currentDateTime)
        assertEquals(originalCurrency, currentCurrency)
    }
    
    @Test
    fun testStringListConversion() {
        // Given
        val originalList = listOf("tag1", "tag2", "tag3", "important")
        
        // When
        val listString = typeConverters.fromStringList(originalList)
        val convertedList = typeConverters.toStringList(listString)
        
        // Then
        assertEquals("tag1,tag2,tag3,important", listString)
        assertEquals(originalList, convertedList)
    }
    
    @Test
    fun testStringListConversion_Null() {
        // When
        val listString = typeConverters.fromStringList(null)
        val convertedList = typeConverters.toStringList(null)
        
        // Then
        assertNull(listString)
        assertNull(convertedList)
    }
    
    @Test
    fun testStringListConversion_Empty() {
        // Given
        val emptyList = emptyList<String>()
        
        // When
        val listString = typeConverters.fromStringList(emptyList)
        val convertedList = typeConverters.toStringList("")
        
        // Then
        assertEquals("", listString)
        assertNull(convertedList) // Empty string should return null
    }
    
    @Test
    fun testStringListConversion_WithSpaces() {
        // Given
        val originalList = listOf("tag with spaces", "another tag", "final tag")
        
        // When
        val listString = typeConverters.fromStringList(originalList)
        val convertedList = typeConverters.toStringList(listString)
        
        // Then
        assertEquals("tag with spaces,another tag,final tag", listString)
        assertEquals(originalList, convertedList)
    }
    
    @Test
    fun testStringListConversion_WithCommasInData() {
        // Test edge case where data contains commas
        val originalList = listOf("tag1", "tag,with,commas", "tag3")
        
        // When
        val listString = typeConverters.fromStringList(originalList)
        val convertedList = typeConverters.toStringList(listString)
        
        // Then - This will not work perfectly due to comma separation
        // This test documents the limitation of this simple approach
        assertNotEquals(originalList, convertedList)
        assertEquals("tag1,tag,with,commas,tag3", listString)
    }
    
    @Test
    fun testTypeConverters_ErrorHandling_InvalidDate() {
        // Test graceful handling of invalid date strings
        val invalidDateString = "invalid-date-format"
        val invalidDateTimeString = "invalid-datetime-format"
        
        // When
        val convertedDate = typeConverters.toLocalDate(invalidDateString)
        val convertedDateTime = typeConverters.toLocalDateTime(invalidDateTimeString)
        
        // Then - Should return null instead of throwing exception
        assertNull(convertedDate)
        assertNull(convertedDateTime)
    }
    
    @Test
    fun testTypeConverters_ErrorHandling_InvalidCurrency() {
        // Test graceful handling of invalid currency codes
        val invalidCurrencyCode = "INVALID_CURRENCY"
        
        // When
        val convertedCurrency = typeConverters.toCurrency(invalidCurrencyCode)
        
        // Then - Should return null instead of throwing exception
        assertNull(convertedCurrency)
    }
    
    @Test
    fun testTypeConverters_ErrorHandling_EmptyStrings() {
        // Test handling of empty strings
        val emptyString = ""
        val blankString = "   "
        
        // When
        val dateFromEmpty = typeConverters.toLocalDate(emptyString)
        val dateTimeFromEmpty = typeConverters.toLocalDateTime(emptyString)
        val currencyFromEmpty = typeConverters.toCurrency(emptyString)
        val listFromBlank = typeConverters.toStringList(blankString)
        
        // Then
        assertNull(dateFromEmpty)
        assertNull(dateTimeFromEmpty)
        assertNull(currencyFromEmpty)
        assertNull(listFromBlank)
    }
}