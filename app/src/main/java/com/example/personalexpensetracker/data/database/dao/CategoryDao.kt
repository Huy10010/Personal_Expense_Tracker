package com.example.personalexpensetracker.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.personalexpensetracker.data.models.Category
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    /**
     * Insert a single category
     */
    @Insert
    suspend fun insertCategory(category: Category): Long

    /**
     * Insert multiple categories
     */
    @Insert
    suspend fun insertCategories(categories: List<Category>)

    /**
     * Update a category
     */
    @Update
    suspend fun updateCategory(category: Category)

    /**
     * Delete a category
     */
    @Delete
    suspend fun deleteCategory(category: Category)

    /**
     * Delete category by ID
     */
    @Query("DELETE FROM categories WHERE id = :categoryId")
    suspend fun deleteCategoryById(categoryId: Long)

    /**
     * Get category by ID
     */
    @Query("SELECT * FROM categories WHERE id = :categoryId")
    suspend fun getCategoryById(categoryId: Long): Category?

    /**
     * Get all categories as Flow for reactive updates
     */
    @Query("SELECT * FROM categories ORDER BY 'order' ASC, name ASC")
    fun getAllCategoriesFlow(): Flow<List<Category>>

    /**
     * Get all categories (one-time query)
     */
    @Query("SELECT * FROM categories ORDER BY 'order' ASC, name ASC")
    suspend fun getAllCategories(): List<Category>

    /**
     * Get predefined categories
     */
    @Query("SELECT * FROM categories WHERE isDefault = 1 ORDER BY 'order' ASC")
    suspend fun getPredefinedCategories(): List<Category>

    /**
     * Get predefined categories as Flow
     */
    @Query("SELECT * FROM categories WHERE isDefault = 1 ORDER BY 'order' ASC")
    fun getPredefinedCategoriesFlow(): Flow<List<Category>>

    /**
     * Get custom categories (user-created)
     */
    @Query("SELECT * FROM categories WHERE isDefault = 0 ORDER BY name ASC")
    suspend fun getCustomCategories(): List<Category>

    /**
     * Get custom categories as Flow
     */
    @Query("SELECT * FROM categories WHERE isDefault = 0 ORDER BY name ASC")
    fun getCustomCategoriesFlow(): Flow<List<Category>>

    /**
     * Get category by name
     */
    @Query("SELECT * FROM categories WHERE name = :name LIMIT 1")
    suspend fun getCategoryByName(name: String): Category?

    /**
     * Get category count
     */
    @Query("SELECT COUNT(*) FROM categories")
    suspend fun getCategoryCount(): Int

    /**
     * Check if category exists by name
     */
    @Query("SELECT EXISTS(SELECT 1 FROM categories WHERE name = :name)")
    suspend fun categoryExists(name: String): Boolean

    /**
     * Delete all categories (use with caution)
     */
    @Query("DELETE FROM categories")
    suspend fun deleteAllCategories()

    /**
     * Search categories by name
     */
    @Query("""
        SELECT * FROM categories 
        WHERE name LIKE '%' || :query || '%' 
        ORDER BY 'order' ASC, name ASC
    """)
    fun searchCategories(query: String): Flow<List<Category>>

    /**
     * Update category order for reordering
     */
    @Query("UPDATE categories SET 'order' = :newOrder WHERE id = :categoryId")
    suspend fun updateCategoryOrder(categoryId: Long, newOrder: Int)
}
