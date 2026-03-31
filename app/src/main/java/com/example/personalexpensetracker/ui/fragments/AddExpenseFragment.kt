package com.example.personalexpensetracker.ui.fragments

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.personalexpensetracker.PersonalExpenseTrackerApplication
import com.example.personalexpensetracker.R
import com.example.personalexpensetracker.data.models.Category
import com.example.personalexpensetracker.databinding.FragmentAddExpenseBinding
import com.example.personalexpensetracker.presentation.viewmodels.AddExpenseViewModel
import com.example.personalexpensetracker.presentation.viewmodels.AddExpenseViewModelFactory
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Calendar

class AddExpenseFragment : Fragment() {

    private var _binding: FragmentAddExpenseBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: AddExpenseViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddExpenseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Get repositories from Application singleton
        val app = PersonalExpenseTrackerApplication.getInstance()
        val factory = AddExpenseViewModelFactory(app.expenseRepository, app.categoryRepository)
        viewModel = ViewModelProvider(this, factory).get(AddExpenseViewModel::class.java)
        
        // Setup category grid
        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            setupCategoryGrid(state.categories)
        }
        
        // Set up date picker button
        binding.btnDate.setOnClickListener {
            showDatePicker()
        }
        
        // Set up time picker button (optional)
        binding.btnTime.setOnClickListener {
            showTimePicker()
        }
        
        // Amount input
        binding.etAmount.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.updateAmount(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
        
        // Description input
        binding.etDescription.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.updateDescription(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
        
        // Save button
        binding.btnSave.setOnClickListener {
            viewModel.addExpense()
        }
        
        // Cancel button
        binding.btnCancel.setOnClickListener {
            findNavController().navigateUp()
        }
        
        // Top app bar navigation
        binding.topAppBar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
        
        // Success observer
        viewModel.isSuccess.observe(viewLifecycleOwner) { success ->
            if (success) {
                findNavController().navigateUp()
                viewModel.resetSuccess()
            }
        }
        
        // Error observer
        viewModel.error.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                // Show error message
                viewModel.clearError()
            }
        }
        
        // Set initial date and time
        updateDateDisplay()
        updateTimeDisplay()
    }

    private fun setupCategoryGrid(categories: List<Category>) {
        binding.categoryGrid.removeAllViews()
        
        for (category in categories) {
            val button = android.widget.Button(requireContext()).apply {
                text = category.name
                layoutParams = android.widget.GridLayout.LayoutParams().apply {
                    width = 0
                    height = android.widget.GridLayout.LayoutParams.WRAP_CONTENT
                    columnSpec = android.widget.GridLayout.spec(
                        android.widget.GridLayout.UNDEFINED,
                        1f
                    )
                    setMargins(8, 8, 8, 8)
                }
                setOnClickListener {
                    viewModel.updateSelectedCategory(category)
                }
            }
            binding.categoryGrid.addView(button)
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        
        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->
                val newDate = LocalDateTime.of(selectedYear, selectedMonth + 1, selectedDay, 
                    viewModel.uiState.value?.selectedDate?.hour ?: 0,
                    viewModel.uiState.value?.selectedDate?.minute ?: 0)
                viewModel.updateSelectedDate(newDate)
                updateDateDisplay()
            },
            year, month, day
        )
        datePickerDialog.show()
    }

    private fun showTimePicker() {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)
        
        android.app.TimePickerDialog(
            requireContext(),
            { _, selectedHour, selectedMinute ->
                val state = viewModel.uiState.value ?: return@TimePickerDialog
                val newDate = state.selectedDate.withHour(selectedHour).withMinute(selectedMinute)
                viewModel.updateSelectedDate(newDate)
                updateTimeDisplay()
            },
            hour, minute, true
        ).show()
    }

    private fun updateDateDisplay() {
        val state = viewModel.uiState.value ?: return
        val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy")
        binding.btnDate.text = state.selectedDate.format(formatter)
    }

    private fun updateTimeDisplay() {
        val state = viewModel.uiState.value ?: return
        val formatter = DateTimeFormatter.ofPattern("HH:mm")
        binding.btnTime.text = state.selectedDate.format(formatter)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
