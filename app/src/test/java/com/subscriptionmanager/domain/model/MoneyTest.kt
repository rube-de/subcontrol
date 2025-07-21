package com.subscriptionmanager.domain.model

import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import java.math.BigDecimal
import java.util.Currency

class MoneyTest {

    private val usd = Currency.getInstance("USD")
    private val eur = Currency.getInstance("EUR")

    @Test
    fun `constructor with double creates correct Money`() {
        val money = Money(10.99, usd)
        assertEquals(BigDecimal("10.99"), money.amount)
        assertEquals(usd, money.currency)
    }

    @Test
    fun `constructor with string creates correct Money`() {
        val money = Money("15.50", usd)
        assertEquals(BigDecimal("15.50"), money.amount)
        assertEquals(usd, money.currency)
    }

    @Test
    fun `toDouble returns correct value`() {
        val money = Money(25.75, usd)
        assertEquals(25.75, money.toDouble(), 0.01)
    }

    @Test
    fun `plus operation works with same currency`() {
        val money1 = Money(10.50, usd)
        val money2 = Money(5.25, usd)
        val result = money1 + money2
        
        assertEquals(Money(15.75, usd), result)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `plus operation throws exception with different currencies`() {
        val money1 = Money(10.50, usd)
        val money2 = Money(5.25, eur)
        
        money1 + money2
    }

    @Test
    fun `minus operation works with same currency`() {
        val money1 = Money(10.50, usd)
        val money2 = Money(5.25, usd)
        val result = money1 - money2
        
        assertEquals(Money(5.25, usd), result)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `minus operation throws exception with different currencies`() {
        val money1 = Money(10.50, usd)
        val money2 = Money(5.25, eur)
        
        money1 - money2
    }

    @Test
    fun `times operation multiplies amount correctly`() {
        val money = Money(10.00, usd)
        val result = money * 2.5
        
        assertEquals(Money(25.00, usd), result)
    }

    @Test
    fun `div operation divides amount correctly`() {
        val money = Money(10.00, usd)
        val result = money / 2.0
        
        assertEquals(Money(5.00, usd), result)
    }

    @Test
    fun `format returns correct string representation`() {
        val money = Money(10.99, usd)
        assertEquals("$10.99", money.format())
    }

    @Test
    fun `zero creates zero amount with correct currency`() {
        val zero = Money.zero(usd)
        assertEquals(BigDecimal.ZERO, zero.amount)
        assertEquals(usd, zero.currency)
    }

    @Test
    fun `usd factory method creates USD money`() {
        val money = Money.usd(15.50)
        assertEquals(Money(15.50, Currency.getInstance("USD")), money)
    }

    @Test
    fun `eur factory method creates EUR money`() {
        val money = Money.eur(20.75)
        assertEquals(Money(20.75, Currency.getInstance("EUR")), money)
    }
}