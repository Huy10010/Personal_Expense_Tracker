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
        
        // Setup RecyclerView for settings
        setupRecyclerView()
        
        // Observe UI state
        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            // Update user name display
            // TODO: Get actual user name from ViewModel
            binding.tvUserName.text = "User Name"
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
    }

    private fun setupRecyclerView() {
        binding.rvSettings.apply {
            layoutManager = LinearLayoutManager(requireContext())
            // Settings adapter will be set up here
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
