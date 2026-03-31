package com.example.personalexpensetracker.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.personalexpensetracker.data.models.Expense
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    /**
     * Insert a single expense
     */
    @Insert
    suspend fun insertExpense(expense: Expense): Long

    /**
     * Insert multiple expenses
     */
    @Insert
    suspend fun insertExpenses(expenses: List<Expense>)

    /**
     * Update an expense
     */
    @Update
    suspend fun updateExpense(expense: Expense)

    /**
     * Delete an expense
     */
    @Delete
    suspend fun deleteExpense(expense: Expense)

    /**
     * Delete expense by ID
     */
    @Query("DELETE FROM expenses WHERE id = :expenseId")
    suspend fun deleteExpenseById(expenseId: Long)

    /**
     * Get expense by ID
     */
    @Query("SELECT * FROM expenses WHERE id = :expenseId")
    suspend fun getExpenseById(expenseId: Long): Expense?

    /**
     * Get all expenses as Flow for reactive updates
     */
    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun getAllExpensesFlow(): Flow<List<Expense>>

    /**
     * Get all expenses (one-time query)
     */
    @Query("SELECT * FROM expenses ORDER BY date DESC")
    suspend fun getAllExpenses(): List<Expense>

    /**
     * Get expenses by category
     */
    @Query("SELECT * FROM expenses WHERE categoryId = :categoryId ORDER BY date DESC")
    fun getExpensesByCategoryFlow(categoryId: Long): Flow<List<Expense>>

    /**
     * Get expenses by category (one-time query)
     */
    @Query("SELECT * FROM expenses WHERE categoryId = :categoryId ORDER BY date DESC")
    suspend fun getExpensesByCategory(categoryId: Long): List<Expense>

    /**
     * Get expenses within a date range
     */
    @Query("""
        SELECT * FROM expenses 
        WHERE date >= :startDate AND date <= :endDate 
        ORDER BY date DESC
    """)
    suspend fun getExpensesByDateRange(startDate: String, endDate: String): List<Expense>

    /**
     * Get expenses within a date range as Flow
     */
    @Query("""
        SELECT * FROM expenses 
        WHERE date >= :startDate AND date <= :endDate 
        ORDER BY date DESC
    """)
    fun getExpensesByDateRangeFlow(startDate: String, endDate: String): Flow<List<Expense>>

    /**
     * Get total spending across all expenses
     */
    @Query("SELECT SUM(amount) FROM expenses")
    suspend fun getTotalSpending(): Double?

    /**
     * Get total spending for a category
     */
    @Query("SELECT SUM(amount) FROM expenses WHERE categoryId = :categoryId")
    suspend fun getTotalSpendingByCategory(categoryId: Long): Double?

    /**
     * Get total spending for a date range
     */
    @Query("""
        SELECT SUM(amount) FROM expenses 
        WHERE date >= :startDate AND date <= :endDate
    """)
    suspend fun getTotalSpendingByDateRange(startDate: String, endDate: String): Double?

    /**
     * Get count of all expenses
     */
    @Query("SELECT COUNT(*) FROM expenses")
    suspend fun getExpenseCount(): Int

    /**
     * Delete all expenses (use with caution)
     */
    @Query("DELETE FROM expenses")
    suspend fun deleteAllExpenses()

    /**
     * Search expenses by description (case-insensitive)
     */
    @Query("""
        SELECT * FROM expenses 
        WHERE description LIKE '%' || :query || '%' 
        ORDER BY date DESC
    """)
    fun searchExpensesByDescription(query: String): Flow<List<Expense>>

    /**
     * Get expenses with all data for export (optimization)
     */
    @Query("SELECT * FROM expenses ORDER BY date DESC LIMIT :limit OFFSET :offset")
    suspend fun getExpensesWithPagination(limit: Int, offset: Int): List<Expense>
}
