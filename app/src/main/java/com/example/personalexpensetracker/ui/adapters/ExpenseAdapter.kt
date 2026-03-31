package com.example.personalexpensetracker.ui.adapters

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.personalexpensetracker.R
import com.example.personalexpensetracker.data.models.Category
import com.example.personalexpensetracker.data.models.Expense
import com.example.personalexpensetracker.databinding.ItemExpenseBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ExpenseAdapter(
    categories: Map<Long, Category>,
    private val onDeleteClick: (Expense) -> Unit
) : ListAdapter<Expense, ExpenseAdapter.ExpenseViewHolder>(DiffCallback()) {

    // categories load sau => phải update được
    private var categories: Map<Long, Category> = categories

    fun updateCategories(newCategories: Map<Long, Category>) {
        categories = newCategories
        // rebind UI để từ Unknown -> đúng category/icon
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val binding = ItemExpenseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ExpenseViewHolder(binding, onDeleteClick) { categoryId ->
            categories[categoryId]
        }
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ExpenseViewHolder(
        private val binding: ItemExpenseBinding,
        private val onDeleteClick: (Expense) -> Unit,
        private val categoryResolver: (Long) -> Category?
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(expense: Expense) {
            val category = categoryResolver(expense.categoryId)

            binding.apply {
                // Amount
                tvAmount.text = String.format(Locale.getDefault(), "₫ %,.0f", expense.amount)

                // Description
                val desc = expense.description.trim()
                tvDescription.isVisible = desc.isNotEmpty()
                tvDescription.text = desc

                // Category name
                tvCategory.text = category?.name ?: itemView.context.getString(R.string.unknown_category)

                // Date
                tvDate.text = formatDate(expense.date)

                // Icon emoji theo DB
                tvCategoryIcon.text = category?.icon?.takeIf { it.isNotBlank() } ?: "📁"

                // Background tint theo colorHex
                val bgColor = category?.getColorInt()
                    ?: itemView.context.getColor(R.color.category_other)
                ivCategoryIcon.backgroundTintList = ColorStateList.valueOf(bgColor)

                // Delete
                btnDelete.setOnClickListener { onDeleteClick(expense) }
            }
        }

        private fun formatDate(dateString: String): String {
            return try {
                val date = Expense.parseLocalDateTime(dateString)
                val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                sdf.format(Date.from(date.atZone(java.time.ZoneId.systemDefault()).toInstant()))
            } catch (_: Exception) {
                dateString
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Expense>() {
        override fun areItemsTheSame(oldItem: Expense, newItem: Expense) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Expense, newItem: Expense) = oldItem == newItem
    }
}