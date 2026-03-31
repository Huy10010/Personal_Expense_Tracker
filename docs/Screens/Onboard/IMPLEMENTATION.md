# Onboarding Screen Implementation Guide

## Overview

The Personal Expense Tracker includes a multi-step onboarding flow that introduces users to the app's key features before they access the main dashboard. This guide covers all onboarding screens, design system integration, and implementation details.

## Onboarding Flow Architecture

```
LaunchScreen
    ↓
Onboard Step 1: Welcome
    ↓
Onboard Step 2: Categories Overview
    ↓
Onboard Step 3: Quick Add Demo
    ↓
Onboard Step 4: Analytics Preview
    ↓
Dashboard (Home Screen)
```

## Design System Integration

### Colors (From Material Design 3)
- **Primary:** `#036b61` (Teal) — Main brand color, CTAs
- **Primary Dim:** `#005e55` — Hover state for primary buttons
- **Surface:** `#f7faf8` — Main background
- **Surface Container Low:** `#f0f5f3` — Secondary containers
- **Error:** `#a83836` — Expense/negative amounts
- **On Surface:** `#2c3433` — Main text color
- **On Surface Variant:** `#58615f` — Secondary text

### Typography
- **Headlines:** Manrope font (bold, modern geometric)
  - Display LG: 56px
  - Headline LG: 32px
  - Headline SM: 16px
- **Body:** Inter font (readable, utility)
  - Body MD: 14px
  - Label MD: 12px

### Spacing
- Page Margins: 24px (1.5rem)
- Component Spacing: 16px (1rem)
- Tight Spacing: 8px (0.5rem)

### Elevation & Shadows
- No hard borders (prohibition on 1px solid borders)
- Tonal layering for depth through background colors
- Ambient shadows for floating elements: `Y: 8px, Blur: 24px, Color: on_surface @ 6%`

---

## Screen 1: Welcome (Step 1/4)

### Purpose
First impression, establish the app's value proposition.

### Components

#### Header
- Skip button (top-right, secondary style)
- No navigation back

#### Hero Icon
- Material Symbols: `account_balance_wallet`
- Size: 160px
- Color: Primary (#036b61)

#### Typography Cluster
```
Headline: "Take Control of Your Finances"
Subtitle: "Track expenses, organize by category, and see clear insights — all in one beautiful, simple app."
```

#### Feature List (3 items)
Each item contains:
- Icon (in 48x48 rounded container)
- Label text

Features:
1. `add_circle` — "Quick expense entry"
2. `category` — "Custom categories"
3. `pie_chart` — "Smart charts & reports"

#### Footer Action
- Primary button: "Get Started" (full width, rounded)
- Progress indicator: 3 dots (first filled, others outlined)

### Implementation (Compose)

```kotlin
@Composable
fun OnboardScreen1() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Surface)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header with Skip button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = { /* Skip onboarding */ }) {
                Text("Skip", style = MaterialTheme.typography.labelMedium)
            }
        }

        // Main content (centered)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Hero Icon
            Icon(
                painter = painterResource(R.drawable.ic_wallet),
                contentDescription = null,
                modifier = Modifier.size(160.dp),
                tint = Color.Primary
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Typography
            Text(
                "Take Control of Your Finances",
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "Track expenses, organize by category, and see clear insights — all in one beautiful, simple app.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.OnSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .widthIn(max = 320.dp)
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Feature List
            Column(
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                OnboardFeatureItem(
                    icon = Icons.Default.AddCircle,
                    label = "Quick expense entry"
                )
                OnboardFeatureItem(
                    icon = Icons.Default.Category,
                    label = "Custom categories"
                )
                OnboardFeatureItem(
                    icon = Icons.Default.PieChart,
                    label = "Smart charts & reports"
                )
            }
        }

        // Footer
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = { /* Navigate to Step 2 */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text("Get Started", style = MaterialTheme.typography.labelLarge)
            }

            // Progress indicator
            OnboardProgressIndicator(current = 0, total = 4)
        }
    }
}

@Composable
fun OnboardFeatureItem(icon: ImageVector, label: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    color = Color.SurfaceContainerLow,
                    shape = RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = Color.Primary
            )
        }
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun OnboardProgressIndicator(current: Int, total: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(total) { index ->
            Box(
                modifier = Modifier
                    .height(4.dp)
                    .weight(if (index == current) 1f else 0.2f)
                    .background(
                        color = if (index == current) Color.Primary else Color.OutlineVariant,
                        shape = RoundedCornerShape(2.dp)
                    )
            )
            if (index < total - 1) Spacer(modifier = Modifier.width(8.dp))
        }
    }
}
```

---

## Screen 2: Categories Overview (Step 2/4)

### Purpose
Show users the category system and how to organize expenses.

### Components

#### Header
- Back button (or Skip)
- Title: "Organize Your Spending"

#### Content
- Explanation of categories
- Grid of 6 category badges (showing predefined categories with colors)

#### Footer
- "Next" button
- Progress: 2/4

### Design Notes
- Use category colors from the data model
- Display icons for each category
- Light, airy grid layout

---

## Screen 3: Quick Add Demo (Step 3/4)

### Purpose
Walkthrough adding a quick expense.

### Components

#### Animated Demo
- Show form fields appearing in sequence
- Example: "Coffee at Cafe" → $5.50 → Food category
- Show confirmation

#### Text Explanation
"Add expenses in seconds with our quick-entry form"

#### Footer
- "Next" button
- Progress: 3/4

---

## Screen 4: Analytics Preview (Step 4/4)

### Purpose
Show the power of analytics and encourage completion.

### Components

#### Preview Chart
- Sample pie chart of spending distribution
- Sample trend chart

#### Text
"Get instant insights into your spending habits"

#### Footer
- "Start Using App" button (primary action)
- Progress: 4/4

---

## ViewModels

### OnboardingViewModel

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
        // Mark as completed in preferences
        // Navigate to home
    }

    fun completeOnboarding() {
        // Mark as completed
        // Navigate to home
    }
}
```

### State Management

- Store onboarding completion status in local preferences
- Use SharedPreferences or DataStore
- Check on app launch: if not completed, show onboarding; otherwise show home

---

## Navigation Integration

### MainActivity Updates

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
        
        composable("home") {
            HomeScreen()
        }
        
        // Other screens...
    }
}

@Composable
fun rememberIsOnboardedState(): Boolean {
    val context = LocalContext.current
    return remember {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        prefs.getBoolean("onboarded", false)
    }
}
```

---

## Animations & Transitions

### Step Transitions
- Page slide animation (left to right)
- Fade in/out for content
- 300ms duration

### Content Animations
- Icons scale in (0.8 → 1.0)
- Text fades in
- Staggered timing for feature list items

### Implementation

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
        0 -> OnboardScreen1()
        1 -> OnboardScreen2()
        2 -> OnboardScreen3()
        3 -> OnboardScreen4()
    }
}
```

---

## Accessibility

### Requirements
- [ ] All icons have `contentDescription`
- [ ] Touch targets are 48x48dp minimum
- [ ] Color is not the only indicator (use icons + text)
- [ ] Sufficient contrast (AA standard)
- [ ] Skip button available on each screen
- [ ] Screen reader compatible

### Implementation

```kotlin
Icon(
    imageVector = Icons.Default.AddCircle,
    contentDescription = "Quick expense entry feature",
    modifier = Modifier.size(24.dp)
)

Button(
    onClick = { },
    modifier = Modifier
        .size(48.dp)
        .semantics {
            contentDescription = "Next step"
        }
)
```

---

## Testing

### Unit Tests

```kotlin
@Test
fun onboardingFlow_nextStep_incrementsProgress() {
    val viewModel = OnboardingViewModel()
    
    viewModel.nextStep()
    
    assertEquals(1, viewModel.currentStep.value)
}

@Test
fun onboardingFlow_skipOnboarding_navigatesToHome() {
    val viewModel = OnboardingViewModel()
    val mockNavigation = mock<NavigationCallback>()
    
    viewModel.skipOnboarding()
    
    verify(mockNavigation).navigateToHome()
}
```

### UI Tests (Compose)

```kotlin
@Test
fun onboardScreen1_displaysAllFeatures() {
    composeTestRule.setContent {
        OnboardScreen1()
    }

    composeTestRule
        .onNodeWithText("Quick expense entry")
        .assertIsDisplayed()

    composeTestRule
        .onNodeWithText("Custom categories")
        .assertIsDisplayed()

    composeTestRule
        .onNodeWithText("Smart charts & reports")
        .assertIsDisplayed()
}
```

---

## Design Specifications Reference

| Element | Specification |
|---------|---------------|
| **Page Padding** | 24dp (1.5rem) |
| **Component Spacing** | 16dp (1rem) |
| **Icon Size (Hero)** | 160dp |
| **Icon Size (Feature)** | 24dp |
| **Container Size (Feature Icon)** | 48x48dp |
| **Button Height** | 56dp (rounded full) |
| **Corner Radius (Default)** | 12dp |
| **Button Radius** | 28dp (full round) |
| **Headline Font** | Manrope, Bold |
| **Body Font** | Inter, Regular |
| **Headline Size** | 32px (lg) |
| **Body Size** | 14px (md) |
| **Primary Color** | #036b61 |
| **Background Color** | #f7faf8 |
| **Text Color** | #2c3433 |

---

## Future Enhancements

- [ ] Biometric quick access setup during onboarding
- [ ] Budget limit setup during onboarding
- [ ] Preferred category selection
- [ ] Avatar/profile setup
- [ ] Localization for different languages
- [ ] Dark mode toggle
- [ ] Tutorial videos for each step

---

## Files to Create

```
app/src/main/java/com/example/personalexpensetracker/
├── presentation/
│   ├── screens/
│   │   └── onboarding/
│   │       ├── OnboardingScreen.kt
│   │       ├── OnboardScreen1Welcome.kt
│   │       ├── OnboardScreen2Categories.kt
│   │       ├── OnboardScreen3QuickAdd.kt
│   │       ├── OnboardScreen4Analytics.kt
│   │       └── OnboardingComponents.kt
│   ├── viewmodels/
│   │   └── OnboardingViewModel.kt
│   └── navigation/
│       └── OnboardingNavigation.kt
└── utils/
    └── OnboardingPreferences.kt
```

---

## Integration Checklist

- [ ] Create OnboardingViewModel
- [ ] Create all 4 onboarding screens
- [ ] Create shared onboarding components
- [ ] Add onboarding preferences utility
- [ ] Update MainActivity navigation
- [ ] Add animations and transitions
- [ ] Implement accessibility features
- [ ] Write unit tests
- [ ] Write UI tests
- [ ] Test on multiple screen sizes
- [ ] Document user flow

---

**Status:** Design ready for implementation  
**Design System:** Material Design 3 + Custom Precision Ledger Aesthetic  
**Last Updated:** March 30, 2026
