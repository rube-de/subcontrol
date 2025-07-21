package com.subscriptionmanager.domain.model

import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue

class CategoryTest {

    @Test
    fun `category creation with all parameters works correctly`() {
        val category = Category(
            id = "test-id",
            name = "Test Category",
            colorHex = "#FF0000",
            icon = "test_icon"
        )
        
        assertEquals("test-id", category.id)
        assertEquals("Test Category", category.name)
        assertEquals("#FF0000", category.colorHex)
        assertEquals("test_icon", category.icon)
    }

    @Test
    fun `category creation without id generates UUID`() {
        val category = Category(
            name = "Test Category",
            colorHex = "#0000FF",
            icon = "test_icon"
        )
        
        assertTrue(category.id.isNotEmpty())
        assertTrue(category.id.contains("-")) // UUID format check
    }

    @Test
    fun `default categories are properly defined`() {
        val defaultCategories = Category.DEFAULT_CATEGORIES
        
        assertTrue(defaultCategories.isNotEmpty())
        assertEquals(8, defaultCategories.size)
        
        // Check that all categories have required properties
        defaultCategories.forEach { category ->
            assertTrue(category.id.isNotEmpty())
            assertTrue(category.name.isNotEmpty())
            assertTrue(category.icon.isNotEmpty())
        }
    }

    @Test
    fun `getDefaultCategory returns correct category for valid id`() {
        val category = Category.getDefaultCategory("entertainment")
        
        assertNotNull(category)
        assertEquals("entertainment", category!!.id)
        assertEquals("Entertainment", category.name)
        assertEquals("play_circle", category.icon)
    }

    @Test
    fun `getDefaultCategory returns null for invalid id`() {
        val category = Category.getDefaultCategory("invalid-id")
        assertNull(category)
    }

    @Test
    fun `getOtherCategory returns the other category`() {
        val otherCategory = Category.getOtherCategory()
        
        assertEquals("other", otherCategory.id)
        assertEquals("Other", otherCategory.name)
        assertEquals("category", otherCategory.icon)
    }

    @Test
    fun `all default category ids are unique`() {
        val ids = Category.DEFAULT_CATEGORIES.map { it.id }
        val uniqueIds = ids.toSet()
        
        assertEquals(ids.size, uniqueIds.size)
    }

    @Test
    fun `all default category names are unique`() {
        val names = Category.DEFAULT_CATEGORIES.map { it.name }
        val uniqueNames = names.toSet()
        
        assertEquals(names.size, uniqueNames.size)
    }
}