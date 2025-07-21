package com.subscriptionmanager.data.mapper

import com.subscriptionmanager.data.local.database.entity.CategoryEntity
import com.subscriptionmanager.domain.model.Category
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CategoryMapperTest {

    private val testCategoryEntity = CategoryEntity(
        id = "entertainment",
        name = "Entertainment",
        colorHex = "#E91E63",
        icon = "play_circle"
    )

    private val testCategory = Category(
        id = "entertainment",
        name = "Entertainment",
        colorHex = "#E91E63",
        icon = "play_circle"
    )

    @Test
    fun `toDomainModel converts entity to domain model correctly`() {
        val result = testCategoryEntity.toDomainModel()

        assertEquals(testCategory.id, result.id)
        assertEquals(testCategory.name, result.name)
        assertEquals(testCategory.colorHex, result.colorHex)
        assertEquals(testCategory.icon, result.icon)
    }

    @Test
    fun `toEntity converts domain model to entity correctly`() {
        val result = testCategory.toEntity()

        assertEquals(testCategoryEntity.id, result.id)
        assertEquals(testCategoryEntity.name, result.name)
        assertEquals(testCategoryEntity.colorHex, result.colorHex)
        assertEquals(testCategoryEntity.icon, result.icon)
    }

    @Test
    fun `toDomainModels converts list of entities correctly`() {
        val entities = listOf(
            testCategoryEntity,
            testCategoryEntity.copy(id = "productivity", name = "Productivity")
        )

        val result = entities.toDomainModels()

        assertEquals(2, result.size)
        assertEquals("entertainment", result[0].id)
        assertEquals("Entertainment", result[0].name)
        assertEquals("productivity", result[1].id)
        assertEquals("Productivity", result[1].name)
    }

    @Test
    fun `toEntities converts list of domain models correctly`() {
        val categories = listOf(
            testCategory,
            testCategory.copy(id = "productivity", name = "Productivity")
        )

        val result = categories.toEntities()

        assertEquals(2, result.size)
        assertEquals("entertainment", result[0].id)
        assertEquals("Entertainment", result[0].name)
        assertEquals("productivity", result[1].id)
        assertEquals("Productivity", result[1].name)
    }

    @Test
    fun `toDomainModelSafe returns null for null entity`() {
        val result = null.toDomainModelSafe()
        assertNull(result)
    }

    @Test
    fun `toDomainModelSafe returns domain model for valid entity`() {
        val result = testCategoryEntity.toDomainModelSafe()
        assertEquals(testCategory.id, result?.id)
        assertEquals(testCategory.name, result?.name)
    }

    @Test
    fun `toDomainModelMap creates correct map from entities`() {
        val entities = listOf(
            testCategoryEntity,
            testCategoryEntity.copy(id = "productivity", name = "Productivity")
        )

        val result = entities.toDomainModelMap()

        assertEquals(2, result.size)
        assertEquals("Entertainment", result["entertainment"]?.name)
        assertEquals("Productivity", result["productivity"]?.name)
    }

    @Test
    fun `toDomainModelMap handles empty list`() {
        val entities = emptyList<CategoryEntity>()
        val result = entities.toDomainModelMap()
        assertEquals(0, result.size)
    }
}