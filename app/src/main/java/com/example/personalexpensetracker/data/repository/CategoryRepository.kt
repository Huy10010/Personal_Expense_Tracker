package com.example.personalexpensetracker.data.repository

import com.example.personalexpensetracker.data.models.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    /**
     * Add a new category
     */
    suspend fun addCategory(category: Category): Long

    /**
     * Update an existing category
     */
    suspend fun updateCategory(category: Category)

    /**
     * Delete a category
     */
    suspend fun deleteCategory(category: Category)

    /**
     * Delete category by ID
     */
    suspend fun deleteCategoryById(categoryId: Long)

    /**
     * Get a single category by ID
     */
    suspend fun getCategoryById(categoryId: Long): Category?

    /**
     * Get all categories as a reactive Flow
     */
    fun getAllCategoriesFlow(): Flow<List<Category>>

    /**
     * Get all categories (one-time query)
     */
    suspend fun getAllCategories(): List<Category>

    /**
     * Get only predefined categories
     */
    suspend fun getPredefinedCategories(): List<Category>

    /**
     * Get only predefined categories as Flow
     */
    fun getPredefinedCategoriesFlow(): Flow<List<Category>>

    /**
     * Get only custom (user-created) categories
     */
    suspend fun getCustomCategories(): List<Category>

    /**
     * Get only custom categories as Flow
     */
    fun getCustomCategoriesFlow(): Flow<List<Category>>

    /**
     * Get category by name
     */
    suspend fun getCategoryByName(name: String): Category?

    /**
     * Check if category exists by name
     */
    suspend fun categoryExists(name: String): Boolean

    /**
     * Get total category count
     */
    suspend fun getCategoryCount(): Int

    /**
     * Delete all categories
     */
    suspend fun deleteAllCategories()

    /**
     * Search categories by name
     */
    fun searchCategories(query: String): Flow<List<Category>>

    /**
     * Update category order for reordering
     */
    suspend fun updateCategoryOrder(categoryId: Long, newOrder: Int)

    /**
     * Initialize predefined categories if they don't exist
     */
    suspend fun initializePredefinedCategories()
}
