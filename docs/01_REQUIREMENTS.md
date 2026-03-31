# Requirements Document - Personal Expense Tracker

**Document Date:** March 31, 2026  
**Version:** 2.0  
**Status:** Implementation

---

## Executive Summary

Personal Expense Tracker is an offline Android app with **4 core screens**:

1. **Home Screen** - Browse and manage expenses
2. **Add Expense Screen** - Create new expenses  
3. **Summary Screen** - View analytics
4. **Profile Screen** - App info and data management

All features are local-only, no network required.

---

## Table of Contents

1. [Core Screens](#core-screens)
2. [Functional Requirements](#functional-requirements)
3. [Non-Functional Requirements](#non-functional-requirements)
4. [User Stories](#user-stories)
5. [Data Model](#data-model)
6. [Acceptance Criteria](#acceptance-criteria)

---

## Core Screens

### Screen 1: Home Screen

**Purpose:** View and manage expenses

**Components:**
- Expense list (sorted by date, newest first)
- Total spent display

**Features:**
- Display: amount, category (color), description, date
- Button delete
- Pull to refresh
- Real-time updates

### Screen 2: Add Expense Screen

**Purpose:** Create new expenses

**Components:**
- Amount input (decimal, required, > 0)
- Category dropdown (predefined or new)
- Custom category input (name + color picker)
- Description input (optional)
- Date picker (not in future)
- Save & Cancel buttons

**Features:**
- Real-time validation with error messages
- Category colors visible
- Predefined categories: Food, Transport, Entertainment, Utilities, Health, Shopping, Other
- Custom categories saved and reusable
- Success confirmation on save

### Screen 3: Summary Screen

**Purpose:** View spending analytics

**Components:**
- Date range selector (7 days/30 days/all time)
- Total spent (large display)
- Daily trends (line/bar chart)
- Top spending categories

**Calculations:**
- Total: Sum of amounts in period
- Trends: Group by date, sum amounts
- Top spending: Sort by amount

### Screen 4: Profile Screen

**Purpose:** App info and data management

**Components:**
- Clear all data button (with confirmation)
- Settings placeholder

---

## Functional Requirements

### FR-1: Add Expense

**Input:**
- Amount (decimal, > 0)
- Category (select or create)
- Description (optional)
- Date

**Processing:**
- Validate all inputs
- Create category if new
- Insert into database
- Update UI

**Output:**
- Expense saved with ID
- Navigation to home

**Acceptance:**
- ✅ Saves with all fields
- ✅ Rejects invalid amount
- ✅ Requires category
- ✅ Creates custom category
- ✅ Shows errors clearly

**Priority:** Critical

---

### FR-2: View Expenses

**Output:**
- List sorted by date (newest first)
- Shows amount, category, date
- Total spent for period

**Interactions:**
- Tap to edit/view details
- Swipe to delete
- Filter by date range

**Acceptance:**
- ✅ All expenses displayed
- ✅ Correct sorting
- ✅ Category colors shown
- ✅ Currency formatted
- ✅ Real-time updates
- ✅ Smooth scrolling

**Priority:** Critical

---

### FR-4: Delete Expense

**Input:**
- Expense ID (swipe action)

**Processing:**
1. Show confirmation dialog
2. On confirm: delete from DB
3. Update UI

**Output:**
- Expense removed
- Confirmation message
- Totals recalculated

**Acceptance:**
- ✅ Confirmation shown
- ✅ Deletes on confirm
- ✅ List updated
- ✅ Totals updated
- ✅ No undo available

**Priority:** Critical

---

### FR-5: Categories

**Predefined (7 total, seeded on first launch):**
- Food
- Transport
- Entertainment
- Utilities
- Health
- Shopping
- Other


**Acceptance:**
- ✅ All 7 predefined available
- ✅ Unique names enforced
- ✅ Colors displayed
- ✅ Persist across sessions

**Priority:** Critical

---

### FR-6: Summary & Analytics

**Total Spent:**
- Sum of amounts in date range
- Updated when expenses change
- Formatted with currency

**Category Breakdown:**
- Pie chart showing % by category
- Legend with amounts
- Sorted by amount (highest first)

**Daily Trends:**
- Line or bar chart over time
- X-axis: dates, Y-axis: daily totals
- Smooth curve/bars

**Top Categories:**
- Top spending by amount
- Shows % of total
- Helps identify major expenses

**Acceptance:**
- ✅ Calculations correct
- ✅ Charts render smoothly
- ✅ Data updates on changes
- ✅ Date filters work
- ✅ Readable legends/labels

**Priority:** Critical

---

### FR-7: Date Filtering

**Options:**
- Today (start to end of day)
- This Week (Mon-Sun)
- This Month (1st to last day)
- All Time (all expenses)

**Applies to:**
- Expense list
- Total spent
- Category breakdown
- Daily trends

**Acceptance:**
- ✅ Filter accurateness
- ✅ Date boundaries correct
- ✅ All views update
- ✅ Easy toggle

**Priority:** High

---



### FR-9: Clear All Data

**Process:**
1. Confirmation dialog
2. On confirm: delete all user data
3. Recreate predefined categories
4. Reset app to initial state

**Acceptance:**
- ✅ Confirmation required
- ✅ All expenses deleted
- ✅ Custom categories deleted
- ✅ Predefined restored
- ✅ Cannot undo

**Priority:** Medium

---


## Non-Functional Requirements

### Performance

| Metric | Target |
|--------|--------|
| App launch | <2 seconds |
| Screen load | <1 second |
| Database insert | <100ms |
| Database query | <500ms |
| List scroll (100 items) | 60 FPS |
| Chart render | <1 second |
| Memory usage | <100MB |

### Reliability

- **Uptime:** 99.9% (no crashes)
- **Data persistence:** 100%
- **Data integrity:** No corruption
- **Recovery:** Graceful error handling

### Usability

- **Task completion:** ≥95% success
- **Time to add expense:** <30 seconds
- **Learnability:** No tutorial needed
- **Accessibility:** WCAG AA
- **Satisfaction:** ≥4/5 stars

### Compatibility

- **Min Android:** API 24 (Android 7.0)
- **Target Android:** API 34+
- **Devices:** Phones (4"-6.5")
- **Orientations:** Portrait & Landscape

### Security

- **Storage:** Local only, no cloud
- **Encryption:** None (acceptable for personal use)
- **Permissions:** None required
- **Input validation:** All inputs validated
- **SQL safety:** Type-safe queries

### Maintainability

- **Code coverage:** ≥80%
- **Architecture:** MVVM + Repository
- **Documentation:** Complete
- **Testing:** Unit + Integration + UI
- **Code style:** Kotlin conventions

---

## User Stories

### US-1: Quick Expense Entry
**As a** busy user  
**I want to** add an expense quickly  
**So that** I don't forget

- Acceptance: Add expense in <30 seconds
- Priority: P0

### US-2: Organize Expenses
**As a** user  
**I want to** categorize expenses  
**So that** I understand my spending

- Acceptance: Use predefined or custom categories
- Priority: P0

### US-3: View History
**As a** user  
**I want to** see my expenses  
**So that** I review my spending

- Acceptance: List all expenses, searchable
- Priority: P0


### US-5: Remove Expenses
**As a** user  
**I want to** delete expenses  
**So that** data is clean

- Acceptance: Delete with confirmation
- Priority: P0

### US-6: Understand Spending
**As a** user  
**I want to** see analytics  
**So that** I identify trends

- Acceptance: Total, breakdown, trends
- Priority: P0


### US-8: Offline Use
**As a** user  
**I want to** use offline  
**So that** I'm not dependent on internet

- Acceptance: Works completely offline
- Priority: P0

---

## Data Model

### Expense
```kotlin
data class Expense(
    id: Long,              // PK, auto-generated
    amount: Double,        // > 0
    categoryName: String,  // FK to Category
    description: String,   // Optional
    date: Long,           // Milliseconds, <= now
    createdAt: Long       // Record creation time
)
```

**Validations:**
- amount > 0
- categoryName not empty
- date ≤ now
- description ≤ 500 chars

### Category
```kotlin
data class Category(
    name: String,         // PK, unique
    color: String,        // Hex color
    isPredefined: Boolean, // Predefined flag
    createdAt: Long       // Creation time
)
```

---

## Acceptance Criteria

### Feature Completion

| Feature | Criteria |
|---------|----------|
| Add Expense | Save with validation |
| View List | Display sorted, filterable |
| Edit Expense | Modify and persist |
| Delete Expense | Remove with confirm |
| Categories | Predefined + custom |
| Summary | Total, charts, trends |
| Clear Data | Reset database |
| Offline | No network calls |

### Quality Metrics

| Criterion | Target |
|-----------|--------|
| Test Coverage | ≥80% |
| Performance | All targets met |
| Crashes | 0 critical bugs |
| Memory | <100MB |

---

## Constraints

- **No network:** Fully offline
- **No authentication:** Single user
- **No cloud:** Local storage only
- **No multi-user:** Personal app
- **No recurring:** One-time expenses only
- **No encryption:** Standard Android sandbox
- **No advanced features:** Keep simple and focused

---

## Out of Scope (Not in v1)

- Onboarding tutorial
- Budget limits
- Recurring expenses
- Receipt photos
- Cloud sync
- Multi-currency
- Complex forecasting
- Expense sharing

---

**Document Status:** Active  
**Last Updated:** March 31, 2026
