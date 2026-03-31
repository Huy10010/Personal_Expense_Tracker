# Generating Test Data (40+ Days of Expenses)

## Overview

Your Personal Expense Tracker app now has built-in functionality to generate realistic test data spanning 40+ days. This is useful for:

- **Testing**: Verify that your app handles large datasets correctly
- **Demo**: Show features like trends, analytics, and filtering with real-looking data
- **Development**: Test UI components with diverse data scenarios

## How to Generate Test Data

### Method 1: Using the Profile Screen (Easiest)

1. Open your app
2. Navigate to the **Profile** screen (bottom navigation)
3. Tap on **"Generate test data (40 days)"**
4. The app will create ~60-80 random expenses across different categories
5. You'll see a confirmation toast message

That's it! Your home screen will now show expenses from the past 40 days.

### Method 2: Programmatically (From Code)

If you want to generate test data from your code:

```kotlin
import com.example.personalexpensetracker.utils.TestDataGenerationHelper
import com.example.personalexpensetracker.data.models.ExpenseTestDataGenerator

// In your Fragment or Activity:
TestDataGenerationHelper.generateAndInsertTestData(
    expenseRepository = app.expenseRepository,
    context = requireContext(),
    scope = lifecycleScope
)
```

## What Gets Generated

### Test Data Includes:

**40 days** of expense data with:
- **60-80 random expenses** (average 2 per day)
- **8 categories**: Food, Transport, Entertainment, Utilities, Shopping, Health, Education, Other
- **Realistic amounts**: 
  - Small expenses ($5-50): 30%
  - Medium expenses ($50-150): 30%
  - Large expenses ($150-300): 20%
  - Very large expenses ($300-1000): 20%
- **Realistic descriptions**: Each category has sample descriptions
- **Random dates & times**: Spread across the 40 days, with random hours

### Example Categories Generated:

| Category | Sample Descriptions |
|----------|-------------------|
| **Food & Dining** | Lunch at restaurant, Grocery shopping, Coffee with friend, Dinner delivery |
| **Transport** | Taxi ride, Gas/Petrol, Bus fare, Uber, Parking fee |
| **Entertainment** | Movie ticket, Concert ticket, Streaming subscription, Game purchase |
| **Utilities** | Electricity bill, Water bill, Internet bill, Phone bill |
| **Shopping** | Clothing purchase, Online shopping, Electronics, Home decoration |
| **Health** | Doctor visit, Pharmacy, Gym membership, Vitamins |
| **Education** | Course fee, Textbook, Online course, Tuition fee |
| **Other** | Miscellaneous, Gift, Donation |

## Advanced Usage

### Generate Data for Specific Date Range

```kotlin
import com.example.personalexpensetracker.utils.TestDataGenerationHelper
import java.time.LocalDateTime

TestDataGenerationHelper.generateAndInsertTestDataForDateRange(
    expenseRepository = app.expenseRepository,
    context = requireContext(),
    startDate = LocalDateTime.now().minusDays(60),
    endDate = LocalDateTime.now(),
    scope = lifecycleScope
)
```

### Generate Data for Specific Category

```kotlin
TestDataGenerationHelper.generateAndInsertExpensesByCategory(
    expenseRepository = app.expenseRepository,
    context = requireContext(),
    category = ExpenseTestDataGenerator.ExpenseCategory.FOOD,
    count = 20,
    scope = lifecycleScope
)
```

### Generate Single Random Expense

```kotlin
import com.example.personalexpensetracker.data.models.ExpenseTestDataGenerator

val randomExpense = ExpenseTestDataGenerator.generateSingleExpense()
expenseRepository.addExpense(randomExpense)
```

## Files Created/Modified

### New Files:

1. **`data/models/ExpenseTestDataGenerator.kt`** (238 lines)
   - Main data generation logic
   - Generates realistic random expenses
   - Includes category definitions and sample descriptions

2. **`utils/TestDataGenerationHelper.kt`** (107 lines)
   - Helper to integrate test data generation with repository
   - Handles coroutines and UI feedback
   - Provides convenience methods for different scenarios

### Modified Files:

1. **`data/repository/ExpenseRepository.kt`**
   - Added `insertExpenses(expenses: List<Expense>)` method to interface

2. **`data/repository/ExpenseRepositoryImpl.kt`**
   - Implemented `insertExpenses()` to insert multiple expenses at once

3. **`ui/fragments/ProfileFragment.kt`**
   - Added "Generate test data (40 days)" button to settings
   - Integrated `TestDataGenerationHelper`

## Features

✅ **Random & Realistic**: Amounts, times, and dates are randomized
✅ **Multiple Categories**: 8 different expense categories
✅ **Persistence**: Data is saved to Room database, survives app restart
✅ **No Network**: Works completely offline, no API calls
✅ **Async**: Runs on background thread, doesn't freeze UI
✅ **Flexible**: Can generate different amounts of data or specific date ranges
✅ **Seed-based**: Uses timestamp as seed, so results are different each time

## Notes

- The "Generate test data" button is always available (not just in debug builds)
- You can generate test data multiple times - it will add more expenses
- Use "Clear all data" button to delete all expenses and start fresh
- Test data uses ISO-8601 date format internally, just like real expenses
- Generated amounts are rounded to 2 decimal places (currency format)

## Troubleshooting

### Problem: No data appears after generating
- Try refreshing the home screen (pull down or navigate away and back)
- Check that database has write permissions
- Check Logcat for any error messages

### Problem: Too much data generated
- Use "Clear all data" to start over
- Adjust the parameters when calling generation methods:
  ```kotlin
  ExpenseTestDataGenerator.generateExpensesForPastDays(
      days = 10,      // Generate fewer days
      expensesPerDay = 1  // Fewer expenses per day
  )
  ```

### Problem: Want specific dates
- Use the date range method:
  ```kotlin
  TestDataGenerationHelper.generateAndInsertTestDataForDateRange(
      startDate = LocalDateTime.of(2025, 1, 1, 0, 0),
      endDate = LocalDateTime.of(2025, 2, 15, 23, 59),
      ...
  )
  ```

## Next Steps

After generating test data, you can:

1. **View statistics**: Check Summary screen for spending breakdown
2. **Test filtering**: Use date filters in Home screen
3. **Test search**: Search for specific descriptions
4. **Test categories**: View expenses by category
5. **Export data**: (Future feature) Export your test data

---

**Happy testing! 🧪📊**
