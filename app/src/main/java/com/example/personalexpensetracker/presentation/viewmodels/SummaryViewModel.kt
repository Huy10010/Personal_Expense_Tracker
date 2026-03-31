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
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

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

    // chart Mon..Sun tuần hiện tại
    val weekAmountsMonToSun: List<Double> = List(7) { 0.0 },

    // NEW: Top Spending = tổng tiền theo category (top 5)
    val topSpending: List<CategorySpendingInfo> = emptyList(),

    val isLoading: Boolean = false,
    val error: String? = null
)

class SummaryViewModel(
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _uiState = MutableLiveData(SummaryUiState())
    val uiState: LiveData<SummaryUiState> = _uiState

    private val _isLoading = MutableLiveData(false)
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

                        val totalSpent = expenses.sumOf { it.amount }

                        // breakdown đã có amount + percentage theo category
                        val breakdown = CategoryUtils.getCategoryBreakdown(expenses, categoryMap)

                        // top 5 category theo amount
                        val topSpending = breakdown
                            .sortedByDescending { it.amount }
                            .take(5)

                        val dailySpending = calculateDailySpending(expenses)
                        val highestDay = dailySpending.maxByOrNull { it.amount }

                        val weekAmounts = calculateWeekAmountsMonToSun(expenses)

                        SummaryUiState(
                            expenses = expenses,
                            categories = categoryMap,
                            categoryBreakdown = breakdown,
                            totalSpent = totalSpent,
                            dailySpending = dailySpending,
                            highestSpendingDay = highestDay,
                            weekAmountsMonToSun = weekAmounts,
                            topSpending = topSpending,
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
                DailySpending(date = date, amount = dayExpenses.sumOf { it.amount })
            }
            .sortedByDescending { it.date }
    }

    private fun calculateWeekAmountsMonToSun(expenses: List<Expense>): List<Double> {
        val today = LocalDate.now()
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val sunday = monday.plusDays(6)

        val totalsByDate: Map<LocalDate, Double> = expenses
            .map { e -> Expense.parseLocalDateTime(e.date).toLocalDate() to e.amount }
            .filter { (d, _) -> !d.isBefore(monday) && !d.isAfter(sunday) }
            .groupBy({ it.first }, { it.second })
            .mapValues { (_, amounts) -> amounts.sum() }

        return (0..6).map { i ->
            totalsByDate[monday.plusDays(i.toLong())] ?: 0.0
        }
    }

    fun setPeriod(period: SummaryPeriod) {
        val state = _uiState.value ?: return
        _uiState.value = state.copy(selectedPeriod = period)
    }

    fun clearError() {
        _error.value = null
    }
}