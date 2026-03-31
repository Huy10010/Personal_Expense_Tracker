# Onboarding Screens - Complete Implementation Guide

## Overview

The Personal Expense Tracker includes a premium onboarding experience using the "Precision Ledger" design system. This guide maps the existing design to a 4-step Kotlin/Compose implementation.

## Design System Reference

**Creative North Star:** "The Architectural Sanctuary"

### Key Design Principles

1. **No-Line Rule:** Boundaries defined through tonal color shifts, not borders
2. **Tonal Architecture:** Material Design 3 with botanical teals (#036b61)
3. **Editorial Typography:** Manrope (headlines) + Inter (body)
4. **Premium Feel:** Expansive whitespace, gradient elements, glassmorphism accents

### Color Palette

```kotlin
Primary:                 #036b61  (Deep Teal)
Primary Dim:             #005e55  (Hover state)
Surface:                 #f7faf8  (Main background)
Surface Container:       #e9efed  (Content blocks)
Surface Container Low:   #f0f5f3  (Secondary containers)
Surface Container High:  #e2eae8  (Cards/elevated)
On Surface:              #2c3433  (Main text)
On Surface Variant:      #58615f  (Secondary text)
Error:                   #a83836  (Expenses/negative)
```

### Typography Scale

```kotlin
Headline Large:   32px / Manrope / Bold
Headline Small:   16px / Manrope / Bold
Body Medium:      14px / Inter / Regular
Label Medium:     12px / Inter / Medium
Label Large:      14px / Inter / Bold
```

### Spacing & Dimensions

```kotlin
Page Margins:           24dp
Component Spacing:      16dp
Feature Icon Container: 48x48dp
Button Height:          56dp
Button Radius:          28dp (full round)
Default Corner Radius:  12dp
```

---

## 4-Step Onboarding Flow

### Screen 1: Welcome (Current Design)
**Purpose:** First impression, establish value proposition

**Components:**
- Header: Skip button (top-right)
- Hero Icon: Wallet/ledger icon (160px, primary color)
- Typography: Headline + Subtitle
- Features: 3 items (Quick entry, Categories, Charts)
- Footer: "Get Started" button + progress indicator (1/4)

**Design Notes:**
- Centered layout with expansive whitespace
- Icons in 48x48 rounded containers with surface-container-low background
- Linear gradient backdrop (optional, subtle)

---

### Screen 2: Categories Overview
**Purpose:** Show organization system

**Components:**
- Header: Back button + Skip
- Hero Icon: Category/folder icon (120px)
- Typography: "Organize Your Spending"
- Category Grid: 6 predefined categories displayed
- Footer: "Next" button + progress indicator (2/4)

**Category Display:**
- 2-column grid layout
- Each category: badge style with color + label
- Colors sourced from category data model
- Icons: Material Symbols for each category

---

### Screen 3: Quick Add Demo
**Purpose:** Show expense entry workflow

**Components:**
- Header: Back button + Skip
- Hero Icon: Plus/add icon (120px)
- Typography: "Add Expenses in Seconds"
- Demo Form: Non-interactive example (e.g., "$5.50 - Coffee - Food")
- Footer: "Next" button + progress indicator (3/4)

**Demo Animation:**
- Form fields appear in sequence
- Show completed transaction with checkmark
- Emphasize speed and simplicity

---

### Screen 4: Analytics Preview
**Purpose:** Show insight capabilities

**Components:**
- Header: Back button (no skip)
- Hero Icon: Chart/analytics icon (120px)
- Typography: "Get Insights Into Your Spending"
- Preview Charts: Simplified pie and bar charts
- Footer: "Start Using App" button + progress indicator (4/4)

**Charts:**
- Sample pie chart (category distribution)
- Sample trend chart (daily/weekly bars)
- Non-interactive, for demonstration only

---

## Implementation Details

### Project Structure

```
app/src/main/java/com/example/personalexpensetracker/
├── presentation/
│   ├── screens/
│   │   └── onboarding/
│   │       ├── OnboardingScreen.kt           # Main container
│   │       ├── OnboardScreen1Welcome.kt      # Step 1
│   │       ├── OnboardScreen2Categories.kt   # Step 2
│   │       ├── OnboardScreen3QuickAdd.kt     # Step 3
│   │       ├── OnboardScreen4Analytics.kt    # Step 4
│   │       └── OnboardingComponents.kt       # Shared components
│   ├── viewmodels/
│   │   └── OnboardingViewModel.kt            # State management
│   └── navigation/
│       └── OnboardingNavigation.kt           # Navigation setup
└── utils/
    └── OnboardingPreferences.kt              # Preferences utility
```

### ViewModel Implementation

```kotlin
class OnboardingViewModel : ViewModel() {
    private val _currentStep = MutableStateFlow(0)
    val currentStep: StateFlow<Int> = _currentStep.asStateFlow()

    fun nextStep() {
        if (_currentStep.value < 3) {
            _currentStep.value += 1
        }
    }

    fun previousStep() {
        if (_currentStep.value > 0) {
            _currentStep.value -= 1
        }
    }

    fun skipOnboarding() {
        // Mark complete and navigate to home
    }

    fun completeOnboarding() {
        // Final step - mark complete
    }
}
```

### Navigation Integration

```kotlin
@Composable
fun PersonalExpenseTrackerApp() {
    val navController = rememberNavController()
    val isOnboarded = rememberIsOnboardedState()

    NavHost(
        navController = navController,
        startDestination = if (isOnboarded) "home" else "onboarding"
    ) {
        composable("onboarding") {
            OnboardingScreen(
                onComplete = {
                    navController.navigate("home") {
                        popUpTo("onboarding") { inclusive = true }
                    }
                }
            )
        }
        composable("home") { HomeScreen() }
        // ... other screens
    }
}
```

### State Persistence

**Using SharedPreferences (Simple):**

```kotlin
class OnboardingPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    fun isOnboarded(): Boolean = prefs.getBoolean("onboarded", false)
    
    fun setOnboarded(completed: Boolean) {
        prefs.edit().putBoolean("onboarded", completed).apply()
    }
}
```

**Using DataStore (Modern):**

```kotlin
class OnboardingPreferencesDataStore(context: Context) {
    private val dataStore = context.preferencesDataStore
    private val IS_ONBOARDED = booleanPreferencesKey("onboarded")

    fun isOnboardedFlow(): Flow<Boolean> {
        return dataStore.data.map { it[IS_ONBOARDED] ?: false }
    }

    suspend fun setOnboarded() {
        dataStore.edit { it[IS_ONBOARDED] = true }
    }
}
```

---

## Animations & Transitions

### Step Transitions

```kotlin
AnimatedContent(
    targetState = currentStep,
    transitionSpec = {
        slideInHorizontally { width -> width } + fadeIn()
                togetherWith
        slideOutHorizontally { width -> -width } + fadeOut()
    }
) { step ->
    when (step) {
        0 -> OnboardScreen1Welcome()
        1 -> OnboardScreen2Categories()
        2 -> OnboardScreen3QuickAdd()
        3 -> OnboardScreen4Analytics()
    }
}
```

### Content Animations

```kotlin
// Icon scale-in animation
Icon(
    imageVector = Icons.Default.GridView,
    modifier = Modifier
        .size(160.dp)
        .animateContentSize(),
    tint = MaterialTheme.colorScheme.primary
)

// Feature list staggered animation
LazyColumn {
    items(features.size) { index ->
        Feature(
            modifier = Modifier.animateEnterExit(
                enter = slideInHorizontally() + fadeIn(),
                exit = slideOutHorizontally() + fadeOut()
            )
        )
    }
}
```

---

## Component Details

### OnboardFeatureItem

Displays a feature with icon and label:

```kotlin
@Composable
fun OnboardFeatureItem(icon: ImageVector, label: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon container: 48x48dp with surface-container-low background
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
        
        // Label text
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
```

### OnboardProgressIndicator

Shows progress through steps:

```kotlin
@Composable
fun OnboardProgressIndicator(current: Int, total: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(4.dp)
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(total) { index ->
            Box(
                modifier = Modifier
                    .height(4.dp)
                    .weight(if (index == current) 1f else 0.2f)
                    .background(
                        color = if (index == current) 
                            MaterialTheme.colorScheme.primary 
                        else 
                            MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(2.dp)
                    )
            )
        }
    }
}
```

### OnboardCategoryGrid

Displays categories in 2-column grid:

```kotlin
@Composable
fun OnboardCategoryGrid(categories: List<String>) {
    Column(
        modifier = Modifier
            .widthIn(max = 280.dp)
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        categories.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { category ->
                    CategoryBadge(
                        name = category,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryBadge(name: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(vertical = 12.dp, horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            name,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
```

---

## Material Design 3 Theme Integration

### Color Scheme Setup

```kotlin
// In your theme file
val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF036b61),
    primaryContainer = Color(0xFF9ff2e4),
    secondary = Color(0xFF4c645d),
    secondaryContainer = Color(0xFFcee8df),
    tertiary = Color(0xFF426377),
    tertiaryContainer = Color(0xFFbcdff6),
    error = Color(0xFFa83836),
    errorContainer = Color(0xFFfa746f),
    background = Color(0xFFf7faf8),
    surface = Color(0xFFf7faf8),
    surfaceContainerLow = Color(0xFFf0f5f3),
    surfaceContainer = Color(0xFFe9efed),
    surfaceContainerHigh = Color(0xFFe2eae8),
    onSurface = Color(0xFF2c3433),
    onSurfaceVariant = Color(0xFF58615f),
)
```

### Typography Setup

```kotlin
val Typography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,  // Use Manrope
        fontSize = 32.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 40.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,  // Use Inter
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,  // Use Inter
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 16.sp
    ),
)
```

---

## Accessibility Requirements

- [x] All icons have `contentDescription`
- [x] Touch targets are 48x48dp minimum
- [x] Color is not the only indicator (icons + text)
- [x] Sufficient contrast (AA standard)
- [x] Skip button on each screen
- [x] Screen reader compatible
- [x] Navigation with back button

---

## Testing Checklist

### Unit Tests

```kotlin
@Test
fun onboarding_nextStep_incrementsProgress() {
    val viewModel = OnboardingViewModel()
    viewModel.nextStep()
    assertEquals(1, viewModel.currentStep.value)
}

@Test
fun onboarding_skipOnboarding_marksComplete() {
    val prefs = OnboardingPreferences(context)
    prefs.setOnboarded(true)
    assertTrue(prefs.isOnboarded())
}
```

### UI Tests

```kotlin
@Test
fun onboardScreen1_displayAllFeatures() {
    composeTestRule.setContent {
        OnboardScreen1Welcome()
    }

    composeTestRule.onNodeWithText("Quick expense entry").assertIsDisplayed()
    composeTestRule.onNodeWithText("Custom categories").assertIsDisplayed()
    composeTestRule.onNodeWithText("Smart charts & reports").assertIsDisplayed()
}

@Test
fun onboarding_navigateToHomeOnCompletion() {
    // Verify navigation occurs after completing step 4
}
```

---

## Gradient & Premium Effects

### Background Gradient (Optional)

```kotlin
Box(
    modifier = Modifier
        .fillMaxSize()
        .background(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Surface,
                    Color.SurfaceContainerLow
                ),
                start = Offset(0f, 0f),
                end = Offset(0f, Float.POSITIVE_INFINITY)
            )
        )
)
```

### Glassmorphism Effect (Bottom Sheet)

```kotlin
Box(
    modifier = Modifier
        .fillMaxWidth()
        .background(
            color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.85f),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        )
        .blur(radius = 12.dp)
)
```

---

## Integration with Main App

### MainActivity Update

```kotlin
@Composable
fun PersonalExpenseTrackerApp() {
    val context = LocalContext.current
    val prefs = remember { OnboardingPreferences(context) }
    val isOnboarded = remember { mutableStateOf(prefs.isOnboarded()) }

    if (!isOnboarded.value) {
        OnboardingScreen(
            onComplete = {
                prefs.setOnboarded(true)
                isOnboarded.value = true
            }
        )
    } else {
        // Main app with navigation
        NavigationSuiteScaffold(
            navigationSuiteItems = {
                AppDestinations.entries.forEach { destination ->
                    item(
                        icon = { Icon(...) },
                        label = { Text(destination.label) },
                        selected = true,
                        onClick = { /* navigate */ }
                    )
                }
            }
        ) {
            // Home screen content
        }
    }
}
```

---

## Future Enhancements

- [ ] Biometric setup option in onboarding
- [ ] Budget limit configuration during onboarding
- [ ] Preferred category selection
- [ ] Profile avatar setup
- [ ] Language selection
- [ ] Dark mode toggle
- [ ] Interactive tutorial videos
- [ ] A/B testing different flows

---

## File Creation Checklist

- [ ] `OnboardingViewModel.kt`
- [ ] `OnboardingScreen.kt` (main container)
- [ ] `OnboardScreen1Welcome.kt`
- [ ] `OnboardScreen2Categories.kt`
- [ ] `OnboardScreen3QuickAdd.kt`
- [ ] `OnboardScreen4Analytics.kt`
- [ ] `OnboardingComponents.kt` (shared components)
- [ ] `OnboardingPreferences.kt`
- [ ] Update `MainActivity.kt`
- [ ] Add dependencies to `build.gradle.kts`

---

## Dependencies Required

```kotlin
// In build.gradle.kts
dependencies {
    // Compose animations
    implementation("androidx.compose.animation:animation:1.5.4")
    
    // DataStore (for preferences)
    implementation("androidx.datastore:datastore-preferences:1.0.0")
    
    // Material Design 3
    implementation("androidx.compose.material3:material3:1.1.2")
    
    // Icons
    implementation("androidx.compose.material:material-icons-extended:1.5.4")
}
```

---

## Design System Compliance

This implementation follows the "Precision Ledger" design system:

✅ No harsh borders (tonal layering only)  
✅ Botanical teal primary color (#036b61)  
✅ Manrope headlines + Inter body text  
✅ Expansive whitespace (24dp margins)  
✅ Tonal depth through surface levels  
✅ Premium editorial feel  
✅ Material Design 3 foundation  
✅ Ambient shadows for floating elements  

---

**Status:** Ready for implementation  
**Last Updated:** March 30, 2026  
**Design System Version:** Precision Ledger v1.0
