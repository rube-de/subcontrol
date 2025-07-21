package com.subscriptionmanager.domain.repository

import com.subscriptionmanager.domain.model.Category
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for category data operations
 */
interface CategoryRepository {
    
    // Basic CRUD operations
    fun getAllCategories(): Flow<List<Category>>
    fun getCategoryById(id: String): Flow<Category?>
    suspend fun getCategoryByIdSync(id: String): Category?
    suspend fun insertCategory(category: Category)
    suspend fun insertCategories(categories: List<Category>)
    suspend fun updateCategory(category: Category)
    suspend fun deleteCategory(category: Category)
    suspend fun deleteCategoryById(id: String)
    suspend fun deleteAllCategories()
    
    // Additional queries
    fun searchCategories(searchQuery: String): Flow<List<Category>>
    fun getCategoryCount(): Flow<Int>
    suspend fun getCategoryByName(name: String): Category?
    suspend fun categoryExists(id: String): Boolean
    suspend fun categoryNameExists(name: String): Boolean
    
    // Default category management
    suspend fun initializeDefaultCategories()
}