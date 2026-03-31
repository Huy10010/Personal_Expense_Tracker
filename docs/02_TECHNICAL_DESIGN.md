# Technical Design Document - Personal Expense Tracker

**Document Date:** March 31, 2026  
**Version:** 2.0  
**Status:** Implementation  
**Author:** Development Team  

---

## Executive Summary

This document provides the technical design for the Personal Expense Tracker Android application. It covers system architecture, technical stack, database design, core components, and implementation patterns for the 4 core screens: Home, Add Expense, Summary, and Profile.

---

## Table of Contents

1. [System Architecture](#system-architecture)
2. [Technical Stack](#technical-stack)
3. [Database Design](#database-design)
4. [Core Components](#core-components)
5. [Data Flow](#data-flow)
6. [State Management](#state-management)
7. [Error Handling](#error-handling)
8. [Performance & Security](#performance--security)

---

## 1. System Architecture

### 1.1 Architectural Pattern: MVVM + Repository

```
┌────────────────────────────────────────┐
│     PRESENTATION LAYER (UI)            │
│  ┌──────────────────────────────────┐  │
│  │  5 Screens (Fragments)           │  │
│  │  • HomeFragment                  │  │
│  │  • OnboardFragment               │  │
│  │  • AddExpenseFragment            │  │
│  │  • SummaryFragment               │  │
│  │  • ProfileFragment               │  │
│  └──────────────────────────────────┘  │
│              ↑ observes
│              ↓ events
│  ┌──────────────────────────────────┐  │
│  │  ViewModels (StateFlow)          │  │
│  │  • HomeViewModel                 │  │
│  │  • AddExpenseViewModel           │  │
│  │  • SummaryViewModel              │  │
│  │  • ProfileViewModel              │  │
│  └──────────────────────────────────┘  │
└────────────────────────────────────────┘
             ↑ calls
             ↓ returns Flow
┌────────────────────────────────────────┐
│   DOMAIN LAYER (Business Logic)        │
│  • DateUtils, CurrencyUtils            │
│  • ValidationUtils, Calculations       │
└────────────────────────────────────────┘
             ↑ calls
             ↓ returns Flow
┌────────────────────────────────────────┐
│    DATA ACCESS LAYER (Repository)      │
│  ┌─────────────────────────────────┐   │
│  │ ExpenseRepository (Interface)   │   │
│  │ ExpenseRepositoryImpl            │   │
│  └─────────────────────────────────┘   │
│  ┌─────────────────────────────────┐   │
│  │ CategoryRepository (Interface)  │   │
│  │ CategoryRepositoryImpl           │   │
│  └─────────────────────────────────┘   │
└────────────────────────────────────────┘
             ↑ queries
             ↓ results
┌────────────────────────────────────────┐
│         DAO LAYER (Room)               │
│  • ExpenseDao                          │
│  • CategoryDao                         │
└────────────────────────────────────────┘
             ↑ SQL
             ↓ results
┌────────────────────────────────────────┐
│    DATABASE LAYER (SQLite)             │
│  • Expenses Table                      │
│  • Categories Table                    │
└────────────────────────────────────────┘
```

### 1.2 Design Principles

1. **Separation of Concerns** - Each layer has single responsibility
2. **Dependency Inversion** - Depend on interfaces, not implementations
3. **Offline-First** - All data stored locally, no network calls
4. **Reactive** - StateFlow for UI updates, Flow for data streams
5. **Testability** - All layers can be tested independently

---

## 2. Technical Stack

| Component | Technology | Version |
|-----------|----------|---------|
| **Language** | Kotlin | 1.9+ |
| **UI Framework** | XML | Latest |
| **UI Components** | Material 3 | Latest |
| **Database** | Room | 2.6.1+ |
| **Storage** | SQLite | Built-in |
| **Async** | Kotlin Coroutines | 1.7.1+ |
| **Reactive** | Flow / StateFlow | Built-in |
| **State** | ViewModel | 2.7.0+ |
| **Navigation** | Fragment Navigation | Latest |
| **Testing** | JUnit, MockK | Latest |
| **Build** | Gradle + Kotlin DSL | 8.0+ |

---

## 3. Database Design

### 3.1 Entity Relationship

```
┌─────────────────────┐
│   CATEGORIES        │
├─────────────────────┤
│ name (PK, String)   │  ◄────── FK
│ color (String)      │
│ isPredefined (Bool) │
│ createdAt (Long)    │
└─────────────────────┘

┌──────────────────────────┐
│   EXPENSES               │
├──────────────────────────┤
│ id (PK, auto-inc)        │
│ amount (Double)          │
│ categoryName (String)────►
│ description (String)     │
│ date (Long)              │
│ createdAt (Long)         │
└──────────────────────────┘
```

### 3.2 Expense Entity

```kotlin
@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,              // > 0
    val categoryName: String,        // FK to categories
    val description: String = "",    // Optional
    val date: Long,                  // milliseconds timestamp
    val createdAt: Long
)
```

### 3.3 Category Entity

```kotlin
@Entity(tableName = "categories")
data class Category(
    @PrimaryKey
    val name: String,                // Unique, non-empty
    val color: String,               // Hex color
    val isPredefined: Boolean,       // true = built-in
    val createdAt: Long
)
```

### 3.4 Database Indexes

```sql
-- Fast date range queries
CREATE INDEX idx_expenses_date ON expenses(date);

-- Fast category filtering
CREATE INDEX idx_expenses_category_name ON expenses(categoryName);

-- Fast predefined category queries
CREATE INDEX idx_categories_is_predefined ON categories(isPredefined);
```

### 3.5 Predefined Categories (7 total)

Seeded on first app launch:

| Name | Color | Predefined |
|------|-------|-----------|
| Food | #FF6B6B | Yes |
| Transport | #4ECDC4 | Yes |
| Entertainment | #FFE66D | Yes |
| Utilities | #A8E6CF | Yes |
| Health | #FFB7B2 | Yes |
| Shopping | #FF8B94 | Yes |
| Other | #C7CEEA | Yes |

---

## 4. Core Components

### 4.1 Repository Layer

#### ExpenseRepository (Interface)

```kotlin
interface ExpenseRepository {
    // Write operations
    suspend fun addExpense(expense: Expense): Long
    suspend fun updateExpense(expense: Expense)
    suspend fun deleteExpense(id: Long)
    
    // Read operations (reactive)
    fun getAllExpenses(): Flow<List<Expense>>
    fun getExpensesByDateRange(startDate: Long, endDate: Long): Flow<List<Expense>>
    fun getExpensesByCategory(categoryName: String): Flow<List<Expense>>
    
    // One-time queries
    suspend fun getExpenseById(id: Long): Expense?
    suspend fun getTotalSpent(startDate: Long, endDate: Long): Double
}
```

#### CategoryRepository (Interface)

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

### 4.2 ViewModel Layer

#### HomeViewModel

**State:**
- `expenses: StateFlow<List<Expense>>` - Current expense list
- `totalSpent: StateFlow<Double>` - Total for selected range
- `selectedDateRange: StateFlow<DateRange>` - Filter selection
- `searchQuery: StateFlow<String>` - Search text

**Functions:**
- `setDateRange(range)` - Change date filter
- `setSearchQuery(query)` - Search expenses
- `deleteExpense(id)` - Remove expense

#### AddExpenseViewModel

**State:**
- `amount: StateFlow<String>`
- `selectedCategory: StateFlow<Category?>`
- `description: StateFlow<String>`
- `selectedDate: StateFlow<LocalDate>`
- `errors: StateFlow<Map<String, String>>`

**Functions:**
- `setAmount(value)` - Update amount
- `setCategory(category)` - Select category
- `setDescription(desc)` - Update description
- `setDate(date)` - Select date
- `saveExpense(): Boolean` - Save with validation
- `addCustomCategory(name, color): Category` - Create category

#### SummaryViewModel

**State:**
- `totalSpent: StateFlow<Double>`
- `categoryBreakdown: StateFlow<Map<String, Double>>`
- `dailyTrends: StateFlow<Map<LocalDate, Double>>`
- `topCategories: StateFlow<List<Pair<String, Double>>>`

**Functions:**
- `setDateRange(range)` - Change period

#### ProfileViewModel

**State:**
- `appVersion: StateFlow<String>`
- `buildNumber: StateFlow<String>`

**Functions:**
- `exportDataAsJson(): File`
- `clearAllData()`

---

## 5. Data Flow

### 5.1 Add Expense Flow

```
User fills form → Validates inputs → 
Creates Expense → Repository.addExpense() → 
DAO.insert() → SQLite INSERT → 
Return ID → ViewModel updates → 
HomeScreen observes → List updates
```

### 5.2 View Expenses Flow

```
HomeScreen loads → ViewModel.expenses → 
Repository.getAllExpenses() → 
DAO query → SQLite SELECT → 
Room emits Flow → 
ViewModel collects → StateFlow updated → 
Compose recomposes
```

### 5.3 Calculate Summary Flow

```
SummaryScreen loads → ViewModel calls:
  • getExpensesByDateRange()
  • group by category → sum amounts
  • group by date → sum amounts
→ Update StateFlows → Charts render
```

---

## 6. State Management

### 6.1 StateFlow Pattern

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

### 6.2 Lifecycle Management

- ViewModelScope tied to ViewModel lifecycle
- Coroutines auto-cancelled when ViewModel destroyed
- No memory leaks
- Proper cleanup

---

## 7. Error Handling

### 7.1 Input Validation

```kotlin
// Amount validation
require(amount > 0) { "Amount must be positive" }

// Category validation  
require(categoryName.isNotEmpty()) { "Category required" }

// Date validation
require(date <= System.currentTimeMillis()) { "Date cannot be future" }
```

### 7.2 Database Error Handling

```kotlin
try {
    expenseDao.insert(expense)
} catch (e: Exception) {
    Log.e("ExpenseRepo", "Insert failed", e)
    throw e
}
```

### 7.3 UI Error Display

```kotlin
val errors by viewModel.errors.collectAsState()
if (errors.isNotEmpty()) {
    // Show error messages
}
```

---

## 8. Performance & Security

### 8.1 Performance Targets

| Operation | Target | Notes |
|-----------|--------|-------|
| Add expense | <100ms | Single insert |
| Query 100 items | <500ms | Date range filter |
| Calculate summary | <500ms | Aggregation on 100 items |
| Chart render | <1s | Pie and line charts |
| App memory | <100MB | With 1000 expenses |

### 8.2 Security

- **No network calls** - Fully offline
- **Local storage only** - SQLite in app directory
- **Input validation** - All user inputs validated
- **Type-safe queries** - Room prevents SQL injection
- **No sensitive data** - Only financial records

---

## 9. Testing Strategy

### 9.1 Unit Tests

- Repository layer with mocked DAOs
- ViewModel logic with fake repositories
- Utility functions
- Validation rules

### 9.2 Integration Tests

- Repository + DAO with Room in-memory DB
- ViewModel + Repository integration
- End-to-end flows

### 9.3 UI Tests

- Screen rendering
- User interactions
- State updates

---

**Document Status:** Active  
**Last Updated:** March 31, 2026
