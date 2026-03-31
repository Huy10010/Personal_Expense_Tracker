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

data class HomeUiState(
    val expenses: List<Expense> = emptyList(),
    val categories: Map<Long, Category> = emptyMap(),
    val totalSpent: Double = 0.0,
    val expenseCount: Int = 0,
    val categoryBreakdown: List<CategorySpendingInfo> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class HomeViewModel(
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {
    
    private val _uiState = MutableLiveData<HomeUiState>(HomeUiState())
    val uiState: LiveData<HomeUiState> = _uiState
    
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
                // Combine expenses and categories flows
                expenseRepository.getAllExpensesFlow()
                    .combine(categoryRepository.getAllCategoriesFlow()) { expenses, categories ->
                        val categoryMap = categories.associateBy { it.id }
                        val totalSpent = expenses.sumOf { it.amount }
                        val breakdown = CategoryUtils.getCategoryBreakdown(expenses, categoryMap)

                        HomeUiState(
                            expenses = expenses,
                            categories = categoryMap,
                            totalSpent = totalSpent,
                            expenseCount = expenses.size,
                            categoryBreakdown = breakdown,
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

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            try {
                expenseRepository.deleteExpense(expense)
            } catch (e: Exception) {
                _error.value = "Failed to delete expense: ${e.message}"
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
