# Verification & Testing Document - Personal Expense Tracker

**Document Date:** March 31, 2026  
**Version:** 2.0  
**Status:** Implementation

---

## Executive Summary

This document outlines testing and verification for the 4 core screens: Home, Add Expense, Summary, and Profile.

---

## 1. Test Strategy

### 1.1 Testing Levels

```
1. UNIT TESTS (Individual components)
   ├── Repository tests
   ├── ViewModel tests
   └── Utility function tests
   
2. INTEGRATION TESTS (Component interaction)
   ├── DAO + Repository
   ├── ViewModel + Repository
   └── Database operations
   
3. UI TESTS (Screen functionality)
   ├── Screen rendering
   ├── User interactions
   └── Data display
   
4. END-TO-END TESTS (Full workflows)
   └── Add → View → Delete workflows
```

### 1.2 Coverage Goals

- **Overall:** ≥80%
- **Data Layer:** >85%
- **ViewModel Layer:** >80%
- **Utilities:** >90%

---

## 2. Unit Testing

### 2.1 Repository Tests

**ExpenseRepositoryTest.kt**

| Test | Input | Expected |
|------|-------|----------|
| `testAddExpense` | Expense object | ID > 0, saved |
| `testDeleteExpense` | ID | Removed from DB |
| `testGetByDateRange` | start, end dates | Filtered list |
| `testGetByCategory` | Category name | Filtered list |
| `testGetTotalSpent` | Date range | Sum calculated |

**CategoryRepositoryTest.kt**

| Test | Input | Expected |
|------|-------|----------|
| `testAddCategory` | Category | Saved |
| `testSeedPredefined` | - | 7 categories |
| `testGetAllCategories` | - | All categories |

### 2.2 ViewModel Tests

**HomeViewModelTest.kt**

| Test | Action | Expected |
|------|--------|----------|
| `testLoadExpenses` | Init | Expenses emitted |
| `testFilterByDateRange` | Change date | Filtered list |
| `testDeleteExpense` | Delete | Removed from list |

**AddExpenseViewModelTest.kt**

| Test | Action | Expected |
|------|--------|----------|
| `testValidation_negativeAmount` | Set -50 | Error |
| `testValidation_futureDate` | Set tomorrow | Error |
| `testValidation_noCategory` | Save empty | False |
| `testSaveExpense` | Valid data | True, saved |

**SummaryViewModelTest.kt**

| Test | Action | Expected |
|------|--------|----------|
| `testCalculateTotal` | Load data | Sum correct |
| `testCategoryBreakdown` | Calculate | Groups correct |
| `testDailyTrends` | Calculate | Daily totals |
| `testTopCategories` | Calculate | Top 3 ranked |

### 2.3 Utility Tests

**DateUtilsTest.kt**

| Test | Input | Expected |
|------|-------|----------|
| `formatDate` | timestamp | Formatted "MM/dd/yyyy" |
| `getDateRange_today` | - | Today boundaries |
| `isDateInFuture` | tomorrow | true |

**ValidationUtilsTest.kt**

| Test | Input | Expected |
|------|-------|----------|
| `validateAmount_positive` | 50.0 | true |
| `validateAmount_negative` | -50.0 | false |
| `validateCategory` | "Food" | true |
| `validateDate_future` | tomorrow | false |

---

## 3. Integration Testing

### 3.1 Database Integration

**DatabaseIntegrationTest.kt**

```
Test: Add expense → Query → Verify
- Insert expense with Room
- Query by date range
- Verify amounts and categories
```

### 3.2 Repository + DAO

**RepositoryDAOIntegrationTest.kt**

```
Test: Full cycle
- Repository.addExpense()
- Repository.getExpensesByDateRange()
- Verify filtering
```

### 3.3 ViewModel + Repository

**ViewModelRepositoryIntegrationTest.kt**

```
Test: ViewModel observes repository changes
- Add expense via repository
- ViewModel updates
- StateFlow reflects change
```

---

## 4. UI Testing

### 4.1 HomeScreen Tests

| Test | Action | Expected |
|------|--------|----------|
| `displayExpensesList` | Load | All expenses shown |
| `clickExpense` | Tap item | Details shown |
| `swipeDelete` | Swipe | Delete dialog |
| `changeDateFilter` | Select range | List filtered |
| `searchExpense` | Type query | Results filtered |

### 4.2 AddExpenseScreen Tests

| Test | Action | Expected |
|------|--------|----------|
| `fillForm` | Enter data | Fields populated |
| `validateForm` | Invalid data | Error messages |
| `saveExpense` | Click save | Expense created, navigate home |
| `createCustomCategory` | New category | Added and available |

### 4.3 SummaryScreen Tests

| Test | Action | Expected |
|------|--------|----------|
| `displayTotal` | Load | Total calculated |
| `displayCharts` | Load | Pie and line charts render |
| `selectDateRange` | Change | Charts update |
| `showTopCategories` | Load | Top 3 displayed |

### 4.4 ProfileScreen Tests

| Test | Action | Expected |
|------|--------|----------|
| `showAppInfo` | Load | Version displayed |
| `exportData` | Click export | JSON file created |
| `clearData` | Confirm | Database reset |

---

## 5. End-to-End Workflows

### 5.1 Workflow: Add and View Expense

```
1. Launch app → HomeScreen shown
2. Click FAB (+) → AddExpenseScreen
3. Fill form:
   - Amount: 50.00
   - Category: Food
   - Description: Lunch
   - Date: Today
4. Click Save
5. ✅ Expense appears in HomeScreen list
6. ✅ Total updated
```

### 5.2 Workflow: View Summary

```
1. Navigate to Summary
2. Verify displays:
   ✅ Total spent
   ✅ Pie chart (category breakdown)
   ✅ Line chart (daily trends)
   ✅ Top 3 categories
3. Change date range
4. ✅ Charts update
```

### 5.3 Workflow: Delete Expense

```
1. HomeScreen shows expense
2. Swipe to delete
3. Confirmation dialog shown
4. Click confirm
5. ✅ Expense removed from list
6. ✅ Total recalculated
```

### 5.4 Workflow: Custom Category

```
1. AddExpenseScreen open
2. Category dropdown → "Add Custom"
3. Enter name: "Gym"
4. Pick color
5. ✅ Category created
6. ✅ Available in dropdown
7. Create expense with custom category
8. ✅ Expense uses custom category
```

---

## 6. Performance Testing

### 6.1 Database Performance

| Operation | Target | Test |
|-----------|--------|------|
| Insert expense | <100ms | Time single insert |
| Query 100 items | <500ms | Time date range query |
| Calculate totals | <100ms | Time aggregation |

### 6.2 UI Performance

| Action | Target | Test |
|--------|--------|------|
| Screen load | <1s | Time transition |
| List scroll | 60fps | Smooth with 100 items |
| Chart render | <1s | Time chart display |

---

## 7. Data Integrity Tests

### 7.1 Validation Rules

```
Amount:     > 0 (reject 0, negative)
Category:   Non-empty, must exist
Date:       <= now (reject future)
Description: Optional, max 500 chars
```

### 7.2 Referential Integrity

```
Expense.categoryName must match Category.name
Foreign key constraint enforced
Cannot delete category with expenses
```

### 7.3 Data Persistence

```
Data survives:
✅ App restart
✅ Screen rotation
✅ Process kill
✅ Device reboot
```

---

## 8. Acceptance Criteria

### 8.1 Feature Acceptance

| Feature | Criteria | Status |
|---------|----------|--------|
| Add Expense | Save with validation | [ ] |
| View List | Display sorted, filtered | [ ] |
| Edit Expense | Modify and save | [ ] |
| Delete Expense | Remove with confirm | [ ] |
| Filter/Search | By category, date | [ ] |
| Categories | Predefined + custom | [ ] |
| Summary | Total, charts, trends | [ ] |
| Offline | No network calls | [ ] |
| Export | JSON file | [ ] |

### 8.2 Quality Acceptance

| Criterion | Target | Status |
|-----------|--------|--------|
| Test Coverage | >80% | [ ] |
| Performance | Targets met | [ ] |
| No crashes | 0 critical bugs | [ ] |
| Memory | <100MB | [ ] |

---

## 9. Release Checklist

Before release:

- [ ] All unit tests passing
- [ ] All integration tests passing
- [ ] All UI tests passing
- [ ] Test coverage ≥80%
- [ ] No critical/high bugs
- [ ] Performance targets met
- [ ] Code review approved
- [ ] Device testing (3+ devices)
- [ ] Offline functionality verified
- [ ] Data export tested
- [ ] Data clear tested

---

## 10. Test Execution Report Template

**Date:** [Date]  
**Build:** v1.0.0  
**Total Tests:** [Count]  
**Passed:** [Count]  
**Failed:** [Count]  
**Coverage:** [%]

### Summary
- Unit tests: [X/Y] passed
- Integration tests: [X/Y] passed
- UI tests: [X/Y] passed
- Overall: [Status]

---

**Document Status:** Active  
**Last Updated:** March 31, 2026
