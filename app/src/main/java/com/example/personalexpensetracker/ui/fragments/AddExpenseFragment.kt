package com.example.personalexpensetracker.ui.fragments

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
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
        
        // Setup category spinner
        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            setupCategorySpinner(state.categories)
        }
        
        // Set up date picker
        binding.etDate.setOnClickListener {
            showDatePicker()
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
        
        // Category spinner listener
        binding.spinnerCategory.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                val state = viewModel.uiState.value ?: return
                if (position < state.categories.size) {
                    viewModel.updateSelectedCategory(state.categories[position])
                }
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
        
        // Save button
        binding.btnSave.setOnClickListener {
            viewModel.addExpense()
        }
        
        // Cancel button
        binding.btnCancel.setOnClickListener {
            findNavController().navigateUp()
        }
        
        // Back button
        binding.btnBack.setOnClickListener {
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
        
        // Set initial date
        updateDateDisplay()
    }

    private fun setupCategorySpinner(categories: List<Category>) {
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            categories.map { it.name }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = adapter
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        
        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->
                val newDate = LocalDateTime.of(selectedYear, selectedMonth + 1, selectedDay, 0, 0)
                viewModel.updateSelectedDate(newDate)
                updateDateDisplay()
            },
            year, month, day
        )
        datePickerDialog.show()
    }

    private fun updateDateDisplay() {
        val state = viewModel.uiState.value ?: return
        val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy")
        binding.etDate.setText(state.selectedDate.format(formatter))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
