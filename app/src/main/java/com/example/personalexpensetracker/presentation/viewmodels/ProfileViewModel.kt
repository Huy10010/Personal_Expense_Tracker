package com.example.personalexpensetracker.presentation.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.personalexpensetracker.data.models.Category
import com.example.personalexpensetracker.data.repository.CategoryRepository
import com.example.personalexpensetracker.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class ProfileUiState(
    val categories: List<Category> = emptyList(),
    val totalExpenses: Int = 0,
    val totalSpent: Double = 0.0,
    val customCategoryCount: Int = 0,
    val isLoadingCategories: Boolean = false,
    val newCategoryName: String = "",
    val newCategoryIcon: String = "📁",
    val newCategoryColor: String = "#036b61",
    val isAddingCategory: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

class ProfileViewModel(
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {
    private val _uiState = MutableLiveData<ProfileUiState>(ProfileUiState())
    val uiState: LiveData<ProfileUiState> = _uiState
    
    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error
    
    private val _successMessage = MutableLiveData<String?>(null)
    val successMessage: LiveData<String?> = _successMessage

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                expenseRepository.getAllExpensesFlow()
                    .combine(categoryRepository.getAllCategoriesFlow()) { expenses, categories ->
                        val customCategories = categories.filter { !it.isDefault }
                        val totalSpent = expenses.sumOf { it.amount }

                        ProfileUiState(
                            categories = categories,
                            totalExpenses = expenses.size,
                            totalSpent = totalSpent,
                            customCategoryCount = customCategories.size,
                            isLoadingCategories = false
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

    fun updateNewCategoryName(name: String) {
        val state = _uiState.value ?: return
        _uiState.value = state.copy(newCategoryName = name)
    }

    fun updateNewCategoryIcon(icon: String) {
        val state = _uiState.value ?: return
        _uiState.value = state.copy(newCategoryIcon = icon)
    }

    fun updateNewCategoryColor(color: String) {
        val state = _uiState.value ?: return
        _uiState.value = state.copy(newCategoryColor = color)
    }

    fun addNewCategory() {
        val state = _uiState.value ?: return

        // Validation
        if (state.newCategoryName.isBlank()) {
            _error.value = "Category name cannot be empty"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Check if category already exists
                if (categoryRepository.categoryExists(state.newCategoryName)) {
                    _error.value = "Category already exists"
                    _isLoading.value = false
                    return@launch
                }

                val newCategory = Category(
                    name = state.newCategoryName,
                    icon = state.newCategoryIcon,
                    colorHex = state.newCategoryColor,
                    isDefault = false
                )

                categoryRepository.addCategory(newCategory)
                _successMessage.value = "Category added successfully!"
                val currentState = _uiState.value ?: return@launch
                _uiState.value = currentState.copy(
                    newCategoryName = "",
                    newCategoryIcon = "📁",
                    newCategoryColor = "#036b61",
                    isAddingCategory = false
                )
                _isLoading.value = false
            } catch (e: Exception) {
                _error.value = "Failed to add category: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // 1) xóa expenses trước
                expenseRepository.deleteAllExpenses()

                // 2) xóa categories
                categoryRepository.deleteAllCategories()

                // 3) tạo lại predefined categories để app không bị rỗng category
                categoryRepository.initializePredefinedCategories()

                _successMessage.value = "Cleared all data"
                _isLoading.value = false
            } catch (e: Exception) {
                _error.value = "Failed to clear data: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    fun deleteCategory(category: Category) {
        if (category.isDefault) {
            _error.value = "Cannot delete predefined categories"
            return
        }

        viewModelScope.launch {
            try {
                categoryRepository.deleteCategory(category)
                _successMessage.value = "Category deleted successfully!"
            } catch (e: Exception) {
                _error.value = "Failed to delete category: ${e.message}"
            }
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun clearSuccessMessage() {
        _successMessage.value = null
    }
}
