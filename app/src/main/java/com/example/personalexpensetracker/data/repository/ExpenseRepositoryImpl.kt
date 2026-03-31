package com.example.personalexpensetracker.data.repository

import com.example.personalexpensetracker.data.database.dao.ExpenseDao
import com.example.personalexpensetracker.data.models.Expense
import kotlinx.coroutines.flow.Flow

class ExpenseRepositoryImpl(private val expenseDao: ExpenseDao) : ExpenseRepository {
    override suspend fun addExpense(expense: Expense): Long {
        return expenseDao.insertExpense(expense)
    }

    override suspend fun insertExpenses(expenses: List<Expense>) {
        expenseDao.insertExpenses(expenses)
    }

    override suspend fun updateExpense(expense: Expense) {
        expenseDao.updateExpense(expense)
    }

    override suspend fun deleteExpense(expense: Expense) {
        expenseDao.deleteExpense(expense)
    }

    override suspend fun deleteExpenseById(expenseId: Long) {
        expenseDao.deleteExpenseById(expenseId)
    }

    override suspend fun getExpenseById(expenseId: Long): Expense? {
        return expenseDao.getExpenseById(expenseId)
    }

    override fun getAllExpensesFlow(): Flow<List<Expense>> {
        return expenseDao.getAllExpensesFlow()
    }

    override suspend fun getAllExpenses(): List<Expense> {
        return expenseDao.getAllExpenses()
    }

    override fun getExpensesByCategoryFlow(categoryId: Long): Flow<List<Expense>> {
        return expenseDao.getExpensesByCategoryFlow(categoryId)
    }

    override suspend fun getExpensesByCategory(categoryId: Long): List<Expense> {
        return expenseDao.getExpensesByCategory(categoryId)
    }

    override suspend fun getExpensesByDateRange(startDate: String, endDate: String): List<Expense> {
        return expenseDao.getExpensesByDateRange(startDate, endDate)
    }

    override fun getExpensesByDateRangeFlow(startDate: String, endDate: String): Flow<List<Expense>> {
        return expenseDao.getExpensesByDateRangeFlow(startDate, endDate)
    }

    override suspend fun getTotalSpending(): Double {
        return expenseDao.getTotalSpending() ?: 0.0
    }

    override suspend fun getTotalSpendingByCategory(categoryId: Long): Double {
        return expenseDao.getTotalSpendingByCategory(categoryId) ?: 0.0
    }

    override suspend fun getTotalSpendingByDateRange(startDate: String, endDate: String): Double {
        return expenseDao.getTotalSpendingByDateRange(startDate, endDate) ?: 0.0
    }

    override suspend fun getExpenseCount(): Int {
        return expenseDao.getExpenseCount()
    }

    override fun searchExpensesByDescription(query: String): Flow<List<Expense>> {
        return expenseDao.searchExpensesByDescription(query)
    }

    override suspend fun deleteAllExpenses() {
        expenseDao.deleteAllExpenses()
    }
}
