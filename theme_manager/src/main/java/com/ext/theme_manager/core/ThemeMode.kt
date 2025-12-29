package com.ext.theme_manager.core

import androidx.appcompat.app.AppCompatDelegate

/**
 * Enum representing the available theme modes in the application.
 *
 * This enum provides a type-safe way to handle theme modes and maps them
 * to Android's AppCompatDelegate night mode constants.
 *
 * @property value The integer value used for persistence in SharedPreferences
 * @property nightMode The corresponding AppCompatDelegate night mode constant
 */
enum class ThemeMode(val value: Int, val nightMode: Int) {
    /**
     * Light theme mode - Forces light theme regardless of system settings
     * Uses AppCompatDelegate.MODE_NIGHT_NO
     */
    LIGHT(
        value = 0,
        nightMode = AppCompatDelegate.MODE_NIGHT_NO
    ),

    /**
     * Dark theme mode - Forces dark theme regardless of system settings
     * Uses AppCompatDelegate.MODE_NIGHT_YES
     */
    DARK(
        value = 1,
        nightMode = AppCompatDelegate.MODE_NIGHT_YES
    ),

    /**
     * System default mode - Follows the system-wide theme setting
     * Uses AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
     *
     * On Android 10+, this respects the system Dark Theme toggle
     * On Android 9 and below, this follows battery saver mode
     */
    SYSTEM(
        value = 2,
        nightMode = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
    );

    companion object {
        /**
         * Converts an integer value back to a ThemeMode enum.
         * Used when reading from SharedPreferences.
         *
         * @param value The stored integer value
         * @return The corresponding ThemeMode, defaults to SYSTEM if invalid
         */
        fun fromValue(value: Int): ThemeMode {
            return entries.find { it.value == value } ?: SYSTEM
        }

        /**
         * Converts an AppCompatDelegate night mode constant to ThemeMode.
         * Useful for determining current theme from system settings.
         *
         * @param nightMode The AppCompatDelegate night mode constant
         * @return The corresponding ThemeMode, defaults to SYSTEM if unknown
         */
        fun fromNightMode(nightMode: Int): ThemeMode {
            return entries.find { it.nightMode == nightMode } ?: SYSTEM
        }
    }
}