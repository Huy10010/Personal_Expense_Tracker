package com.example.personalexpensetracker.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.example.personalexpensetracker.databinding.ItemSettingBinding

data class SettingItem(
    val title: String,
    val subtitle: String,
    val iconRes: Int,
    val trailing: String = "",
    val trailingIconRes: Int? = null,
    val isDestructive: Boolean = false,     // NEW: tô đỏ nếu muốn
    val onClick: (() -> Unit)? = null       // NEW: click action
)

class SettingsAdapter(
    private val items: List<SettingItem>
) : RecyclerView.Adapter<SettingsAdapter.VH>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemSettingBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class VH(private val binding: ItemSettingBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: SettingItem) {
            binding.tvTitle.text = item.title
            binding.tvSubtitle.text = item.subtitle
            binding.ivIcon.setImageResource(item.iconRes)

            binding.tvTrailing.text = item.trailing
            binding.tvTrailing.isVisible = item.trailing.isNotBlank()

            // trailing icon (nếu item_setting.xml có ivTrailingIcon)
            binding.ivTrailingIcon.isVisible = item.trailingIconRes != null
            item.trailingIconRes?.let { binding.ivTrailingIcon.setImageResource(it) }

            // Click
            binding.root.setOnClickListener { item.onClick?.invoke() }
        }
    }
}