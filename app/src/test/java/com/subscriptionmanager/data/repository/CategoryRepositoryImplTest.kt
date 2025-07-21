package com.subscriptionmanager.data.repository

import com.subscriptionmanager.data.local.database.dao.CategoryDao
import com.subscriptionmanager.data.local.database.entity.CategoryEntity
import com.subscriptionmanager.domain.model.Category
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
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(MockitoJUnitRunner::class)
class CategoryRepositoryImplTest {

    @Mock
    private lateinit var categoryDao: CategoryDao

    private lateinit var repository: CategoryRepositoryImpl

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

    @Before
    fun setup() {
        repository = CategoryRepositoryImpl(categoryDao)
    }

    @Test
    fun `getAllCategories returns mapped categories`() = runTest {
        // Given
        whenever(categoryDao.getAllCategories()).thenReturn(flowOf(listOf(testCategoryEntity)))

        // When
        val result = repository.getAllCategories().first()

        // Then
        assertEquals(1, result.size)
        assertEquals(testCategory.id, result[0].id)
        assertEquals(testCategory.name, result[0].name)
        assertEquals(testCategory.colorHex, result[0].colorHex)
        assertEquals(testCategory.icon, result[0].icon)
        verify(categoryDao).getAllCategories()
    }

    @Test
    fun `getAllCategories returns empty list when no categories exist`() = runTest {
        // Given
        whenever(categoryDao.getAllCategories()).thenReturn(flowOf(emptyList()))

        // When
        val result = repository.getAllCategories().first()

        // Then
        assertEquals(0, result.size)
        verify(categoryDao).getAllCategories()
    }

    @Test
    fun `getCategoryById returns category when found`() = runTest {
        // Given
        whenever(categoryDao.getCategoryById("test-category")).thenReturn(flowOf(testCategoryEntity))

        // When
        val result = repository.getCategoryById("test-category").first()

        // Then
        assertEquals(testCategory.id, result?.id)
        assertEquals(testCategory.name, result?.name)
        verify(categoryDao).getCategoryById("test-category")
    }

    @Test
    fun `getCategoryById returns null when not found`() = runTest {
        // Given
        whenever(categoryDao.getCategoryById("non-existent")).thenReturn(flowOf(null))

        // When
        val result = repository.getCategoryById("non-existent").first()

        // Then
        assertNull(result)
        verify(categoryDao).getCategoryById("non-existent")
    }

    @Test
    fun `getCategoryByIdSync returns category when found`() = runTest {
        // Given
        whenever(categoryDao.getCategoryByIdSync("test-category")).thenReturn(testCategoryEntity)

        // When
        val result = repository.getCategoryByIdSync("test-category")

        // Then
        assertEquals(testCategory.id, result?.id)
        assertEquals(testCategory.name, result?.name)
        verify(categoryDao).getCategoryByIdSync("test-category")
    }

    @Test
    fun `getCategoryByIdSync returns null when not found`() = runTest {
        // Given
        whenever(categoryDao.getCategoryByIdSync("non-existent")).thenReturn(null)

        // When
        val result = repository.getCategoryByIdSync("non-existent")

        // Then
        assertNull(result)
        verify(categoryDao).getCategoryByIdSync("non-existent")
    }

    @Test
    fun `insertCategory calls dao with entity`() = runTest {
        // When
        repository.insertCategory(testCategory)

        // Then
        verify(categoryDao).insertCategory(any())
    }

    @Test
    fun `insertCategories calls dao with entities`() = runTest {
        // When
        repository.insertCategories(listOf(testCategory))

        // Then
        verify(categoryDao).insertCategories(any())
    }

    @Test
    fun `updateCategory calls dao with entity`() = runTest {
        // When
        repository.updateCategory(testCategory)

        // Then
        verify(categoryDao).updateCategory(any())
    }

    @Test
    fun `deleteCategory calls dao with entity`() = runTest {
        // When
        repository.deleteCategory(testCategory)

        // Then
        verify(categoryDao).deleteCategory(any())
    }

    @Test
    fun `deleteCategoryById calls dao with id`() = runTest {
        // When
        repository.deleteCategoryById("test-id")

        // Then
        verify(categoryDao).deleteCategoryById("test-id")
    }

    @Test
    fun `deleteAllCategories calls dao`() = runTest {
        // When
        repository.deleteAllCategories()

        // Then
        verify(categoryDao).deleteAllCategories()
    }

    @Test
    fun `searchCategories returns mapped search results`() = runTest {
        // Given
        val searchQuery = "test"
        whenever(categoryDao.searchCategories(searchQuery)).thenReturn(flowOf(listOf(testCategoryEntity)))

        // When
        val result = repository.searchCategories(searchQuery).first()

        // Then
        assertEquals(1, result.size)
        assertEquals(testCategory.id, result[0].id)
        verify(categoryDao).searchCategories(searchQuery)
    }

    @Test
    fun `getCategoryCount returns count from dao`() = runTest {
        // Given
        whenever(categoryDao.getCategoryCount()).thenReturn(flowOf(5))

        // When
        val result = repository.getCategoryCount().first()

        // Then
        assertEquals(5, result)
        verify(categoryDao).getCategoryCount()
    }

    @Test
    fun `getCategoryByName returns category when found`() = runTest {
        // Given
        whenever(categoryDao.getCategoryByName("Test Category")).thenReturn(testCategoryEntity)

        // When
        val result = repository.getCategoryByName("Test Category")

        // Then
        assertEquals(testCategory.id, result?.id)
        assertEquals(testCategory.name, result?.name)
        verify(categoryDao).getCategoryByName("Test Category")
    }

    @Test
    fun `getCategoryByName returns null when not found`() = runTest {
        // Given
        whenever(categoryDao.getCategoryByName("Non-existent")).thenReturn(null)

        // When
        val result = repository.getCategoryByName("Non-existent")

        // Then
        assertNull(result)
        verify(categoryDao).getCategoryByName("Non-existent")
    }

    @Test
    fun `categoryExists returns true when category exists`() = runTest {
        // Given
        whenever(categoryDao.categoryExists("test-category")).thenReturn(true)

        // When
        val result = repository.categoryExists("test-category")

        // Then
        assertTrue(result)
        verify(categoryDao).categoryExists("test-category")
    }

    @Test
    fun `categoryExists returns false when category does not exist`() = runTest {
        // Given
        whenever(categoryDao.categoryExists("non-existent")).thenReturn(false)

        // When
        val result = repository.categoryExists("non-existent")

        // Then
        assertFalse(result)
        verify(categoryDao).categoryExists("non-existent")
    }

    @Test
    fun `categoryNameExists returns true when category name exists`() = runTest {
        // Given
        whenever(categoryDao.categoryNameExists("Test Category")).thenReturn(true)

        // When
        val result = repository.categoryNameExists("Test Category")

        // Then
        assertTrue(result)
        verify(categoryDao).categoryNameExists("Test Category")
    }

    @Test
    fun `categoryNameExists returns false when category name does not exist`() = runTest {
        // Given
        whenever(categoryDao.categoryNameExists("Non-existent")).thenReturn(false)

        // When
        val result = repository.categoryNameExists("Non-existent")

        // Then
        assertFalse(result)
        verify(categoryDao).categoryNameExists("Non-existent")
    }

    @Test
    fun `initializeDefaultCategories inserts default categories when none exist`() = runTest {
        // Given
        Category.DEFAULT_CATEGORIES.forEach { category ->
            whenever(categoryDao.categoryExists(category.id)).thenReturn(false)
        }

        // When
        repository.initializeDefaultCategories()

        // Then
        verify(categoryDao).insertCategories(any())
    }

    @Test
    fun `initializeDefaultCategories does not insert when default categories already exist`() = runTest {
        // Given
        Category.DEFAULT_CATEGORIES.forEach { category ->
            whenever(categoryDao.categoryExists(category.id)).thenReturn(true)
        }

        // When
        repository.initializeDefaultCategories()

        // Then
        verify(categoryDao, org.mockito.kotlin.never()).insertCategories(any())
    }

    @Test
    fun `initializeDefaultCategories inserts when some default categories exist but not all`() = runTest {
        // Given
        whenever(categoryDao.categoryExists("entertainment")).thenReturn(true)
        whenever(categoryDao.categoryExists("productivity")).thenReturn(false)
        Category.DEFAULT_CATEGORIES.drop(2).forEach { category ->
            whenever(categoryDao.categoryExists(category.id)).thenReturn(false)
        }

        // When
        repository.initializeDefaultCategories()

        // Then
        verify(categoryDao).insertCategories(any())
    }
}