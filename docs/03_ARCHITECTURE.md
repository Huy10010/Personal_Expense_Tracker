# Architecture Overview

## System Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER (UI)                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐              │
│  │  HomeScreen  │  │AddExpenseScreen│SummaryScreen│ ProfileScreen│  │
│  │  (Compose)   │  │  (Compose)     │  (Compose)  │  (Compose)   │  │
│  └──────────────┘  └──────────────┘  └──────────────┘              │
│         ↓                 ↓                  ↓           ↓          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────────────┐  │
│  │HomeViewModel │  │AddExpense    │  │SummaryViewModel          │  │
│  │(StateFlow)   │  │ViewModel    │  │ + ProfileViewModel      │  │
│  └──────────────┘  └──────────────┘  └──────────────────────────┘  │
└──────────────────────────────────────────────────────────────────────┘
                            ↑ observes
                            ↓ emit
┌──────────────────────────────────────────────────────────────────────┐
│                   DOMAIN LAYER (Business Logic)                      │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │  Utils: DateUtils, CurrencyUtils, ValidationUtils           │   │
│  │  Calculation Logic: Trends, Category Breakdown, Totals       │   │
│  └─────────────────────────────────────────────────────────────┘   │
└──────────────────────────────────────────────────────────────────────┘
                            ↑ calls
                            ↓ returns Flow
┌──────────────────────────────────────────────────────────────────────┐
│                    DATA ACCESS LAYER                                 │
│  ┌──────────────────────────┐  ┌────────────────────────────────┐  │
│  │  ExpenseRepository       │  │  CategoryRepository            │  │
│  │  - getAllExpenses()      │  │  - getAllCategories()          │  │
│  │  - getByDateRange()      │  │  - getPredefinedCategories()   │  │
│  │  - getByCategory()       │  │  - addCategory()               │  │
│  │  - getTotalSpent()       │  │  - seedPredefined()            │  │
│  │  - addExpense()          │  │                                │  │
│  │  - deleteExpense()       │  │                                │  │
│  └──────────────────────────┘  └────────────────────────────────┘  │
│           ↓                              ↓                          │
│  ┌──────────────────────────┐  ┌────────────────────────────────┐  │
│  │  ExpenseDao (Room)       │  │  CategoryDao (Room)            │  │
│  │  @Query annotations      │  │  @Query annotations            │  │
│  └──────────────────────────┘  └────────────────────────────────┘  │
└──────────────────────────────────────────────────────────────────────┘
                            ↓ SQL operations
┌──────────────────────────────────────────────────────────────────────┐
│                    DATABASE LAYER                                    │
│  ┌──────────────────────────┐  ┌────────────────────────────────┐  │
│  │  EXPENSES TABLE          │  │  CATEGORIES TABLE              │  │
│  │  - id (PK)               │  │  - name (PK)                   │  │
│  │  - amount                │  │  - color                       │  │
│  │  - category_name (FK)    │  │  - is_predefined               │  │
│  │  - description           │  │  - created_at                  │  │
│  │  - date                  │  │                                │  │
│  │  - created_at            │  │                                │  │
│  │  INDEXES: date, category │  │  INDEXES: is_predefined        │  │
│  └──────────────────────────┘  └────────────────────────────────┘  │
│                                                                      │
│  SQLite Database File: /data/data/.../databases/expense_tracker.db  │
└──────────────────────────────────────────────────────────────────────┘
```

## Data Flow Examples

### 1. Adding an Expense

```
User Input (AddExpenseScreen)
        ↓
    ViewModel validates input
        ↓
    addExpense(expenseData) → Repository
        ↓
    Repository.addExpense()
        ↓
    ExpenseDao.insert(expense)
        ↓
    Room generates SQL INSERT
        ↓
    SQLite saves to EXPENSES table
        ↓
    Return expense ID to ViewModel
        ↓
    ViewModel updates StateFlow
        ↓
    Screen observes new state
        ↓
    Compose recomposes and shows success
```

### 2. Viewing Expenses List

```
HomeScreen loads (or user changes date range)
        ↓
    HomeViewModel.setDateRange(range)
        ↓
    ViewModel calls Repository.getExpensesByDateRange()
        ↓
    Repository emits Flow<List<Expense>>
        ↓
    Room queries: SELECT * FROM expenses WHERE date BETWEEN X AND Y
        ↓
    Results emitted as Flow
        ↓
    ViewModel collects and updates StateFlow
        ↓
    Screen observes expenses StateFlow
        ↓
    Compose recomposes and renders list
```

### 3. Calculating Summary Analytics

```
SummaryScreen loads or user changes date range
        ↓
    SummaryViewModel.setDateRange(range)
        ↓
    ViewModel calls multiple Repository methods in parallel:
        - getExpensesByDateRange() → for total & trends
        - getAllExpenses() → for category breakdown
        ↓
    Repository queries database
        ↓
    Data collected as List<Expense>
        ↓
    ViewModel performs calculations:
        - sumOf(amount) → total spent
        - groupBy(category) → breakdown
        - groupBy(date) → daily trends
        ↓
    Updates StateFlow for each metric
        ↓
    Screen observes and renders charts/numbers
```

## Component Relationships

### ViewModel ↔ Repository ↔ DAO

```kotlin
// Example: HomeViewModel calls ExpenseRepository
class HomeViewModel(private val expenseRepository: ExpenseRepository) {
    val expenses = MutableStateFlow<List<Expense>>(emptyList())
    
    init {
        viewModelScope.launch {
            expenseRepository.getAllExpenses().collect { expenses ->
                expenses.value = expenses
            }
        }
    }
}

// ExpenseRepository abstracts data sources
class ExpenseRepositoryImpl(private val expenseDao: ExpenseDao) : ExpenseRepository {
    override fun getAllExpenses(): Flow<List<Expense>> {
        return expenseDao.getAllExpenses()  // Room returns Flow automatically
    }
}

// DAO uses Room annotations
@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun getAllExpenses(): Flow<List<Expense>>
}
```

## State Management with StateFlow

```
UI Event (user action)
        ↓
ViewModel function called
        ↓
ViewModel processes data
        ↓
ViewModel.stateFlow.value = newState
        ↓
StateFlow emits new value
        ↓
Screen observes via collectAsState()
        ↓
Compose recomposes with new state
        ↓
UI updates reflect new state
```

## Threading Model

- **Main Thread:** UI rendering, state updates
- **Background (Coroutines):** Database queries, calculations
- **ViewModelScope:** Lifecycle-aware coroutines (canceled when ViewModel destroyed)

```kotlin
class HomeViewModel : ViewModel() {
    fun deleteExpense(id: Long) {
        viewModelScope.launch {
            // Runs on Dispatchers.Main.immediate, but suspends without blocking
            expenseRepository.deleteExpense(id)  // IO operation on background thread
        }
    }
}
```

## Offline-First Design

```
All Operations:
    ↓
Check Local Database First
    ↓
Return Cached Data via Flow/StateFlow
    ↓
UI renders immediately (no network wait)
    ↓
Data persists between app sessions
    ↓
No network calls needed (fully offline)
```

## Error Handling Strategy

```
User Action
    ↓
ViewModel input validation
    ↓
Repository operation (with try-catch if needed)
    ↓
DAO executes query
    ↓
If error: ViewModel updates error StateFlow
    ↓
Screen observes error state
    ↓
Display error message to user
    ↓
User can retry
```

## Dependency Injection (Optional, Simple Approach)

```kotlin
// In Application class or MainActivity
val expenseDao = AppDatabase.getDatabase(context).expenseDao()
val expenseRepository = ExpenseRepositoryImpl(expenseDao)
val homeViewModel = HomeViewModel(expenseRepository)
```

Or with Hilt (advanced, not in v1):
```kotlin
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository
) : ViewModel()
```

---

## Key Architectural Decisions

1. **Repository Pattern:** Abstracts data sources, enables testing with mocks
2. **StateFlow over LiveData:** Coroutine-native, works seamlessly with Compose
3. **ViewModel Scope:** Ensures coroutines cancel when user leaves screen
4. **Single Database Instance:** Shared via Room's singleton pattern
5. **Type-Safe Queries:** Room generates SQL at compile-time, no string-based queries
6. **Flow for Real-Time Updates:** Automatic updates when data changes
7. **No Caching Layer:** Database is the cache (for this simple app)

---

**For implementation details, see DESIGN_SPEC.md**
