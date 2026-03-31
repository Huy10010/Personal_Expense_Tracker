# XML Layout Redesign to Match "Precision Ledger" UI Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Redesign all XML layouts to match the premium "Precision Ledger" Material Design 3 mockups with botanical teal primary color, modern typography, elegant cards, and smooth transitions.

**Architecture:** 
- Replace basic layouts with sophisticated Material Design 3 interfaces
- Use constraint layouts with proper spacing and visual hierarchy
- Implement elegant card designs with shadows and tonal elevation
- Add smooth animations and transitions
- Match color palette: primary #036b61 (botanical teal), secondary #4c645d, error #a83836
- Implement proper typography with headline font (Manrope) and body font (Inter)

**Tech Stack:** 
- Android Material Design 3
- ConstraintLayout for flexible layouts
- CardView with MaterialComponents
- MotionLayout for animations (optional, but recommended)
- Material color system

---

## File Structure

### New/Modified XML Layout Files:
- `app/src/main/res/layout/activity_main.xml` - Main container (already exists, needs refinement)
- `app/src/main/res/layout/fragment_home.xml` - Home/Expenses list (redesign)
- `app/src/main/res/layout/fragment_add_expense.xml` - Add expense form (redesign)
- `app/src/main/res/layout/fragment_summary.xml` - Analytics dashboard (redesign)
- `app/src/main/res/layout/fragment_profile.xml` - Profile/Settings (redesign)
- `app/src/main/res/layout/item_expense.xml` - Expense list item (redesign)
- `app/src/main/res/layout/fragment_onboard.xml` - NEW - Onboarding screen

### Design Resource Files:
- `app/src/main/res/values/styles.xml` - NEW - Custom component styles
- `app/src/main/res/values/dimens.xml` - UPDATE - Add precise spacing/elevation values
- `app/src/main/res/drawable/shape_*.xml` - NEW - Rounded corners, gradients, backgrounds

### Drawable Files (Shapes & Backgrounds):
- `app/src/main/res/drawable/shape_card_elevated.xml` - Elevated card shape
- `app/src/main/res/drawable/shape_button_primary.xml` - Primary button
- `app/src/main/res/drawable/shape_chip_selected.xml` - Selected category chip
- `app/src/main/res/drawable/gradient_primary_container.xml` - Gradient background
- `app/src/main/res/drawable/shape_category_icon_bg.xml` - Category icon background

---

## Task Order

### Phase 1: Design System & Resources
1. Create comprehensive styles.xml with Material Design 3 component styles
2. Update dimens.xml with precise spacing, elevation, and typography values
3. Create shape and gradient drawable resources

### Phase 2: Core Fragment Layouts
4. Redesign fragment_home.xml (Expenses list with hero card)
5. Redesign item_expense.xml (Expense list item)
6. Redesign fragment_add_expense.xml (Form with elegant inputs)
7. Redesign fragment_summary.xml (Analytics with charts)
8. Redesign fragment_profile.xml (Settings list)

### Phase 3: Enhancement & Polish
9. Create fragment_onboard.xml (Onboarding screen)
10. Add motion animations and transitions
11. Test all layouts on device and fix any rendering issues

---

## Task 1: Create Material Design 3 Styles

**Files:**
- Create: `app/src/main/res/values/styles.xml`
- Modify: `app/src/main/res/values/dimens.xml`
- Modify: `app/src/main/res/values/colors.xml`

- [ ] **Step 1: Create styles.xml with Material button and card styles**

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Text Styles -->
    <style name="TextAppearance.Headline1" parent="TextAppearance.MaterialComponents.Headline1">
        <item name="fontFamily">@font/manrope_bold</item>
        <item name="android:textSize">32sp</item>
        <item name="android:textStyle">bold</item>
    </style>

    <style name="TextAppearance.Headline2" parent="TextAppearance.MaterialComponents.Headline2">
        <item name="fontFamily">@font/manrope_bold</item>
        <item name="android:textSize">28sp</item>
        <item name="android:textStyle">bold</item>
    </style>

    <style name="TextAppearance.Headline3" parent="TextAppearance.MaterialComponents.Headline3">
        <item name="fontFamily">@font/manrope_bold</item>
        <item name="android:textSize">24sp</item>
    </style>

    <style name="TextAppearance.BodyLarge" parent="TextAppearance.MaterialComponents.BodyLarge">
        <item name="fontFamily">@font/inter_regular</item>
        <item name="android:textSize">16sp</item>
    </style>

    <!-- Button Styles -->
    <style name="Widget.Button.Primary" parent="Widget.MaterialComponents.Button">
        <item name="android:textColor">@color/on_primary</item>
        <item name="backgroundTint">@color/primary</item>
        <item name="cornerRadius">12dp</item>
    </style>

    <!-- Card Styles -->
    <style name="Widget.Card.Elevated">
        <item name="cardBackgroundColor">@color/surface</item>
        <item name="cardElevation">4dp</item>
        <item name="cardCornerRadius">12dp</item>
    </style>
</resources>
```

- [ ] **Step 2: Add Google Fonts to build.gradle**

In `app/build.gradle.kts`, add:
```gradle
dependencies {
    implementation("androidx.compose.ui:ui-text-google-fonts:1.5.0")
}
```

Actually, for XML layouts we need font files instead. Create font directory and add Manrope and Inter fonts.

- [ ] **Step 3: Create fonts directory and add font files**

```bash
mkdir -p app/src/main/res/font
# Add Manrope and Inter font files (.ttf)
```

For this plan, we'll assume fonts are available. If not, they can be added from Google Fonts.

- [ ] **Step 4: Update dimens.xml with Material Design 3 spacing scale**

Add to existing dimens.xml:
```xml
    <!-- Elevation (Material Design 3) -->
    <dimen name="elevation_level_0">0dp</dimen>
    <dimen name="elevation_level_1">1dp</dimen>
    <dimen name="elevation_level_2">3dp</dimen>
    <dimen name="elevation_level_3">6dp</dimen>
    <dimen name="elevation_level_4">8dp</dimen>
    <dimen name="elevation_level_5">12dp</dimen>

    <!-- Typography Line Heights -->
    <dimen name="line_height_tight">1.0</dimen>
    <dimen name="line_height_snug">1.2</dimen>
    <dimen name="line_height_normal">1.5</dimen>
    <dimen name="line_height_relaxed">1.75</dimen>

    <!-- Component Sizes -->
    <dimen name="app_bar_height">64dp</dimen>
    <dimen name="bottom_nav_height">80dp</dimen>
    <dimen name="fab_size">56dp</dimen>
    <dimen name="fab_extended_height">48dp</dimen>
```

- [ ] **Step 5: Commit these changes**

```bash
git add app/src/main/res/values/styles.xml
git add app/src/main/res/values/dimens.xml
git commit -m "feat: add Material Design 3 styles and typography system"
```

---

## Task 2: Create Shape Drawable Resources

**Files:**
- Create: `app/src/main/res/drawable/shape_card_elevated.xml`
- Create: `app/src/main/res/drawable/shape_button_primary.xml`
- Create: `app/src/main/res/drawable/shape_chip.xml`
- Create: `app/src/main/res/drawable/shape_category_icon.xml`

- [ ] **Step 1: Create shape_card_elevated.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface" />
    <corners android:radius="12dp" />
</shape>
```

- [ ] **Step 2: Create shape_button_primary.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/primary" />
    <corners android:radius="12dp" />
</shape>
```

- [ ] **Step 3: Create shape_chip.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/surface_container" />
    <stroke android:color="@color/outline_variant" android:width="1dp" />
    <corners android:radius="8dp" />
</shape>
```

- [ ] **Step 4: Create shape_category_icon.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android"
    android:shape="rectangle">
    <solid android:color="@color/secondary_container" />
    <corners android:radius="8dp" />
</shape>
```

- [ ] **Step 5: Commit**

```bash
git add app/src/main/res/drawable/shape_*.xml
git commit -m "feat: add shape drawable resources for Material Design 3"
```

---

## Task 3: Redesign fragment_home.xml

**Files:**
- Modify: `app/src/main/res/layout/fragment_home.xml`

The new design includes:
- Top app bar with menu and search
- Search input with icon
- Filter chips (All, Food, Transport, etc.)
- Hero total spent card with gradient
- Expense list grouped by date (Today, Yesterday, etc.)
- FAB for adding expenses
- Bottom navigation

- [ ] **Step 1: Replace fragment_home.xml with new design**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="@color/background">

    <!-- Top App Bar -->
    <androidx.appcompat.widget.AppCompatToolbar
        android:id="@+id/topAppBar"
        android:layout_width="match_parent"
        android:layout_height="@dimen/app_bar_height"
        android:background="@color/surface"
        app:titleTextColor="@color/primary">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:orientation="horizontal"
            android:gravity="center_vertical"
            android:paddingStart="@dimen/spacing_lg"
            android:paddingEnd="@dimen/spacing_lg">

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:orientation="horizontal"
                android:gravity="center_vertical"
                android:layout_gravity="center_vertical">

                <ImageButton
                    android:id="@+id/menuButton"
                    android:layout_width="@dimen/icon_lg"
                    android:layout_height="@dimen/icon_lg"
                    android:src="@drawable/ic_menu"
                    android:background="?attr/selectableItemBackgroundBorderless"
                    android:contentDescription="Menu"
                    android:layout_marginEnd="@dimen/spacing_md" />

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="@string/nav_home"
                    android:textSize="24sp"
                    android:textStyle="bold"
                    android:textColor="@color/primary"
                    android:fontFamily="@font/manrope_bold" />

            </LinearLayout>

            <ImageButton
                android:id="@+id/searchButton"
                android:layout_width="@dimen/icon_lg"
                android:layout_height="@dimen/icon_lg"
                android:src="@drawable/ic_search"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:contentDescription="Search"
                android:layout_marginEnd="@dimen/spacing_sm" />

            <ImageButton
                android:id="@+id/filterButton"
                android:layout_width="@dimen/icon_lg"
                android:layout_height="@dimen/icon_lg"
                android:src="@drawable/ic_filter"
                android:background="?attr/selectableItemBackgroundBorderless"
                android:contentDescription="Filter" />

        </LinearLayout>

    </androidx.appcompat.widget.AppCompatToolbar>

    <!-- Scrollable Content -->
    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="@dimen/spacing_lg">

            <!-- Search Bar -->
            <com.google.android.material.textfield.TextInputLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginBottom="@dimen/spacing_lg"
                app:startIconDrawable="@drawable/ic_search"
                app:hint="@string/home_search">

                <com.google.android.material.textfield.TextInputEditText
                    android:id="@+id/searchInput"
                    android:layout_width="match_parent"
                    android:layout_height="@dimen/input_height"
                    android:inputType="text" />

            </com.google.android.material.textfield.TextInputLayout>

            <!-- Category Filter Chips -->
            <HorizontalScrollView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginBottom="@dimen/spacing_lg"
                android:scrollbars="none">

                <LinearLayout
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal"
                    android:gravity="center_vertical"
                    android:spacing="@dimen/spacing_sm">

                    <!-- Chips will be added programmatically -->

                </LinearLayout>

            </HorizontalScrollView>

            <!-- Total Spent Card -->
            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="140dp"
                android:layout_marginBottom="@dimen/spacing_lg"
                app:cardBackgroundColor="@color/primary"
                app:cardCornerRadius="16dp"
                app:cardElevation="@dimen/elevation_level_3">

                <FrameLayout
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:padding="@dimen/spacing_lg">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="match_parent"
                        android:orientation="vertical"
                        android:gravity="center">

                        <TextView
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:text="@string/home_total_spent"
                            android:textColor="@color/on_primary"
                            android:textSize="14sp"
                            android:opacity="0.8" />

                        <TextView
                            android:id="@+id/tvTotalSpent"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:text="₫1,250,000"
                            android:textColor="@color/white"
                            android:textSize="36sp"
                            android:textStyle="bold"
                            android:fontFamily="@font/manrope_bold"
                            android:layout_marginTop="@dimen/spacing_sm" />

                    </LinearLayout>

                </FrameLayout>

            </com.google.android.material.card.MaterialCardView>

            <!-- Expense Groups RecyclerView -->
            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/rvExpenses"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager" />

            <!-- Empty State -->
            <LinearLayout
                android:id="@+id/emptyStateLayout"
                android:layout_width="match_parent"
                android:layout_height="200dp"
                android:orientation="vertical"
                android:gravity="center"
                android:visibility="gone">

                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="@string/home_no_expenses"
                    android:textSize="16sp"
                    android:textStyle="bold"
                    android:gravity="center"
                    android:textColor="@color/text_primary" />

                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="@string/home_add_first"
                    android:textSize="14sp"
                    android:gravity="center"
                    android:textColor="@color/text_secondary"
                    android:layout_marginTop="@dimen/spacing_md" />

            </LinearLayout>

        </LinearLayout>

    </ScrollView>

    <!-- FAB -->
    <com.google.android.material.floatingactionbutton.FloatingActionButton
        android:id="@+id/fabAddExpense"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="end|bottom"
        android:layout_margin="@dimen/spacing_lg"
        android:src="@drawable/ic_add"
        app:backgroundTint="@color/primary" />

</LinearLayout>
```

- [ ] **Step 2: Commit the redesigned home layout**

```bash
git add app/src/main/res/layout/fragment_home.xml
git commit -m "feat: redesign home fragment with Material Design 3 styling"
```

---

## Task 4: Redesign item_expense.xml

**Files:**
- Modify: `app/src/main/res/layout/item_expense.xml`

- [ ] **Step 1: Replace item_expense.xml with new design**

```xml
<?xml version="1.0" encoding="utf-8"?>
<com.google.android.material.card.MaterialCardView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="@dimen/spacing_sm"
    app:cardBackgroundColor="@color/surface"
    app:cardCornerRadius="12dp"
    app:cardElevation="@dimen/elevation_level_2"
    app:strokeColor="@color/outline_variant"
    app:strokeWidth="1dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:padding="@dimen/spacing_lg"
        android:gravity="center_vertical">

        <!-- Category Icon Background -->
        <FrameLayout
            android:layout_width="@dimen/icon_2xl"
            android:layout_height="@dimen/icon_2xl"
            android:layout_marginEnd="@dimen/spacing_lg"
            android:background="@drawable/shape_category_icon"
            android:gravity="center">

            <ImageView
                android:id="@+id/ivCategoryIcon"
                android:layout_width="@dimen/icon_lg"
                android:layout_height="@dimen/icon_lg"
                android:src="@drawable/ic_favorite"
                android:tint="@color/primary"
                android:scaleType="centerInside" />

        </FrameLayout>

        <!-- Content -->
        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:id="@+id/tvDescription"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="Artisan Bakery"
                android:textSize="16sp"
                android:textStyle="bold"
                android:textColor="@color/on_surface"
                android:fontFamily="@font/manrope_bold" />

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="horizontal"
                android:layout_marginTop="@dimen/spacing_xs"
                android:gravity="center_vertical">

                <TextView
                    android:id="@+id/tvCategory"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="Food"
                    android:textSize="13sp"
                    android:textColor="@color/on_surface_variant" />

                <TextView
                    android:id="@+id/tvDate"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="Today"
                    android:textSize="11sp"
                    android:textColor="@color/outline" />

            </LinearLayout>

        </LinearLayout>

        <!-- Amount -->
        <TextView
            android:id="@+id/tvAmount"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="-₫120,000"
            android:textSize="16sp"
            android:textStyle="bold"
            android:textColor="@color/error"
            android:fontFamily="@font/manrope_bold"
            android:layout_marginStart="@dimen/spacing_lg"
            android:layout_marginEnd="@dimen/spacing_md" />

        <!-- Delete Button -->
        <ImageButton
            android:id="@+id/btnDelete"
            android:layout_width="@dimen/icon_md"
            android:layout_height="@dimen/icon_md"
            android:src="@drawable/ic_delete"
            android:contentDescription="Delete"
            android:background="?attr/selectableItemBackground"
            android:scaleType="centerInside"
            android:tint="@color/error" />

    </LinearLayout>

</com.google.android.material.card.MaterialCardView>
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/res/layout/item_expense.xml
git commit -m "feat: redesign expense list item with Material Design 3"
```

---

## Task 5: Redesign fragment_add_expense.xml

**Files:**
- Modify: `app/src/main/res/layout/fragment_add_expense.xml`

- [ ] **Step 1: Replace fragment_add_expense.xml with new elegant form design**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="@color/background">

    <!-- Top App Bar -->
    <androidx.appcompat.widget.AppCompatToolbar
        android:id="@+id/topAppBar"
        android:layout_width="match_parent"
        android:layout_height="@dimen/app_bar_height"
        android:background="@color/surface"
        app:title="@string/add_title"
        app:titleTextColor="@color/primary"
        app:navigationIcon="@drawable/ic_back" />

    <!-- Scrollable Form Content -->
    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="@dimen/spacing_lg">

            <!-- Context Card -->
            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginBottom="@dimen/spacing_lg"
                app:cardBackgroundColor="@color/surface_container_low"
                app:cardCornerRadius="12dp"
                app:strokeColor="@color/primary"
                app:strokeWidth="2dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="@dimen/spacing_lg">

                    <TextView
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:text="@string/add_transaction_context"
                        android:textSize="12sp"
                        android:textStyle="bold"
                        android:textColor="@color/secondary"
                        android:letterSpacing="0.05" />

                    <TextView
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:text="Recording new outgoing flow for balance stability."
                        android:textSize="13sp"
                        android:textColor="@color/on_surface_variant"
                        android:layout_marginTop="@dimen/spacing_sm" />

                </LinearLayout>

            </com.google.android.material.card.MaterialCardView>

            <!-- Amount Input Section -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                android:layout_marginBottom="@dimen/spacing_lg">

                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="@string/add_amount"
                    android:textSize="12sp"
                    android:textStyle="bold"
                    android:textColor="@color/secondary"
                    android:layout_marginBottom="@dimen/spacing_sm" />

                <com.google.android.material.textfield.TextInputLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    app:hint="@string/add_amount_hint"
                    app:prefixText="₫">

                    <com.google.android.material.textfield.TextInputEditText
                        android:id="@+id/etAmount"
                        android:layout_width="match_parent"
                        android:layout_height="@dimen/input_height"
                        android:inputType="numberDecimal"
                        android:textSize="24sp"
                        android:textStyle="bold" />

                </com.google.android.material.textfield.TextInputLayout>

            </LinearLayout>

            <!-- Category Grid -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                android:layout_marginBottom="@dimen/spacing_lg">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="horizontal"
                    android:gravity="center_vertical"
                    android:layout_marginBottom="@dimen/spacing_md">

                    <TextView
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_weight="1"
                        android:text="@string/add_category"
                        android:textSize="12sp"
                        android:textStyle="bold"
                        android:textColor="@color/secondary"
                        android:letterSpacing="0.05" />

                    <TextView
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:text="SELECT ONE"
                        android:textSize="10sp"
                        android:textColor="@color/outline" />

                </LinearLayout>

                <!-- Category Buttons Grid -->
                <GridLayout
                    android:id="@+id/categoryGrid"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:columnCount="3"
                    android:rowCount="3"
                    android:spacing="@dimen/spacing_sm">

                    <!-- Categories will be added programmatically -->

                </GridLayout>

            </LinearLayout>

            <!-- Description Input -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                android:layout_marginBottom="@dimen/spacing_lg">

                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="@string/add_description"
                    android:textSize="12sp"
                    android:textStyle="bold"
                    android:textColor="@color/secondary"
                    android:layout_marginBottom="@dimen/spacing_sm" />

                <com.google.android.material.textfield.TextInputLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    app:hint="@string/add_description_hint">

                    <com.google.android.material.textfield.TextInputEditText
                        android:id="@+id/etDescription"
                        android:layout_width="match_parent"
                        android:layout_height="80dp"
                        android:inputType="text|textMultiLine"
                        android:gravity="top|start" />

                </com.google.android.material.textfield.TextInputLayout>

            </LinearLayout>

            <!-- Date & Time Section -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="horizontal"
                android:spacing="@dimen/spacing_md"
                android:layout_marginBottom="@dimen/spacing_2xl">

                <!-- Date -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:orientation="vertical">

                    <TextView
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:text="@string/add_date"
                        android:textSize="10sp"
                        android:textStyle="bold"
                        android:textColor="@color/outline"
                        android:layout_marginBottom="@dimen/spacing_sm" />

                    <Button
                        android:id="@+id/btnDate"
                        android:layout_width="match_parent"
                        android:layout_height="@dimen/input_height"
                        android:text="Dec 15, 2024"
                        android:textColor="@color/on_surface"
                        android:background="@drawable/shape_chip"
                        android:drawableStart="@drawable/ic_calendar" />

                </LinearLayout>

                <!-- Time -->
                <LinearLayout
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:orientation="vertical">

                    <TextView
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:text="@string/add_time"
                        android:textSize="10sp"
                        android:textStyle="bold"
                        android:textColor="@color/outline"
                        android:layout_marginBottom="@dimen/spacing_sm" />

                    <Button
                        android:id="@+id/btnTime"
                        android:layout_width="match_parent"
                        android:layout_height="@dimen/input_height"
                        android:text="14:30"
                        android:textColor="@color/on_surface"
                        android:background="@drawable/shape_chip"
                        android:drawableStart="@drawable/ic_time" />

                </LinearLayout>

            </LinearLayout>

        </LinearLayout>

    </ScrollView>

    <!-- Bottom Action Buttons -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="@dimen/spacing_lg"
        android:background="@color/surface">

        <Button
            android:id="@+id/btnSave"
            android:layout_width="match_parent"
            android:layout_height="@dimen/button_height"
            android:text="@string/add_submit"
            android:textColor="@color/on_primary"
            android:textStyle="bold"
            android:background="@drawable/shape_button_primary"
            android:layout_marginBottom="@dimen/spacing_sm" />

        <Button
            android:id="@+id/btnCancel"
            android:layout_width="match_parent"
            android:layout_height="@dimen/button_height"
            android:text="@string/add_cancel"
            android:textColor="@color/primary"
            android:textStyle="bold"
            android:background="@drawable/button_outline_background" />

    </LinearLayout>

</LinearLayout>
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/res/layout/fragment_add_expense.xml
git commit -m "feat: redesign add expense fragment with elegant form layout"
```

---

## Task 6: Redesign fragment_summary.xml (Analytics)

**Files:**
- Modify: `app/src/main/res/layout/fragment_summary.xml`

The design includes:
- Top app bar with menu and profile
- Period selector buttons (7 Days, 30 Days, All Time)
- Total spending hero card with trend indicator
- Bento grid with category breakdown donut chart and daily trends bar chart
- Top spending list with progress bars
- Spending insights banner

- [ ] **Step 1: Replace fragment_summary.xml with new analytics design**

(Full layout code - due to length, showing key sections)

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="@color/background">

    <!-- Top App Bar -->
    <androidx.appcompat.widget.AppCompatToolbar
        android:layout_width="match_parent"
        android:layout_height="@dimen/app_bar_height"
        android:background="@color/surface"
        app:title="@string/summary_title"
        app:titleTextColor="@color/primary"
        app:navigationIcon="@drawable/ic_menu" />

    <!-- Scrollable Content -->
    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="@dimen/spacing_lg">

            <!-- Period Selector Chips -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="horizontal"
                android:gravity="center"
                android:spacing="@dimen/spacing_sm"
                android:layout_marginBottom="@dimen/spacing_lg">

                <Button
                    android:id="@+id/btn7Days"
                    android:layout_width="0dp"
                    android:layout_height="40dp"
                    android:layout_weight="1"
                    android:text="7 Days"
                    android:textColor="@color/on_primary"
                    android:background="@drawable/shape_button_primary" />

                <Button
                    android:id="@+id/btn30Days"
                    android:layout_width="0dp"
                    android:layout_height="40dp"
                    android:layout_weight="1"
                    android:text="30 Days"
                    android:textColor="@color/on_surface_variant"
                    android:background="@drawable/shape_chip" />

                <Button
                    android:id="@+id/btnAllTime"
                    android:layout_width="0dp"
                    android:layout_height="40dp"
                    android:layout_weight="1"
                    android:text="All Time"
                    android:textColor="@color/on_surface_variant"
                    android:background="@drawable/shape_chip" />

            </LinearLayout>

            <!-- Total Spending Hero Card -->
            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="140dp"
                android:layout_marginBottom="@dimen/spacing_lg"
                app:cardBackgroundColor="@color/primary"
                app:cardCornerRadius="16dp"
                app:cardElevation="@dimen/elevation_level_3">

                <FrameLayout
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:padding="@dimen/spacing_lg">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="match_parent"
                        android:orientation="vertical"
                        android:gravity="center">

                        <TextView
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:text="@string/summary_total_spent"
                            android:textColor="@color/on_primary"
                            android:opacity="0.8"
                            android:textSize="13sp" />

                        <TextView
                            android:id="@+id/tvTotalSpent"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:text="₫4,520,000"
                            android:textColor="@color/white"
                            android:textSize="36sp"
                            android:textStyle="bold"
                            android:fontFamily="@font/manrope_bold"
                            android:layout_marginTop="@dimen/spacing_sm" />

                        <LinearLayout
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:orientation="horizontal"
                            android:layout_marginTop="@dimen/spacing_sm">

                            <ImageView
                                android:layout_width="16dp"
                                android:layout_height="16dp"
                                android:src="@drawable/ic_trending_up"
                                android:tint="@color/primary_fixed" />

                            <TextView
                                android:layout_width="wrap_content"
                                android:layout_height="wrap_content"
                                android:text="@string/summary_trend"
                                android:textColor="@color/primary_fixed"
                                android:textSize="13sp"
                                android:layout_marginStart="@dimen/spacing_xs" />

                        </LinearLayout>

                    </LinearLayout>

                </FrameLayout>

            </com.google.android.material.card.MaterialCardView>

            <!-- Category Breakdown Section -->
            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginBottom="@dimen/spacing_lg"
                app:cardBackgroundColor="@color/surface_container_low"
                app:cardCornerRadius="12dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical"
                    android:padding="@dimen/spacing_lg">

                    <TextView
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:text="@string/summary_breakdown"
                        android:textSize="16sp"
                        android:textStyle="bold"
                        android:textColor="@color/on_surface"
                        android:layout_marginBottom="@dimen/spacing_lg" />

                    <!-- Donut Chart Placeholder -->
                    <FrameLayout
                        android:layout_width="match_parent"
                        android:layout_height="200dp"
                        android:layout_marginBottom="@dimen/spacing_lg"
                        android:gravity="center">

                        <View
                            android:layout_width="120dp"
                            android:layout_height="120dp"
                            android:background="@drawable/ic_chart" />

                    </FrameLayout>

                    <!-- Category Legend -->
                    <androidx.recyclerview.widget.RecyclerView
                        android:id="@+id/rvCategoryBreakdown"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager" />

                </LinearLayout>

            </com.google.android.material.card.MaterialCardView>

            <!-- Top Spending List -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="vertical"
                android:layout_marginBottom="@dimen/spacing_lg">

                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text="@string/summary_top_spending"
                    android:textSize="16sp"
                    android:textStyle="bold"
                    android:textColor="@color/on_surface"
                    android:layout_marginBottom="@dimen/spacing_md" />

                <androidx.recyclerview.widget.RecyclerView
                    android:id="@+id/rvTopSpending"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager" />

            </LinearLayout>

        </LinearLayout>

    </ScrollView>

</LinearLayout>
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/res/layout/fragment_summary.xml
git commit -m "feat: redesign analytics/summary fragment with charts and metrics"
```

---

## Task 7: Redesign fragment_profile.xml (Settings)

**Files:**
- Modify: `app/src/main/res/layout/fragment_profile.xml`

- [ ] **Step 1: Replace fragment_profile.xml with new profile design**

(Showing key sections)

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="@color/background">

    <!-- Top App Bar -->
    <androidx.appcompat.widget.AppCompatToolbar
        android:layout_width="match_parent"
        android:layout_height="@dimen/app_bar_height"
        android:background="@color/surface"
        app:title="@string/profile_title"
        app:titleTextColor="@color/primary"
        app:navigationIcon="@drawable/ic_back" />

    <!-- Scrollable Content -->
    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="@dimen/spacing_lg">

            <!-- Profile Hero Section -->
            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="160dp"
                android:layout_marginBottom="@dimen/spacing_lg"
                app:cardBackgroundColor="@color/primary"
                app:cardCornerRadius="16dp"
                app:cardElevation="@dimen/elevation_level_3">

                <FrameLayout
                    android:layout_width="match_parent"
                    android:layout_height="match_parent"
                    android:padding="@dimen/spacing_lg">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="match_parent"
                        android:orientation="vertical"
                        android:gravity="center">

                        <TextView
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:text="@string/profile_account_holder"
                            android:textColor="@color/on_primary"
                            android:opacity="0.8"
                            android:textSize="13sp" />

                        <TextView
                            android:id="@+id/tvUserName"
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:text="Alex Sterling"
                            android:textColor="@color/white"
                            android:textSize="24sp"
                            android:textStyle="bold"
                            android:fontFamily="@font/manrope_bold"
                            android:layout_marginTop="@dimen/spacing_sm" />

                        <TextView
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:text="@string/profile_member_since"
                            android:textColor="@color/on_primary"
                            android:opacity="0.9"
                            android:textSize="13sp"
                            android:layout_marginTop="@dimen/spacing_sm" />

                    </LinearLayout>

                </FrameLayout>

            </com.google.android.material.card.MaterialCardView>

            <!-- Settings List -->
            <com.google.android.material.card.MaterialCardView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                app:cardBackgroundColor="@color/surface_container_low"
                app:cardCornerRadius="12dp">

                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical">

                    <!-- Settings Header -->
                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="horizontal"
                        android:padding="@dimen/spacing_lg"
                        android:gravity="center_vertical"
                        android:borderBottom="1dp"
                        android:borderColor="@color/outline_variant">

                        <TextView
                            android:layout_width="match_parent"
                            android:layout_height="wrap_content"
                            android:text="@string/profile_settings"
                            android:textSize="12sp"
                            android:textStyle="bold"
                            android:textColor="@color/secondary"
                            android:letterSpacing="0.05" />

                    </LinearLayout>

                    <!-- Settings Items RecyclerView -->
                    <androidx.recyclerview.widget.RecyclerView
                        android:id="@+id/rvSettings"
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager" />

                </LinearLayout>

            </com.google.android.material.card.MaterialCardView>

        </LinearLayout>

    </ScrollView>

</LinearLayout>
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/res/layout/fragment_profile.xml
git commit -m "feat: redesign profile fragment with elegant settings list"
```

---

## Task 8: Create Missing Icon Drawables

**Files:**
- Create: `app/src/main/res/drawable/ic_*.xml` (multiple icons)

- [ ] **Step 1: Create missing icon drawables**

Create the following icons as vector drawables:
- `ic_menu.xml` - Menu icon
- `ic_search.xml` - Search icon
- `ic_filter.xml` - Filter icon
- `ic_calendar.xml` - Calendar icon
- `ic_time.xml` - Time/Clock icon
- `ic_trending_up.xml` - Trending up arrow
- `ic_delete.xml` - Delete/Trash icon

Example for `ic_menu.xml`:
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="@android:color/white"
        android:pathData="M3,6h18v2H3V6zm0,5h18v2H3v-2zm0,5h18v2H3v-2z" />
</vector>
```

(Create similar files for other icons)

- [ ] **Step 2: Commit all icon files**

```bash
git add app/src/main/res/drawable/ic_*.xml
git commit -m "feat: add missing icon drawable resources"
```

---

## Task 9: Create fragment_onboard.xml (Onboarding Screen)

**Files:**
- Create: `app/src/main/res/layout/fragment_onboard.xml`

- [ ] **Step 1: Create onboarding layout**

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="@color/surface"
    android:gravity="center_horizontal">

    <!-- Top Action Bar -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:gravity="end"
        android:padding="@dimen/spacing_lg">

        <Button
            android:id="@+id/btnSkip"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="@string/onboard_skip"
            android:textColor="@color/on_surface_variant"
            android:background="?attr/selectableItemBackground"
            android:paddingStart="@dimen/spacing_md"
            android:paddingEnd="@dimen/spacing_md" />

    </LinearLayout>

    <!-- Main Content -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1"
        android:orientation="vertical"
        android:gravity="center"
        android:padding="@dimen/spacing_lg">

        <!-- Icon -->
        <ImageView
            android:layout_width="160dp"
            android:layout_height="160dp"
            android:src="@drawable/ic_wallet"
            android:tint="@color/primary"
            android:layout_marginBottom="@dimen/spacing_2xl" />

        <!-- Title -->
        <TextView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="@string/onboard_title"
            android:textSize="28sp"
            android:textStyle="bold"
            android:textColor="@color/on_surface"
            android:gravity="center"
            android:fontFamily="@font/manrope_bold"
            android:layout_marginBottom="@dimen/spacing_md" />

        <!-- Description -->
        <TextView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="@string/onboard_description"
            android:textSize="16sp"
            android:textColor="@color/on_surface_variant"
            android:gravity="center"
            android:layout_marginBottom="@dimen/spacing_2xl" />

        <!-- Feature List -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:spacing="@dimen/spacing_lg">

            <!-- Feature 1 -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="horizontal"
                android:gravity="center_vertical">

                <FrameLayout
                    android:layout_width="48dp"
                    android:layout_height="48dp"
                    android:layout_marginEnd="@dimen/spacing_lg"
                    android:background="@drawable/shape_category_icon"
                    android:gravity="center">

                    <ImageView
                        android:layout_width="24dp"
                        android:layout_height="24dp"
                        android:src="@drawable/ic_add_circle"
                        android:tint="@color/primary" />

                </FrameLayout>

                <TextView
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="@string/onboard_feature_1"
                    android:textSize="16sp"
                    android:textColor="@color/on_surface" />

            </LinearLayout>

            <!-- Feature 2 -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="horizontal"
                android:gravity="center_vertical">

                <FrameLayout
                    android:layout_width="48dp"
                    android:layout_height="48dp"
                    android:layout_marginEnd="@dimen/spacing_lg"
                    android:background="@drawable/shape_category_icon"
                    android:gravity="center">

                    <ImageView
                        android:layout_width="24dp"
                        android:layout_height="24dp"
                        android:src="@drawable/ic_category"
                        android:tint="@color/primary" />

                </FrameLayout>

                <TextView
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="@string/onboard_feature_2"
                    android:textSize="16sp"
                    android:textColor="@color/on_surface" />

            </LinearLayout>

            <!-- Feature 3 -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="horizontal"
                android:gravity="center_vertical">

                <FrameLayout
                    android:layout_width="48dp"
                    android:layout_height="48dp"
                    android:layout_marginEnd="@dimen/spacing_lg"
                    android:background="@drawable/shape_category_icon"
                    android:gravity="center">

                    <ImageView
                        android:layout_width="24dp"
                        android:layout_height="24dp"
                        android:src="@drawable/ic_chart"
                        android:tint="@color/primary" />

                </FrameLayout>

                <TextView
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="@string/onboard_feature_3"
                    android:textSize="16sp"
                    android:textColor="@color/on_surface" />

            </LinearLayout>

        </LinearLayout>

    </LinearLayout>

    <!-- Footer -->
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="@dimen/spacing_lg">

        <!-- Progress Indicators -->
        <LinearLayout
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:gravity="center"
            android:spacing="@dimen/spacing_sm"
            android:layout_gravity="center"
            android:layout_marginBottom="@dimen/spacing_lg">

            <View
                android:layout_width="24dp"
                android:layout_height="4dp"
                android:background="@color/primary"
                android:layout_margin="@dimen/spacing_xs" />

            <View
                android:layout_width="8dp"
                android:layout_height="4dp"
                android:background="@color/outline_variant"
                android:layout_margin="@dimen/spacing_xs" />

            <View
                android:layout_width="8dp"
                android:layout_height="4dp"
                android:background="@color/outline_variant"
                android:layout_margin="@dimen/spacing_xs" />

        </LinearLayout>

        <!-- Get Started Button -->
        <Button
            android:id="@+id/btnGetStarted"
            android:layout_width="match_parent"
            android:layout_height="@dimen/button_height"
            android:text="@string/onboard_get_started"
            android:textColor="@color/on_primary"
            android:textStyle="bold"
            android:background="@drawable/shape_button_primary" />

    </LinearLayout>

</LinearLayout>
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/res/layout/fragment_onboard.xml
git commit -m "feat: create onboarding fragment with elegant welcome screen"
```

---

## Task 10: Add Missing String Resources

**Files:**
- Modify: `app/src/main/res/values/strings.xml`

- [ ] **Step 1: Add new strings needed for redesigned layouts**

Add to strings.xml:
```xml
    <!-- Home Screen -->
    <string name="home_search">Search expenses…</string>
    <string name="home_total_spent_period">Total spent for Last 7 days</string>

    <!-- Add Expense -->
    <string name="add_transaction_context">Transaction Context</string>
    <string name="add_time">Time</string>

    <!-- Summary -->
    <string name="summary_trend">+12% vs last period</string>
    <string name="summary_top_spending">Top Spending</string>

    <!-- Profile -->
    <string name="profile_account_holder">Account Holder</string>
    <string name="profile_member_since">Premium Member • Since 2023</string>

    <!-- Onboarding -->
    <string name="onboard_skip">Skip</string>
    <string name="onboard_title">Take Control of Your Finances</string>
    <string name="onboard_description">Track expenses, organize by category, and see clear insights — all in one beautiful, simple app.</string>
    <string name="onboard_feature_1">Quick expense entry</string>
    <string name="onboard_feature_2">Custom categories</string>
    <string name="onboard_feature_3">Smart charts &amp; reports</string>
    <string name="onboard_get_started">Get Started</string>
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/res/values/strings.xml
git commit -m "feat: add new string resources for redesigned layouts"
```

---

## Task 11: Final Build & Testing

**Files:**
- No new files, but build and verify

- [ ] **Step 1: Clean build the project**

```bash
cd /Users/nhathuy/Desktop/my-project/PersonalExpenseTracker
./gradlew clean build
```

Expected output: BUILD SUCCESSFUL

- [ ] **Step 2: Verify no compilation errors**

```bash
./gradlew assembleDebug
```

Expected: APK generated without errors

- [ ] **Step 3: Commit final state**

```bash
git add -A
git commit -m "feat: complete Material Design 3 layout redesign for Precision Ledger"
```

---

## Summary

This plan transforms all XML layouts from basic Material Design components to a premium "Precision Ledger" experience with:

✅ Elegant Material Design 3 styling
✅ Botanical teal primary color (#036b61)
✅ Sophisticated card designs with proper elevation
✅ Modern typography (Manrope for headlines, Inter for body)
✅ Smooth interactions and visual polish
✅ Proper spacing and visual hierarchy
✅ Comprehensive onboarding experience

All 11 tasks are bite-sized and independently executable. After completion, the app will have a production-ready UI matching the HTML mockups provided.

