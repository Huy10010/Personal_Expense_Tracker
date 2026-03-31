package com.example.personalexpensetracker.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.personalexpensetracker.PersonalExpenseTrackerApplication
import com.example.personalexpensetracker.databinding.FragmentSummaryBinding
import com.example.personalexpensetracker.presentation.viewmodels.SummaryPeriod
import com.example.personalexpensetracker.presentation.viewmodels.SummaryViewModel
import com.example.personalexpensetracker.presentation.viewmodels.SummaryViewModelFactory
import java.time.format.DateTimeFormatter

class SummaryFragment : Fragment() {

    private var _binding: FragmentSummaryBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: SummaryViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSummaryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Get repositories from Application singleton
        val app = PersonalExpenseTrackerApplication.getInstance()
        val factory = SummaryViewModelFactory(app.expenseRepository, app.categoryRepository)
        viewModel = ViewModelProvider(this, factory).get(SummaryViewModel::class.java)
        
        // Setup period buttons
        setupPeriodButtons()
        
        // Observe UI state
        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            // Update total spent
            binding.tvTotalSpent.text = String.format("₫ %.0f", state.totalSpent)
            
            // Update highest spending day
            if (state.highestSpendingDay != null) {
                val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy")
                binding.tvHighestDay.text = "${state.highestSpendingDay.date.format(formatter)} - ₫ ${String.format("%.0f", state.highestSpendingDay.amount)}"
            } else {
                binding.tvHighestDay.text = "No data"
            }
            
            // Show/hide empty state
            if (state.expenses.isEmpty()) {
                binding.emptyStateLayout.visibility = View.VISIBLE
                binding.rvCategoryBreakdown.visibility = View.GONE
            } else {
                binding.emptyStateLayout.visibility = View.GONE
                binding.rvCategoryBreakdown.visibility = View.VISIBLE
            }
        }
        
        // Handle errors
        viewModel.error.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                viewModel.clearError()
            }
        }
    }

    private fun setupPeriodButtons() {
        binding.btnDaily.setOnClickListener {
            viewModel.setPeriod(SummaryPeriod.DAILY)
        }
        binding.btnWeekly.setOnClickListener {
            viewModel.setPeriod(SummaryPeriod.WEEKLY)
        }
        binding.btnMonthly.setOnClickListener {
            viewModel.setPeriod(SummaryPeriod.MONTHLY)
        }
        binding.btnYearly.setOnClickListener {
            viewModel.setPeriod(SummaryPeriod.YEARLY)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
