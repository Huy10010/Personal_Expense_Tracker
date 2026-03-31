# Implementation Guide

## Overview
This document provides step-by-step guidance for implementing the Personal Expense Tracker app based on the design specification.

## Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- Kotlin 1.9+
- Gradle 8.0+
- Basic understanding of:
  - Jetpack Compose
  - Room Database
  - Kotlin Coroutines
  - MVVM architecture

## Implementation Order

### Phase 1: Foundation (Data Layer)
1. Add Room dependencies to `build.gradle.kts`
2. Create data models (Expense, Category entities)
3. Create Room DAOs (ExpenseDao, CategoryDao)
4. Create AppDatabase
5. Implement Repository classes
6. Set up database initialization with predefined categories

### Phase 2: Business Logic (ViewModels)
7. Create ViewModel for Home screen
8. Create ViewModel for Add Expense screen
9. Create ViewModel for Summary screen
10. Create ViewModel for Profile screen
11. Add input validation utilities
12. Add calculation utilities (sums, trends, etc.)

### Phase 3: UI (Presentation Layer)
13. Create UI components (reusable Compose components)
14. Implement Home screen
15. Implement Add Expense screen
16. Implement Summary screen (with chart integration)
17. Implement Profile screen
18. Update navigation in MainActivity

### Phase 4: Testing & Polish
19. Write unit tests for repositories
20. Write ViewModel tests
21. Write UI component preview tests
22. Integration testing on device
23. Performance optimization
24. Bug fixes and refinements

## Detailed Steps

### Step 1: Update build.gradle.kts

Add these dependencies:

```kotlin
dependencies {
    // Existing dependencies...
    
    // Room Database
    val roomVersion = "2.6.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    ksp("androidx.room:room-compiler:$roomVersion")
    
    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.1")
    
    // Lifecycle
    val lifecycleVersion = "2.7.0"
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:$lifecycleVersion")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:$lifecycleVersion")
    
    // Charts
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")
    
    // Testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.mockito.kotlin:mockito-kotlin:5.1.0")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.1")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("com.google.devtools.ksp") version "1.9.22-1.0.17"
}
```

### Step 2: Create Data Models

**File: `data/models/Expense.kt`**
```kotlin
package com.example.personalexpensetracker.data.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "expenses",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["name"],
            childColumns = ["categoryName"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("date"),
        Index("categoryName")
    ]
)
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val categoryName: String,
    val description: String = "",
    val date: Long,
    val createdAt: Long = System.currentTimeMillis()
)
```

**File: `data/models/Category.kt`**
```kotlin
package com.example.personalexpensetracker.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey
    val name: String,
    val color: String,
    val isPredefined: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
```

### Step 3: Create DAOs

**File: `data/database/dao/ExpenseDao.kt`**
```kotlin
package com.example.personalexpensetracker.data.database.dao

import androidx.room.*
import com.example.personalexpensetracker.data.models.Expense
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: Expense): Long

    @Update
    suspend fun update(expense: Expense)

    @Delete
    suspend fun delete(expense: Expense)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun getAllExpenses(): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getExpensesByDateRange(startDate: Long, endDate: Long): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE categoryName = :categoryName ORDER BY date DESC")
    fun getExpensesByCategory(categoryName: String): Flow<List<Expense>>

    @Query("SELECT * FROM expenses WHERE id = :id")
    suspend fun getExpenseById(id: Long): Expense?

    @Query("SELECT SUM(amount) FROM expenses WHERE date BETWEEN :startDate AND :endDate")
    suspend fun getTotalSpent(startDate: Long, endDate: Long): Double?

    @Query("SELECT * FROM expenses WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    suspend fun getExpensesByDateRangeAsList(startDate: Long, endDate: Long): List<Expense>
}
```

**File: `data/database/dao/CategoryDao.kt`**
```kotlin
package com.example.personalexpensetracker.data.database.dao

import androidx.room.*
import com.example.personalexpensetracker.data.models.Category
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: Category)

    @Delete
    suspend fun delete(category: Category)

    @Query("DELETE FROM categories WHERE name = :name")
    suspend fun deleteByName(name: String)

    @Query("SELECT * FROM categories ORDER BY name ASC")
    fun getAllCategories(): Flow<List<Category>>

    @Query("SELECT * FROM categories WHERE isPredefined = 1 ORDER BY name ASC")
    fun getPredefinedCategories(): Flow<List<Category>>

    @Query("SELECT * FROM categories WHERE name = :name")
    suspend fun getCategoryByName(name: String): Category?
}
```

### Step 4: Create AppDatabase

**File: `data/database/AppDatabase.kt`**
```kotlin
package com.example.personalexpensetracker.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.personalexpensetracker.data.database.dao.CategoryDao
import com.example.personalexpensetracker.data.database.dao.ExpenseDao
import com.example.personalexpensetracker.data.models.Category
import com.example.personalexpensetracker.data.models.Expense

@Database(
    entities = [Expense::class, Category::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        @Volatile
        private var Instance: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context,
                    AppDatabase::class.java,
                    "expense_tracker.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { Instance = it }
            }
        }
    }
}
```

### Step 5: Create Repositories

**File: `data/repository/ExpenseRepository.kt`** (Interface)
```kotlin
package com.example.personalexpensetracker.data.repository

import com.example.personalexpensetracker.data.models.Expense
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    suspend fun addExpense(expense: Expense): Long
    suspend fun updateExpense(expense: Expense)
    suspend fun deleteExpense(id: Long)
    fun getAllExpenses(): Flow<List<Expense>>
    fun getExpensesByDateRange(startDate: Long, endDate: Long): Flow<List<Expense>>
    fun getExpensesByCategory(categoryName: String): Flow<List<Expense>>
    suspend fun getExpenseById(id: Long): Expense?
    suspend fun getTotalSpent(startDate: Long, endDate: Long): Double
    suspend fun getExpensesByDateRangeAsList(startDate: Long, endDate: Long): List<Expense>
}
```

**File: `data/repository/ExpenseRepositoryImpl.kt`** (Implementation)
```kotlin
package com.example.personalexpensetracker.data.repository

import com.example.personalexpensetracker.data.database.dao.ExpenseDao
import com.example.personalexpensetracker.data.models.Expense
import kotlinx.coroutines.flow.Flow

class ExpenseRepositoryImpl(
    private val expenseDao: ExpenseDao
) : ExpenseRepository {
    override suspend fun addExpense(expense: Expense): Long {
        return expenseDao.insert(expense)
    }

    override suspend fun updateExpense(expense: Expense) {
        expenseDao.update(expense)
    }

    override suspend fun deleteExpense(id: Long) {
        expenseDao.deleteById(id)
    }

    override fun getAllExpenses(): Flow<List<Expense>> {
        return expenseDao.getAllExpenses()
    }

    override fun getExpensesByDateRange(
        startDate: Long,
        endDate: Long
    ): Flow<List<Expense>> {
        return expenseDao.getExpensesByDateRange(startDate, endDate)
    }

    override fun getExpensesByCategory(categoryName: String): Flow<List<Expense>> {
        return expenseDao.getExpensesByCategory(categoryName)
    }

    override suspend fun getExpenseById(id: Long): Expense? {
        return expenseDao.getExpenseById(id)
    }

    override suspend fun getTotalSpent(startDate: Long, endDate: Long): Double {
        return expenseDao.getTotalSpent(startDate, endDate) ?: 0.0
    }

    override suspend fun getExpensesByDateRangeAsList(
        startDate: Long,
        endDate: Long
    ): List<Expense> {
        return expenseDao.getExpensesByDateRangeAsList(startDate, endDate)
    }
}
```

### Step 6: Continue with CategoryRepository

(Similar pattern to ExpenseRepository)

### Step 7-10: Create ViewModels

Follow the same pattern as shown in the design spec, using StateFlow and Flow collectors.

### Step 11-18: Create UI Screens and Components

Implement Compose screens using the design specification as reference.

## Key Implementation Tips

### Tip 1: Database Initialization
```kotlin
// In Application class or MainActivity
private fun initializeDatabase() {
    val db = AppDatabase.getDatabase(this)
    viewModelScope.launch {
        db.categoryDao().seedPredefinedCategories()
    }
}
```

### Tip 2: Date Handling
```kotlin
// Convert date picker result to timestamp
val selectedDateMillis = datePickerState.selectedDateMillis ?: System.currentTimeMillis()

// Calculate date ranges
fun getStartOfDay(timestamp: Long): Long {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = timestamp
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.timeInMillis
}
```

### Tip 3: StateFlow Best Practices
```kotlin
class HomeViewModel(private val repository: ExpenseRepository) : ViewModel() {
    private val _expenses = MutableStateFlow<List<Expense>>(emptyList())
    val expenses: StateFlow<List<Expense>> = _expenses.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllExpenses().collect { expenses ->
                _expenses.value = expenses
            }
        }
    }
}
```

### Tip 4: Compose State Observation
```kotlin
@Composable
fun HomeScreen(viewModel: HomeViewModel) {
    val expenses by viewModel.expenses.collectAsState()
    
    LazyColumn {
        items(expenses) { expense ->
            ExpenseListItem(expense)
        }
    }
}
```

## Testing Strategy

### Unit Tests (Repository Layer)
- Test CRUD operations
- Test query filters
- Mock DAO with test data

### ViewModel Tests
- Test state transitions
- Test business logic
- Use `Turbine` for Flow testing

### UI Tests
- Compose preview tests
- Integration tests on device
- Test navigation between screens

## Common Issues & Solutions

### Issue: Database doesn't exist error
**Solution:** Ensure Room dependency is added, KSP compiler is configured, and build passes

### Issue: StateFlow not updating UI
**Solution:** Verify `collectAsState()` is used, ViewModel scope is active, and data changes are emitted

### Issue: Date range queries return empty
**Solution:** Check timestamp format, date range calculation, and database indices

## Debugging Tools

1. **Database Inspector** (Android Studio)
   - Tools → App Inspection → Database Inspector
   - Query and inspect tables in real-time

2. **Logcat**
   - Filter by package name
   - Use Timber for structured logging

3. **Compose Layout Inspector**
   - Tools → Layout Inspector
   - Inspect composition hierarchy

## Performance Optimization

1. Add indices on frequently queried columns (done in schema)
2. Use pagination for large expense lists
3. Cache calculations in ViewModel
4. Profile with Android Profiler before release

## Next Steps

1. Start with Phase 1 (Data Layer)
2. Test database operations with emulator
3. Move to Phase 2 (ViewModels)
4. Implement Phase 3 (UI)
5. Complete Phase 4 (Testing)

---

**For detailed specifications, see DESIGN_SPEC.md**  
**For architecture details, see ARCHITECTURE.md**
