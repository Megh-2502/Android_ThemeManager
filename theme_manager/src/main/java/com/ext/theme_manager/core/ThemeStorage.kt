package com.ext.theme_manager.core

import android.content.Context
import android.content.SharedPreferences

/**
 * Handles persistent storage of theme preferences using SharedPreferences.
 *
 * This class abstracts away the storage implementation details and provides
 * a clean interface for saving and retrieving theme settings. It uses
 * SharedPreferences for lightweight, fast storage that persists across
 * app sessions.
 *
 * Design pattern: Repository pattern for data persistence
 * Thread-safety: SharedPreferences operations are thread-safe
 *
 * @property context Application context (not Activity context to avoid leaks)
 */
class ThemeStorage(context: Context) {

    // Use application context to prevent memory leaks
    private val prefs: SharedPreferences = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        // SharedPreferences file name
        private const val PREFS_NAME = "theme_manager_prefs"

        // Keys for stored values
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_PRIMARY_COLOR = "primary_color"
        private const val KEY_SECONDARY_COLOR = "secondary_color"
        private const val KEY_BACKGROUND_COLOR = "background_color"
        private const val KEY_ANIMATION_ENABLED = "animation_enabled"
        private const val KEY_FORCE_DARK_ALLOWED = "force_dark_allowed"

        // Default values
        private const val DEFAULT_THEME_MODE = 2 // SYSTEM
        private const val DEFAULT_ANIMATION_ENABLED = true
        private const val DEFAULT_FORCE_DARK_ALLOWED = true
    }

    /**
     * Saves the current theme mode to persistent storage.
     *
     * @param mode The theme mode to save
     * @return True if saved successfully, false otherwise
     */
    fun saveThemeMode(mode: ThemeMode): Boolean {
        return try {
            prefs.edit()
                .putInt(KEY_THEME_MODE, mode.value)
                .apply() // Use apply() for async, commit() for sync
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Retrieves the saved theme mode from storage.
     *
     * @return The saved ThemeMode, defaults to SYSTEM if none saved
     */
    fun getThemeMode(): ThemeMode {
        val value = prefs.getInt(KEY_THEME_MODE, DEFAULT_THEME_MODE)
        return ThemeMode.fromValue(value)
    }

    /**
     * Saves custom primary color.
     *
     * @param color The color value to save (ARGB integer)
     */
    fun savePrimaryColor(color: Int) {
        prefs.edit().putInt(KEY_PRIMARY_COLOR, color).apply()
    }

    /**
     * Retrieves the saved primary color.
     *
     * @param defaultColor Default color if none is saved
     * @return The saved color or default
     */
    fun getPrimaryColor(defaultColor: Int): Int {
        return prefs.getInt(KEY_PRIMARY_COLOR, defaultColor)
    }

    /**
     * Saves custom secondary color.
     */
    fun saveSecondaryColor(color: Int) {
        prefs.edit().putInt(KEY_SECONDARY_COLOR, color).apply()
    }

    /**
     * Retrieves the saved secondary color.
     */
    fun getSecondaryColor(defaultColor: Int): Int {
        return prefs.getInt(KEY_SECONDARY_COLOR, defaultColor)
    }

    /**
     * Saves custom background color.
     */
    fun saveBackgroundColor(color: Int) {
        prefs.edit().putInt(KEY_BACKGROUND_COLOR, color).apply()
    }

    /**
     * Retrieves the saved background color.
     */
    fun getBackgroundColor(defaultColor: Int): Int {
        return prefs.getInt(KEY_BACKGROUND_COLOR, defaultColor)
    }

    /**
     * Saves whether theme animations are enabled.
     */
    fun saveAnimationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ANIMATION_ENABLED, enabled).apply()
    }

    /**
     * Checks if theme animations are enabled.
     */
    fun isAnimationEnabled(): Boolean {
        return prefs.getBoolean(KEY_ANIMATION_ENABLED, DEFAULT_ANIMATION_ENABLED)
    }

    /**
     * Saves whether force dark mode is allowed.
     * Force dark can invert colors automatically in dark mode.
     */
    fun saveForceDarkAllowed(allowed: Boolean) {
        prefs.edit().putBoolean(KEY_FORCE_DARK_ALLOWED, allowed).apply()
    }

    /**
     * Checks if force dark mode is allowed.
     */
    fun isForceDarkAllowed(): Boolean {
        return prefs.getBoolean(KEY_FORCE_DARK_ALLOWED, DEFAULT_FORCE_DARK_ALLOWED)
    }

    /**
     * Clears all saved theme preferences.
     * Useful for reset functionality.
     */
    fun clearAll() {
        prefs.edit().clear().apply()
    }

    /**
     * Checks if this is the first app launch (no preferences saved yet).
     */
    fun isFirstLaunch(): Boolean {
        return !prefs.contains(KEY_THEME_MODE)
    }
}