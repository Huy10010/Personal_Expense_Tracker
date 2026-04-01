# How to Run - Personal Expense Tracker

**Phiên bản:** 1.0  
**Cập nhật lần cuối:** April 1, 2026  
**Ứng dụng:** Personal Expense Tracker (Android)

---

## 📋 Table of Contents

1. [System Requirements](#system-requirements)
2. [Setup Prerequisites](#setup-prerequisites)
3. [Method 1: Android Studio (Recommended)](#method-1-android-studio-recommended)
4. [Method 2: Command Line (Gradle)](#method-2-command-line-gradle)
5. [Method 3: Android Emulator](#method-3-android-emulator)
6. [Method 4: Physical Device](#method-4-physical-device)
7. [Troubleshooting](#troubleshooting)
8. [After Running](#after-running)

---

## System Requirements

### Minimum Requirements

| Requirement | Specification |
|-------------|---------------|
| **Android SDK** | API Level 24 (Android 7.0 Nougat) or higher |
| **Target SDK** | API Level 35 (Android 15) |
| **Java** | JDK 11 or higher |
| **Gradle** | 8.0 or higher |
| **RAM** | Minimum 4GB (8GB recommended) |
| **Disk Space** | 2GB minimum for SDK and build artifacts |

### Supported Devices

- ✅ Android phones (API 24+)
- ✅ Android tablets (API 24+)
- ✅ Android emulators
- ✅ Physical devices via ADB

---

## Setup Prerequisites

### Step 1: Install Java Development Kit (JDK)

**Check if Java is installed:**
```bash
java -version
```

**Expected output:**
```
openjdk version "11" 2018-09-25
OpenJDK Runtime Environment (build 11+28)
```

**If Java 11 is not installed:**

**On macOS (using Homebrew):**
```bash
brew install openjdk@11
# Link it to your system
sudo ln -sfn /usr/local/opt/openjdk@11/libexec/openjdk.jdk /Library/Java/JavaVirtualMachines/openjdk-11.jdk
```

**On Windows:**
- Download from: https://jdk.java.net/11/
- Follow the installation wizard
- Set JAVA_HOME environment variable

**On Linux:**
```bash
sudo apt-get update
sudo apt-get install openjdk-11-jdk
```

### Step 2: Install Android Studio

1. Download from: https://developer.android.com/studio
2. Follow the installation wizard
3. Accept the Android SDK License Agreement
4. Let it download the necessary SDK components

### Step 3: Verify Android SDK Installation

Open Terminal/Command Prompt and check:
```bash
# Check if sdkmanager exists
sdkmanager --version

# Should show version like: 34.0.0
```

**If command not found, add SDK tools to PATH:**

**On macOS/Linux:**
```bash
# Add to ~/.zshrc or ~/.bash_profile
export ANDROID_SDK_ROOT=~/Library/Android/sdk
export PATH=$ANDROID_SDK_ROOT/tools:$ANDROID_SDK_ROOT/tools/bin:$PATH
```

**On Windows:**
- Set ANDROID_SDK_ROOT to: `C:\Users\YourUsername\AppData\Local\Android\sdk`
- Add to PATH: `%ANDROID_SDK_ROOT%\tools;%ANDROID_SDK_ROOT%\platform-tools`

### Step 4: Clone the Project

```bash
# Navigate to your desired directory
cd ~/Desktop/my-project

# Clone the repository (if using git)
git clone <repository-url>

# Or navigate to existing project
cd PersonalExpenseTracker
```

---

## Method 1: Android Studio (Recommended)

This is the **easiest method** for beginners.

### Step-by-Step Instructions

**Step 1: Open the Project**

1. Open **Android Studio**
2. Click **File → Open** (or **Open Project** on startup screen)
3. Navigate to `/Users/nhathuy/Desktop/my-project/PersonalExpenseTracker`
4. Click **Open**
5. Android Studio will load the project (this takes 1-2 minutes)

**Step 2: Wait for Gradle Sync**

- You should see a notification: "Gradle Sync in progress..."
- Wait until it completes (✅ Gradle Sync Successful)
- If sync fails, see [Troubleshooting](#troubleshooting)

**Step 3: Select or Create an Emulator**

Two options:

**Option A: Use Existing Emulator**
1. Click on **Device Manager** icon (right side panel)
2. Select an emulator from the list
3. Click the ▶️ Play button to start it
4. Wait for Android to fully boot (1-2 minutes)

**Option B: Create a New Emulator**
1. Click **Device Manager**
2. Click **Create Device**
3. Choose a device profile (e.g., "Pixel 5")
4. Click **Next**
5. Select **Android 15 (API 35)** (or API 24+ if you prefer)
6. Click **Next**
7. Name the device and click **Finish**
8. Start the emulator (▶️ Play button)

**Step 4: Build and Run**

1. Open the **Run** menu → **Run 'app'** (or press ⌃ Control + R on Mac, Shift + F10 on Windows)
2. Select your emulator/device from the dialog
3. Click **OK**
4. Android Studio will:
   - Compile the project
   - Generate the APK
   - Install it on the emulator
   - Launch the app

**Expected result:**
- App opens showing the **Home screen** with empty expense list
- ✅ See "No expenses yet" message
- ✅ Navigation tabs at the bottom work

### Build Output

You should see in the **Build** console:
```
> Task :app:processDebugResources
> Task :app:compileDebugKotlin
> Task :app:packageDebug
> Task :app:assembleDebug

BUILD SUCCESSFUL in 45s
39 actionable tasks: 8 executed, 31 up-to-date

Application installation finished
```

---

## Method 2: Command Line (Gradle)

For those who prefer terminal-based development.

### Prerequisites

Ensure you have:
- ✅ Gradle installed
- ✅ Android SDK installed and PATH configured
- ✅ Emulator running OR physical device connected

### Build Steps

**Step 1: Navigate to Project Directory**

```bash
cd ~/Desktop/my-project/PersonalExpenseTracker
```

**Step 2: Clean Previous Builds (Optional but Recommended)**

```bash
./gradlew clean
```

Expected output:
```
> Task :app:clean

BUILD SUCCESSFUL in 2s
```

**Step 3: Build the Debug APK**

```bash
./gradlew assembleDebug
```

This creates an APK at:
```
app/build/outputs/apk/debug/app-debug.apk
```

Expected output:
```
> Task :app:assembleDebug

BUILD SUCCESSFUL in 45s
```

**Step 4: Install on Emulator/Device**

First, ensure your emulator is running or device is connected:
```bash
adb devices
```

You should see:
```
List of attached devices
emulator-5554          device
```

Then install the APK:
```bash
./gradlew installDebug
```

Or manually:
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

**Step 5: Launch the App**

```bash
# Find the package name (from AndroidManifest.xml)
adb shell am start -n com.example.personalexpensetracker/.ui.MainActivity

# Or use adb shell to launch via package manager
adb shell monkey -p com.example.personalexpensetracker 1
```

---

## Method 3: Android Emulator

Running on a virtual Android device (recommended for testing).

### Setup Emulator

**Start the emulator from command line:**

```bash
# List available emulators
$ANDROID_SDK_ROOT/tools/emulator -list-avds

# Start specific emulator (example)
$ANDROID_SDK_ROOT/tools/emulator -avd Pixel_5_API_35 &
```

**Or use Android Studio's Device Manager:**
1. Click **Device Manager** icon
2. Select emulator
3. Click ▶️ Play button

### Install and Run

Once emulator is running:

```bash
# Build and install
./gradlew installDebug

# Launch app
adb shell am start -n com.example.personalexpensetracker/.ui.MainActivity
```

### Performance Tips

- Emulator is slower than physical device
- Use **AMD processor** or **Intel HAXM** for better performance
- Allocate sufficient RAM (2GB minimum for emulator)
- Use **Android 15 (API 35)** for best compatibility

---

## Method 4: Physical Device

Running on an actual Android phone/tablet.

### Enable Developer Mode

1. Open **Settings** on your Android device
2. Navigate to **About Phone**
3. Tap **Build Number** 7 times rapidly
4. You'll see: "You are now a developer!"
5. Go back and open **Developer Options**
6. Enable **USB Debugging**

### Connect via USB

1. Connect Android device to computer with USB cable
2. Trust the computer prompt if it appears
3. Verify connection:
   ```bash
   adb devices
   ```
4. You should see your device listed:
   ```
   List of attached devices
   XXXXX               device
   ```

### Install and Run

```bash
# Build and install
./gradlew installDebug

# Verify installation
adb shell pm list packages | grep personalexpensetracker

# Launch app
adb shell am start -n com.example.personalexpensetracker/.ui.MainActivity

# Or just see it appear on your device home screen
```

### Monitor Logs (Optional)

While app is running, view logs:
```bash
adb logcat | grep PersonalExpenseTracker
```

---

## Troubleshooting

### Issue 1: "Gradle sync failed"

**Problem:** Android Studio shows "Gradle Sync Failed"

**Solution:**
```bash
# Clean gradle cache
./gradlew --stop
./gradlew clean

# Resync
./gradlew --refresh-dependencies
```

In Android Studio: **File → Invalidate Caches → Invalidate and Restart**

---

### Issue 2: "Android SDK not found"

**Problem:** Build fails with "Android SDK not found"

**Solution:**

Create or update `local.properties`:
```properties
# On macOS/Linux
sdk.dir=/Users/YourUsername/Library/Android/sdk

# On Windows
sdk.dir=C:\\Users\\YourUsername\\AppData\\Local\\Android\\sdk
```

Then retry:
```bash
./gradlew build
```

---

### Issue 3: "Java version mismatch"

**Problem:** Build fails with "No matching toolchains found for JDK 11"

**Solution:**

Check your Java version:
```bash
java -version
# Should show: openjdk version "11"
```

If incorrect, set JAVA_HOME:

**macOS/Linux:**
```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 11)
echo $JAVA_HOME
# Should output path ending in jdk-11.jdk/Contents/Home
```

**Windows:**
```bash
set JAVA_HOME=C:\Program Files\Java\jdk-11
echo %JAVA_HOME%
```

Then retry build.

---

### Issue 4: Emulator won't start

**Problem:** Emulator freezes or won't launch

**Solution:**
```bash
# Kill all emulator processes
adb kill-server

# Restart emulator with more verbose output
$ANDROID_SDK_ROOT/tools/emulator -avd Pixel_5_API_35 -verbose
```

Or in Android Studio:
1. Click **Device Manager**
2. Right-click emulator
3. Click **Wipe Data**
4. Try again

---

### Issue 5: "Build failed: Resource compilation failed"

**Problem:** XML layout or resource files have errors

**Solution:**
```bash
# Clean build artifacts
./gradlew clean

# Force rebuild
./gradlew build --info
```

Check error output for specific resource file errors. Common causes:
- Syntax errors in `fragment_*.xml` files
- Missing drawable resources
- Incorrect color hex codes

---

### Issue 6: App crashes on launch

**Problem:** App installs but crashes immediately

**Solution:**

View logcat to see crash:
```bash
adb logcat | grep "FATAL\|Exception\|ERROR"
```

Common causes:
- Database migration issue → Check `AppDatabase.kt`
- Missing Android runtime permissions (unlikely for this app)
- Layout inflation error → Check XML files

---

### Issue 7: "No connected devices"

**Problem:** ADB can't find your device/emulator

**Solution:**
```bash
# Restart ADB server
adb kill-server
adb start-server

# List connected devices
adb devices

# If device shows "unauthorized", accept prompt on device
```

---

## After Running

### 1. Verify App Works

When the app launches, you should see:

**Home Screen:**
- ✅ Navigation bar at bottom with 4 tabs
- ✅ Empty state message "No expenses yet"
- ✅ Floating Action Button (FAB) to add expense

**Add Expense Screen:**
- ✅ Form with Amount, Category, Description, Date fields
- ✅ Save button works
- ✅ Returns to Home screen

**Summary Screen:**
- ✅ Shows total spent (0.00 initially)
- ✅ Period selector buttons (7 days, 30 days, All)
- ✅ Empty chart display

**Profile Screen:**
- ✅ Shows app version
- ✅ Shows 0 total expenses
- ✅ "Generate Test Data" button

### 2. Generate Test Data (Optional)

To quickly test with data:

1. Navigate to **Profile** screen
2. Tap **"Generate Test Data (40 days)"** button
3. Wait 1-2 seconds for generation
4. Tap **Home** screen
5. You should see 40+ expenses from past 40 days

### 3. Test Features

**Home Screen:**
- Swipe or tap to delete an expense
- See expenses grouped by date
- Count badge shows total expenses

**Add Expense Screen:**
- Fill in amount (e.g., "25.50")
- Select category (Food, Transport, etc.)
- Add description (e.g., "Lunch at cafe")
- Choose date (default today)
- Tap Save
- Verify on Home screen

**Summary Screen:**
- Tap period buttons to see different time ranges
- Watch totals and charts update
- See top 5 spending categories

**Profile Screen:**
- See total stats update
- Export data (if implemented)
- Clear all data (with confirmation)

### 4. Check Logs

To see app activity and debug:

```bash
# Real-time app logs
adb logcat -s PersonalExpenseTracker

# Search for errors
adb logcat | grep "ERROR\|Exception"
```

---

## Build Variants

The app supports multiple build configurations:

### Debug Build (Default)
```bash
./gradlew assembleDebug
# Faster builds, includes debugging info
# Output: app/build/outputs/apk/debug/app-debug.apk
```

### Release Build
```bash
./gradlew assembleRelease
# Optimized, smaller file size
# Output: app/build/outputs/apk/release/app-release.apk
```

---

## Project Structure Quick Reference

```
PersonalExpenseTracker/
├── app/
│   ├── src/main/
│   │   ├── AndroidManifest.xml          # App configuration
│   │   ├── java/com/example/
│   │   │   ├── data/
│   │   │   │   ├── models/              # Entity classes
│   │   │   │   ├── dao/                 # Database access
│   │   │   │   └── repository/          # Repository implementation
│   │   │   ├── presentation/
│   │   │   │   └── viewmodels/          # ViewModels (business logic)
│   │   │   └── ui/
│   │   │       ├── fragments/           # Screen UI files
│   │   │       └── MainActivity.kt      # Main entry point
│   │   └── res/
│   │       ├── layout/                  # XML layouts
│   │       ├── drawable/                # Images and vectors
│   │       ├── values/                  # Colors, strings, styles
│   │       └── values-night/            # Dark mode styles
│   ├── build.gradle.kts                 # App-level build config
│   └── src/androidTest/                 # Instrumentation tests
├── gradle/                              # Gradle wrapper
├── build.gradle.kts                     # Project-level build config
├── gradlew                              # Gradle wrapper script (Mac/Linux)
├── gradlew.bat                          # Gradle wrapper script (Windows)
├── settings.gradle.kts                  # Project settings
├── local.properties                     # Local SDK path
└── README.md                            # Main documentation
```

---

## Performance Benchmarks

Expected performance after running:

| Operation | Expected Time |
|-----------|---------------|
| Clean build | 45-60 seconds |
| Incremental build | 10-15 seconds |
| Install on emulator | 5-10 seconds |
| Install on device | 5 seconds |
| App startup | 1-2 seconds |
| Load 100 expenses | <100 ms |
| Generate 40 days data | 1-2 seconds |

---

## Environment Variables (Optional)

For advanced configuration:

```bash
# Set Android SDK path
export ANDROID_SDK_ROOT=~/Library/Android/sdk

# Set Java home
export JAVA_HOME=$(/usr/libexec/java_home -v 11)

# Disable Gradle daemon (if having issues)
export GRADLE_OPTS="-XX:+HeapDumpOnOutOfMemoryError"
```

---

## Getting Help

If you encounter issues:

1. **Check logs:**
   ```bash
   adb logcat -v threadtime | grep -i exception
   ```

2. **Check Gradle errors:**
   ```bash
   ./gradlew clean build 2>&1 | tee build_error.log
   ```

3. **Refer to documentation:**
   - `docs/README.md` — Project overview
   - `docs/DEVELOPER_MANUAL.md` — Detailed development guide
   - `docs/TROUBLESHOOTING.md` — Common issues and solutions

4. **Android Documentation:**
   - https://developer.android.com/guide/topics/fundamentals
   - https://developer.android.com/studio/run/emulator

---

## Summary Commands Reference

```bash
# Clone and setup
cd ~/Desktop/my-project/PersonalExpenseTracker

# Clean build
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Build and install
./gradlew installDebug

# Start emulator (if not using Android Studio)
emulator -avd Pixel_5_API_35 &

# Check connected devices
adb devices

# Install manually
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Launch app
adb shell am start -n com.example.personalexpensetracker/.ui.MainActivity

# View logs
adb logcat -s PersonalExpenseTracker

# Clear app data
adb shell pm clear com.example.personalexpensetracker
```

---

## Next Steps After Running

1. ✅ Verify app launches without crashes
2. ✅ Test basic functionality (add, view, delete expenses)
3. ✅ Generate test data to see full app
4. ✅ Review code in `app/src/main/java/`
5. ✅ Read `DEVELOPER_MANUAL.md` for code structure
6. ✅ Run unit tests: `./gradlew test`
7. ✅ Run instrumentation tests: `./gradlew connectedAndroidTest`

---

**Version:** 1.0  
**Last Updated:** April 1, 2026  
**Status:** Complete and tested
