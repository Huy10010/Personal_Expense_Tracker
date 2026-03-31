package com.example.personalexpensetracker.presentation.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.personalexpensetracker.data.models.Category
import com.example.personalexpensetracker.data.models.CategorySpendingInfo
import com.example.personalexpensetracker.data.models.CategoryUtils
import com.example.personalexpensetracker.data.models.Expense
import com.example.personalexpensetracker.data.repository.CategoryRepository
import com.example.personalexpensetracker.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter

enum class SummaryPeriod {
    DAILY, WEEKLY, MONTHLY, YEARLY, ALL
}

data class DailySpending(
    val date: LocalDate,
    val amount: Double
)

data class SummaryUiState(
    val expenses: List<Expense> = emptyList(),
    val categories: Map<Long, Category> = emptyMap(),
    val categoryBreakdown: List<CategorySpendingInfo> = emptyList(),
    val totalSpent: Double = 0.0,
    val selectedPeriod: SummaryPeriod = SummaryPeriod.MONTHLY,
    val dailySpending: List<DailySpending> = emptyList(),
    val highestSpendingDay: DailySpending? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class SummaryViewModel(
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {
    private val _uiState = MutableLiveData<SummaryUiState>(SummaryUiState())
    val uiState: LiveData<SummaryUiState> = _uiState
    
    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                expenseRepository.getAllExpensesFlow()
                    .combine(categoryRepository.getAllCategoriesFlow()) { expenses, categories ->
                        val categoryMap = categories.associateBy { it.id }
                        val breakdown = CategoryUtils.getCategoryBreakdown(expenses, categoryMap)
                        val totalSpent = expenses.sumOf { it.amount }
                        val dailySpending = calculateDailySpending(expenses)
                        val highestDay = dailySpending.maxByOrNull { it.amount }

                        SummaryUiState(
                            expenses = expenses,
                            categories = categoryMap,
                            categoryBreakdown = breakdown,
                            totalSpent = totalSpent,
                            dailySpending = dailySpending,
                            highestSpendingDay = highestDay,
                            isLoading = false
                        )
                    }
                    .collect { newState ->
                        _uiState.value = newState
                        _isLoading.value = false
                    }
            } catch (e: Exception) {
                _error.value = e.message ?: "Unknown error"
                _isLoading.value = false
            }
        }
    }

    private fun calculateDailySpending(expenses: List<Expense>): List<DailySpending> {
        return expenses
            .groupBy { Expense.parseLocalDateTime(it.date).toLocalDate() }
            .map { (date, dayExpenses) ->
                DailySpending(
                    date = date,
                    amount = dayExpenses.sumOf { it.amount }
                )
            }
            .sortedByDescending { it.date }
    }

    fun setPeriod(period: SummaryPeriod) {
        val state = _uiState.value ?: return
        _uiState.value = state.copy(selectedPeriod = period)
    }

    fun getFilteredExpenses(): List<Expense> {
        val now = LocalDateTime.now()
        val expenses = _uiState.value?.expenses ?: return emptyList()

        return when (_uiState.value?.selectedPeriod) {
            SummaryPeriod.DAILY -> {
                val today = now.toLocalDate()
                expenses.filter {
                    Expense.parseLocalDateTime(it.date).toLocalDate() == today
                }
            }
            SummaryPeriod.WEEKLY -> {
                val weekAgo = now.minusDays(7)
                expenses.filter {
                    val expenseDate = Expense.parseLocalDateTime(it.date)
                    expenseDate.isAfter(weekAgo) && expenseDate.isBefore(now)
                }
            }
            SummaryPeriod.MONTHLY -> {
                val monthAgo = now.minusMonths(1)
                expenses.filter {
                    val expenseDate = Expense.parseLocalDateTime(it.date)
                    expenseDate.isAfter(monthAgo) && expenseDate.isBefore(now)
                }
            }
            SummaryPeriod.YEARLY -> {
                val yearAgo = now.minusYears(1)
                expenses.filter {
                    val expenseDate = Expense.parseLocalDateTime(it.date)
                    expenseDate.isAfter(yearAgo) && expenseDate.isBefore(now)
                }
            }
            SummaryPeriod.ALL -> expenses
            null -> expenses
        }
    }

    fun clearError() {
        _error.value = null
    }
}
