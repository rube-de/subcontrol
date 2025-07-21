package com.subscriptionmanager.util

import org.junit.Test
import org.junit.Assert.*
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

class LocaleUtilsTest {
    
    @Test
    fun `formatCurrency formats USD correctly for US locale`() {
        val amount = 123.45
        val currency = Currency.getInstance("USD")
        val locale = Locale.US
        
        val result = LocaleUtils.formatCurrency(amount, currency, locale)
        
        assertEquals("$123.45", result)
    }
    
    @Test
    fun `formatCurrency formats EUR correctly for German locale`() {
        val amount = 123.45
        val currency = Currency.getInstance("EUR")
        val locale = Locale.GERMANY
        
        val result = LocaleUtils.formatCurrency(amount, currency, locale)
        
        // German locale uses comma as decimal separator and € symbol
        assertTrue(result.contains("123,45"))
        assertTrue(result.contains("€"))
    }
    
    @Test
    fun `formatDate formats date correctly for US locale`() {
        val date = LocalDate.of(2024, 2, 15)
        val locale = Locale.US
        
        val result = LocaleUtils.formatDate(date, locale)
        
        // US locale typically formats as "Feb 15, 2024"
        assertTrue(result.contains("Feb"))
        assertTrue(result.contains("15"))
        assertTrue(result.contains("2024"))
    }
    
    @Test
    fun `formatDate formats date correctly for German locale`() {
        val date = LocalDate.of(2024, 2, 15)
        val locale = Locale.GERMANY
        
        val result = LocaleUtils.formatDate(date, locale)
        
        // German locale typically formats as "15.02.2024"
        assertTrue(result.contains("15"))
        assertTrue(result.contains("2024"))
    }
    
    @Test
    fun `formatDateTime formats datetime correctly`() {
        val dateTime = LocalDateTime.of(2024, 2, 15, 14, 30)
        val locale = Locale.US
        
        val result = LocaleUtils.formatDateTime(dateTime, locale)
        
        assertTrue(result.contains("Feb"))
        assertTrue(result.contains("15"))
        assertTrue(result.contains("2024"))
        assertTrue(result.contains("2:30") || result.contains("14:30"))
    }
    
    @Test
    fun `formatNumber formats number correctly for US locale`() {
        val number = 1234.56
        val locale = Locale.US
        
        val result = LocaleUtils.formatNumber(number, locale)
        
        assertEquals("1,234.56", result)
    }
    
    @Test
    fun `formatNumber formats number correctly for German locale`() {
        val number = 1234.56
        val locale = Locale.GERMANY
        
        val result = LocaleUtils.formatNumber(number, locale)
        
        // German locale uses period as thousands separator and comma as decimal
        assertEquals("1.234,56", result)
    }
    
    @Test
    fun `isRtlLocale returns true for Arabic`() {
        val locale = Locale("ar")
        
        val result = LocaleUtils.isRtlLocale(locale)
        
        assertTrue(result)
    }
    
    @Test
    fun `isRtlLocale returns true for Hebrew`() {
        val locale = Locale("he")
        
        val result = LocaleUtils.isRtlLocale(locale)
        
        assertTrue(result)
    }
    
    @Test
    fun `isRtlLocale returns false for English`() {
        val locale = Locale.ENGLISH
        
        val result = LocaleUtils.isRtlLocale(locale)
        
        assertFalse(result)
    }
    
    @Test
    fun `isRtlLocale returns false for German`() {
        val locale = Locale.GERMAN
        
        val result = LocaleUtils.isRtlLocale(locale)
        
        assertFalse(result)
    }
    
    @Test
    fun `getLayoutDirection returns RTL for Arabic`() {
        val locale = Locale("ar")
        
        val result = LocaleUtils.getLayoutDirection(locale)
        
        assertEquals(android.util.LayoutDirection.RTL, result)
    }
    
    @Test
    fun `getLayoutDirection returns LTR for English`() {
        val locale = Locale.ENGLISH
        
        val result = LocaleUtils.getLayoutDirection(locale)
        
        assertEquals(android.util.LayoutDirection.LTR, result)
    }
    
    @Test
    fun `getSupportedLocales returns expected locales`() {
        val result = LocaleUtils.getSupportedLocales()
        
        assertEquals(5, result.size)
        assertTrue(result.contains(Locale.ENGLISH))
        assertTrue(result.contains(Locale("es")))
        assertTrue(result.contains(Locale.FRENCH))
        assertTrue(result.contains(Locale.GERMAN))
        assertTrue(result.contains(Locale("ar")))
    }
    
    @Test
    fun `parseLocale returns correct locale for language codes`() {
        assertEquals(Locale.ENGLISH, LocaleUtils.parseLocale("en"))
        assertEquals(Locale("es"), LocaleUtils.parseLocale("es"))
        assertEquals(Locale.FRENCH, LocaleUtils.parseLocale("fr"))
        assertEquals(Locale.GERMAN, LocaleUtils.parseLocale("de"))
        assertEquals(Locale("ar"), LocaleUtils.parseLocale("ar"))
    }
    
    @Test
    fun `parseLocale returns English for unknown language code`() {
        val result = LocaleUtils.parseLocale("unknown")
        
        assertEquals(Locale.ENGLISH, result)
    }
    
    @Test
    fun `getLanguageCode returns correct language codes`() {
        assertEquals("en", LocaleUtils.getLanguageCode(Locale.ENGLISH))
        assertEquals("es", LocaleUtils.getLanguageCode(Locale("es")))
        assertEquals("fr", LocaleUtils.getLanguageCode(Locale.FRENCH))
        assertEquals("de", LocaleUtils.getLanguageCode(Locale.GERMAN))
        assertEquals("ar", LocaleUtils.getLanguageCode(Locale("ar")))
    }
    
    @Test
    fun `formatPercentage formats percentage correctly for US locale`() {
        val value = 25.5
        val locale = Locale.US
        
        val result = LocaleUtils.formatPercentage(value, locale)
        
        assertEquals("25.5%", result)
    }
    
    @Test
    fun `formatPercentage formats percentage correctly for German locale`() {
        val value = 25.5
        val locale = Locale.GERMANY
        
        val result = LocaleUtils.formatPercentage(value, locale)
        
        // German locale uses comma as decimal separator
        assertTrue(result.contains("25,5") && result.contains("%"))
    }
    
    @Test
    fun `getCommonCurrencies returns list with USD`() {
        val result = LocaleUtils.getCommonCurrencies(Locale.US)
        
        assertTrue(result.isNotEmpty())
        assertTrue(result.any { it.currencyCode == "USD" })
    }
    
    @Test
    fun `getCommonCurrencies returns list with EUR for German locale`() {
        val result = LocaleUtils.getCommonCurrencies(Locale.GERMANY)
        
        assertTrue(result.isNotEmpty())
        assertTrue(result.any { it.currencyCode == "EUR" })
    }
    
    @Test
    fun `getCurrencyDisplayName returns display name in locale`() {
        val currency = Currency.getInstance("USD")
        val locale = Locale.US
        
        val result = LocaleUtils.getCurrencyDisplayName(currency, locale)
        
        assertEquals("US Dollar", result)
    }
    
    @Test
    fun `getCurrencySymbol returns symbol for locale`() {
        val currency = Currency.getInstance("USD")
        val locale = Locale.US
        
        val result = LocaleUtils.getCurrencySymbol(currency, locale)
        
        assertEquals("$", result)
    }
}