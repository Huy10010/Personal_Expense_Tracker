# Personal Expense Tracker - Design Specification

**Document Date:** March 30, 2026  
**Version:** 1.0  
**Status:** Approved

---

## 1. Overview

Personal Expense Tracker is a fully offline Android application that allows users to:
- Add expenses with relevant details (amount, category, description, date/time)
- View their expenses in a useful, organized way
- See basic summaries of their spending with trends and category breakdowns

The app is built with **Kotlin**, **Jetpack Compose**, and **Room Database** for offline-first architecture.

---

## 2. Architecture

### 2.1 Architecture Pattern: MVVM + Repository

```
┌─────────────────────────────────────────────────────┐
│           Presentation Layer (UI)                   │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────┐  │
│  │   Screens    │  │  ViewModels  │  │Components│  │
│  │  (Compose)   │  │  (StateFlow) │  │(Reusable)│  │
│  └──────────────┘  └──────────────┘  └──────────┘  │
└──────────────────┬──────────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────────┐
│           Domain/Business Logic Layer               │
│  ┌──────────────────────────────────────────────┐  │
│  │  Use Cases (optional), Validators, Helpers   │  │
│  └──────────────────────────────────────────────┘  │
└──────────────────┬──────────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────────┐
│            Data Access Layer                        │
│  ┌──────────────┐  ┌──────────────────────────┐    │
│  │ Repositories │  │  DAOs (Data Access      │    │
│  │ (abstracts   │  │   Objects)              │    │
│  │ data source) │  │                          │    │
│  └──────────────┘  └──────────────────────────┘    │
└──────────────────┬──────────────────────────────────┘
                   │
┌──────────────────▼──────────────────────────────────┐
│         Database Layer (Room/SQLite)                │
│  ┌──────────────────────────────────────────────┐  │
│  │  Expense Table | Category Table | Migrations  │  │
│  └──────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────┘
```

### 2.2 Data Flow

1. **UI → ViewModel:** User interacts with Compose UI, triggers ViewModel functions
2. **ViewModel → Repository:** ViewModel calls repository methods via coroutines
3. **Repository → DAO:** Repository abstracts data sources, delegates to Room DAOs
4. **DAO → Database:** DAOs execute SQL queries via Room
5. **Database → DAO:** Results are emitted as Flows
6. **Repository → ViewModel:** ViewModel collects Flow updates and exposes as StateFlow
7. **ViewModel → UI:** UI observes StateFlow, recomposes when state changes

---

## 3. Data Model

### 3.1 Expense Entity

```kotlin
@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val amount: Double,           // e.g., 25.50
    val categoryName: String,     // references Category.name
    val description: String,      // e.g., "Lunch at cafe"
    val date: Long,               // timestamp in milliseconds
    val createdAt: Long = System.currentTimeMillis()
)
```

**Constraints:**
- `amount` > 0
- `categoryName` is non-empty
- `date` cannot be in the future (validation in ViewModel)
- `description` is optional (can be empty string)

### 3.2 Category Entity

```kotlin
@Entity(tableName = "categories")
data class Category(
    @PrimaryKey
    val name: String,             // e.g., "Food", "Transport"
    
    val color: String,            // hex color, e.g., "#FF6B6B"
    val isPredefined: Boolean,    // true for built-in categories
    val createdAt: Long = System.currentTimeMillis()
)
```

### 3.3 Predefined Categories

| Name | Color | Icon Notes |
|------|-------|-----------|
| Food | #FF6B6B | 🍽️ |
| Transport | #4ECDC4 | 🚗 |
| Entertainment | #FFE66D | 🎬 |
| Utilities | #A8E6CF | 💡 |
| Health | #FFB7B2 | ❤️ |
| Shopping | #FF8B94 | 🛍️ |
| Other | #C7CEEA | 📌 |

These categories are seeded into the database on first app launch.

---

## 4. Feature Specifications

### 4.1 Home Screen

**Purpose:** Display user's recent expenses and provide quick navigation to add new expenses.

**Components:**
- **Header:** "Your Expenses" with a date range selector (Today/This Week/This Month/All Time)
- **List:** Paginated or scrollable list of expenses, sorted by date (newest first)
  - Each item shows: category icon/color, amount, description, date
  - Tap to edit/view details
  - Swipe to delete (with confirmation)
- **FAB (Floating Action Button):** "+" button to add new expense
- **Search Bar:** Filter expenses by category or description

**Data Requirements:**
- Fetch expenses from ExpenseRepository
- Calculate total for the selected date range
- Display count of expenses in selected range

### 4.2 Add Expense Screen

**Purpose:** Allow users to create a new expense with all required details.

**Components:**
- **Amount Input:** Text field, decimal validation, shows currency symbol
- **Category Dropdown:** Shows predefined categories + option to add custom
- **Custom Category Input:** Text field + color picker (appears if user selects "Add Custom")
- **Description Input:** Multi-line text field (optional)
- **Date/Time Picker:** Material 3 date + time picker
- **Save Button:** Validates and saves to database
- **Cancel Button:** Returns to home screen without saving

**Validation:**
- Amount is required and > 0
- Category is required
- Date cannot be in the future
- Description is optional

**Business Logic:**
- If user selects a custom category that doesn't exist, create it
- If custom category already exists, reuse it
- Save Expense and Category (if new) to database atomically

### 4.3 Summary/Analytics Screen

**Purpose:** Provide insights into spending patterns.

**Components:**
- **Date Range Toggle:** Last 7 Days / Last 30 Days / All Time (buttons or segmented control)
- **Total Spent Card:** Large display of total spending for selected range
- **Category Breakdown:**
  - Pie chart showing % breakdown by category
  - Below chart: list of categories with amounts and %
- **Trend Chart:** Line/bar chart showing daily spending over selected range
- **Top Categories:** Display top 3 categories by spending amount

**Calculations:**
- Total spent: sum of all expenses in date range
- Category breakdown: group expenses by category, sum amounts
- Daily trends: group expenses by day, calculate daily totals
- Percentages: (category total / overall total) × 100

### 4.4 Profile Screen

**Purpose:** Lightweight screen for app info and data management.

**Components:**
- **App Info:** App version, build number, developer credit
- **Data Management:**
  - "Export Data as JSON" button — downloads all expenses/categories as JSON
  - "Clear All Data" button — with confirmation dialog, wipes database
- **Settings placeholder:** Future use

---

## 5. API Design

### 5.1 Repository Interfaces

**ExpenseRepository**
```kotlin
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

**CategoryRepository**
```kotlin
interface CategoryRepository {
    suspend fun addCategory(category: Category)
    suspend fun deleteCategory(name: String)
    fun getAllCategories(): Flow<List<Category>>
    fun getPredefinedCategories(): Flow<List<Category>>
    suspend fun getCategoryByName(name: String): Category?
    suspend fun seedPredefinedCategories()
}
```

### 5.2 ViewModel Interfaces

**HomeViewModel**
```kotlin
class HomeViewModel(
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {
    val expenses: StateFlow<List<Expense>>
    val totalSpent: StateFlow<Double>
    val selectedDateRange: StateFlow<DateRange>
    
    fun setDateRange(range: DateRange)
    fun deleteExpense(id: Long)
    fun searchExpenses(query: String)
}
```

**AddExpenseViewModel**
```kotlin
class AddExpenseViewModel(
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {
    val categories: StateFlow<List<Category>>
    val amount: StateFlow<String>
    val selectedCategory: StateFlow<Category?>
    val description: StateFlow<String>
    val selectedDate: StateFlow<LocalDate>
    val errors: StateFlow<Map<String, String>>
    
    fun setAmount(amount: String)
    fun setCategory(category: Category)
    fun setDescription(desc: String)
    fun setDate(date: LocalDate)
    suspend fun saveExpense(): Boolean  // returns true if successful
    suspend fun addCustomCategory(name: String, color: String): Category
}
```

**SummaryViewModel**
```kotlin
class SummaryViewModel(
    private val expenseRepository: ExpenseRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {
    val totalSpent: StateFlow<Double>
    val categoryBreakdown: StateFlow<Map<String, Double>>
    val dailyTrends: StateFlow<Map<String, Double>>
    val selectedDateRange: StateFlow<DateRange>
    val topCategories: StateFlow<List<Pair<String, Double>>>
    
    fun setDateRange(range: DateRange)
}
```

---

## 6. Technology Stack

| Layer | Technology |
|-------|-----------|
| **Language** | Kotlin 1.9+ |
| **UI Framework** | Jetpack Compose |
| **UI Components** | Material 3 |
| **Database** | Room 2.6+ (SQLite) |
| **Async** | Kotlin Coroutines, Flow |
| **State Management** | ViewModel, StateFlow |
| **Charts** | MPAndroidChart or Compose Charts |
| **Testing** | JUnit, MockK, Turbine (Flow testing) |
| **Build** | Gradle 8+, Kotlin DSL |

---

## 7. Project Structure

```
app/src/main/
├── java/com/example/personalexpensetracker/
│   ├── data/
│   │   ├── database/
│   │   │   ├── AppDatabase.kt          # Room database definition
│   │   │   └── dao/
│   │   │       ├── ExpenseDao.kt
│   │   │       └── CategoryDao.kt
│   │   ├── models/
│   │   │   ├── Expense.kt
│   │   │   └── Category.kt
│   │   └── repository/
│   │       ├── ExpenseRepository.kt     # Interface
│   │       ├── ExpenseRepositoryImpl.kt  # Implementation
│   │       ├── CategoryRepository.kt
│   │       └── CategoryRepositoryImpl.kt
│   │
│   ├── presentation/
│   │   ├── screens/
│   │   │   ├── HomeScreen.kt
│   │   │   ├── AddExpenseScreen.kt
│   │   │   ├── SummaryScreen.kt
│   │   │   └── ProfileScreen.kt
│   │   ├── viewmodels/
│   │   │   ├── HomeViewModel.kt
│   │   │   ├── AddExpenseViewModel.kt
│   │   │   ├── SummaryViewModel.kt
│   │   │   └── ProfileViewModel.kt
│   │   └── components/
│   │       ├── ExpenseListItem.kt
│   │       ├── CategoryPicker.kt
│   │       ├── TrendChart.kt
│   │       ├── CategoryBreaddown.kt
│   │       └── DateRangeToggle.kt
│   │
│   ├── ui/
│   │   └── theme/
│   │       ├── Color.kt
│   │       ├── Theme.kt
│   │       └── Type.kt
│   │
│   ├── utils/
│   │   ├── DateUtils.kt                 # Date formatting, range calculations
│   │   ├── CurrencyUtils.kt             # Amount formatting
│   │   └── ValidationUtils.kt           # Input validation
│   │
│   ├── di/                              # Dependency Injection (optional, can start simple)
│   │   └── RepositoryModule.kt
│   │
│   ├── MainActivity.kt
│   └── App.kt                           # Application class for DB init
│
└── res/
    ├── drawable/                        # Icons, colors swatches
    ├── values/                          # Strings, colors, dimensions
    └── xml/                             # Backup/extraction rules
```

---

## 8. Database Schema

### Expenses Table
```sql
CREATE TABLE expenses (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    amount REAL NOT NULL,
    category_name TEXT NOT NULL,
    description TEXT,
    date INTEGER NOT NULL,
    created_at INTEGER NOT NULL,
    FOREIGN KEY (category_name) REFERENCES categories(name)
);
```

### Categories Table
```sql
CREATE TABLE categories (
    name TEXT PRIMARY KEY,
    color TEXT NOT NULL,
    is_predefined INTEGER NOT NULL,
    created_at INTEGER NOT NULL
);
```

### Indexes
- Index on `expenses.date` for efficient range queries
- Index on `expenses.category_name` for filtering by category
- Index on `categories.is_predefined` for predefined category queries

---

## 9. Key Design Decisions

1. **Room Database:** Chosen for offline-first, type-safe, local-only storage
2. **MVVM + Repository:** Follows Google's architecture guide, provides separation of concerns
3. **StateFlow over LiveData:** Modern, coroutine-native, better for Compose
4. **Timestamps as Long:** Milliseconds since epoch, easier to work with date ranges
5. **Color as String (Hex):** Simple to store and display, doesn't require a separate color entity
6. **Predefined Categories:** Seeded on first launch, user can still add custom ones
7. **Soft Delete Not Used:** Deleted expenses are hard-deleted (can be changed later for audit trails)

---

## 10. Constraints & Limitations

1. **No backend:** All data is stored locally, no cloud sync
2. **Single user:** No multi-user support or authentication
3. **No recurring expenses:** Marked as boolean but not actively used in v1
4. **Date/time picker:** Uses Material 3 date picker (no custom time selection initially)
5. **Export format:** JSON for simplicity (not CSV or other formats)
6. **Offline only:** Requires no internet permissions

---

## 11. Success Criteria

- [x] Users can add expenses with amount, category, description, date
- [x] Expenses are persisted in Room database
- [x] Users can view a list of their expenses
- [x] Users can see a summary with category breakdown and trends
- [x] App works completely offline
- [x] UI is intuitive and responsive using Jetpack Compose
- [x] Code is well-organized and testable
- [x] No external API calls or backend dependencies

---

## 12. Future Enhancements (Out of Scope for v1)

- Budget limits per category with alerts
- Recurring expense patterns and forecasting
- Data export to CSV/Excel
- Receipt photo capture and storage
- Cloud backup/sync
- Multi-currency support
- Expense splitting between users
- Advanced analytics and machine learning insights

---

**Approved by:** [You]  
**Date:** March 30, 2026
