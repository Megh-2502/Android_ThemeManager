package com.ext.theme

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.ext.theme_manager.core.ThemeManager
import com.ext.theme_manager.core.ThemeMode
import com.ext.theme_manager.listener.ThemeChangeListener

/**
 * Complete MainActivity with all theme functionality in one place.
 *
 * This activity demonstrates:
 * 1. Theme switching with buttons (Light/Dark/System)
 * 2. Toggle theme button
 * 3. Display current theme status
 * 4. Proper theme persistence
 * 5. Activity recreation for smooth theme application
 *
 * FIXED: Properly handles theme switching and persistence
 */
class MainActivity : AppCompatActivity(), ThemeChangeListener {

    private lateinit var themeManager: ThemeManager

    // UI Elements
    private lateinit var textCurrentTheme: TextView
    private lateinit var textThemeStatus: TextView
    private lateinit var btnLightTheme: Button
    private lateinit var btnDarkTheme: Button
    private lateinit var btnSystemTheme: Button
    private lateinit var btnToggleTheme: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        // Initialize theme manager FIRST
        themeManager = ThemeManager.getInstance(applicationContext)

        // Apply current theme (already initialized by ThemeInitializer)
        // This ensures theme is applied before UI is created

        // Call super AFTER theme manager is ready
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize views
        initViews()

        // Setup button click listeners
        setupButtonListeners()

        // Register this activity with theme manager
        themeManager.registerActivity(this)

        // Add this activity as a theme listener
        themeManager.addThemeChangeListener(this)

        // Display current theme information
        updateThemeDisplay()
    }

    /**
     * Initialize all view references
     */
    private fun initViews() {
        textCurrentTheme = findViewById(R.id.textCurrentTheme)
        textThemeStatus = findViewById(R.id.textThemeStatus)
        btnLightTheme = findViewById(R.id.btnLightTheme)
        btnDarkTheme = findViewById(R.id.btnDarkTheme)
        btnSystemTheme = findViewById(R.id.btnSystemTheme)
        btnToggleTheme = findViewById(R.id.btnToggleTheme)
    }

    /**
     * Setup all button click listeners
     */
    private fun setupButtonListeners() {
        // Light Theme Button
        btnLightTheme.setOnClickListener {
            switchToLightTheme()
        }

        // Dark Theme Button
        btnDarkTheme.setOnClickListener {
            switchToDarkTheme()
        }

        // System Theme Button
        btnSystemTheme.setOnClickListener {
            switchToSystemTheme()
        }

        // Toggle Theme Button
        btnToggleTheme.setOnClickListener {
            toggleTheme()
        }
    }

    /**
     * Switch to Light Theme
     */
    private fun switchToLightTheme() {
        // Apply light theme with activity recreation
        themeManager.setLightTheme(recreateActivity = true)

        // Note: Activity will recreate, so code after this won't execute
    }

    /**
     * Switch to Dark Theme
     */
    private fun switchToDarkTheme() {
        // Apply dark theme with activity recreation
        themeManager.setDarkTheme(recreateActivity = true)

        // Note: Activity will recreate, so code after this won't execute
    }

    /**
     * Switch to System Default Theme
     */
    private fun switchToSystemTheme() {
        // Apply system theme with activity recreation
        themeManager.setSystemTheme(recreateActivity = true)

        // Note: Activity will recreate, so code after this won't execute
    }

    /**
     * Toggle between Light and Dark themes
     */
    private fun toggleTheme() {
        val currentTheme = themeManager.getCurrentTheme()

        when (currentTheme) {
            ThemeMode.LIGHT -> {
                themeManager.setDarkTheme(recreateActivity = true)
            }
            ThemeMode.DARK -> {
                themeManager.setLightTheme(recreateActivity = true)
            }
            ThemeMode.SYSTEM -> {
                // If system theme, toggle to light first
                themeManager.setLightTheme(recreateActivity = true)
            }
        }
    }

    /**
     * Update the theme display text
     */
    private fun updateThemeDisplay() {
        val currentTheme = themeManager.getCurrentTheme()
        val isDark = themeManager.isDarkThemeActive(this)

        // Update current theme text
        textCurrentTheme.text = when (currentTheme) {
            ThemeMode.LIGHT -> "☀️ Light Theme"
            ThemeMode.DARK -> "🌙 Dark Theme"
            ThemeMode.SYSTEM -> "⚙️ System Default"
        }

        // Update status text
        textThemeStatus.text = buildString {
            append("Current Mode: ${currentTheme.name}\n")
            append("Is Dark Active: $isDark\n")
        }

        // Highlight the active button
        highlightActiveButton(currentTheme)
    }

    /**
     * Highlight the currently active theme button
     */
    private fun highlightActiveButton(currentTheme: ThemeMode) {
        // Reset all buttons to default state
        btnLightTheme.alpha = 0.6f
        btnDarkTheme.alpha = 0.6f
        btnSystemTheme.alpha = 0.6f

        // Highlight the active button
        when (currentTheme) {
            ThemeMode.LIGHT -> btnLightTheme.alpha = 1.0f
            ThemeMode.DARK -> btnDarkTheme.alpha = 1.0f
            ThemeMode.SYSTEM -> btnSystemTheme.alpha = 1.0f
        }
    }

    override fun onResume() {
        super.onResume()
        // Re-register when activity resumes
        themeManager.registerActivity(this)
        // Update display in case system theme changed while away
        updateThemeDisplay()
    }

    override fun onPause() {
        super.onPause()
        // Unregister when activity pauses
        themeManager.unregisterActivity()
    }

    override fun onDestroy() {
        super.onDestroy()
        // Remove listener to prevent memory leaks
        themeManager.removeThemeChangeListener(this)
    }

    // ===== ThemeChangeListener Implementation =====

    override fun onThemeChanged(oldMode: ThemeMode, newMode: ThemeMode) {
        // This is called when theme changes
        // Activity will recreate automatically, so this mostly runs before recreation
        updateThemeDisplay()
    }

    override fun onThemeChanging(newMode: ThemeMode) {
        // Called before theme changes
        // Can be used to prepare for transition
    }

    override fun onColorsChanged(
        primaryColor: Int?,
        secondaryColor: Int?,
        backgroundColor: Int?
    ) {
        // Called when custom colors are updated
        // Can be used to update UI colors dynamically
    }
}