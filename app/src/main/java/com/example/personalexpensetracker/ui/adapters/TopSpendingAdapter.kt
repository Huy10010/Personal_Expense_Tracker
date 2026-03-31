package com.example.personalexpensetracker.ui.adapters

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.personalexpensetracker.data.models.CategorySpendingInfo
import com.example.personalexpensetracker.databinding.ItemTopSpendingBinding
import java.text.NumberFormat
import java.util.Locale

class TopSpendingAdapter : RecyclerView.Adapter<TopSpendingAdapter.VH>() {

    private val items = mutableListOf<CategorySpendingInfo>()
    private val numberFormat = NumberFormat.getInstance(Locale.getDefault())

    fun submitList(newItems: List<CategorySpendingInfo>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemTopSpendingBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding, numberFormat)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class VH(
        private val binding: ItemTopSpendingBinding,
        private val numberFormat: NumberFormat
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CategorySpendingInfo) {
            binding.tvName.text = item.category.name
            binding.tvIcon.text = item.category.icon.ifBlank { "📁" }

            binding.tvPercent.text = String.format(
                Locale.getDefault(),
                "%.2f%%",
                item.percentage
            )

            binding.tvAmount.text = "₫ ${numberFormat.format(item.amount)}"

            val bgColor = item.category.getColorInt()
            binding.iconBg.backgroundTintList = ColorStateList.valueOf(bgColor)
        }
    }
}