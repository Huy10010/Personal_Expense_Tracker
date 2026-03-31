# Personal Expense Tracker

A fully offline Android application for tracking personal expenses, built with Kotlin and Jetpack Compose.

## 🎯 Overview

Personal Expense Tracker is a simple yet powerful expense management app that allows you to:
- ➕ **Add expenses** with amount, category, description, and date/time
- 📋 **View expenses** in a clean, organized list
- 📊 **See spending summaries** with category breakdowns and daily trends
- 🏷️ **Organize with categories** using predefined or custom options
- 📱 **Work completely offline** — no backend, no network required

## ✨ Features

### Home Screen
- Browse recent expenses sorted by date
- Quick search and filter by category
- Floating action button to add new expense
- Swipe to delete expenses with confirmation
- Display total spending for selected date range

### Add Expense Screen
- Input amount, category, optional description
- Date and time picker (Material 3)
- Predefined categories: Food, Transport, Entertainment, Utilities, Health, Shopping, Other
- Create custom categories on-the-fly
- Input validation with error messages
- Support for decimal amounts

### Summary/Analytics Screen
- **Date Range Selection:** Last 7 Days, Last 30 Days, All Time
- **Spending Overview:** Total amount spent
- **Category Breakdown:** Pie chart showing distribution by category
- **Daily Trends:** Line/bar chart showing spending over time
- **Top Categories:** Highlight top 3 spending categories

### Profile Screen
- App information and version
- Export data as JSON
- Clear all data (with confirmation)
- Settings placeholder for future expansion

## 🏗️ Architecture

**Pattern:** MVVM (Model-View-ViewModel) with Repository Pattern

```
UI (Compose) → ViewModel (StateFlow) → Repository → Room Database
```

### Layers
1. **Presentation Layer:** Compose screens, ViewModels, UI components
2. **Domain Layer:** Business logic, validators, utilities
3. **Data Layer:** Repositories, DAOs, database abstraction
4. **Database Layer:** Room/SQLite for local persistence

### Key Components
- **Repositories:** Abstract data access, provide clean API
- **ViewModels:** Manage UI state using StateFlow
- **Room Database:** Type-safe local database with migrations
- **Coroutines & Flow:** Asynchronous operations and reactive updates

## 📱 Tech Stack

| Component | Technology |
|-----------|-----------|
| **Language** | Kotlin 1.9+ |
| **UI Framework** | Jetpack Compose |
| **UI Components** | Material 3 Design |
| **Database** | Room 2.6+ (SQLite) |
| **Async** | Kotlin Coroutines, Flow |
| **State Management** | ViewModel, StateFlow |
| **Charts** | MPAndroidChart or Compose Charts |
| **Testing** | JUnit, MockK, Espresso |
| **Build** | Gradle 8+ with Kotlin DSL |

## 📊 Data Model

### Expense
```kotlin
@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,           // e.g., 25.50
    val categoryName: String,     // references Category.name
    val description: String,      // optional note
    val date: Long,               // timestamp in milliseconds
    val createdAt: Long
)
```

### Category
```kotlin
@Entity(tableName = "categories")
data class Category(
    @PrimaryKey val name: String,           // e.g., "Food"
    val color: String,                       // hex color #RRGGBB
    val isPredefined: Boolean,                // built-in vs custom
    val createdAt: Long
)
```

## 🔧 How to Run

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- Kotlin 1.9+
- Gradle 8.0+
- Android SDK 24-36 (minSdk=24, targetSdk=36)

### Setup
1. Clone the repository:
   ```bash
   git clone <repo-url>
   cd PersonalExpenseTracker
   ```

2. Open in Android Studio

3. Sync Gradle dependencies:
   ```bash
   ./gradlew sync
   ```

4. Build and run on emulator or device:
   ```bash
   ./gradlew installDebug
   ```

   Or use Android Studio's Run button (Shift+F10)

### Database Initialization
- On first app launch, predefined categories are automatically seeded into the database
- No manual setup required

## 📁 Project Structure

```
PersonalExpenseTracker/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/personalexpensetracker/
│   │   │   ├── data/               # Data layer (DB, repositories)
│   │   │   ├── presentation/       # UI layer (screens, viewmodels)
│   │   │   ├── ui/theme/           # Material 3 theme configuration
│   │   │   ├── utils/              # Helper functions
│   │   │   ├── MainActivity.kt
│   │   │   └── App.kt
│   │   ├── res/                    # Resources (strings, drawables, etc.)
│   │   └── AndroidManifest.xml
│   ├── src/test/                   # Unit tests
│   ├── src/androidTest/            # Instrumentation tests
│   └── build.gradle.kts
├── gradle/                         # Gradle wrapper
├── docs/                           # Documentation
│   ├── DESIGN_SPEC.md             # Detailed design specification
│   ├── README.md                  # This file
│   └── AI_CHAT_LOG.md             # AI interaction log
└── build.gradle.kts               # Root Gradle file
```

## 🧪 Testing

### Run Unit Tests
```bash
./gradlew test
```

### Run Instrumentation Tests (on device/emulator)
```bash
./gradlew connectedAndroidTest
```

### Test Coverage
- Repository layer: Mocked dependencies
- ViewModel logic: State transitions and calculations
- UI Components: Compose preview tests
- Database: Room DAO tests

## 📝 API Design

### ExpenseRepository
```kotlin
interface ExpenseRepository {
    suspend fun addExpense(expense: Expense): Long
    suspend fun updateExpense(expense: Expense)
    suspend fun deleteExpense(id: Long)
    fun getAllExpenses(): Flow<List<Expense>>
    fun getExpensesByDateRange(startDate: Long, endDate: Long): Flow<List<Expense>>
    fun getExpensesByCategory(categoryName: String): Flow<List<Expense>>
    suspend fun getTotalSpent(startDate: Long, endDate: Long): Double
}
```

### CategoryRepository
```kotlin
interface CategoryRepository {
    suspend fun addCategory(category: Category)
    fun getAllCategories(): Flow<List<Category>>
    fun getPredefinedCategories(): Flow<List<Category>>
    suspend fun seedPredefinedCategories()
}
```

### ViewModels
- **HomeViewModel:** Manages expense list, date range filtering, deletion
- **AddExpenseViewModel:** Handles form state, validation, saving
- **SummaryViewModel:** Calculates and manages analytics data
- **ProfileViewModel:** Data export and management

## 🎨 UI/UX

- **Design System:** Material 3 with custom color palette
- **Navigation:** Bottom navigation suite (adaptive to phone/tablet)
- **Responsiveness:** Compose's native support for different screen sizes
- **Accessibility:** Material 3 components include proper semantics

## ⚙️ Configuration

### Supported Android Versions
- **Min SDK:** API 24 (Android 7.0 Nougat)
- **Target SDK:** API 36 (Android 15)
- **Tested on:** Emulator API 30-35, Physical devices API 30+

### Build Configuration
- **Debug:** Full logs, debuggable, instant run support
- **Release:** ProGuard enabled, optimized, signed (configure in gradle)

## 🔐 Permissions

The app requires **NO special permissions** (fully offline operation):
- No internet access
- No file system access outside app-specific directory
- No camera, microphone, or sensor access
- Data is isolated to app sandbox

## 📦 Dependencies

Core dependencies (see `app/build.gradle.kts` for full list):
```kotlin
// AndroidX & Jetpack
androidx.core.ktx
androidx.lifecycle.runtime.ktx
androidx.activity.compose
androidx.compose.ui
androidx.compose.material3

// Room Database
androidx.room

// Testing
junit
androidx.test.junit
androidx.espresso.core
androidx.compose.ui.test.junit4
```

## 🐛 Debugging

### Enable Verbose Logging
In ViewModel or DAO:
```kotlin
Timber.d("DEBUG: %s", message)
```

### Database Inspector (Android Studio)
1. Run app on emulator/device
2. Tools → App Inspection → Database Inspector
3. Query database tables in real-time

### Compose Layout Inspector
1. Tools → Layout Inspector
2. Inspect composition hierarchy and recompositions

## 📋 Constraints

- ✅ Kotlin only
- ✅ Fully offline (no backend, no network)
- ✅ Local data persistence (Room Database)
- ✅ No external APIs
- ✅ No authentication required

## 🚀 Future Enhancements

- Budget limits per category with notifications
- Recurring expense detection and forecasting
- Receipt image capture and OCR
- Data encryption for sensitive information
- Cloud backup and sync (optional)
- Multi-language support
- Dark mode optimization
- Expense sharing between users

## 📄 Documentation

- **DESIGN_SPEC.md** — Detailed architecture, data model, feature specs
- **AI_CHAT_LOG.md** — Documentation of AI interactions and decisions
- This **README.md** — Quick start and overview

## 📧 Support

For issues, questions, or feedback:
- Check existing documentation
- Review code comments
- Examine test files for usage examples

## 📄 License

This project is provided as-is for educational and interview purposes.

---

**Version:** 1.0  
**Last Updated:** March 30, 2026  
**Developer:** [Your Name]
