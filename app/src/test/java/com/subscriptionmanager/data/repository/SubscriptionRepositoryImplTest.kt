package com.subscriptionmanager.data.repository

import com.subscriptionmanager.data.local.database.dao.CategoryDao
import com.subscriptionmanager.data.local.database.dao.CategoryCostResult
import com.subscriptionmanager.data.local.database.dao.SubscriptionDao
import com.subscriptionmanager.data.local.database.entity.CategoryEntity
import com.subscriptionmanager.data.local.database.entity.SubscriptionEntity
import com.subscriptionmanager.domain.model.BillingCycle
import com.subscriptionmanager.domain.model.Category
import com.subscriptionmanager.domain.model.Money
import com.subscriptionmanager.domain.model.Subscription
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.mockito.kotlin.any
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Currency
import kotlin.test.assertEquals
import kotlin.test.assertNull

@RunWith(MockitoJUnitRunner::class)
class SubscriptionRepositoryImplTest {

    @Mock
    private lateinit var subscriptionDao: SubscriptionDao

    @Mock
    private lateinit var categoryDao: CategoryDao

    private lateinit var repository: SubscriptionRepositoryImpl

    private val testCategory = Category(
        id = "test-category",
        name = "Test Category",
        colorHex = "#FF0000",
        icon = "test_icon"
    )

    private val testCategoryEntity = CategoryEntity(
        id = "test-category",
        name = "Test Category",
        colorHex = "#FF0000",
        icon = "test_icon"
    )

    private val testSubscription = Subscription(
        id = "test-subscription",
        name = "Test Subscription",
        description = "Test Description",
        cost = Money.usd(9.99),
        billingCycle = BillingCycle.MONTHLY,
        nextRenewalDate = LocalDate.now().plusDays(30),
        category = testCategory,
        isActive = true,
        isTrialPeriod = false,
        trialEndDate = null,
        createdAt = LocalDateTime.now(),
        updatedAt = LocalDateTime.now()
    )

    private val testSubscriptionEntity = SubscriptionEntity(
        id = "test-subscription",
        name = "Test Subscription",
        description = "Test Description",
        costAmount = "9.99",
        costCurrency = "USD",
        billingCycle = "MONTHLY",
        nextRenewalDate = LocalDate.now().plusDays(30),
        categoryId = "test-category",
        isActive = true,
        isTrialPeriod = false,
        trialEndDate = null,
        createdAt = LocalDateTime.now(),
        updatedAt = LocalDateTime.now()
    )

    @Before
    fun setup() {
        repository = SubscriptionRepositoryImpl(subscriptionDao, categoryDao)
    }

    @Test
    fun `getAllSubscriptions returns mapped subscriptions with categories`() = runTest {
        // Given
        whenever(subscriptionDao.getAllSubscriptions()).thenReturn(flowOf(listOf(testSubscriptionEntity)))
        whenever(categoryDao.getAllCategories()).thenReturn(flowOf(listOf(testCategoryEntity)))

        // When
        val result = repository.getAllSubscriptions().first()

        // Then
        assertEquals(1, result.size)
        assertEquals(testSubscription.id, result[0].id)
        assertEquals(testSubscription.name, result[0].name)
        assertEquals(testSubscription.category.id, result[0].category.id)
    }

    @Test
    fun `getSubscriptionById returns subscription when found`() = runTest {
        // Given
        whenever(subscriptionDao.getSubscriptionById("test-subscription")).thenReturn(flowOf(testSubscriptionEntity))
        whenever(categoryDao.getAllCategories()).thenReturn(flowOf(listOf(testCategoryEntity)))

        // When
        val result = repository.getSubscriptionById("test-subscription").first()

        // Then
        assertEquals(testSubscription.id, result?.id)
        assertEquals(testSubscription.name, result?.name)
    }

    @Test
    fun `getSubscriptionById returns null when not found`() = runTest {
        // Given
        whenever(subscriptionDao.getSubscriptionById("non-existent")).thenReturn(flowOf(null))
        whenever(categoryDao.getAllCategories()).thenReturn(flowOf(listOf(testCategoryEntity)))

        // When
        val result = repository.getSubscriptionById("non-existent").first()

        // Then
        assertNull(result)
    }

    @Test
    fun `getSubscriptionByIdSync returns subscription when found`() = runTest {
        // Given
        whenever(subscriptionDao.getSubscriptionByIdSync("test-subscription")).thenReturn(testSubscriptionEntity)
        whenever(categoryDao.getCategoryByIdSync("test-category")).thenReturn(testCategoryEntity)

        // When
        val result = repository.getSubscriptionByIdSync("test-subscription")

        // Then
        assertEquals(testSubscription.id, result?.id)
        assertEquals(testSubscription.name, result?.name)
    }

    @Test
    fun `getSubscriptionByIdSync returns null when subscription not found`() = runTest {
        // Given
        whenever(subscriptionDao.getSubscriptionByIdSync("non-existent")).thenReturn(null)

        // When
        val result = repository.getSubscriptionByIdSync("non-existent")

        // Then
        assertNull(result)
    }

    @Test
    fun `getSubscriptionByIdSync returns null when category not found`() = runTest {
        // Given
        whenever(subscriptionDao.getSubscriptionByIdSync("test-subscription")).thenReturn(testSubscriptionEntity)
        whenever(categoryDao.getCategoryByIdSync("test-category")).thenReturn(null)

        // When
        val result = repository.getSubscriptionByIdSync("test-subscription")

        // Then
        assertNull(result)
    }

    @Test
    fun `insertSubscription calls dao with entity`() = runTest {
        // When
        repository.insertSubscription(testSubscription)

        // Then
        verify(subscriptionDao).insertSubscription(any())
    }

    @Test
    fun `insertSubscriptions calls dao with entities`() = runTest {
        // When
        repository.insertSubscriptions(listOf(testSubscription))

        // Then
        verify(subscriptionDao).insertSubscriptions(any())
    }

    @Test
    fun `updateSubscription calls dao with entity`() = runTest {
        // When
        repository.updateSubscription(testSubscription)

        // Then
        verify(subscriptionDao).updateSubscription(any())
    }

    @Test
    fun `deleteSubscription calls dao with entity`() = runTest {
        // When
        repository.deleteSubscription(testSubscription)

        // Then
        verify(subscriptionDao).deleteSubscription(any())
    }

    @Test
    fun `deleteSubscriptionById calls dao with id`() = runTest {
        // When
        repository.deleteSubscriptionById("test-id")

        // Then
        verify(subscriptionDao).deleteSubscriptionById("test-id")
    }

    @Test
    fun `deleteAllSubscriptions calls dao`() = runTest {
        // When
        repository.deleteAllSubscriptions()

        // Then
        verify(subscriptionDao).deleteAllSubscriptions()
    }

    @Test
    fun `getActiveSubscriptions returns mapped active subscriptions`() = runTest {
        // Given
        whenever(subscriptionDao.getActiveSubscriptions()).thenReturn(flowOf(listOf(testSubscriptionEntity)))
        whenever(categoryDao.getAllCategories()).thenReturn(flowOf(listOf(testCategoryEntity)))

        // When
        val result = repository.getActiveSubscriptions().first()

        // Then
        assertEquals(1, result.size)
        assertEquals(testSubscription.id, result[0].id)
        verify(subscriptionDao).getActiveSubscriptions()
    }

    @Test
    fun `getInactiveSubscriptions returns mapped inactive subscriptions`() = runTest {
        // Given
        whenever(subscriptionDao.getInactiveSubscriptions()).thenReturn(flowOf(listOf(testSubscriptionEntity)))
        whenever(categoryDao.getAllCategories()).thenReturn(flowOf(listOf(testCategoryEntity)))

        // When
        val result = repository.getInactiveSubscriptions().first()

        // Then
        assertEquals(1, result.size)
        verify(subscriptionDao).getInactiveSubscriptions()
    }

    @Test
    fun `getSubscriptionsByCategory returns mapped subscriptions for category`() = runTest {
        // Given
        whenever(subscriptionDao.getSubscriptionsByCategory("test-category")).thenReturn(flowOf(listOf(testSubscriptionEntity)))
        whenever(categoryDao.getAllCategories()).thenReturn(flowOf(listOf(testCategoryEntity)))

        // When
        val result = repository.getSubscriptionsByCategory("test-category").first()

        // Then
        assertEquals(1, result.size)
        verify(subscriptionDao).getSubscriptionsByCategory("test-category")
    }

    @Test
    fun `getTrialSubscriptions returns mapped trial subscriptions`() = runTest {
        // Given
        whenever(subscriptionDao.getTrialSubscriptions()).thenReturn(flowOf(listOf(testSubscriptionEntity)))
        whenever(categoryDao.getAllCategories()).thenReturn(flowOf(listOf(testCategoryEntity)))

        // When
        val result = repository.getTrialSubscriptions().first()

        // Then
        assertEquals(1, result.size)
        verify(subscriptionDao).getTrialSubscriptions()
    }

    @Test
    fun `getUpcomingRenewals returns mapped upcoming renewals`() = runTest {
        // Given
        val withinDays = 7
        whenever(subscriptionDao.getUpcomingRenewals(any(), any())).thenReturn(flowOf(listOf(testSubscriptionEntity)))
        whenever(categoryDao.getAllCategories()).thenReturn(flowOf(listOf(testCategoryEntity)))

        // When
        val result = repository.getUpcomingRenewals(withinDays).first()

        // Then
        assertEquals(1, result.size)
        verify(subscriptionDao).getUpcomingRenewals(any(), any())
    }

    @Test
    fun `getTrialsEndingSoon returns mapped trials ending soon`() = runTest {
        // Given
        val withinDays = 3
        whenever(subscriptionDao.getTrialsEndingSoon(any(), any())).thenReturn(flowOf(listOf(testSubscriptionEntity)))
        whenever(categoryDao.getAllCategories()).thenReturn(flowOf(listOf(testCategoryEntity)))

        // When
        val result = repository.getTrialsEndingSoon(withinDays).first()

        // Then
        assertEquals(1, result.size)
        verify(subscriptionDao).getTrialsEndingSoon(any(), any())
    }

    @Test
    fun `searchSubscriptions returns mapped search results`() = runTest {
        // Given
        val searchQuery = "test"
        whenever(subscriptionDao.searchSubscriptions(searchQuery)).thenReturn(flowOf(listOf(testSubscriptionEntity)))
        whenever(categoryDao.getAllCategories()).thenReturn(flowOf(listOf(testCategoryEntity)))

        // When
        val result = repository.searchSubscriptions(searchQuery).first()

        // Then
        assertEquals(1, result.size)
        verify(subscriptionDao).searchSubscriptions(searchQuery)
    }

    @Test
    fun `getSubscriptionsSorted returns mapped sorted subscriptions`() = runTest {
        // Given
        val sortBy = "name"
        whenever(subscriptionDao.getSubscriptionsSorted(sortBy)).thenReturn(flowOf(listOf(testSubscriptionEntity)))
        whenever(categoryDao.getAllCategories()).thenReturn(flowOf(listOf(testCategoryEntity)))

        // When
        val result = repository.getSubscriptionsSorted(sortBy).first()

        // Then
        assertEquals(1, result.size)
        verify(subscriptionDao).getSubscriptionsSorted(sortBy)
    }

    @Test
    fun `getActiveSubscriptionCount returns count from dao`() = runTest {
        // Given
        whenever(subscriptionDao.getActiveSubscriptionCount()).thenReturn(flowOf(5))

        // When
        val result = repository.getActiveSubscriptionCount().first()

        // Then
        assertEquals(5, result)
        verify(subscriptionDao).getActiveSubscriptionCount()
    }

    @Test
    fun `getTrialSubscriptionCount returns count from dao`() = runTest {
        // Given
        whenever(subscriptionDao.getTrialSubscriptionCount()).thenReturn(flowOf(2))

        // When
        val result = repository.getTrialSubscriptionCount().first()

        // Then
        assertEquals(2, result)
        verify(subscriptionDao).getTrialSubscriptionCount()
    }

    @Test
    fun `getTotalMonthlyCost returns cost from dao`() = runTest {
        // Given
        val currency = Currency.getInstance("USD")
        whenever(subscriptionDao.getTotalMonthlyCostByCurrency("USD")).thenReturn(flowOf(99.99))

        // When
        val result = repository.getTotalMonthlyCost(currency).first()

        // Then
        assertEquals(99.99, result)
        verify(subscriptionDao).getTotalMonthlyCostByCurrency("USD")
    }

    @Test
    fun `getTotalMonthlyCost returns zero when dao returns null`() = runTest {
        // Given
        val currency = Currency.getInstance("USD")
        whenever(subscriptionDao.getTotalMonthlyCostByCurrency("USD")).thenReturn(flowOf(null))

        // When
        val result = repository.getTotalMonthlyCost(currency).first()

        // Then
        assertEquals(0.0, result)
    }

    @Test
    fun `getTotalYearlyCost returns cost from dao`() = runTest {
        // Given
        val currency = Currency.getInstance("USD")
        whenever(subscriptionDao.getTotalYearlyCostByCurrency("USD")).thenReturn(flowOf(1199.88))

        // When
        val result = repository.getTotalYearlyCost(currency).first()

        // Then
        assertEquals(1199.88, result)
        verify(subscriptionDao).getTotalYearlyCostByCurrency("USD")
    }

    @Test
    fun `getTotalYearlyCost returns zero when dao returns null`() = runTest {
        // Given
        val currency = Currency.getInstance("USD")
        whenever(subscriptionDao.getTotalYearlyCostByCurrency("USD")).thenReturn(flowOf(null))

        // When
        val result = repository.getTotalYearlyCost(currency).first()

        // Then
        assertEquals(0.0, result)
    }

    @Test
    fun `getMonthlyCostByCategory returns mapped cost by category`() = runTest {
        // Given
        val currency = Currency.getInstance("USD")
        val costResults = listOf(
            CategoryCostResult("category1", 29.99),
            CategoryCostResult("category2", 19.99)
        )
        whenever(subscriptionDao.getMonthlyCostByCategory("USD")).thenReturn(flowOf(costResults))

        // When
        val result = repository.getMonthlyCostByCategory(currency).first()

        // Then
        assertEquals(2, result.size)
        assertEquals(29.99, result["category1"])
        assertEquals(19.99, result["category2"])
        verify(subscriptionDao).getMonthlyCostByCategory("USD")
    }

    @Test
    fun `updateSubscriptionActiveStatus calls dao with parameters`() = runTest {
        // When
        repository.updateSubscriptionActiveStatus("test-id", false)

        // Then
        verify(subscriptionDao).updateSubscriptionActiveStatus(org.mockito.kotlin.eq("test-id"), org.mockito.kotlin.eq(false), any())
    }

    @Test
    fun `updateSubscriptionRenewalDate calls dao with parameters`() = runTest {
        // Given
        val newDate = LocalDate.now().plusDays(30)

        // When
        repository.updateSubscriptionRenewalDate("test-id", newDate)

        // Then
        verify(subscriptionDao).updateSubscriptionRenewalDate(org.mockito.kotlin.eq("test-id"), org.mockito.kotlin.eq(newDate), any())
    }

    @Test
    fun `endTrialPeriod calls dao with id`() = runTest {
        // When
        repository.endTrialPeriod("test-id")

        // Then
        verify(subscriptionDao).endTrialPeriod(org.mockito.kotlin.eq("test-id"), any())
    }
}