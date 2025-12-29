package com.ext.theme_manager.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ext.theme_manager.core.ThemeManager
import com.ext.theme_manager.core.ThemeMode
import com.ext.theme_manager.listener.ThemeChangeListener

/**
 * Base Activity with built-in theme support.
 *
 * Extend this instead of AppCompatActivity to get automatic theme management.
 * This class handles:
 * - Applying theme before setContentView()
 * - Registering with ThemeManager
 * - Optional theme change listening
 * - Proper cleanup
 *
 * Usage:
 * ```
 * class MainActivity : ThemeAwareActivity() {
 *     override fun onCreate(savedInstanceState: Bundle?) {
 *         super.onCreate(savedInstanceState)
 *         setContentView(R.layout.activity_main)
 *     }
 * }
 * ```
 *
 * The theme is applied BEFORE onCreate(), ensuring consistent theming
 * from the moment the Activity becomes visible.
 */
abstract class ThemeAwareActivity : AppCompatActivity(), ThemeChangeListener {

    protected lateinit var themeManager: ThemeManager

    /**
     * Whether this activity should automatically recreate on theme change.
     * Override this to control recreation behavior.
     *
     * Default: true (activity recreates when theme changes)
     */
    protected open val shouldRecreateOnThemeChange: Boolean = true

    /**
     * Whether this activity should listen to theme changes.
     * Override this to control listener registration.
     *
     * Default: false (no listening, just applies theme on start)
     */
    protected open val listenToThemeChanges: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        // Initialize theme manager
        themeManager = ThemeManager.getInstance(applicationContext)

        // Apply theme BEFORE super.onCreate()
        // This ensures theme is set before any views are inflated
        applyTheme()

        super.onCreate(savedInstanceState)

        // Register this activity with theme manager
        themeManager.registerActivity(this)

        // Add as listener if requested
        if (listenToThemeChanges) {
            themeManager.addThemeChangeListener(this)
        }
    }

    override fun onResume() {
        super.onResume()
        // Re-register in case activity was paused
        themeManager.registerActivity(this)
    }

    override fun onPause() {
        super.onPause()
        // Unregister to prevent potential issues
        themeManager.unregisterActivity()
    }

    override fun onDestroy() {
        super.onDestroy()
        // Remove listener to prevent memory leaks
        if (listenToThemeChanges) {
            themeManager.removeThemeChangeListener(this)
        }
    }

    /**
     * Applies the current theme to this activity.
     * Override this to customize theme application.
     */
    protected open fun applyTheme() {
        // The theme is applied globally by ThemeManager
        // Individual activities can override this for custom behavior
    }

    /**
     * Called when theme changes.
     * Override this to react to theme changes without recreation.
     */
    override fun onThemeChanged(oldMode: ThemeMode, newMode: ThemeMode) {
        if (shouldRecreateOnThemeChange) {
            // Recreate activity to apply new theme
            recreate()
        }
    }

    /**
     * Called before theme changes.
     * Override this to prepare for theme change (e.g., save state).
     */
    override fun onThemeChanging(newMode: ThemeMode) {
        // Override in subclass if needed
    }

    /**
     * Called when custom colors change.
     * Override this to react to color changes.
     */
    override fun onColorsChanged(
        primaryColor: Int?,
        secondaryColor: Int?,
        backgroundColor: Int?
    ) {
        // Override in subclass if needed
    }

    /**
     * Helper method to check if dark theme is currently active.
     */
    protected fun isDarkThemeActive(): Boolean {
        return themeManager.isDarkThemeActive(this)
    }

    /**
     * Helper method to get current theme mode.
     */
    protected fun getCurrentTheme(): ThemeMode {
        return themeManager.getCurrentTheme()
    }
}