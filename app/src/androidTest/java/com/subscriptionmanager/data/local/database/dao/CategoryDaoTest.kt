package com.subscriptionmanager.data.local.database.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.subscriptionmanager.data.local.database.AppDatabase
import com.subscriptionmanager.data.local.database.entity.CategoryEntity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CategoryDaoTest {
    
    private lateinit var database: AppDatabase
    private lateinit var categoryDao: CategoryDao
    
    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        
        categoryDao = database.categoryDao()
    }
    
    @After
    fun teardown() {
        database.close()
    }
    
    @Test
    fun insertAndGetCategory() = runTest {
        // Given
        val category = createTestCategory()
        
        // When
        categoryDao.insertCategory(category)
        
        // Then
        categoryDao.getCategoryById(category.id).test {
            val result = awaitItem()
            assertNotNull(result)
            assertEquals(category.id, result!!.id)
            assertEquals(category.name, result.name)
            assertEquals(category.colorHex, result.colorHex)
            assertEquals(category.icon, result.icon)
        }
    }
    
    @Test
    fun updateCategory() = runTest {
        // Given
        val category = createTestCategory()
        categoryDao.insertCategory(category)
        
        // When
        val updatedCategory = category.copy(
            name = "Updated Entertainment",
            colorHex = "#FF0000"
        )
        categoryDao.updateCategory(updatedCategory)
        
        // Then
        categoryDao.getCategoryById(category.id).test {
            val result = awaitItem()
            assertNotNull(result)
            assertEquals("Updated Entertainment", result!!.name)
            assertEquals("#FF0000", result.colorHex)
        }
    }
    
    @Test
    fun deleteCategory() = runTest {
        // Given
        val category = createTestCategory()
        categoryDao.insertCategory(category)
        
        // When
        categoryDao.deleteCategoryById(category.id)
        
        // Then
        categoryDao.getCategoryById(category.id).test {
            val result = awaitItem()
            assertNull(result)
        }
    }
    
    @Test
    fun getAllCategories() = runTest {
        // Given
        val categories = listOf(
            createTestCategory(id = "1", name = "Entertainment"),
            createTestCategory(id = "2", name = "Productivity"),
            createTestCategory(id = "3", name = "Health")
        )
        categoryDao.insertCategories(categories)
        
        // When & Then
        categoryDao.getAllCategories().test {
            val result = awaitItem()
            assertEquals(3, result.size)
            // Should be ordered by name ASC
            assertEquals("Entertainment", result[0].name)
            assertEquals("Health", result[1].name)
            assertEquals("Productivity", result[2].name)
        }
    }
    
    @Test
    fun searchCategories() = runTest {
        // Given
        val categories = listOf(
            createTestCategory(id = "1", name = "Entertainment"),
            createTestCategory(id = "2", name = "Productivity"),
            createTestCategory(id = "3", name = "Health & Fitness")
        )
        categoryDao.insertCategories(categories)
        
        // When & Then
        categoryDao.searchCategories("ent").test {
            val result = awaitItem()
            assertEquals(1, result.size)
            assertEquals("Entertainment", result.first().name)
        }
    }
    
    @Test
    fun getCategoryCount() = runTest {
        // Given
        val categories = listOf(
            createTestCategory(id = "1", name = "Entertainment"),
            createTestCategory(id = "2", name = "Productivity")
        )
        categoryDao.insertCategories(categories)
        
        // When & Then
        categoryDao.getCategoryCount().test {
            val result = awaitItem()
            assertEquals(2, result)
        }
    }
    
    @Test
    fun getCategoryByName() = runTest {
        // Given
        val category = createTestCategory(name = "Entertainment")
        categoryDao.insertCategory(category)
        
        // When
        val result = categoryDao.getCategoryByName("Entertainment")
        
        // Then
        assertNotNull(result)
        assertEquals("Entertainment", result!!.name)
        assertEquals(category.id, result.id)
    }
    
    @Test
    fun getCategoryByNameNotFound() = runTest {
        // When
        val result = categoryDao.getCategoryByName("NonExistent")
        
        // Then
        assertNull(result)
    }
    
    @Test
    fun categoryExists() = runTest {
        // Given
        val category = createTestCategory()
        categoryDao.insertCategory(category)
        
        // When & Then
        assertTrue(categoryDao.categoryExists(category.id))
        assertFalse(categoryDao.categoryExists("non-existent-id"))
    }
    
    @Test
    fun categoryNameExists() = runTest {
        // Given
        val category = createTestCategory(name = "Entertainment")
        categoryDao.insertCategory(category)
        
        // When & Then
        assertTrue(categoryDao.categoryNameExists("Entertainment"))
        assertFalse(categoryDao.categoryNameExists("NonExistent"))
    }
    
    @Test
    fun insertCategoriesWithConflict() = runTest {
        // Given
        val originalCategory = createTestCategory(id = "1", name = "Entertainment")
        categoryDao.insertCategory(originalCategory)
        
        // When - Insert category with same ID but different data
        val conflictingCategory = createTestCategory(id = "1", name = "Updated Entertainment")
        categoryDao.insertCategory(conflictingCategory)
        
        // Then - Should replace due to OnConflictStrategy.REPLACE
        categoryDao.getCategoryById("1").test {
            val result = awaitItem()
            assertNotNull(result)
            assertEquals("Updated Entertainment", result!!.name)
        }
    }
    
    private fun createTestCategory(
        id: String = "test-id",
        name: String = "Test Category",
        colorHex: String = "#E91E63",
        icon: String = "category"
    ): CategoryEntity {
        return CategoryEntity(
            id = id,
            name = name,
            colorHex = colorHex,
            icon = icon
        )
    }
}