package com.subscriptionmanager.data.local.database.dao

import androidx.room.*
import com.subscriptionmanager.data.local.database.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for category operations
 */
@Dao
interface CategoryDao {
    
    // Basic CRUD operations
    
    @Query("SELECT * FROM categories ORDER BY name ASC")
    fun getAllCategories(): Flow<List<CategoryEntity>>
    
    @Query("SELECT * FROM categories WHERE id = :id")
    fun getCategoryById(id: String): Flow<CategoryEntity?>
    
    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getCategoryByIdSync(id: String): CategoryEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CategoryEntity>)
    
    @Update
    suspend fun updateCategory(category: CategoryEntity)
    
    @Delete
    suspend fun deleteCategory(category: CategoryEntity)
    
    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteCategoryById(id: String)
    
    @Query("DELETE FROM categories")
    suspend fun deleteAllCategories()
    
    // Additional queries
    
    @Query("SELECT * FROM categories WHERE name LIKE '%' || :searchQuery || '%' ORDER BY name ASC")
    fun searchCategories(searchQuery: String): Flow<List<CategoryEntity>>
    
    @Query("SELECT COUNT(*) FROM categories")
    fun getCategoryCount(): Flow<Int>
    
    @Query("SELECT * FROM categories WHERE name = :name")
    suspend fun getCategoryByName(name: String): CategoryEntity?
    
    @Query("SELECT EXISTS(SELECT 1 FROM categories WHERE id = :id)")
    suspend fun categoryExists(id: String): Boolean
    
    @Query("SELECT EXISTS(SELECT 1 FROM categories WHERE name = :name)")
    suspend fun categoryNameExists(name: String): Boolean
}