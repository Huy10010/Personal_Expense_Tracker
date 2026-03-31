package com.example.personalexpensetracker.data.models

object CategoryUtils {
    /**
     * Get a category by name (searches both predefined and custom)
     */
    fun findCategoryByName(name: String, allCategories: List<Category>): Category? {
        return allCategories.find { it.name.equals(name, ignoreCase = true) }
    }

    /**
     * Filter only predefined (default) categories
     */
    fun getPredefinedCategories(allCategories: List<Category>): List<Category> {
        return allCategories.filter { it.isDefault }.sortedBy { it.order }
    }

    /**
     * Filter only custom categories (user-created)
     */
    fun getCustomCategories(allCategories: List<Category>): List<Category> {
        return allCategories.filter { !it.isDefault }.sortedBy { it.name }
    }

    /**
     * Group expenses by category
     */
    fun groupExpensesByCategory(
        expenses: List<Expense>,
        categories: Map<Long, Category>
    ): Map<Category, List<Expense>> {
        return expenses
            .groupBy { it.categoryId }
            .mapKeys { (categoryId, _) -> categories[categoryId] ?: CategoryDefaults.getDefaultCategory() }
    }

    /**
     * Calculate total spending by category
     */
    fun calculateCategoryTotals(
        expenses: List<Expense>,
        categories: Map<Long, Category>
    ): Map<Category, Double> {
        return expenses
            .groupBy { it.categoryId }
            .mapKeys { (categoryId, _) -> categories[categoryId] ?: CategoryDefaults.getDefaultCategory() }
            .mapValues { (_, expenses) -> expenses.sumOf { it.amount } }
    }

    /**
     * Get the most spent category
     */
    fun getMostSpentCategory(
        expenses: List<Expense>,
        categories: Map<Long, Category>
    ): Pair<Category, Double>? {
        val totals = calculateCategoryTotals(expenses, categories)
        return totals.maxByOrNull { it.value }?.let { (category, total) ->
            Pair(category, total)
        }
    }

    /**
     * Get spending breakdown by category (for pie charts)
     */
    fun getCategoryBreakdown(
        expenses: List<Expense>,
        categories: Map<Long, Category>
    ): List<CategorySpendingInfo> {
        val totals = calculateCategoryTotals(expenses, categories)
        val total = totals.values.sum()

        return if (total > 0) {
            totals
                .map { (category, amount) ->
                    CategorySpendingInfo(
                        category = category,
                        amount = amount,
                        percentage = (amount / total) * 100
                    )
                }
                .sortedByDescending { it.amount }
        } else {
            emptyList()
        }
    }
}

/**
 * Data class for category spending information (used in charts)
 */
data class CategorySpendingInfo(
    val category: Category,
    val amount: Double,
    val percentage: Double
)
