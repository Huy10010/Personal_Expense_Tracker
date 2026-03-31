package com.example.personalexpensetracker.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.personalexpensetracker.PersonalExpenseTrackerApplication
import com.example.personalexpensetracker.databinding.FragmentProfileBinding
import com.example.personalexpensetracker.presentation.viewmodels.ProfileViewModel
import com.example.personalexpensetracker.presentation.viewmodels.ProfileViewModelFactory
import com.example.personalexpensetracker.ui.adapters.SettingItem
import com.example.personalexpensetracker.ui.adapters.SettingsAdapter
import com.example.personalexpensetracker.utils.TestDataGenerationHelper

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: ProfileViewModel
    private lateinit var settingsAdapter: SettingsAdapter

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

        val app = PersonalExpenseTrackerApplication.getInstance()
        val factory = ProfileViewModelFactory(app.expenseRepository, app.categoryRepository)
        viewModel = ViewModelProvider(this, factory)[ProfileViewModel::class.java]

        setupRecyclerView()

        viewModel.uiState.observe(viewLifecycleOwner) { _ ->
            // demo data giống ảnh
            binding.tvUserName.text = "Alex Sterling"
            binding.tvMemberSince.text = "Premium Member • Since 2023"
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            if (error != null) viewModel.clearError()
        }

        viewModel.successMessage.observe(viewLifecycleOwner) { msg ->
            if (msg != null) viewModel.clearSuccessMessage()
        }
    }

    private fun setupRecyclerView() {
        val items = mutableListOf(
            SettingItem(
                title = "Settings",
                subtitle = "Coming soon",
                iconRes = com.example.personalexpensetracker.R.drawable.ic_settings,
                trailingIconRes = null
            ),
            SettingItem(
                title = "Clear all data",
                subtitle = "Permanent destructive action",
                iconRes = com.example.personalexpensetracker.R.drawable.ic_trash,
                trailingIconRes = com.example.personalexpensetracker.R.drawable.ic_warning,
                isDestructive = true,
                onClick = { showClearAllDataConfirm() }
            ),
            SettingItem(
                title = "Generate test data (40 days)",
                subtitle = "Creates sample expenses for testing",
                iconRes = com.example.personalexpensetracker.R.drawable.ic_settings,
                trailingIconRes = null,
                onClick = { generateTestData() }
            )
        )

        settingsAdapter = SettingsAdapter(items)

        binding.rvSettings.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = settingsAdapter
        }
    }

    private fun generateTestData() {
        val app = PersonalExpenseTrackerApplication.getInstance()
        TestDataGenerationHelper.generateAndInsertTestData(
            expenseRepository = app.expenseRepository,
            categoryRepository = app.categoryRepository,
            context = requireContext(),
            scope = lifecycleScope
        )
    }

    private fun showClearAllDataConfirm() {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Clear all data?")
            .setMessage("This will permanently delete all expenses and categories. This action cannot be undone.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->
                viewModel.clearAllData()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}