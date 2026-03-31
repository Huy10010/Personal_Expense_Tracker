package com.example.personalexpensetracker.data.repository

import com.example.personalexpensetracker.data.database.dao.CategoryDao
import com.example.personalexpensetracker.data.models.Category
import com.example.personalexpensetracker.data.models.CategoryDefaults
import kotlinx.coroutines.flow.Flow

class CategoryRepositoryImpl(private val categoryDao: CategoryDao) : CategoryRepository {
    override suspend fun addCategory(category: Category): Long {
        return categoryDao.insertCategory(category)
    }

    override suspend fun updateCategory(category: Category) {
        categoryDao.updateCategory(category)
    }

    override suspend fun deleteCategory(category: Category) {
        categoryDao.deleteCategory(category)
    }

    override suspend fun deleteCategoryById(categoryId: Long) {
        categoryDao.deleteCategoryById(categoryId)
    }

    override suspend fun getCategoryById(categoryId: Long): Category? {
        return categoryDao.getCategoryById(categoryId)
    }

    override fun getAllCategoriesFlow(): Flow<List<Category>> {
        return categoryDao.getAllCategoriesFlow()
    }

    override suspend fun getAllCategories(): List<Category> {
        return categoryDao.getAllCategories()
    }

    override suspend fun getPredefinedCategories(): List<Category> {
        return categoryDao.getPredefinedCategories()
    }

    override fun getPredefinedCategoriesFlow(): Flow<List<Category>> {
        return categoryDao.getPredefinedCategoriesFlow()
    }

    override suspend fun getCustomCategories(): List<Category> {
        return categoryDao.getCustomCategories()
    }

    override fun getCustomCategoriesFlow(): Flow<List<Category>> {
        return categoryDao.getCustomCategoriesFlow()
    }

    override suspend fun getCategoryByName(name: String): Category? {
        return categoryDao.getCategoryByName(name)
    }

    override suspend fun categoryExists(name: String): Boolean {
        return categoryDao.categoryExists(name)
    }

    override suspend fun getCategoryCount(): Int {
        return categoryDao.getCategoryCount()
    }

    override suspend fun deleteAllCategories() {
        categoryDao.deleteAllCategories()
    }

    override fun searchCategories(query: String): Flow<List<Category>> {
        return categoryDao.searchCategories(query)
    }

    override suspend fun updateCategoryOrder(categoryId: Long, newOrder: Int) {
        categoryDao.updateCategoryOrder(categoryId, newOrder)
    }

    override suspend fun initializePredefinedCategories() {
        // Check if we already have predefined categories
        val existingCount = categoryDao.getCategoryCount()
        if (existingCount == 0) {
            // Insert predefined categories
            categoryDao.insertCategories(CategoryDefaults.PREDEFINED_CATEGORIES)
        }
    }
}
