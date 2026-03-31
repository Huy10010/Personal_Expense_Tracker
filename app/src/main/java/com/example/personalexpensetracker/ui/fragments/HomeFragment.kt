package com.example.personalexpensetracker.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.personalexpensetracker.PersonalExpenseTrackerApplication
import com.example.personalexpensetracker.R
import com.example.personalexpensetracker.databinding.FragmentHomeBinding
import com.example.personalexpensetracker.presentation.viewmodels.HomeViewModel
import com.example.personalexpensetracker.presentation.viewmodels.HomeViewModelFactory
import com.example.personalexpensetracker.ui.adapters.ExpenseAdapter

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: HomeViewModel
    private lateinit var adapter: ExpenseAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Get repositories from Application singleton
        val app = PersonalExpenseTrackerApplication.getInstance()
        val factory = HomeViewModelFactory(app.expenseRepository, app.categoryRepository)
        viewModel = ViewModelProvider(this, factory).get(HomeViewModel::class.java)
        
        // Setup RecyclerView
        setupRecyclerView()
        
        // Observe UI state
        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            binding.tvTotalSpent.text = String.format("₫ %.0f", state.totalSpent)
            binding.tvExpenseCount.text = resources.getQuantityString(
                R.plurals.expense_count,
                state.expenseCount,
                state.expenseCount
            )
            
            // Update RecyclerView data
            adapter.submitList(state.expenses)
            
            // Show/hide empty state
            if (state.expenses.isEmpty()) {
                binding.emptyStateLayout.visibility = View.VISIBLE
                binding.rvExpenses.visibility = View.GONE
            } else {
                binding.emptyStateLayout.visibility = View.GONE
                binding.rvExpenses.visibility = View.VISIBLE
            }
        }
        
        // Handle errors
        viewModel.error.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                // Show error message (you can use a Snackbar or Toast)
                viewModel.clearError()
            }
        }
        
        // FAB click listener
        binding.fabAddExpense.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_add)
        }
    }

    private fun setupRecyclerView() {
        val state = viewModel.uiState.value ?: return
        adapter = ExpenseAdapter(state.categories) { expense ->
            viewModel.deleteExpense(expense)
        }
        binding.rvExpenses.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@HomeFragment.adapter
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
