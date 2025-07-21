package com.subscriptionmanager.data.mapper

import com.subscriptionmanager.data.local.database.entity.CategoryEntity
import com.subscriptionmanager.domain.model.Category

/**
 * Mapper functions to convert between CategoryEntity and Category domain model
 */

/**
 * Converts CategoryEntity to Category domain model
 * @param entity The database entity to convert
 * @return Category domain model
 * @throws IllegalArgumentException if entity data is invalid
 */
fun CategoryEntity.toDomainModel(): Category {
    return try {
        Category(
            id = id,
            name = name,
            colorHex = colorHex,
            icon = icon
        )
    } catch (e: Exception) {
        throw IllegalArgumentException("Invalid category entity data: ${e.message}", e)
    }
}

/**
 * Converts Category domain model to CategoryEntity
 * @param category The domain model to convert
 * @return CategoryEntity for database storage
 */
fun Category.toEntity(): CategoryEntity {
    return CategoryEntity(
        id = id,
        name = name,
        colorHex = colorHex,
        icon = icon
    )
}

/**
 * Converts a list of CategoryEntity to a list of Category domain models
 * @param entities The list of database entities to convert
 * @return List of Category domain models
 * @throws IllegalArgumentException if any entity data is invalid
 */
fun List<CategoryEntity>.toDomainModels(): List<Category> {
    return map { entity ->
        entity.toDomainModel()
    }
}

/**
 * Converts a list of Category domain models to a list of CategoryEntity
 * @param categories The list of domain models to convert
 * @return List of CategoryEntity for database storage
 */
fun List<Category>.toEntities(): List<CategoryEntity> {
    return map { it.toEntity() }
}

/**
 * Safely converts CategoryEntity to Category domain model with null safety
 * @param entity The database entity to convert (nullable)
 * @return Category domain model or null if input is null or invalid
 */
fun CategoryEntity?.toDomainModelSafe(): Category? {
    return if (this != null) {
        try {
            toDomainModel()
        } catch (e: IllegalArgumentException) {
            null // Return null for invalid data instead of throwing
        }
    } else {
        null
    }
}

/**
 * Creates a map of category IDs to Category objects from a list of entities
 * @param entities The list of category entities
 * @return Map of category ID to Category domain model
 */
fun List<CategoryEntity>.toDomainModelMap(): Map<String, Category> {
    return associate { entity ->
        entity.id to entity.toDomainModel()
    }
}