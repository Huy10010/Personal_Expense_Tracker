package com.example.personalexpensetracker.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.personalexpensetracker.PersonalExpenseTrackerApplication
import com.example.personalexpensetracker.R
import com.example.personalexpensetracker.databinding.FragmentSummaryBinding
import com.example.personalexpensetracker.presentation.viewmodels.SummaryPeriod
import com.example.personalexpensetracker.presentation.viewmodels.SummaryViewModel
import com.example.personalexpensetracker.presentation.viewmodels.SummaryViewModelFactory
import com.example.personalexpensetracker.ui.adapters.TopSpendingAdapter

class SummaryFragment : Fragment() {

    private var _binding: FragmentSummaryBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: SummaryViewModel
    private lateinit var topSpendingAdapter: TopSpendingAdapter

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

        val app = PersonalExpenseTrackerApplication.getInstance()
        val factory = SummaryViewModelFactory(app.expenseRepository, app.categoryRepository)
        viewModel = ViewModelProvider(this, factory)[SummaryViewModel::class.java]

        setupTopSpendingRecycler()
        setupPeriodButtons()

        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            binding.tvTotalSpent.text = String.format(
                java.util.Locale.getDefault(),
                "₫ %,.0f",
                state.totalSpent
            )

            // DAILY TRENDS
            renderWeeklyBars(state.weekAmountsMonToSun)

            // TOP SPENDING by category
            topSpendingAdapter.submitList(state.topSpending)
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                viewModel.clearError()
            }
        }
    }

    private fun setupTopSpendingRecycler() {
        topSpendingAdapter = TopSpendingAdapter()
        binding.rvTopSpending.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = topSpendingAdapter
        }
    }

    private fun setupPeriodButtons() {
        binding.btn7Days.setOnClickListener { viewModel.setPeriod(SummaryPeriod.WEEKLY) }
        binding.btn30Days.setOnClickListener { viewModel.setPeriod(SummaryPeriod.MONTHLY) }
        binding.btnAllTime.setOnClickListener { viewModel.setPeriod(SummaryPeriod.ALL) }
    }

    private fun renderWeeklyBars(amounts: List<Double>) {
        if (amounts.size != 7) return

        val bars = listOf(
            binding.barMon,
            binding.barTue,
            binding.barWed,
            binding.barThu,
            binding.barFri,
            binding.barSat,
            binding.barSun
        )

        val maxVal = amounts.maxOrNull() ?: 0.0
        val max = if (maxVal > 0) maxVal else 1.0

        val minHeightDp = 18
        val maxHeightDp = 120

        val activeIndex = amounts.indexOf(maxVal).takeIf { it >= 0 } ?: 0

        bars.forEachIndexed { index, bar ->
            val ratio = (amounts[index] / max).coerceIn(0.0, 1.0)
            val hDp = (minHeightDp + (maxHeightDp - minHeightDp) * ratio).toInt()
            val hPx = (hDp * resources.displayMetrics.density).toInt()

            bar.layoutParams = bar.layoutParams.apply { height = hPx }
            bar.requestLayout()

            bar.setBackgroundResource(
                if (index == activeIndex) R.drawable.bg_trend_bar_active
                else R.drawable.button_background
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}