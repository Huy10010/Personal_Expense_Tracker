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

        val app = PersonalExpenseTrackerApplication.getInstance()
        val factory = HomeViewModelFactory(app.expenseRepository, app.categoryRepository)
        viewModel = ViewModelProvider(this, factory)[HomeViewModel::class.java]

        setupRecyclerView()

        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            binding.tvTotalSpent.text = String.format(java.util.Locale.getDefault(), "₫ %,.0f", state.totalSpent)
            binding.tvExpenseCount.text = resources.getQuantityString(
                R.plurals.expense_count,
                state.expenseCount,
                state.expenseCount
            )

            // IMPORTANT: update categories trước để hết Unknown + đúng icon
            adapter.updateCategories(state.categories)

            // Update list
            adapter.submitList(state.expenses)

            // Empty state
            if (state.expenses.isEmpty()) {
                binding.emptyStateLayout.visibility = View.VISIBLE
                binding.rvExpenses.visibility = View.GONE
            } else {
                binding.emptyStateLayout.visibility = View.GONE
                binding.rvExpenses.visibility = View.VISIBLE
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                viewModel.clearError()
            }
        }

//        binding.fabAddExpense.setOnClickListener {
//            findNavController().navigate(R.id.action_home_to_add)
//        }
    }

    private fun setupRecyclerView() {
        // Tạo adapter 1 lần, categories lúc đầu có thể rỗng
        adapter = ExpenseAdapter(emptyMap()) { expense ->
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