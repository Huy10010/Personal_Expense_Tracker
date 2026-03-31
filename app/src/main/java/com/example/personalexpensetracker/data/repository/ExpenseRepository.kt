package com.example.personalexpensetracker.data.repository

import com.example.personalexpensetracker.data.models.Expense
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    /**
     * Insert a new expense
     */
    suspend fun addExpense(expense: Expense): Long

    /**
     * Insert multiple expenses at once
     */
    suspend fun insertExpenses(expenses: List<Expense>)

    /**
     * Update an existing expense
     */
    suspend fun updateExpense(expense: Expense)

    /**
     * Delete an expense
     */
    suspend fun deleteExpense(expense: Expense)

    /**
     * Delete expense by ID
     */
    suspend fun deleteExpenseById(expenseId: Long)

    /**
     * Get a single expense by ID
     */
    suspend fun getExpenseById(expenseId: Long): Expense?

    /**
     * Get all expenses as a reactive Flow
     */
    fun getAllExpensesFlow(): Flow<List<Expense>>

    /**
     * Get all expenses (one-time query)
     */
    suspend fun getAllExpenses(): List<Expense>

    /**
     * Get expenses filtered by category
     */
    fun getExpensesByCategoryFlow(categoryId: Long): Flow<List<Expense>>

    /**
     * Get expenses filtered by category (one-time query)
     */
    suspend fun getExpensesByCategory(categoryId: Long): List<Expense>

    /**
     * Get expenses within a date range
     */
    suspend fun getExpensesByDateRange(startDate: String, endDate: String): List<Expense>

    /**
     * Get expenses within a date range as Flow
     */
    fun getExpensesByDateRangeFlow(startDate: String, endDate: String): Flow<List<Expense>>

    /**
     * Get total spending across all expenses
     */
    suspend fun getTotalSpending(): Double

    /**
     * Get total spending for a category
     */
    suspend fun getTotalSpendingByCategory(categoryId: Long): Double

    /**
     * Get total spending for a date range
     */
    suspend fun getTotalSpendingByDateRange(startDate: String, endDate: String): Double

    /**
     * Get expense count
     */
    suspend fun getExpenseCount(): Int

    /**
     * Search expenses by description
     */
    fun searchExpensesByDescription(query: String): Flow<List<Expense>>

    /**
     * Delete all expenses
     */
    suspend fun deleteAllExpenses()
}
