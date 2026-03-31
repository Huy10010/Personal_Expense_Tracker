package com.example.personalexpensetracker.data.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Entity(
    tableName = "expenses",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val categoryId: Long,
    val amount: Double,
    val description: String = "",
    val date: String, // ISO-8601 format: "2025-03-30T14:30:00"
    val createdAt: String = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME),
    val updatedAt: String = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME)
) {
    companion object {
        fun fromLocalDateTime(dateTime: LocalDateTime): String {
            return dateTime.format(DateTimeFormatter.ISO_DATE_TIME)
        }

        fun parseLocalDateTime(dateString: String): LocalDateTime {
            return LocalDateTime.parse(dateString, DateTimeFormatter.ISO_DATE_TIME)
        }
    }
}

// Extension function to get date as LocalDateTime
fun Expense.getDateAsLocalDateTime(): LocalDateTime {
    return Expense.parseLocalDateTime(date)
}

// Extension function to get creation date as LocalDateTime
fun Expense.getCreatedAtAsLocalDateTime(): LocalDateTime {
    return Expense.parseLocalDateTime(createdAt)
}
