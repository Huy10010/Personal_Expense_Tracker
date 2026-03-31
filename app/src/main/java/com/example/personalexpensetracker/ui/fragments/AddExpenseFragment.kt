package com.example.personalexpensetracker.ui.fragments

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.personalexpensetracker.PersonalExpenseTrackerApplication
import com.example.personalexpensetracker.R
import com.example.personalexpensetracker.data.models.Category
import com.example.personalexpensetracker.data.models.Expense
import com.example.personalexpensetracker.databinding.FragmentAddExpenseBinding
import com.example.personalexpensetracker.databinding.ItemCategoryTileBinding
import com.example.personalexpensetracker.presentation.viewmodels.AddExpenseViewModel
import com.example.personalexpensetracker.presentation.viewmodels.AddExpenseViewModelFactory
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale

class AddExpenseFragment : Fragment() {

    private var _binding: FragmentAddExpenseBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: AddExpenseViewModel

    private var tileBindings: List<Pair<Long, ItemCategoryTileBinding>> = emptyList()
    private var gridBuilt = false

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

        val app = PersonalExpenseTrackerApplication.getInstance()
        val factory = AddExpenseViewModelFactory(app.expenseRepository, app.categoryRepository)
        viewModel = ViewModelProvider(this, factory)[AddExpenseViewModel::class.java]

        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            if (!gridBuilt && state.categories.isNotEmpty()) {
                buildCategoryTiles(state.categories)
                gridBuilt = true
            }
            updateTileSelection(state.selectedCategory)
        }

        binding.btnDate.setOnClickListener { showDatePicker() }
        binding.btnTime.setOnClickListener { showTimePicker() }

        binding.etAmount.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable?) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val numeric = s?.toString().orEmpty().toAmountNumberString()
                viewModel.updateAmount(numeric)
            }
        })

        binding.etDescription.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable?) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.updateDescription(s?.toString() ?: "")
            }
        })

        binding.btnSave.setOnClickListener { viewModel.addExpense() }
        binding.btnCancel.setOnClickListener { findNavController().navigateUp() }
        binding.topAppBar.setNavigationOnClickListener { findNavController().navigateUp() }

        viewModel.isSuccess.observe(viewLifecycleOwner) { success ->
            if (success) {
                findNavController().navigateUp()
                viewModel.resetSuccess()
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                // TODO show Snackbar/Toast
                viewModel.clearError()
            }
        }

        updateDateDisplay()
        updateTimeDisplay()
    }

    private fun buildCategoryTiles(categories: List<Category>) {
        binding.categoryGrid.removeAllViews()
        tileBindings = emptyList()

        // 3 cột giống ảnh
        binding.categoryGrid.columnCount = 3

        val inflater = LayoutInflater.from(requireContext())

        val pairs = mutableListOf<Pair<Long, ItemCategoryTileBinding>>()

        categories.forEach { category ->
            val itemBinding = ItemCategoryTileBinding.inflate(inflater, binding.categoryGrid, false)

            itemBinding.tvIcon.text = category.icon.ifBlank { "📁" }
            itemBinding.tvName.text = category.name

            itemBinding.cardRoot.setOnClickListener {
                viewModel.updateSelectedCategory(category)
            }

            // LayoutParams cho GridLayout: mỗi tile chiếm 1 cột, rộng theo weight
            val lp = GridLayout.LayoutParams().apply {
                width = 0
                height = ViewGroup.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(12, 12, 12, 12)
            }
            itemBinding.root.layoutParams = lp

            binding.categoryGrid.addView(itemBinding.root)
            pairs += category.id to itemBinding
        }

        // (Tuỳ chọn) thêm tile "New" nét đứt như ảnh:
        val newTile = ItemCategoryTileBinding.inflate(inflater, binding.categoryGrid, false)
        newTile.tvIcon.text = "+"
        newTile.tvIcon.textSize = 28f
        newTile.tvName.text = "New"
        newTile.cardRoot.setCardBackgroundColor(requireContext().getColor(R.color.surface_container_low))
        newTile.cardRoot.strokeWidth = 3
        newTile.cardRoot.strokeColor = requireContext().getColor(R.color.outline_variant)
        newTile.cardRoot.setOnClickListener {
            // TODO: mở dialog tạo category mới, hoặc điều hướng qua Profile
        }
        val lpNew = GridLayout.LayoutParams().apply {
            width = 0
            height = ViewGroup.LayoutParams.WRAP_CONTENT
            columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            setMargins(12, 12, 12, 12)
        }
        newTile.root.layoutParams = lpNew
        binding.categoryGrid.addView(newTile.root)

        tileBindings = pairs
    }

    private fun updateTileSelection(selected: Category?) {
        val selectedId = selected?.id

        tileBindings.forEach { (id, b) ->
            val isSelected = id == selectedId

            if (isSelected) {
                b.cardRoot.setCardBackgroundColor(requireContext().getColor(R.color.category_tile_selected_bg))
                b.tvName.setTextColor(requireContext().getColor(R.color.category_tile_selected_text))
            } else {
                b.cardRoot.setCardBackgroundColor(requireContext().getColor(R.color.surface_container_low))
                b.tvName.setTextColor(requireContext().getColor(R.color.on_surface_variant))
            }
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->
                val current = viewModel.uiState.value?.selectedDate ?: LocalDateTime.now()
                val newDate = LocalDateTime.of(
                    selectedYear,
                    selectedMonth + 1,
                    selectedDay,
                    current.hour,
                    current.minute
                )
                viewModel.updateSelectedDate(newDate)
                updateDateDisplay()
            },
            year, month, day
        ).show()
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
        val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.getDefault())
        binding.btnDate.text = state.selectedDate.format(formatter)
    }

    private fun updateTimeDisplay() {
        val state = viewModel.uiState.value ?: return
        val formatter = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
        binding.btnTime.text = state.selectedDate.format(formatter)
    }

    private fun String.toAmountNumberString(): String {
        val noCurrency = trim()
            .replace("₫", "")
            .replace("đ", "", ignoreCase = true)
            .replace("\\s".toRegex(), "")

        val cleaned = noCurrency.replace("[^0-9.,]".toRegex(), "")

        if (cleaned.contains(",") && cleaned.contains(".")) {
            return cleaned.replace(",", "").replace(".", "")
        }

        if (cleaned.contains(",") && !cleaned.contains(".")) {
            return cleaned.replace(",", "")
        }

        val dotCount = cleaned.count { it == '.' }
        return if (dotCount >= 2) cleaned.replace(".", "") else cleaned
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}