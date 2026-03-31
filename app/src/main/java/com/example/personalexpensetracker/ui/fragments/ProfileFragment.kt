package com.example.personalexpensetracker.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.personalexpensetracker.PersonalExpenseTrackerApplication
import com.example.personalexpensetracker.databinding.FragmentProfileBinding
import com.example.personalexpensetracker.presentation.viewmodels.ProfileViewModel
import com.example.personalexpensetracker.presentation.viewmodels.ProfileViewModelFactory

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: ProfileViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Get repositories from Application singleton
        val app = PersonalExpenseTrackerApplication.getInstance()
        val factory = ProfileViewModelFactory(app.expenseRepository, app.categoryRepository)
        viewModel = ViewModelProvider(this, factory).get(ProfileViewModel::class.java)
        
        // Setup RecyclerView
        setupRecyclerView()
        
        // Observe UI state
        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            // Update statistics
            binding.tvTotalExpenses.text = state.totalExpenses.toString()
            binding.tvTotalSpent.text = String.format("₫ %.0f", state.totalSpent)
            
            // Update categories
            // In a real implementation, you would submit list to adapter
            
            // Show/hide empty state
            if (state.categories.isEmpty()) {
                binding.emptyStateLayout.visibility = View.VISIBLE
                binding.rvCategories.visibility = View.GONE
            } else {
                binding.emptyStateLayout.visibility = View.GONE
                binding.rvCategories.visibility = View.VISIBLE
            }
        }
        
        // Handle errors
        viewModel.error.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                viewModel.clearError()
            }
        }
        
        // Handle success messages
        viewModel.successMessage.observe(viewLifecycleOwner) { message ->
            if (message != null) {
                viewModel.clearSuccessMessage()
            }
        }
        
        // Setup add category button
        binding.btnAddCategory.setOnClickListener {
            val name = binding.etCategoryName.text.toString()
            val icon = binding.etCategoryIcon.text.toString()
            val color = binding.etCategoryColor.text.toString()
            
            if (name.isNotBlank()) {
                viewModel.updateNewCategoryName(name)
                viewModel.updateNewCategoryIcon(icon.ifEmpty { "📁" })
                viewModel.updateNewCategoryColor(color.ifEmpty { "#036b61" })
                viewModel.addNewCategory()
                
                // Clear inputs
                binding.etCategoryName.text?.clear()
                binding.etCategoryIcon.text?.clear()
                binding.etCategoryColor.text?.clear()
            }
        }
    }

    private fun setupRecyclerView() {
        binding.rvCategories.apply {
            layoutManager = LinearLayoutManager(requireContext())
            // Adapter will be set up later with data
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
