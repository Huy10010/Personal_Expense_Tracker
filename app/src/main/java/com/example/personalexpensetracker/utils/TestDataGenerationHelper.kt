package com.example.personalexpensetracker.utils

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.example.personalexpensetracker.data.models.ExpenseTestDataGenerator
import com.example.personalexpensetracker.data.repository.CategoryRepository
import com.example.personalexpensetracker.data.repository.ExpenseRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDateTime

/**
 * Helper class to generate test data for development and testing purposes
 * This should only be used in debug builds or development mode
 */
object TestDataGenerationHelper {
    
    private const val TAG = "TestDataGenerator"
    
    /**
     * Generate and insert 40 days of test expense data
     * This creates realistic expenses across multiple categories
     */
    fun generateAndInsertTestData(
        expenseRepository: ExpenseRepository,
        categoryRepository: CategoryRepository,
        context: Context,
        scope: CoroutineScope = CoroutineScope(Dispatchers.Main)
    ) {
        scope.launch(Dispatchers.IO) {
            try {
                Log.d(TAG, "Starting to generate test data for 40 days...")
                
                // First, get all available categories from database
                val categories = categoryRepository.getAllCategories()
                Log.d(TAG, "Found ${categories.size} categories: ${categories.map { it.name }}")
                
                if (categories.isEmpty()) {
                    Log.e(TAG, "No categories found in database!")
                    scope.launch(Dispatchers.Main) {
                        Toast.makeText(
                            context,
                            "Error: No categories found. Please check database initialization.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    return@launch
                }
                
                // Generate 40 days of expenses (average 2-3 per day)
                val testExpenses = ExpenseTestDataGenerator.generateExpensesForPastDays(
                    categories = categories,
                    days = 40,
                    expensesPerDay = 2
                )
                
                Log.d(TAG, "Generated ${testExpenses.size} test expenses")
                
                // Insert all expenses
                expenseRepository.insertExpenses(testExpenses)
                
                Log.d(TAG, "Successfully inserted ${testExpenses.size} test expenses")
                
                // Show success message on main thread
                scope.launch(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        "✓ Generated ${testExpenses.size} test expenses for 40 days",
                        Toast.LENGTH_LONG
                    ).show()
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "Error generating test data", e)
                scope.launch(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        "Error generating test data: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
    
    /**
     * Generate test data for a specific date range
     */
    fun generateAndInsertTestDataForDateRange(
        expenseRepository: ExpenseRepository,
        categoryRepository: CategoryRepository,
        context: Context,
        startDate: LocalDateTime,
        endDate: LocalDateTime,
        scope: CoroutineScope = CoroutineScope(Dispatchers.Main)
    ) {
        scope.launch(Dispatchers.IO) {
            try {
                Log.d(TAG, "Starting to generate test data from $startDate to $endDate")
                
                val categories = categoryRepository.getAllCategories()
                if (categories.isEmpty()) {
                    throw IllegalArgumentException("No categories found in database")
                }
                
                val testExpenses = ExpenseTestDataGenerator.generateExpensesForDateRange(
                    categories = categories,
                    startDate = startDate,
                    endDate = endDate,
                    expensesPerDay = 2
                )
                
                Log.d(TAG, "Generated ${testExpenses.size} test expenses")
                
                expenseRepository.insertExpenses(testExpenses)
                
                Log.d(TAG, "Successfully inserted ${testExpenses.size} test expenses")
                
                scope.launch(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        "✓ Generated ${testExpenses.size} test expenses",
                        Toast.LENGTH_LONG
                    ).show()
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "Error generating test data", e)
                scope.launch(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        "Error: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
    
    /**
     * Generate test data for a specific category
     */
    fun generateAndInsertExpensesByCategory(
        expenseRepository: ExpenseRepository,
        context: Context,
        category: com.example.personalexpensetracker.data.models.Category,
        count: Int = 20,
        scope: CoroutineScope = CoroutineScope(Dispatchers.Main)
    ) {
        scope.launch(Dispatchers.IO) {
            try {
                Log.d(TAG, "Generating $count test expenses for ${category.name}")
                
                val testExpenses = ExpenseTestDataGenerator.generateExpensesByCategory(
                    category = category,
                    count = count,
                    daysAgo = 40
                )
                
                expenseRepository.insertExpenses(testExpenses)
                
                Log.d(TAG, "Successfully inserted ${testExpenses.size} test expenses for ${category.name}")
                
                scope.launch(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        "✓ Generated $count expenses for ${category.name}",
                        Toast.LENGTH_LONG
                    ).show()
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "Error generating test data", e)
                scope.launch(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        "Error: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}
