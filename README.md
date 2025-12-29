# ThemeManager - Complete Light/Dark Theme System for Android

[![Kotlin](https://img.shields.io/badge/Kotlin-1.9-blue?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![API](https://img.shields.io/badge/API-21%2B-orange.svg)](#)
[![](https://jitpack.io/v/Excelsior-Technologies-Community/Android_ThemeManager.svg)](https://jitpack.io/#Excelsior-Technologies-Community/Android_ThemeManager)

**ThemeManager** is a powerful Android library that provides a complete light/dark theme switching system. Easily implement Light, Dark, and System theme modes with smooth animations, persistent preferences, and Material Design compliance. Zero-configuration setup with automatic initialization.

---

## 📸 Preview

<img src="app/src/main/assets/Video.gif"
       alt="Theme Manager Library Demo" 
      height="320"/>

---

## ✨ Features

- **Three Theme Modes**: Light, Dark, and Follow System settings
- **Automatic Persistence**: Saves user preferences across app restarts
- **Smooth Animations**: Background color transitions with customizable duration
- **Zero-Configuration**: Automatic initialization via ContentProvider
- **Runtime Customization**: Change themes and colors programmatically
- **Material Design 3**: Full compatibility with Material Components
- **System Bar Styling**: Automatic status and navigation bar color adaptation
- **Custom Layout Support**: `ThemeLayout` with theme-aware background animations
- **Listener System**: React to theme changes without activity recreation
- **Lightweight**: Minimal overhead, uses native AppCompat APIs

---

## 📦 Installation

**Step 1:** Add JitPack repository to your root `build.gradle`:

```gradle
allprojects {
    repositories {
        maven { url 'https://jitpack.io' }
    }
}
```

**Step 2:** Add dependency to your app module's `build.gradle`:

```gradle
dependencies {
    implementation("com.github.Excelsior-Technologies-Community:Android_ThemeManager:1.0.0")
}
```

---

## 🚀 Usage

### Basic Setup - Manifest

```xml
<application
    android:name=".ThemeApplication"
    android:theme="@style/Theme.ThemeManager.Light"
    android:allowBackup="true">
    
    <activity
        android:name=".MainActivity"
        android:exported="true">
        <intent-filter>
            <action android:name="android.intent.action.MAIN" />
            <category android:name="android.intent.category.LAUNCHER" />
        </intent-filter>
    </activity>
</application>
```

### Application Class (Optional but Recommended)

```kotlin
class ThemeApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // ThemeManager initializes automatically via ContentProvider
        // This ensures everything is ready before activities start
        ThemeManager.getInstance(this).initialize()
    }
}
```

### ThemeAwareActivity (Recommended Approach)

```kotlin
class MainActivity : ThemeAwareActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        // Access theme manager directly
        val themeManager = this.themeManager
        
        // Theme switching buttons
        findViewById<Button>(R.id.btnLightTheme).setOnClickListener {
            themeManager.setLightTheme(recreateActivity = true)
        }
        
        findViewById<Button>(R.id.btnDarkTheme).setOnClickListener {
            themeManager.setDarkTheme(recreateActivity = true)
        }
        
        findViewById<Button>(R.id.btnSystemTheme).setOnClickListener {
            themeManager.setSystemTheme(recreateActivity = true)
        }
        
        findViewById<Button>(R.id.btnToggleTheme).setOnClickListener {
            themeManager.toggleTheme(recreateActivity = true)
        }
        
        // Display current theme
        findViewById<TextView>(R.id.textCurrentTheme).text = 
            "Current: ${themeManager.getCurrentTheme().name}"
    }
    
    // Optional: Override to react to theme changes without recreation
    override fun onThemeChanged(oldMode: ThemeMode, newMode: ThemeMode) {
        super.onThemeChanged(oldMode, newMode)
        // Update UI elements that don't need recreation
        updateCustomViews(newMode)
    }
}
```

### Manual Integration with AppCompatActivity

```kotlin
class ManualActivity : AppCompatActivity(), ThemeChangeListener {
    private lateinit var themeManager: ThemeManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        // Initialize before super
        themeManager = ThemeManager.getInstance(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manual)
        
        // Register activity for recreation
        themeManager.registerActivity(this)
        themeManager.addThemeChangeListener(this)
        
        setupButtons()
        updateThemeDisplay()
    }
    
    private fun setupButtons() {
        findViewById<Button>(R.id.btnLight).setOnClickListener {
            themeManager.setLightTheme(recreateActivity = true)
        }
        findViewById<Button>(R.id.btnDark).setOnClickListener {
            themeManager.setDarkTheme(recreateActivity = true)
        }
        findViewById<Button>(R.id.btnSystem).setOnClickListener {
            themeManager.setSystemTheme(recreateActivity = true)
        }
    }
    
    private fun updateThemeDisplay() {
        val current = themeManager.getCurrentTheme()
        val isDark = themeManager.isDarkThemeActive(this)
        
        findViewById<TextView>(R.id.statusText).text = buildString {
            append("Mode: ${current.name}\n")
            append("Dark Active: $isDark")
        }
    }
    
    override fun onThemeChanged(oldMode: ThemeMode, newMode: ThemeMode) {
        updateThemeDisplay()
    }
    
    override fun onDestroy() {
        themeManager.removeThemeChangeListener(this)
        super.onDestroy()
    }
}
```

### Using ThemeLayout for Animated Backgrounds

```xml
<com.ext.theme_manager.ui.ThemeLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    app:themeAnimationEnabled="true"
    app:enableDarkMode="true"
    app:themeMode="2"
    app:backgroundColor="@color/white">

    <ScrollView
        android:layout_width="match_parent"
        android:layout_height="match_parent">
        
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="24dp">
            
            <!-- Your content here -->
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Theme-Aware Content"
                android:textColor="?attr/colorOnBackground"
                android:textSize="24sp" />
                
        </LinearLayout>
        
    </ScrollView>

</com.ext.theme_manager.ui.ThemeLayout>
```

### Runtime Theme & Color Customization

```kotlin
class SettingsActivity : ThemeAwareActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        
        val themeManager = this.themeManager
        
        // Custom color switching
        findViewById<Button>(R.id.btnBlueTheme).setOnClickListener {
            themeManager.saveColors(
                primaryColor = Color.parseColor("#2196F3"),
                secondaryColor = Color.parseColor("#03DAC6"),
                backgroundColor = Color.parseColor("#E3F2FD")
            )
        }
        
        // Toggle animations
        findViewById<Switch>(R.id.switchAnimations).setOnCheckedChangeListener { _, isChecked ->
            themeManager.setAnimationEnabled(isChecked)
        }
        
        // Force dark mode control
        findViewById<Switch>(R.id.switchForceDark).setOnCheckedChangeListener { _, isChecked ->
            themeManager.setForceDarkAllowed(isChecked)
        }
        
        // Reset to defaults
        findViewById<Button>(R.id.btnReset).setOnClickListener {
            themeManager.resetToDefaults()
        }
    }
}
```

---

## 💻 Advanced Usage

### Custom ThemeListener Implementation

```kotlin
class CustomFragment : Fragment(), ThemeChangeListener {
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val themeManager = ThemeManager.getInstance(requireContext())
        themeManager.addThemeChangeListener(this)
    }
    
    override fun onThemeChanged(oldMode: ThemeMode, newMode: ThemeMode) {
        // Update custom views without recreation
        when (newMode) {
            ThemeMode.LIGHT -> {
                binding.cardView.setCardBackgroundColor(Color.WHITE)
                binding.iconImage.setColorFilter(Color.BLACK)
            }
            ThemeMode.DARK -> {
                binding.cardView.setCardBackgroundColor(Color.parseColor("#121212"))
                binding.iconImage.setColorFilter(Color.WHITE)
            }
            else -> { /* System mode */ }
        }
    }
    
    override fun onColorsChanged(primaryColor: Int?, secondaryColor: Int?, backgroundColor: Int?) {
        primaryColor?.let { binding.toolbar.setBackgroundColor(it) }
        secondaryColor?.let { binding.fab.setBackgroundColor(it) }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        ThemeManager.getInstance(requireContext()).removeThemeChangeListener(this)
    }
}
```

### Custom System Bar Styling

```kotlin
class FullscreenActivity : ThemeAwareActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fullscreen)
        
        // Custom status bar colors based on theme
        val themeManager = this.themeManager
        val isDark = themeManager.isDarkThemeActive(this)
        
        window.statusBarColor = if (isDark) 
            Color.parseColor("#121212") else Color.WHITE
        
        ThemeUtils.setStatusBarStyle(
            window = window,
            color = window.statusBarColor,
            isLight = !isDark
        )
    }
}
```

---

## 🔧 API Reference

### ThemeManager Methods

| Method | Description | Parameters |
|--------|-------------|------------|
| `getInstance(context: Context)` | Get singleton instance | `Context` |
| `setLightTheme(recreateActivity: Boolean)` | Switch to light theme | `recreateActivity: Boolean` |
| `setDarkTheme(recreateActivity: Boolean)` | Switch to dark theme | `recreateActivity: Boolean` |
| `setSystemTheme(recreateActivity: Boolean)` | Follow system theme | `recreateActivity: Boolean` |
| `toggleTheme(recreateActivity: Boolean)` | Toggle light/dark | `recreateActivity: Boolean` |
| `getCurrentTheme()` | Get active theme | Returns `ThemeMode` |
| `isDarkThemeActive(context: Context)` | Check if dark is active | `Context`, Returns `Boolean` |
| `saveColors(primary, secondary, background)` | Save custom colors | `Int?` colors |
| `setAnimationEnabled(enabled: Boolean)` | Enable/disable animations | `Boolean` |
| `setForceDarkAllowed(allowed: Boolean)` | Allow force dark | `Boolean` |
| `resetToDefaults()` | Reset all settings | - |

### ThemeMode Enum

```kotlin
enum class ThemeMode(val value: Int, val nightMode: Int) {
    LIGHT(0, AppCompatDelegate.MODE_NIGHT_NO),
    DARK(1, AppCompatDelegate.MODE_NIGHT_YES),
    SYSTEM(2, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
}
```

### ThemeChangeListener Interface

```kotlin
interface ThemeChangeListener {
    fun onThemeChanged(oldMode: ThemeMode, newMode: ThemeMode)
    fun onThemeChanging(newMode: ThemeMode) // Optional
    fun onColorsChanged(primary: Int?, secondary: Int?, background: Int?) // Optional
}
```

### ThemeLayout Attributes

| Attribute | Type | Default | Description |
|-----------|------|---------|-------------|
| `enableDarkMode` | boolean | true | Enable dark mode support |
| `themeMode` | integer | 2 (SYSTEM) | 0=Light, 1=Dark, 2=System |
| `primaryColor` | color | system default | Custom primary color |
| `secondaryColor` | color | system default | Custom secondary color |
| `backgroundColor` | color | white | Layout background color |
| `themeAnimationEnabled` | boolean | true | Enable background animations |
| `statusBarColor` | color | transparent | Custom status bar color |
| `navigationBarColor` | color | transparent | Custom navigation bar color |
| `forceDarkAllowed` | boolean | true | Allow force dark mode |
| `autoApplyTheme` | boolean | false | Auto-apply theme on inflation |

---

## 📱 ThemeLayout Methods

```kotlin
fun setThemeMode(mode: ThemeMode)                    // Change theme mode
fun setAnimationEnabled(enabled: Boolean)            // Toggle animations
fun getPrimaryColor(): Int                           // Get current primary
fun getSecondaryColor(): Int                         // Get current secondary
```

## 🎨 Included Colors & Themes

### Light Theme Colors (`values/colors.xml`)
- Primary: `#6200EE` (Deep Purple)
- Secondary: `#03DAC6` (Teal)
- Background: `#FFFFFF` (White)
- Surface: `#FFFFFF` (White)

### Dark Theme Colors (`values-night/colors.xml`)
- Primary: `#BB86FC` (Light Purple)
- Secondary: `#03DAC6` (Teal)
- Background: `#121212` (Dark Gray)
- Surface: `#121212` (Dark Gray)

### Base Theme (`values/styles.xml`)
- Parent: `Theme.MaterialComponents.DayNight.DarkActionBar`
- Full Material 3 attribute support

### Dark Theme Overrides (`values-night/styles.xml`)
- Optimized for dark mode with proper contrast ratios
- Elevation overlays enabled
- Force dark disabled for consistent experience

---

## 🛠️ Architecture

### Initialization Flow
1. **ContentProvider** (`ThemeInitializer`) runs before `Application.onCreate()`
2. **ThemeManager** singleton created and saved theme applied
3. **AppCompatDelegate** sets default night mode globally
4. **Activities** start with correct theme applied
5. **ThemeLayout** components register for change notifications

### Theme Switching Process
1. **User clicks** theme button
2. **ThemeManager.applyTheme()** saves preference first
3. **AppCompatDelegate.setDefaultNightMode()** triggers config change
4. **Activities recreate** (if enabled) to reload resources
5. **Listeners notified** of theme change
6. **Animations** run for background transitions

---

## 📝 Methods Summary

### Core Theme Operations
```kotlin
// Theme switching
themeManager.setLightTheme(recreateActivity = true)
themeManager.setDarkTheme(recreateActivity = true)
themeManager.setSystemTheme(recreateActivity = true)
themeManager.toggleTheme(recreateActivity = true)

// State checking
val current = themeManager.getCurrentTheme()
val isDark = themeManager.isDarkThemeActive(context)

// Activity management
themeManager.registerActivity(activity)
themeManager.unregisterActivity()
```

### Color Management
```kotlin
// Save custom colors
themeManager.saveColors(
    primaryColor = Color.BLUE,
    secondaryColor = Color.CYAN,
    backgroundColor = Color.WHITE
)

// Get saved colors with defaults
val (primary, secondary, background) = themeManager.getSavedColors(
    defaultPrimary = Color.BLUE,
    defaultSecondary = Color.CYAN,
    defaultBackground = Color.WHITE
)
```

### Settings
```kotlin
// Animation control
themeManager.setAnimationEnabled(true)
val animationsEnabled = themeManager.isAnimationEnabled()

// Force dark control
themeManager.setForceDarkAllowed(false)
val forceDarkAllowed = themeManager.isForceDarkAllowed()

// Reset everything
themeManager.resetToDefaults()
```

---

## 📄 License

```
MIT License

Copyright (c) 2025 Excelsior Technologies

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

---
