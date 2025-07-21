package com.subscriptionmanager.testutil

import com.subscriptionmanager.data.local.database.entity.CategoryEntity
import com.subscriptionmanager.data.local.database.entity.SubscriptionEntity
import com.subscriptionmanager.domain.model.BillingCycle
import com.subscriptionmanager.domain.model.Category
import com.subscriptionmanager.domain.model.Money
import com.subscriptionmanager.domain.model.Subscription
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Currency
import java.util.UUID

/**
 * Test data builders for creating test instances of domain models and entities
 * Following the Builder pattern for flexible test data creation
 */

/**
 * Builder for creating test Subscription instances
 */
class SubscriptionBuilder {
    private var id: String = UUID.randomUUID().toString()
    private var name: String = "Test Subscription"
    private var description: String? = "Test Description"
    private var cost: Money = Money.usd(9.99)
    private var billingCycle: BillingCycle = BillingCycle.MONTHLY
    private var nextRenewalDate: LocalDate = LocalDate.now().plusDays(30)
    private var category: Category = CategoryBuilder().build()
    private var isActive: Boolean = true
    private var isTrialPeriod: Boolean = false
    private var trialEndDate: LocalDate? = null
    private var createdAt: LocalDateTime = LocalDateTime.now()
    private var updatedAt: LocalDateTime = LocalDateTime.now()

    fun id(id: String) = apply { this.id = id }
    fun name(name: String) = apply { this.name = name }
    fun description(description: String?) = apply { this.description = description }
    fun cost(cost: Money) = apply { this.cost = cost }
    fun cost(amount: Double, currency: Currency = Currency.getInstance("USD")) = apply { 
        this.cost = Money(amount, currency) 
    }
    fun billingCycle(billingCycle: BillingCycle) = apply { this.billingCycle = billingCycle }
    fun nextRenewalDate(nextRenewalDate: LocalDate) = apply { this.nextRenewalDate = nextRenewalDate }
    fun category(category: Category) = apply { this.category = category }
    fun isActive(isActive: Boolean) = apply { this.isActive = isActive }
    fun isTrialPeriod(isTrialPeriod: Boolean) = apply { this.isTrialPeriod = isTrialPeriod }
    fun trialEndDate(trialEndDate: LocalDate?) = apply { this.trialEndDate = trialEndDate }
    fun createdAt(createdAt: LocalDateTime) = apply { this.createdAt = createdAt }
    fun updatedAt(updatedAt: LocalDateTime) = apply { this.updatedAt = updatedAt }

    fun build(): Subscription = Subscription(
        id = id,
        name = name,
        description = description,
        cost = cost,
        billingCycle = billingCycle,
        nextRenewalDate = nextRenewalDate,
        category = category,
        isActive = isActive,
        isTrialPeriod = isTrialPeriod,
        trialEndDate = trialEndDate,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

/**
 * Builder for creating test Category instances
 */
class CategoryBuilder {
    private var id: String = UUID.randomUUID().toString()
    private var name: String = "Test Category"
    private var colorHex: String = "#FF0000"
    private var icon: String = "test_icon"

    fun id(id: String) = apply { this.id = id }
    fun name(name: String) = apply { this.name = name }
    fun colorHex(colorHex: String) = apply { this.colorHex = colorHex }
    fun icon(icon: String) = apply { this.icon = icon }

    fun build(): Category = Category(
        id = id,
        name = name,
        colorHex = colorHex,
        icon = icon
    )
}

/**
 * Builder for creating test Money instances
 */
class MoneyBuilder {
    private var amount: BigDecimal = BigDecimal("9.99")
    private var currency: Currency = Currency.getInstance("USD")

    fun amount(amount: BigDecimal) = apply { this.amount = amount }
    fun amount(amount: Double) = apply { this.amount = BigDecimal.valueOf(amount) }
    fun amount(amount: String) = apply { this.amount = BigDecimal(amount) }
    fun currency(currency: Currency) = apply { this.currency = currency }
    fun currency(currencyCode: String) = apply { this.currency = Currency.getInstance(currencyCode) }

    fun build(): Money = Money(amount, currency)
}

/**
 * Builder for creating test SubscriptionEntity instances
 */
class SubscriptionEntityBuilder {
    private var id: String = UUID.randomUUID().toString()
    private var name: String = "Test Subscription"
    private var description: String? = "Test Description"
    private var costAmount: String = "9.99"
    private var costCurrency: String = "USD"
    private var billingCycle: String = "MONTHLY"
    private var nextRenewalDate: LocalDate = LocalDate.now().plusDays(30)
    private var categoryId: String = "test-category"
    private var isActive: Boolean = true
    private var isTrialPeriod: Boolean = false
    private var trialEndDate: LocalDate? = null
    private var createdAt: LocalDateTime = LocalDateTime.now()
    private var updatedAt: LocalDateTime = LocalDateTime.now()

    fun id(id: String) = apply { this.id = id }
    fun name(name: String) = apply { this.name = name }
    fun description(description: String?) = apply { this.description = description }
    fun costAmount(costAmount: String) = apply { this.costAmount = costAmount }
    fun costAmount(costAmount: Double) = apply { this.costAmount = costAmount.toString() }
    fun costCurrency(costCurrency: String) = apply { this.costCurrency = costCurrency }
    fun billingCycle(billingCycle: String) = apply { this.billingCycle = billingCycle }
    fun billingCycle(billingCycle: BillingCycle) = apply { this.billingCycle = billingCycle.name }
    fun nextRenewalDate(nextRenewalDate: LocalDate) = apply { this.nextRenewalDate = nextRenewalDate }
    fun categoryId(categoryId: String) = apply { this.categoryId = categoryId }
    fun isActive(isActive: Boolean) = apply { this.isActive = isActive }
    fun isTrialPeriod(isTrialPeriod: Boolean) = apply { this.isTrialPeriod = isTrialPeriod }
    fun trialEndDate(trialEndDate: LocalDate?) = apply { this.trialEndDate = trialEndDate }
    fun createdAt(createdAt: LocalDateTime) = apply { this.createdAt = createdAt }
    fun updatedAt(updatedAt: LocalDateTime) = apply { this.updatedAt = updatedAt }

    fun build(): SubscriptionEntity = SubscriptionEntity(
        id = id,
        name = name,
        description = description,
        costAmount = costAmount,
        costCurrency = costCurrency,
        billingCycle = billingCycle,
        nextRenewalDate = nextRenewalDate,
        categoryId = categoryId,
        isActive = isActive,
        isTrialPeriod = isTrialPeriod,
        trialEndDate = trialEndDate,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

/**
 * Builder for creating test CategoryEntity instances
 */
class CategoryEntityBuilder {
    private var id: String = UUID.randomUUID().toString()
    private var name: String = "Test Category"
    private var colorHex: String = "#FF0000"
    private var icon: String = "test_icon"

    fun id(id: String) = apply { this.id = id }
    fun name(name: String) = apply { this.name = name }
    fun colorHex(colorHex: String) = apply { this.colorHex = colorHex }
    fun icon(icon: String) = apply { this.icon = icon }

    fun build(): CategoryEntity = CategoryEntity(
        id = id,
        name = name,
        colorHex = colorHex,
        icon = icon
    )
}

/**
 * Extension functions for easier test data creation
 */

// Subscription builder extensions
fun aSubscription() = SubscriptionBuilder()
fun aCategory() = CategoryBuilder()
fun aMoney() = MoneyBuilder()
fun aSubscriptionEntity() = SubscriptionEntityBuilder()
fun aCategoryEntity() = CategoryEntityBuilder()

// Quick creation functions
fun createTestSubscription(
    name: String = "Test Subscription",
    cost: Double = 9.99,
    billingCycle: BillingCycle = BillingCycle.MONTHLY,
    category: Category = CategoryBuilder().build(),
    isActive: Boolean = true
): Subscription {
    return SubscriptionBuilder()
        .name(name)
        .cost(cost)
        .billingCycle(billingCycle)
        .category(category)
        .isActive(isActive)
        .build()
}

fun createTestCategory(
    name: String = "Test Category",
    colorHex: String = "#FF0000",
    icon: String = "test_icon"
): Category {
    return CategoryBuilder()
        .name(name)
        .colorHex(colorHex)
        .icon(icon)
        .build()
}

fun createTestMoney(
    amount: Double = 9.99,
    currency: Currency = Currency.getInstance("USD")
): Money {
    return MoneyBuilder()
        .amount(amount)
        .currency(currency)
        .build()
}

// List creation helpers
fun createTestSubscriptions(count: Int): List<Subscription> {
    return (1..count).map { index ->
        SubscriptionBuilder()
            .name("Test Subscription $index")
            .cost(9.99 + index)
            .build()
    }
}

fun createTestCategories(count: Int): List<Category> {
    return (1..count).map { index ->
        CategoryBuilder()
            .name("Test Category $index")
            .colorHex("#FF000$index")
            .build()
    }
}

// Scenario-specific builders
fun createExpensiveSubscription(): Subscription {
    return SubscriptionBuilder()
        .name("Expensive Service")
        .cost(99.99)
        .billingCycle(BillingCycle.MONTHLY)
        .build()
}

fun createCheapSubscription(): Subscription {
    return SubscriptionBuilder()
        .name("Cheap Service")
        .cost(1.99)
        .billingCycle(BillingCycle.MONTHLY)
        .build()
}

fun createYearlySubscription(): Subscription {
    return SubscriptionBuilder()
        .name("Yearly Service")
        .cost(120.00)
        .billingCycle(BillingCycle.YEARLY)
        .build()
}

fun createTrialSubscription(): Subscription {
    return SubscriptionBuilder()
        .name("Trial Service")
        .cost(9.99)
        .isTrialPeriod(true)
        .trialEndDate(LocalDate.now().plusDays(7))
        .build()
}

fun createInactiveSubscription(): Subscription {
    return SubscriptionBuilder()
        .name("Inactive Service")
        .cost(15.99)
        .isActive(false)
        .nextRenewalDate(LocalDate.now().minusDays(5))
        .build()
}