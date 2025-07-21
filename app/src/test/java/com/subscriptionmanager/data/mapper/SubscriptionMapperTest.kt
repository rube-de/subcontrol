package com.subscriptionmanager.data.mapper

import com.subscriptionmanager.data.local.database.entity.SubscriptionEntity
import com.subscriptionmanager.domain.model.BillingCycle
import com.subscriptionmanager.domain.model.Category
import com.subscriptionmanager.domain.model.Money
import com.subscriptionmanager.domain.model.Subscription
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Currency
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertFailsWith

class SubscriptionMapperTest {

    private val testCategory = Category(
        id = "entertainment",
        name = "Entertainment",
        colorHex = "#E91E63",
        icon = "play_circle"
    )

    private val testSubscriptionEntity = SubscriptionEntity(
        id = "test-id",
        name = "Netflix",
        description = "Streaming service",
        costAmount = "15.99",
        costCurrency = "USD",
        billingCycle = "MONTHLY",
        nextRenewalDate = LocalDate.of(2024, 12, 15),
        categoryId = "entertainment",
        isActive = true,
        isTrialPeriod = false,
        trialEndDate = null,
        createdAt = LocalDateTime.of(2024, 1, 1, 10, 0),
        updatedAt = LocalDateTime.of(2024, 1, 1, 10, 0)
    )

    private val testSubscription = Subscription(
        id = "test-id",
        name = "Netflix",
        description = "Streaming service",
        cost = Money(BigDecimal("15.99"), Currency.getInstance("USD")),
        billingCycle = BillingCycle.MONTHLY,
        nextRenewalDate = LocalDate.of(2024, 12, 15),
        category = testCategory,
        isActive = true,
        isTrialPeriod = false,
        trialEndDate = null,
        createdAt = LocalDateTime.of(2024, 1, 1, 10, 0),
        updatedAt = LocalDateTime.of(2024, 1, 1, 10, 0)
    )

    @Test
    fun `toDomainModel converts entity to domain model correctly`() {
        val result = testSubscriptionEntity.toDomainModel(testCategory)

        assertEquals(testSubscription.id, result.id)
        assertEquals(testSubscription.name, result.name)
        assertEquals(testSubscription.description, result.description)
        assertEquals(testSubscription.cost.amount, result.cost.amount)
        assertEquals(testSubscription.cost.currency, result.cost.currency)
        assertEquals(testSubscription.billingCycle, result.billingCycle)
        assertEquals(testSubscription.nextRenewalDate, result.nextRenewalDate)
        assertEquals(testSubscription.category, result.category)
        assertEquals(testSubscription.isActive, result.isActive)
        assertEquals(testSubscription.isTrialPeriod, result.isTrialPeriod)
        assertEquals(testSubscription.trialEndDate, result.trialEndDate)
        assertEquals(testSubscription.createdAt, result.createdAt)
        assertEquals(testSubscription.updatedAt, result.updatedAt)
    }

    @Test
    fun `toEntity converts domain model to entity correctly`() {
        val result = testSubscription.toEntity()

        assertEquals(testSubscriptionEntity.id, result.id)
        assertEquals(testSubscriptionEntity.name, result.name)
        assertEquals(testSubscriptionEntity.description, result.description)
        assertEquals(testSubscriptionEntity.costAmount, result.costAmount)
        assertEquals(testSubscriptionEntity.costCurrency, result.costCurrency)
        assertEquals(testSubscriptionEntity.billingCycle, result.billingCycle)
        assertEquals(testSubscriptionEntity.nextRenewalDate, result.nextRenewalDate)
        assertEquals(testSubscriptionEntity.categoryId, result.categoryId)
        assertEquals(testSubscriptionEntity.isActive, result.isActive)
        assertEquals(testSubscriptionEntity.isTrialPeriod, result.isTrialPeriod)
        assertEquals(testSubscriptionEntity.trialEndDate, result.trialEndDate)
        assertEquals(testSubscriptionEntity.createdAt, result.createdAt)
        assertEquals(testSubscriptionEntity.updatedAt, result.updatedAt)
    }

    @Test
    fun `toDomainModel throws exception for invalid currency`() {
        val invalidEntity = testSubscriptionEntity.copy(costCurrency = "INVALID")

        assertFailsWith<IllegalArgumentException> {
            invalidEntity.toDomainModel(testCategory)
        }
    }

    @Test
    fun `toDomainModel throws exception for invalid billing cycle`() {
        val invalidEntity = testSubscriptionEntity.copy(billingCycle = "INVALID")

        assertFailsWith<IllegalArgumentException> {
            invalidEntity.toDomainModel(testCategory)
        }
    }

    @Test
    fun `toDomainModel throws exception for invalid cost amount`() {
        val invalidEntity = testSubscriptionEntity.copy(costAmount = "invalid-number")

        assertFailsWith<IllegalArgumentException> {
            invalidEntity.toDomainModel(testCategory)
        }
    }

    @Test
    fun `toDomainModels converts list of entities correctly`() {
        val entities = listOf(testSubscriptionEntity, testSubscriptionEntity.copy(id = "test-id-2"))
        val categoryMap = mapOf("entertainment" to testCategory)

        val result = entities.toDomainModels(categoryMap)

        assertEquals(2, result.size)
        assertEquals("test-id", result[0].id)
        assertEquals("test-id-2", result[1].id)
    }

    @Test
    fun `toDomainModels throws exception when category not found`() {
        val entities = listOf(testSubscriptionEntity)
        val categoryMap = emptyMap<String, Category>()

        assertFailsWith<IllegalArgumentException> {
            entities.toDomainModels(categoryMap)
        }
    }

    @Test
    fun `toEntities converts list of domain models correctly`() {
        val subscriptions = listOf(testSubscription, testSubscription.copy(id = "test-id-2"))

        val result = subscriptions.toEntities()

        assertEquals(2, result.size)
        assertEquals("test-id", result[0].id)
        assertEquals("test-id-2", result[1].id)
    }

    @Test
    fun `toDomainModelSafe returns null for null entity`() {
        val result = null.toDomainModelSafe(testCategory)
        assertNull(result)
    }

    @Test
    fun `toDomainModelSafe returns null for null category`() {
        val result = testSubscriptionEntity.toDomainModelSafe(null)
        assertNull(result)
    }

    @Test
    fun `toDomainModelSafe returns null for invalid entity data`() {
        val invalidEntity = testSubscriptionEntity.copy(costCurrency = "INVALID")
        val result = invalidEntity.toDomainModelSafe(testCategory)
        assertNull(result)
    }

    @Test
    fun `toDomainModelSafe returns domain model for valid data`() {
        val result = testSubscriptionEntity.toDomainModelSafe(testCategory)
        assertEquals(testSubscription.id, result?.id)
    }
}