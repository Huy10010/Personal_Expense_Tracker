package com.example.personalexpensetracker.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val icon: String = "📁", // Unicode emoji or icon name
    val colorHex: String = "#036b61", // Default teal color
    val isDefault: Boolean = false, // True for predefined categories
    val order: Int = 0 // For sorting in UI
) {
    fun getColorInt(): Int {
        return try {
            android.graphics.Color.parseColor(colorHex)
        } catch (e: Exception) {
            android.graphics.Color.parseColor("#036b61") // Fallback to primary color
        }
    }
}

object CategoryDefaults {
    val PREDEFINED_CATEGORIES = listOf(
        Category(
            name = "Food",
            icon = "🍔",
            colorHex = "#FF6B6B",
            isDefault = true,
            order = 0
        ),
        Category(
            name = "Transport",
            icon = "🚗",
            colorHex = "#4ECDC4",
            isDefault = true,
            order = 1
        ),
        Category(
            name = "Entertainment",
            icon = "🎬",
            colorHex = "#FFE66D",
            isDefault = true,
            order = 2
        ),
        Category(
            name = "Health",
            icon = "⚕️",
            colorHex = "#95E1D3",
            isDefault = true,
            order = 3
        ),
        Category(
            name = "Shopping",
            icon = "🛍️",
            colorHex = "#F38181",
            isDefault = true,
            order = 4
        ),
        Category(
            name = "Utilities",
            icon = "💡",
            colorHex = "#AA96DA",
            isDefault = true,
            order = 5
        ),
        Category(
            name = "Other",
            icon = "📌",
            colorHex = "#FCBAD3",
            isDefault = true,
            order = 6
        )
    )

    fun getDefaultCategory(): Category {
        return PREDEFINED_CATEGORIES.last() // "Other"
    }
}
