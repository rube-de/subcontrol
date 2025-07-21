package com.subscriptionmanager.data.repository

import com.subscriptionmanager.data.local.database.dao.CategoryDao
import com.subscriptionmanager.data.mapper.toDomainModel
import com.subscriptionmanager.data.mapper.toDomainModels
import com.subscriptionmanager.data.mapper.toDomainModelSafe
import com.subscriptionmanager.data.mapper.toEntities
import com.subscriptionmanager.data.mapper.toEntity
import com.subscriptionmanager.domain.model.Category
import com.subscriptionmanager.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of CategoryRepository using Room database
 */
@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao
) : CategoryRepository {

    // Basic CRUD operations

    override fun getAllCategories(): Flow<List<Category>> {
        return categoryDao.getAllCategories().map { entities ->
            entities.toDomainModels()
        }
    }

    override fun getCategoryById(id: String): Flow<Category?> {
        return categoryDao.getCategoryById(id).map { entity ->
            entity.toDomainModelSafe()
        }
    }

    override suspend fun getCategoryByIdSync(id: String): Category? {
        val entity = categoryDao.getCategoryByIdSync(id)
        return entity?.toDomainModel()
    }

    override suspend fun insertCategory(category: Category) {
        categoryDao.insertCategory(category.toEntity())
    }

    override suspend fun insertCategories(categories: List<Category>) {
        categoryDao.insertCategories(categories.toEntities())
    }

    override suspend fun updateCategory(category: Category) {
        categoryDao.updateCategory(category.toEntity())
    }

    override suspend fun deleteCategory(category: Category) {
        categoryDao.deleteCategory(category.toEntity())
    }

    override suspend fun deleteCategoryById(id: String) {
        categoryDao.deleteCategoryById(id)
    }

    override suspend fun deleteAllCategories() {
        categoryDao.deleteAllCategories()
    }

    // Additional queries

    override fun searchCategories(searchQuery: String): Flow<List<Category>> {
        return categoryDao.searchCategories(searchQuery).map { entities ->
            entities.toDomainModels()
        }
    }

    override fun getCategoryCount(): Flow<Int> {
        return categoryDao.getCategoryCount()
    }

    override suspend fun getCategoryByName(name: String): Category? {
        val entity = categoryDao.getCategoryByName(name)
        return entity?.toDomainModel()
    }

    override suspend fun categoryExists(id: String): Boolean {
        return categoryDao.categoryExists(id)
    }

    override suspend fun categoryNameExists(name: String): Boolean {
        return categoryDao.categoryNameExists(name)
    }

    // Default category management

    override suspend fun initializeDefaultCategories() {
        // Find default categories that don't exist yet
        val missingCategories = Category.DEFAULT_CATEGORIES.filter { defaultCategory ->
            !categoryDao.categoryExists(defaultCategory.id)
        }
        
        // Insert only the missing default categories
        if (missingCategories.isNotEmpty()) {
            categoryDao.insertCategories(missingCategories.toEntities())
        }
    }
}