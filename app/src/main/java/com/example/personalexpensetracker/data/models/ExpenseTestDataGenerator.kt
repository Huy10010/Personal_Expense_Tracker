package com.example.personalexpensetracker.data.models

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.random.Random

/**
 * Helper class to generate test expense data for the past 30+ days
 * Useful for development, testing, and demo purposes
 */
object ExpenseTestDataGenerator {
    
    private val random = Random(System.currentTimeMillis())
    
    /**
     * Mapping of category names to sample descriptions
     */
    private val categoryDescriptions = mapOf(
        "Food" to listOf(
            "Lunch at restaurant",
            "Grocery shopping",
            "Coffee with friend",
            "Dinner delivery",
            "Breakfast at cafe",
            "Food court",
            "Restaurant meal"
        ),
        "Transport" to listOf(
            "Taxi ride",
            "Gas/Petrol",
            "Bus fare",
            "Uber",
            "Parking fee",
            "Train ticket",
            "Car maintenance"
        ),
        "Entertainment" to listOf(
            "Movie ticket",
            "Concert ticket",
            "Streaming subscription",
            "Game purchase",
            "Karaoke night",
            "Amusement park",
            "Sports event"
        ),
        "Utilities" to listOf(
            "Electricity bill",
            "Water bill",
            "Internet bill",
            "Phone bill",
            "Gas bill",
            "Electricity payment",
            "Utility payment"
        ),
        "Shopping" to listOf(
            "Clothing purchase",
            "Online shopping",
            "Electronics",
            "Home decoration",
            "Fashion item",
            "Book purchase",
            "Accessories"
        ),
        "Health" to listOf(
            "Doctor visit",
            "Pharmacy",
            "Gym membership",
            "Vitamins",
            "Medical checkup",
            "Dental appointment",
            "Health supplement"
        ),
        "Other" to listOf(
            "Miscellaneous",
            "Gift",
            "Donation",
            "Other expense",
            "Random purchase",
            "Unexpected cost"
        )
    )
    
    /**
     * Generate random expenses for the past N days (default 40 days)
     * Uses actual categories from the database
     * 
     * @param categories List of actual Category objects from database
     * @param days Number of days to generate expenses for (default 40)
     * @param expensesPerDay Average number of expenses per day (default 2)
     * @return List of generated expenses
     */
    fun generateExpensesForPastDays(
        categories: List<Category>,
        days: Int = 40,
        expensesPerDay: Int = 2
    ): List<Expense> {
        if (categories.isEmpty()) {
            throw IllegalArgumentException("Categories list cannot be empty")
        }
        
        val expenses = mutableListOf<Expense>()
        val now = LocalDateTime.now()
        
        for (dayOffset in 0 until days) {
            val date = now.minusDays(dayOffset.toLong())
            
            // Vary number of expenses per day (some days 0-1, some days 3-4)
            val numExpenses = random.nextInt(0, expensesPerDay + 2)
            
            for (i in 0 until numExpenses) {
                // Random hour and minute
                val hour = random.nextInt(6, 24)
                val minute = random.nextInt(0, 60)
                val second = random.nextInt(0, 60)
                
                val expenseDateTime = date
                    .withHour(hour)
                    .withMinute(minute)
                    .withSecond(second)
                
                val category = categories.random()
                val amount = generateRandomAmount()
                val description = getDescriptionForCategory(category.name)
                
                expenses.add(
                    Expense(
                        categoryId = category.id,
                        amount = amount,
                        description = description,
                        date = expenseDateTime.format(DateTimeFormatter.ISO_DATE_TIME),
                        createdAt = expenseDateTime.format(DateTimeFormatter.ISO_DATE_TIME),
                        updatedAt = expenseDateTime.format(DateTimeFormatter.ISO_DATE_TIME)
                    )
                )
            }
        }
        
        return expenses.sortedByDescending { it.date }
    }
    
    /**
     * Generate expenses for a specific date range
     * 
     * @param categories List of actual Category objects from database
     * @param startDate Start date (LocalDateTime)
     * @param endDate End date (LocalDateTime)
     * @param expensesPerDay Average number of expenses per day
     * @return List of generated expenses
     */
    fun generateExpensesForDateRange(
        categories: List<Category>,
        startDate: LocalDateTime,
        endDate: LocalDateTime,
        expensesPerDay: Int = 2
    ): List<Expense> {
        if (categories.isEmpty()) {
            throw IllegalArgumentException("Categories list cannot be empty")
        }
        
        val expenses = mutableListOf<Expense>()
        var currentDate = startDate
        
        while (currentDate.isBefore(endDate)) {
            val numExpenses = random.nextInt(0, expensesPerDay + 2)
            
            for (i in 0 until numExpenses) {
                val hour = random.nextInt(6, 24)
                val minute = random.nextInt(0, 60)
                val second = random.nextInt(0, 60)
                
                val expenseDateTime = currentDate
                    .withHour(hour)
                    .withMinute(minute)
                    .withSecond(second)
                
                val category = categories.random()
                val amount = generateRandomAmount()
                val description = getDescriptionForCategory(category.name)
                
                expenses.add(
                    Expense(
                        categoryId = category.id,
                        amount = amount,
                        description = description,
                        date = expenseDateTime.format(DateTimeFormatter.ISO_DATE_TIME),
                        createdAt = expenseDateTime.format(DateTimeFormatter.ISO_DATE_TIME),
                        updatedAt = expenseDateTime.format(DateTimeFormatter.ISO_DATE_TIME)
                    )
                )
            }
            
            currentDate = currentDate.plusDays(1)
        }
        
        return expenses.sortedByDescending { it.date }
    }
    
    /**
     * Generate specific category-based expenses
     * 
     * @param category Category to generate expenses for
     * @param count Number of expenses to generate
     * @param daysAgo Days in the past to include (default 40)
     * @return List of generated expenses
     */
    fun generateExpensesByCategory(
        category: Category,
        count: Int = 10,
        daysAgo: Int = 40
    ): List<Expense> {
        val expenses = mutableListOf<Expense>()
        val now = LocalDateTime.now()
        
        repeat(count) {
            val daysOffset = random.nextInt(0, daysAgo)
            val hoursOffset = random.nextInt(0, 24)
            val minutesOffset = random.nextInt(0, 60)
            
            val expenseDateTime = now
                .minusDays(daysOffset.toLong())
                .minusHours(hoursOffset.toLong())
                .minusMinutes(minutesOffset.toLong())
            
            val amount = generateRandomAmount()
            val description = getDescriptionForCategory(category.name)
            
            expenses.add(
                Expense(
                    categoryId = category.id,
                    amount = amount,
                    description = description,
                    date = expenseDateTime.format(DateTimeFormatter.ISO_DATE_TIME),
                    createdAt = expenseDateTime.format(DateTimeFormatter.ISO_DATE_TIME),
                    updatedAt = expenseDateTime.format(DateTimeFormatter.ISO_DATE_TIME)
                )
            )
        }
        
        return expenses.sortedByDescending { it.date }
    }
    
    /**
     * Generate a single random expense
     * 
     * @param categories List of actual Category objects from database
     * @param daysAgo Maximum days ago (default 40)
     * @return Generated expense
     */
    fun generateSingleExpense(
        categories: List<Category>,
        daysAgo: Int = 40
    ): Expense {
        if (categories.isEmpty()) {
            throw IllegalArgumentException("Categories list cannot be empty")
        }
        
        val selectedCategory = categories.random()
        val dayOffset = random.nextInt(0, daysAgo)
        val hour = random.nextInt(6, 24)
        val minute = random.nextInt(0, 60)
        
        val expenseDateTime = LocalDateTime.now()
            .minusDays(dayOffset.toLong())
            .withHour(hour)
            .withMinute(minute)
        
        val amount = generateRandomAmount()
        val description = getDescriptionForCategory(selectedCategory.name)
        
        return Expense(
            categoryId = selectedCategory.id,
            amount = amount,
            description = description,
            date = expenseDateTime.format(DateTimeFormatter.ISO_DATE_TIME),
            createdAt = expenseDateTime.format(DateTimeFormatter.ISO_DATE_TIME),
            updatedAt = expenseDateTime.format(DateTimeFormatter.ISO_DATE_TIME)
        )
    }
    
    /**
     * Get description for a category
     */
    private fun getDescriptionForCategory(categoryName: String): String {
        return categoryDescriptions[categoryName]?.random() ?: "Expense"
    }
    
    /**
     * Generate realistic random amount based on category
     * Food/Transport: 5-100
     * Entertainment/Shopping: 10-200
     * Utilities: 20-300
     * Others: 5-150
     */
    private fun generateRandomAmount(): Double {
        val baseAmount = when {
            random.nextDouble() < 0.3 -> random.nextDouble(5.0, 50.0)
            random.nextDouble() < 0.6 -> random.nextDouble(50.0, 150.0)
            random.nextDouble() < 0.8 -> random.nextDouble(150.0, 300.0)
            else -> random.nextDouble(300.0, 1000.0)
        }
        
        // Round to 2 decimal places
        return (baseAmount * 100).toInt() / 100.0
    }
}
