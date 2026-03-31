# Personal Expense Tracker - Developer User Manual

## Table of Contents

1. [Introduction](#introduction)
2. [Getting Started](#getting-started)
3. [Project Structure](#project-structure)
4. [Core Features](#core-features)
5. [Development Workflow](#development-workflow)
6. [Testing & Test Data](#testing--test-data)
7. [Database & Models](#database--models)
8. [API & Repositories](#api--repositories)
9. [UI & Fragments](#ui--fragments)
10. [ViewModels & State Management](#viewmodels--state-management)
11. [Debugging & Troubleshooting](#debugging--troubleshooting)
12. [Build & Deployment](#build--deployment)
13. [Code Style & Best Practices](#code-style--best-practices)
14. [Common Tasks](#common-tasks)

---

## Introduction

Personal Expense Tracker is an Android application built with **Kotlin**, **Jetpack Compose/XML**, and **Room Database**. It follows the **MVVM** architecture pattern with a **Repository** pattern for data access.

### Tech Stack

- **Language:** Kotlin 1.9+
- **Android Min SDK:** 24
- **Target SDK:** 35
- **Architecture:** MVVM + Repository Pattern
- **Database:** Room 2.6.1+
- **State Management:** StateFlow + Coroutines
- **UI:** XML Layouts with Material Design 3
- **Build Tool:** Gradle (AGP 8.0+)

---

## Getting Started

### Prerequisites

- Android Studio Koala or later
- JDK 11+
- Git
- 5GB free disk space

### Clone & Setup

```bash
# Clone the repository
git clone <repository-url>
cd PersonalExpenseTracker

# Sync Gradle
./gradlew sync

# Build debug APK
./gradlew assembleDebug

# Run on emulator/device
./gradlew installDebug
```

### Verify Installation

```bash
# Check Kotlin compilation
./gradlew compileDebugKotlin

# Run unit tests
./gradlew testDebug

# Check code style
./gradlew lint
```

---

## Project Structure

```
PersonalExpenseTracker/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/personalexpensetracker/
│   │   │   ├── PersonalExpenseTrackerApplication.kt          # App initialization
│   │   │   ├── MainActivity.kt                               # Main activity
│   │   │   │
│   │   │   ├── data/
│   │   │   │   ├── database/
│   │   │   │   │   ├── AppDatabase.kt                        # Room database config
│   │   │   │   │   └── dao/
│   │   │   │   │       ├── ExpenseDao.kt                     # Expense queries
│   │   │   │   │       └── CategoryDao.kt                    # Category queries
│   │   │   │   │
│   │   │   │   ├── models/
│   │   │   │   │   ├── Expense.kt                            # Expense entity
│   │   │   │   │   ├── Category.kt                           # Category entity
│   │   │   │   │   ├── ExpenseTestDataGenerator.kt           # Test data factory
│   │   │   │   │   └── CategoryUtils.kt                      # Category helpers
│   │   │   │   │
│   │   │   │   └── repository/
│   │   │   │       ├── ExpenseRepository.kt                  # Expense interface
│   │   │   │       ├── ExpenseRepositoryImpl.kt               # Expense implementation
│   │   │   │       ├── CategoryRepository.kt                 # Category interface
│   │   │   │       └── CategoryRepositoryImpl.kt              # Category implementation
│   │   │   │
│   │   │   ├── presentation/
│   │   │   │   └── viewmodels/
│   │   │   │       ├── HomeViewModel.kt                      # Home screen logic
│   │   │   │       ├── AddExpenseViewModel.kt                # Add expense logic
│   │   │   │       ├── SummaryViewModel.kt                   # Summary/analytics logic
│   │   │   │       └── ProfileViewModel.kt                   # Profile/settings logic
│   │   │   │
│   │   │   ├── ui/
│   │   │   │   ├── fragments/
│   │   │   │   │   ├── HomeFragment.kt                       # Home screen (expenses list)
│   │   │   │   │   ├── AddExpenseFragment.kt                 # Add/edit expense screen
│   │   │   │   │   ├── SummaryFragment.kt                    # Analytics screen
│   │   │   │   │   ├── ProfileFragment.kt                    # Settings screen
│   │   │   │   │   └── OnboardFragment.kt                    # Onboarding (optional)
│   │   │   │   │
│   │   │   │   ├── adapters/
│   │   │   │   │   ├── ExpenseAdapter.kt                     # Expense list adapter
│   │   │   │   │   ├── SettingsAdapter.kt                    # Settings list adapter
│   │   │   │   │   └── TopSpendingAdapter.kt                 # Top spending adapter
│   │   │   │   │
│   │   │   │   └── theme/
│   │   │   │       └── Theme files
│   │   │   │
│   │   │   └── utils/
│   │   │       └── TestDataGenerationHelper.kt               # Test data utilities
│   │   │
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   ├── activity_main.xml
│   │   │   │   ├── fragment_home.xml
│   │   │   │   ├── fragment_add_expense.xml
│   │   │   │   ├── fragment_summary.xml
│   │   │   │   └── fragment_profile.xml
│   │   │   │
│   │   │   ├── drawable/      # Icons & images
│   │   │   ├── values/        # Colors, strings, dimensions
│   │   │   ├── menu/          # Navigation menus
│   │   │   └── navigation/    # Navigation graphs
│   │   │
│   │   └── AndroidManifest.xml
│   │
│   ├── build.gradle.kts        # App-level Gradle config
│   └── proguard-rules.pro      # ProGuard rules
│
├── docs/                        # Documentation
│   ├── 01_REQUIREMENTS.md       # Feature requirements
│   ├── 02_TECHNICAL_DESIGN.md   # Technical design
│   ├── 03_ARCHITECTURE.md       # Architecture overview
│   ├── 04_DESIGN_SPEC.md        # UI/UX specifications
│   ├── 05_IMPLEMENTATION_GUIDE.md
│   ├── 06_VERIFICATION_DOCS.md  # Testing guide
│   ├── TEST_DATA_GENERATION.md  # Test data guide
│   └── FOREIGN_KEY_FIX.md       # Known issues & fixes
│
├── build.gradle.kts             # Root Gradle config
├── settings.gradle.kts          # Gradle settings
├── gradlew / gradlew.bat        # Gradle wrapper
└── README.md                    # Project README
```

---

## Core Features

### 1. Home Screen (HomeFragment)

**Location:** `ui/fragments/HomeFragment.kt`

**Features:**
- Display list of all expenses (sorted by date, newest first)
- Filter by date range
- Search expenses by description
- Delete individual expenses
- Quick add button

**Key Methods:**
```kotlin
// In HomeViewModel
fun getExpenses(): Flow<List<Expense>>
fun deleteExpense(expense: Expense)
fun searchExpenses(query: String): Flow<List<Expense>>
fun getExpensesByDateRange(start: String, end: String): Flow<List<Expense>>
```

### 2. Add Expense Screen (AddExpenseFragment)

**Location:** `ui/fragments/AddExpenseFragment.kt`

**Features:**
- Add new expense with amount, description, category, date
- Edit existing expense
- Category selection
- Date/time picker
- Form validation

**Key Methods:**
```kotlin
// In AddExpenseViewModel
fun saveExpense(expense: Expense)
fun updateExpense(expense: Expense)
fun validateExpense(expense: Expense): Boolean
```

### 3. Summary Screen (SummaryFragment)

**Location:** `ui/fragments/SummaryFragment.kt`

**Features:**
- Total spending overview
- Category breakdown (pie chart)
- Top spending categories
- Spending trends by period
- Period selection (Week/Month/Year)

**Key Methods:**
```kotlin
// In SummaryViewModel
fun getTotalSpending(): Flow<Double>
fun getCategoryBreakdown(): Flow<List<CategorySpendingInfo>>
fun getSpendingByPeriod(period: String): Flow<Double>
```

### 4. Profile Screen (ProfileFragment)

**Location:** `ui/fragments/ProfileFragment.kt`

**Features:**
- User profile display
- Settings options
- Clear all data (destructive)
- **Generate test data (40 days)** ← For development

**Key Methods:**
```kotlin
// In ProfileViewModel
fun clearAllData()
fun generateTestData()
```

---

## Development Workflow

### Adding a New Feature

#### Step 1: Create the Model/Entity

```kotlin
// data/models/YourModel.kt
@Entity(tableName = "your_table")
data class YourModel(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val amount: Double
)
```

#### Step 2: Create DAO

```kotlin
// data/database/dao/YourModelDao.kt
@Dao
interface YourModelDao {
    @Insert
    suspend fun insert(model: YourModel): Long
    
    @Query("SELECT * FROM your_table")
    fun getAll(): Flow<List<YourModel>>
}
```

#### Step 3: Update Database

```kotlin
// data/database/AppDatabase.kt
@Database(
    entities = [Expense::class, Category::class, YourModel::class],  // Add here
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun yourModelDao(): YourModelDao  // Add here
}
```

#### Step 4: Create Repository Interface & Implementation

```kotlin
// data/repository/YourRepository.kt
interface YourRepository {
    suspend fun add(model: YourModel): Long
    fun getAll(): Flow<List<YourModel>>
}

// data/repository/YourRepositoryImpl.kt
class YourRepositoryImpl(private val dao: YourModelDao) : YourRepository {
    override suspend fun add(model: YourModel): Long = dao.insert(model)
    override fun getAll(): Flow<List<YourModel>> = dao.getAll()
}
```

#### Step 5: Create ViewModel

```kotlin
// presentation/viewmodels/YourViewModel.kt
class YourViewModel(
    private val repository: YourRepository
) : ViewModel() {
    val items = repository.getAll()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    
    fun addItem(model: YourModel) {
        viewModelScope.launch {
            repository.add(model)
        }
    }
}
```

#### Step 6: Create UI Fragment

```kotlin
// ui/fragments/YourFragment.kt
class YourFragment : Fragment() {
    private lateinit var viewModel: YourViewModel
    private var _binding: FragmentYourBinding? = null
    private val binding get() = _binding!!
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        viewModel.items.observe(viewLifecycleOwner) { items ->
            // Update UI
        }
    }
}
```

---

## Testing & Test Data

### Running Tests

```bash
# Unit tests
./gradlew testDebug

# Instrumented tests
./gradlew connectedAndroidTest

# Lint checks
./gradlew lint

# All checks
./gradlew check
```

### Generating Test Data

#### Quick Method (UI)

1. Open app → Profile screen
2. Tap "Generate test data (40 days)"
3. Done! 60-80 expenses created across 7 categories

#### Programmatic Method

```kotlin
import com.example.personalexpensetracker.utils.TestDataGenerationHelper

// In your code
val app = (context.applicationContext as PersonalExpenseTrackerApplication)
TestDataGenerationHelper.generateAndInsertTestData(
    expenseRepository = app.expenseRepository,
    categoryRepository = app.categoryRepository,
    context = context,
    scope = lifecycleScope
)
```

#### Advanced: Custom Date Range

```kotlin
import java.time.LocalDateTime

TestDataGenerationHelper.generateAndInsertTestDataForDateRange(
    expenseRepository = app.expenseRepository,
    categoryRepository = app.categoryRepository,
    context = context,
    startDate = LocalDateTime.of(2025, 1, 1, 0, 0),
    endDate = LocalDateTime.of(2025, 3, 31, 23, 59),
    scope = lifecycleScope
)
```

**For more details, see:** `docs/TEST_DATA_GENERATION.md`

---

## Database & Models

### Expense Model

```kotlin
@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val categoryId: Long,           // Foreign key
    val amount: Double,              // Amount in currency
    val description: String = "",    // Optional description
    val date: String,                // ISO-8601 format
    val createdAt: String,           // Timestamp
    val updatedAt: String            // Last modified
)
```

### Category Model

```kotlin
@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,               // "Food", "Transport", etc.
    val icon: String = "📁",        // Unicode emoji
    val colorHex: String = "#036b61", // Color for UI
    val isDefault: Boolean = false,  // Predefined or custom
    val order: Int = 0               // Display order
)
```

### Predefined Categories

```
1. Food 🍔 (#FF6B6B)
2. Transport 🚗 (#4ECDC4)
3. Entertainment 🎬 (#FFE66D)
4. Health ⚕️ (#95E1D3)
5. Shopping 🛍️ (#F38181)
6. Utilities 💡 (#AA96DA)
7. Other 📌 (#FCBAD3)
```

### Database Operations

```kotlin
// Get all expenses
val expenses = expenseRepository.getAllExpenses()

// Get by date range
val rangeExpenses = expenseRepository.getExpensesByDateRange(startDate, endDate)

// Get by category
val categoryExpenses = expenseRepository.getExpensesByCategory(categoryId)

// Get reactive stream
expenseRepository.getAllExpensesFlow().collect { expenses ->
    // Auto-update when data changes
}

// Calculate totals
val total = expenseRepository.getTotalSpending()
val categoryTotal = expenseRepository.getTotalSpendingByCategory(categoryId)

// Search
expenseRepository.searchExpensesByDescription(query).collect { results ->
    // Search results
}
```

---

## API & Repositories

### ExpenseRepository Interface

```kotlin
interface ExpenseRepository {
    suspend fun addExpense(expense: Expense): Long
    suspend fun insertExpenses(expenses: List<Expense>)
    suspend fun updateExpense(expense: Expense)
    suspend fun deleteExpense(expense: Expense)
    suspend fun deleteExpenseById(expenseId: Long)
    suspend fun getExpenseById(expenseId: Long): Expense?
    fun getAllExpensesFlow(): Flow<List<Expense>>
    suspend fun getAllExpenses(): List<Expense>
    fun getExpensesByCategoryFlow(categoryId: Long): Flow<List<Expense>>
    suspend fun getExpensesByCategory(categoryId: Long): List<Expense>
    suspend fun getExpensesByDateRange(startDate: String, endDate: String): List<Expense>
    fun getExpensesByDateRangeFlow(startDate: String, endDate: String): Flow<List<Expense>>
    suspend fun getTotalSpending(): Double
    suspend fun getTotalSpendingByCategory(categoryId: Long): Double
    suspend fun getTotalSpendingByDateRange(startDate: String, endDate: String): Double
    suspend fun getExpenseCount(): Int
    fun searchExpensesByDescription(query: String): Flow<List<Expense>>
    suspend fun deleteAllExpenses()
}
```

### CategoryRepository Interface

```kotlin
interface CategoryRepository {
    suspend fun addCategory(category: Category): Long
    suspend fun updateCategory(category: Category)
    suspend fun deleteCategory(category: Category)
    suspend fun getCategoryById(categoryId: Long): Category?
    fun getAllCategoriesFlow(): Flow<List<Category>>
    suspend fun getAllCategories(): List<Category>
    suspend fun getPredefinedCategories(): List<Category>
}
```

### Using Repositories in ViewModels

```kotlin
class HomeViewModel(
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {
    
    val expenses = expenseRepository.getAllExpensesFlow()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    
    val categories = categoryRepository.getAllCategoriesFlow()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    
    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            expenseRepository.deleteExpense(expense)
        }
    }
}
```

---

## UI & Fragments

### Fragment Lifecycle

```kotlin
class YourFragment : Fragment() {
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate layout
        _binding = YourFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Setup UI, observers, listeners
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null  // Prevent memory leaks
    }
}
```

### Working with RecyclerView

```kotlin
// Create adapter
val adapter = ExpenseAdapter(
    expenses = mutableListOf(),
    onDelete = { expense -> viewModel.deleteExpense(expense) },
    onEdit = { expense -> navigateToEdit(expense) }
)

// Setup RecyclerView
binding.rvExpenses.apply {
    layoutManager = LinearLayoutManager(context)
    adapter = adapter
}

// Observe data
viewModel.expenses.observe(viewLifecycleOwner) { expenses ->
    adapter.submitList(expenses)
}
```

### Navigation Between Fragments

```kotlin
// From HomeFragment to AddExpenseFragment
findNavController().navigate(R.id.action_home_to_addExpense)

// With arguments
val bundle = Bundle().apply {
    putLong("expenseId", expenseId)
}
findNavController().navigate(R.id.action_home_to_addExpense, bundle)

// Back navigation
findNavController().navigateUp()
```

---

## ViewModels & State Management

### ViewModel Pattern

```kotlin
class YourViewModel(
    private val repository: YourRepository
) : ViewModel() {
    
    // Mutable state
    private val _uiState = MutableStateFlow(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()
    
    // Data flow
    val data = repository.getData()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    
    // Events
    private val _events = MutableSharedFlow<Event>()
    val events: SharedFlow<Event> = _events.asSharedFlow()
    
    fun doSomething() {
        viewModelScope.launch {
            try {
                _uiState.value = UiState.Loading
                repository.doWork()
                _uiState.value = UiState.Success
                _events.emit(Event.ShowToast("Success!"))
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "Unknown error")
            }
        }
    }
}

sealed class UiState {
    object Loading : UiState()
    object Success : UiState()
    data class Error(val message: String) : UiState()
}

sealed class Event {
    data class ShowToast(val message: String) : Event()
}
```

### Observing StateFlow in Fragment

```kotlin
// Lifecycle-safe observation
viewModel.uiState.observe(viewLifecycleOwner) { state ->
    when (state) {
        is UiState.Loading -> showLoading()
        is UiState.Success -> showContent()
        is UiState.Error -> showError(state.message)
    }
}

// Or using collectLatest
lifecycleScope.launch {
    repeatOnLifecycle(Lifecycle.State.STARTED) {
        viewModel.uiState.collectLatest { state ->
            // Handle state
        }
    }
}
```

### Creating ViewModel Factories

```kotlin
class HomeViewModelFactory(
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository
) : ViewModelProvider.Factory {
    
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            HomeViewModel(expenseRepository, categoryRepository) as T
        } else {
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

// Usage in Fragment
val factory = HomeViewModelFactory(app.expenseRepository, app.categoryRepository)
viewModel = ViewModelProvider(this, factory)[HomeViewModel::class.java]
```

---

## Debugging & Troubleshooting

### Common Issues & Solutions

#### Issue 1: Foreign Key Constraint Failed

**Error:**
```
android.database.sqlite.SQLiteConstraintException: 
FOREIGN KEY constraint failed
```

**Cause:** Trying to insert expense with invalid category ID

**Solution:**
- Always use categories fetched from database
- Use `ExpenseTestDataGenerator` which handles this automatically
- See `docs/FOREIGN_KEY_FIX.md`

#### Issue 2: Data Not Showing in UI

**Debugging steps:**
```kotlin
// 1. Check if data exists in database
val count = expenseRepository.getExpenseCount()
Log.d("DEBUG", "Expense count: $count")

// 2. Check if Flow is emitting
viewModel.expenses.collect { expenses ->
    Log.d("DEBUG", "Expenses: ${expenses.size}")
}

// 3. Check adapter update
adapter.submitList(newList)
Log.d("DEBUG", "Adapter updated with ${newList.size} items")
```

#### Issue 3: Memory Leaks in Fragments

**Prevention:**
```kotlin
override fun onDestroyView() {
    super.onDestroyView()
    _binding = null  // Always do this!
}
```

#### Issue 4: Coroutines Not Completing

**Debugging:**
```kotlin
viewModelScope.launch {
    try {
        val result = repository.getData()
        Log.d("DEBUG", "Got result: $result")
    } catch (e: Exception) {
        Log.e("ERROR", "Failed:", e)
    }
}
```

### Logcat Filtering

```bash
# View only app logs
adb logcat com.example.personalexpensetracker:V

# View errors only
adb logcat com.example.personalexpensetracker:E

# Clear logs
adb logcat -c

# Save logs to file
adb logcat > logs.txt
```

### Database Inspection

```bash
# View database using Android Studio
1. Device File Explorer → /data/data/com.example.personalexpensetracker/databases/
2. Download pet_tracker_database
3. Open with DB Browser for SQLite
```

---

## Build & Deployment

### Building APKs

```bash
# Debug APK (for testing)
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk

# Release APK (for distribution)
./gradlew assembleRelease
# Output: app/build/outputs/apk/release/app-release.apk
```

### Installing on Device

```bash
# Install and run
./gradlew installDebug

# Install only
adb install app/build/outputs/apk/debug/app-debug.apk

# Uninstall
adb uninstall com.example.personalexpensetracker
```

### Clean Build

```bash
# Clean build cache
./gradlew clean

# Full rebuild
./gradlew clean assembleDebug

# Clean specific build type
./gradlew cleanDebugBuildCache
```

### Gradle Tasks

```bash
# Build APK
./gradlew build

# Run tests
./gradlew test

# Lint checks
./gradlew lint

# Dependency check
./gradlew dependencies

# Task list
./gradlew tasks
```

---

## Code Style & Best Practices

### Naming Conventions

```kotlin
// Classes: PascalCase
class ExpenseRepository { }

// Functions: camelCase
fun getTotalSpending(): Double { }

// Variables: camelCase
val userName: String = ""
var userAge: Int = 0

// Constants: UPPER_SNAKE_CASE
companion object {
    const val DEFAULT_AMOUNT = 0.0
    const val TAG = "ExpenseTracker"
}

// Layout files: snake_case
fragment_home.xml
item_expense.xml

// Drawable files: ic_noun_verb.xml
ic_plus_button.xml
ic_trash_icon.xml
```

### Kotlin Style Guide

```kotlin
// ✅ Good
class HomeViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {
    val expenses = repository.getAll()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
}

// ❌ Bad
class HomeViewModel : ViewModel(){
    var expenses: StateFlow<List<Expense>>? = null
}
```

### Documentation

```kotlin
/**
 * Adds a new expense to the database
 * 
 * @param expense The expense to add
 * @return The ID of the newly created expense
 * @throws IllegalArgumentException if expense is invalid
 */
suspend fun addExpense(expense: Expense): Long

// Simple comment for clarity
val filteredExpenses = expenses.filter { it.amount > 100 } // Only large expenses
```

### Error Handling

```kotlin
// ✅ Good: Handle errors properly
viewModelScope.launch {
    try {
        val result = repository.getData()
        _uiState.value = UiState.Success(result)
    } catch (e: IOException) {
        _uiState.value = UiState.Error("Network error")
    } catch (e: Exception) {
        _uiState.value = UiState.Error("Unknown error")
    }
}

// ❌ Bad: Swallow errors
viewModelScope.launch {
    try {
        repository.getData()
    } catch (e: Exception) {
        // Ignored
    }
}
```

---

## Common Tasks

### Task 1: Add a New Expense Category

```kotlin
// 1. Update CategoryDefaults in Category.kt
object CategoryDefaults {
    val PREDEFINED_CATEGORIES = listOf(
        // ... existing categories ...
        Category(
            name = "Insurance",
            icon = "🛡️",
            colorHex = "#FF00FF",
            isDefault = true,
            order = 7
        )
    )
}

// 2. Clear app data or increment database version
// 3. Rebuild and run
./gradlew installDebug
```

### Task 2: Add a New Filter to Home Screen

```kotlin
// 1. Add method to ViewModel
class HomeViewModel(/* ... */) {
    fun filterByCategory(categoryId: Long): Flow<List<Expense>> {
        return repository.getExpensesByCategoryFlow(categoryId)
    }
}

// 2. Update Fragment UI
binding.spinnerCategory.setOnItemSelectedListener { category ->
    viewModel.filterByCategory(category.id)
}

// 3. Observe filtered results
viewModel.filteredExpenses.observe(viewLifecycleOwner) { expenses ->
    adapter.submitList(expenses)
}
```

### Task 3: Modify Database Schema

```kotlin
// 1. Add new field to entity
@Entity(tableName = "expenses")
data class Expense(
    // ... existing fields ...
    val notes: String = "",  // New field
    val tags: String = ""    // New field
)

// 2. Increment database version
@Database(
    entities = [Expense::class, Category::class],
    version = 2,  // ← Change this
    exportSchema = false
)

// 3. Create migration
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE expenses ADD COLUMN notes TEXT DEFAULT ''")
        database.execSQL("ALTER TABLE expenses ADD COLUMN tags TEXT DEFAULT ''")
    }
}

// 4. Add migration to database
Room.databaseBuilder(
    context,
    AppDatabase::class.java,
    "pet_tracker_database"
)
    .addMigrations(MIGRATION_1_2)
    .build()
```

### Task 4: Add Unit Test

```kotlin
// src/test/java/...YourTest.kt
@RunWith(RobolectricTestRunner::class)
class HomeViewModelTest {
    
    private lateinit var viewModel: HomeViewModel
    private val expenseRepository = mockk<ExpenseRepository>(relaxed = true)
    private val categoryRepository = mockk<CategoryRepository>(relaxed = true)
    
    @Before
    fun setup() {
        viewModel = HomeViewModel(expenseRepository, categoryRepository)
    }
    
    @Test
    fun testGetExpenses() = runTest {
        // Arrange
        val mockExpenses = listOf(
            Expense(id = 1, categoryId = 1, amount = 100.0, date = "2025-03-30T10:00:00"),
            Expense(id = 2, categoryId = 2, amount = 50.0, date = "2025-03-29T15:00:00")
        )
        coEvery { expenseRepository.getAllExpenses() } returns mockExpenses
        
        // Act
        val result = viewModel.expenses.value
        
        // Assert
        assertEquals(2, result.size)
    }
}
```

### Task 5: Test New Feature with Test Data

```bash
# 1. Run app
./gradlew installDebug

# 2. Open app → Profile
# 3. Tap "Generate test data (40 days)"
# 4. View Home, Summary, etc. with populated data
# 5. Test new feature
# 6. Verify no crashes, proper filtering, etc.
```

---

## Quick Reference

### Key Files to Know

| File | Purpose |
|------|---------|
| `AppDatabase.kt` | Database config, creation |
| `*Dao.kt` | Database queries |
| `*Repository.kt` | Data access interface |
| `*ViewModel.kt` | Business logic, state |
| `*Fragment.kt` | UI, user interactions |
| `*Adapter.kt` | RecyclerView list items |

### Common Gradle Commands

```bash
./gradlew assembleDebug      # Build debug APK
./gradlew installDebug        # Install on device
./gradlew testDebug           # Run unit tests
./gradlew lint                # Check code style
./gradlew clean               # Clean build cache
./gradlew compileDebugKotlin  # Compile only
```

### StateFlow vs LiveData

```kotlin
// StateFlow (Preferred for Kotlin/Coroutines)
val data: StateFlow<List<Expense>> = repository.getAll()
    .stateIn(scope, SharingStarted.Lazily, emptyList())

// LiveData (Traditional Android)
val data: LiveData<List<Expense>> = repository.getAll()
    .asLiveData()
```

### DateTime Operations

```kotlin
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// Create DateTime
val now = LocalDateTime.now()
val past = now.minusDays(30)

// Format to String
val formatted = now.format(DateTimeFormatter.ISO_DATE_TIME)

// Parse from String
val parsed = LocalDateTime.parse("2025-03-30T14:30:00")

// Comparison
if (past.isBefore(now)) { /* ... */ }
if (past.isAfter(now)) { /* ... */ }
```

---

## Additional Resources

- **Android Documentation:** https://developer.android.com/docs
- **Kotlin Documentation:** https://kotlinlang.org/docs/
- **Room Database:** https://developer.android.com/training/data-storage/room
- **Coroutines:** https://kotlinlang.org/docs/coroutines-overview.html
- **MVVM Pattern:** https://developer.android.com/topic/architecture
- **Material Design:** https://m3.material.io/

---

## Support & Questions

For questions or issues:

1. **Check documentation** in `/docs` folder
2. **Review code comments** in relevant files
3. **Check Logcat** for error messages
4. **Search issues** in git repository
5. **Contact team lead** if needed

---

**Last Updated:** April 1, 2026
**Version:** 1.0
**Maintainer:** Development Team
