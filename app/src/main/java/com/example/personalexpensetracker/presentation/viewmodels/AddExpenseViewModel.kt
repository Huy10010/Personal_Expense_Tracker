package com.example.personalexpensetracker.presentation.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.personalexpensetracker.data.models.Category
import com.example.personalexpensetracker.data.models.Expense
import com.example.personalexpensetracker.data.repository.CategoryRepository
import com.example.personalexpensetracker.data.repository.ExpenseRepository
import kotlinx.coroutines.launch
import java.time.LocalDateTime

data class AddExpenseUiState(
    val categories: List<Category> = emptyList(),
    val selectedCategory: Category? = null,
    val amount: String = "",
    val description: String = "",
    val selectedDate: LocalDateTime = LocalDateTime.now(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

class AddExpenseViewModel(
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {
    
    private val _uiState = MutableLiveData<AddExpenseUiState>(AddExpenseUiState())
    val uiState: LiveData<AddExpenseUiState> = _uiState
    
    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error
    
    private val _isSuccess = MutableLiveData<Boolean>(false)
    val isSuccess: LiveData<Boolean> = _isSuccess

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            try {
                val categories = categoryRepository.getAllCategories()
                _uiState.value = _uiState.value?.copy(
                    categories = categories,
                    selectedCategory = categories.firstOrNull()
                ) ?: AddExpenseUiState(
                    categories = categories,
                    selectedCategory = categories.firstOrNull()
                )
            } catch (e: Exception) {
                _error.value = "Failed to load categories: ${e.message}"
            }
        }
    }

    fun updateAmount(amount: String) {
        _uiState.value = _uiState.value?.copy(amount = amount)
    }

    fun updateDescription(description: String) {
        _uiState.value = _uiState.value?.copy(description = description)
    }

    fun updateSelectedCategory(category: Category) {
        _uiState.value = _uiState.value?.copy(selectedCategory = category)
    }

    fun updateSelectedDate(date: LocalDateTime) {
        _uiState.value = _uiState.value?.copy(selectedDate = date)
    }

    fun addExpense() {
        val state = _uiState.value ?: return
        val category = state.selectedCategory ?: return

        // Validation
        val amountDouble = state.amount.toDoubleOrNull()
        if (amountDouble == null || amountDouble <= 0) {
            _error.value = "Please enter a valid amount"
            return
        }

        if (category.id == 0L && !state.categories.contains(category)) {
            _error.value = "Please select a valid category"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val expense = Expense(
                    categoryId = category.id,
                    amount = amountDouble,
                    description = state.description,
                    date = Expense.fromLocalDateTime(state.selectedDate)
                )
                expenseRepository.addExpense(expense)
                _isSuccess.value = true
                _isLoading.value = false
                _uiState.value = _uiState.value?.copy(
                    amount = "",
                    description = "",
                    selectedDate = LocalDateTime.now()
                )
            } catch (e: Exception) {
                _error.value = "Failed to add expense: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    fun resetSuccess() {
        _isSuccess.value = false
    }

    fun clearError() {
        _error.value = null
    }
}
