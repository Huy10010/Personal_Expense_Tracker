package com.example.personalexpensetracker.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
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
    private val categories: Map<Long, Category>,
    private val onDeleteClick: (Expense) -> Unit
) : ListAdapter<Expense, ExpenseAdapter.ExpenseViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val binding = ItemExpenseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ExpenseViewHolder(binding, categories, onDeleteClick)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ExpenseViewHolder(
        private val binding: ItemExpenseBinding,
        private val categories: Map<Long, Category>,
        private val onDeleteClick: (Expense) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(expense: Expense) {
            val category = categories[expense.categoryId]
            
            binding.apply {
                // Set amount
                tvAmount.text = String.format("₫ %.0f", expense.amount)
                
                // Set description
                tvDescription.text = expense.description
                
                // Set category
                tvCategory.text = category?.name ?: "Unknown"
                
                // Set date
                tvDate.text = formatDate(expense.date)
                
                // Set category icon color
                val categoryColor = getCategoryColor(expense.categoryId)
                ivCategoryIcon.setBackgroundColor(categoryColor)
                
                // Delete button
                btnDelete.setOnClickListener {
                    onDeleteClick(expense)
                }
            }
        }

        private fun formatDate(dateString: String): String {
            return try {
                val date = Expense.parseLocalDateTime(dateString)
                val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                sdf.format(Date.from(date.atZone(java.time.ZoneId.systemDefault()).toInstant()))
            } catch (e: Exception) {
                dateString
            }
        }

        private fun getCategoryColor(categoryId: Long): Int {
            return when (categoryId) {
                1L -> itemView.context.getColor(R.color.category_food)
                2L -> itemView.context.getColor(R.color.category_transport)
                3L -> itemView.context.getColor(R.color.category_entertainment)
                4L -> itemView.context.getColor(R.color.category_utilities)
                5L -> itemView.context.getColor(R.color.category_healthcare)
                6L -> itemView.context.getColor(R.color.category_shopping)
                else -> itemView.context.getColor(R.color.category_other)
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Expense>() {
        override fun areItemsTheSame(oldItem: Expense, newItem: Expense) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Expense, newItem: Expense) = oldItem == newItem
    }
}
