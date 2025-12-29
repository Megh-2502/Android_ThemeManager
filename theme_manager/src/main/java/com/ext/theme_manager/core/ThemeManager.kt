package com.ext.theme_manager.core

import android.app.Activity
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import com.ext.theme_manager.listener.ThemeChangeListener
import java.lang.ref.WeakReference

/**
 * Central manager for theme operations in the application.
 *
 * This singleton class coordinates all theme-related functionality:
 * - Applying themes using AppCompatDelegate
 * - Managing theme state
 * - Persisting user preferences
 * - Notifying listeners of changes
 * - Handling activity recreation
 *
 * Design Pattern: Singleton with lazy initialization
 * Thread Safety: Synchronized methods for concurrent access
 *
 * How Android Theme System Works:
 * 1. AppCompatDelegate.setDefaultNightMode() sets global theme
 * 2. This triggers Configuration change in all activities
 * 3. Activities can recreate() to apply new resources
 * 4. System loads appropriate resource qualifiers (-night)
 *
 * @see ThemeMode
 * @see ThemeStorage
 */
class ThemeManager private constructor(context: Context) {

    private val storage: ThemeStorage = ThemeStorage(context)
    private var currentTheme: ThemeMode = storage.getThemeMode()

    // Store listeners using WeakReference to prevent memory leaks
    private val listeners = mutableListOf<WeakReference<ThemeChangeListener>>()

    // Track current activity for recreation
    private var currentActivity: WeakReference<Activity>? = null

    companion object {
        @Volatile
        private var INSTANCE: ThemeManager? = null

        /**
         * Gets the singleton instance of ThemeManager.
         * Thread-safe double-checked locking pattern.
         *
         * @param context Application context
         * @return The ThemeManager instance
         */
        fun getInstance(context: Context): ThemeManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ThemeManager(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }
    }

    /**
     * Initializes the theme system.
     * Should be called from Application.onCreate() or automatically by ThemeInitializer.
     *
     * This applies the saved theme immediately, before any Activity is created,
     * ensuring consistent theming from app start.
     */
    fun initialize() {
        applyTheme(currentTheme, notifyListeners = false)
    }

    /**
     * Applies the specified theme mode.
     *
     * FIXED: Ensures theme is properly saved and applied
     *
     * How it works:
     * 1. Saves preference FIRST (prevents race conditions)
     * 2. Calls AppCompatDelegate.setDefaultNightMode()
     * 3. Android system processes the mode change
     * 4. Configuration change propagates to all activities
     * 5. Resources are reloaded with correct qualifiers
     * 6. UI reflects the new theme
     *
     * @param mode The theme mode to apply
     * @param savePreference Whether to persist this choice (default true)
     * @param recreateActivity Whether to recreate current activity (default false)
     * @param notifyListeners Whether to notify registered listeners (default true)
     */
    @Synchronized
    fun applyTheme(
        mode: ThemeMode,
        savePreference: Boolean = true,
        recreateActivity: Boolean = false,
        notifyListeners: Boolean = true
    ) {
        val oldMode = currentTheme

        // IMPORTANT: Save preference BEFORE applying to prevent race conditions
        if (savePreference) {
            val saved = storage.saveThemeMode(mode)
            if (!saved) {
                android.util.Log.e("ThemeManager", "Failed to save theme preference")
            }
        }

        // Update current state BEFORE applying
        currentTheme = mode

        // Notify listeners before change
        if (notifyListeners) {
            notifyThemeChanging(mode)
        }

        // Apply theme using AppCompatDelegate
        // This is the core Android API that handles theme switching
        try {
            AppCompatDelegate.setDefaultNightMode(mode.nightMode)
        } catch (e: Exception) {
            android.util.Log.e("ThemeManager", "Error applying theme", e)
        }

        // Notify listeners after change
        if (notifyListeners && oldMode != mode) {
            notifyThemeChanged(oldMode, mode)
        }

        // Recreate activity if requested
        if (recreateActivity) {
            currentActivity?.get()?.recreate()
        }
    }

    /**
     * Sets the theme to Light mode.
     */
    fun setLightTheme(recreateActivity: Boolean = false) {
        applyTheme(ThemeMode.LIGHT, recreateActivity = recreateActivity)
    }

    /**
     * Sets the theme to Dark mode.
     */
    fun setDarkTheme(recreateActivity: Boolean = false) {
        applyTheme(ThemeMode.DARK, recreateActivity = recreateActivity)
    }

    /**
     * Sets the theme to System default mode.
     */
    fun setSystemTheme(recreateActivity: Boolean = false) {
        applyTheme(ThemeMode.SYSTEM, recreateActivity = recreateActivity)
    }

    /**
     * Toggles between Light and Dark mode.
     * If currently in SYSTEM mode, switches to LIGHT.
     */
    fun toggleTheme(recreateActivity: Boolean = false) {
        val newMode = when (currentTheme) {
            ThemeMode.LIGHT -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.LIGHT
            ThemeMode.SYSTEM -> ThemeMode.LIGHT
        }
        applyTheme(newMode, recreateActivity = recreateActivity)
    }

    /**
     * Gets the currently active theme mode.
     */
    fun getCurrentTheme(): ThemeMode = currentTheme

    /**
     * Checks if dark theme is currently active.
     *
     * @param context Context to check system configuration
     * @return True if dark theme is active
     */
    fun isDarkThemeActive(context: Context): Boolean {
        return when (currentTheme) {
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
            ThemeMode.SYSTEM -> {
                val nightMode = context.resources.configuration.uiMode and
                        android.content.res.Configuration.UI_MODE_NIGHT_MASK
                nightMode == android.content.res.Configuration.UI_MODE_NIGHT_YES
            }
        }
    }

    /**
     * Registers the current activity for potential recreation.
     * Call this in Activity.onCreate() or onResume().
     */
    fun registerActivity(activity: Activity) {
        currentActivity = WeakReference(activity)
    }

    /**
     * Unregisters the current activity.
     * Call this in Activity.onPause() or onDestroy().
     */
    fun unregisterActivity() {
        currentActivity = null
    }

    /**
     * Adds a theme change listener.
     * Uses WeakReference to prevent memory leaks.
     */
    fun addThemeChangeListener(listener: ThemeChangeListener) {
        synchronized(listeners) {
            // Remove any dead references first
            listeners.removeAll { it.get() == null }
            // Add new listener
            listeners.add(WeakReference(listener))
        }
    }

    /**
     * Removes a theme change listener.
     */
    fun removeThemeChangeListener(listener: ThemeChangeListener) {
        synchronized(listeners) {
            listeners.removeAll { it.get() == listener || it.get() == null }
        }
    }

    /**
     * Notifies all listeners that theme is about to change.
     */
    private fun notifyThemeChanging(newMode: ThemeMode) {
        synchronized(listeners) {
            listeners.forEach { ref ->
                ref.get()?.onThemeChanging(newMode)
            }
        }
    }

    /**
     * Notifies all listeners that theme has changed.
     */
    private fun notifyThemeChanged(oldMode: ThemeMode, newMode: ThemeMode) {
        synchronized(listeners) {
            listeners.forEach { ref ->
                ref.get()?.onThemeChanged(oldMode, newMode)
            }
        }
    }

    /**
     * Saves custom colors to storage.
     */
    fun saveColors(
        primaryColor: Int? = null,
        secondaryColor: Int? = null,
        backgroundColor: Int? = null
    ) {
        primaryColor?.let { storage.savePrimaryColor(it) }
        secondaryColor?.let { storage.saveSecondaryColor(it) }
        backgroundColor?.let { storage.saveBackgroundColor(it) }

        // Notify listeners
        synchronized(listeners) {
            listeners.forEach { ref ->
                ref.get()?.onColorsChanged(primaryColor, secondaryColor, backgroundColor)
            }
        }
    }

    /**
     * Gets saved colors from storage.
     */
    fun getSavedColors(
        defaultPrimary: Int,
        defaultSecondary: Int,
        defaultBackground: Int
    ): Triple<Int, Int, Int> {
        return Triple(
            storage.getPrimaryColor(defaultPrimary),
            storage.getSecondaryColor(defaultSecondary),
            storage.getBackgroundColor(defaultBackground)
        )
    }

    /**
     * Checks if theme animations are enabled.
     */
    fun isAnimationEnabled(): Boolean = storage.isAnimationEnabled()

    /**
     * Sets whether theme animations are enabled.
     */
    fun setAnimationEnabled(enabled: Boolean) {
        storage.saveAnimationEnabled(enabled)
    }

    /**
     * Checks if force dark mode is allowed.
     */
    fun isForceDarkAllowed(): Boolean = storage.isForceDarkAllowed()

    /**
     * Sets whether force dark mode is allowed.
     */
    fun setForceDarkAllowed(allowed: Boolean) {
        storage.saveForceDarkAllowed(allowed)
    }

    /**
     * Resets all theme settings to defaults.
     */
    fun resetToDefaults() {
        storage.clearAll()
        applyTheme(ThemeMode.SYSTEM, recreateActivity = true)
    }
}