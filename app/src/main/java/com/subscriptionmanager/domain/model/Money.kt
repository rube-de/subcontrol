package com.subscriptionmanager.domain.model

import kotlinx.serialization.Serializable
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Currency

/**
 * Represents a monetary amount with currency
 */
@Serializable
data class Money(
    @Serializable(with = BigDecimalSerializer::class)
    val amount: BigDecimal,
    @Serializable(with = CurrencySerializer::class)
    val currency: Currency
) {
    constructor(amount: Double, currency: Currency) : this(
        BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP),
        currency
    )

    constructor(amount: String, currency: Currency) : this(
        BigDecimal(amount).setScale(2, RoundingMode.HALF_UP),
        currency
    )

    /**
     * Returns the amount as a double value
     */
    fun toDouble(): Double = amount.toDouble()

    /**
     * Adds another Money amount (must be same currency)
     */
    operator fun plus(other: Money): Money {
        require(currency == other.currency) { "Cannot add different currencies" }
        return Money(amount.add(other.amount).setScale(2, RoundingMode.HALF_UP), currency)
    }

    /**
     * Subtracts another Money amount (must be same currency)
     */
    operator fun minus(other: Money): Money {
        require(currency == other.currency) { "Cannot subtract different currencies" }
        return Money(amount.subtract(other.amount).setScale(2, RoundingMode.HALF_UP), currency)
    }

    /**
     * Multiplies the amount by a factor
     */
    operator fun times(factor: Double): Money {
        return Money(amount.multiply(BigDecimal.valueOf(factor)).setScale(2, RoundingMode.HALF_UP), currency)
    }

    /**
     * Divides the amount by a divisor
     */
    operator fun div(divisor: Double): Money {
        return Money(amount.divide(BigDecimal.valueOf(divisor), 2, RoundingMode.HALF_UP), currency)
    }

    /**
     * Formats the money amount according to the currency's default format
     */
    fun format(): String {
        val symbol = when (currency.currencyCode) {
            "USD" -> "$"
            "EUR" -> "€"
            "GBP" -> "£"
            "JPY" -> "¥"
            "CAD" -> "C$"
            "AUD" -> "A$"
            "CHF" -> "CHF"
            "CNY" -> "¥"
            "INR" -> "₹"
            "KRW" -> "₩"
            else -> currency.symbol
        }
        return "$symbol${amount.setScale(2, RoundingMode.HALF_UP)}"
    }

    companion object {
        /**
         * Creates a zero amount for the given currency
         */
        fun zero(currency: Currency): Money = Money(BigDecimal.ZERO, currency)

        /**
         * Creates Money from USD amount
         */
        fun usd(amount: Double): Money = Money(amount, Currency.getInstance("USD"))

        /**
         * Creates Money from EUR amount
         */
        fun eur(amount: Double): Money = Money(amount, Currency.getInstance("EUR"))
    }
}