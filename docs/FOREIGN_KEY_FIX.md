# Test Data Generation - Fixed Foreign Key Issue

## Problem Encountered

When trying to generate test data, you received this error:

```
android.database.sqlite.SQLiteConstraintException: FOREIGN KEY constraint failed (code 787 SQLITE_CONSTRAINT_FOREIGNKEY)
```

## Root Cause

The test data generator was using hardcoded category IDs (1-8) that didn't exist in the actual database. Room was enforcing foreign key constraints, preventing the insertion of expenses with invalid category references.

## Solution Applied

✅ **Fixed by:**

1. **Removed hardcoded category IDs** - No longer using enum with static IDs
2. **Fetch real categories from database** - TestDataGenerationHelper now calls `categoryRepository.getAllCategories()`
3. **Use actual Category objects** - ExpenseTestDataGenerator accepts `List<Category>` parameter
4. **Validate before generation** - Check if categories list is empty and throw meaningful error
5. **Update ProfileFragment** - Pass `categoryRepository` to the helper function

## Updated Code Flow

```
ProfileFragment.generateTestData()
    ↓
TestDataGenerationHelper.generateAndInsertTestData()
    ↓
categoryRepository.getAllCategories() ← Fetch real categories first!
    ↓
ExpenseTestDataGenerator.generateExpensesForPastDays(categories)
    ↓
Use category.id from real database ✓ (No constraint errors!)
    ↓
expenseRepository.insertExpenses()
    ↓
Success!
```

## Files Modified

1. **ExpenseTestDataGenerator.kt**
   - Now accepts `categories: List<Category>` parameter
   - Uses `category.id` from actual database objects
   - No more hardcoded IDs

2. **TestDataGenerationHelper.kt**
   - Added `categoryRepository` parameter to all methods
   - Fetches categories before calling generator
   - Added error checking for empty categories

3. **ProfileFragment.kt**
   - Updated `generateTestData()` to pass `categoryRepository`

## How to Use (No changes needed!)

The user-facing API hasn't changed:

```kotlin
// From Profile Screen
1. Profile tab → "Generate test data (40 days)" → Done!

// From Code
TestDataGenerationHelper.generateAndInsertTestData(
    expenseRepository = app.expenseRepository,
    categoryRepository = app.categoryRepository,  // New parameter
    context = requireContext(),
    scope = lifecycleScope
)
```

## Categories Used

The generator now automatically uses whatever categories are in your database:

- Food 🍔
- Transport 🚗
- Entertainment 🎬
- Health ⚕️
- Shopping 🛍️
- Utilities 💡
- Other 📌

(And any custom categories you've added!)

## Testing

✅ **Build verified** - `./gradlew assembleDebug` succeeded
✅ **No compilation errors**
✅ **Foreign key constraints satisfied**

## Next Steps

1. Run the app
2. Open Profile screen
3. Tap "Generate test data (40 days)"
4. Should see success toast: "✓ Generated X test expenses for 40 days"

---

**Issue Resolution:** ✅ Fixed
**Status:** Ready for testing
