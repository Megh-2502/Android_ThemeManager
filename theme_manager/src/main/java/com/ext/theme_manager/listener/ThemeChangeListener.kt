package com.ext.theme_manager.listener

import com.ext.theme_manager.core.ThemeMode

/**
 * Listener interface for observing theme changes.
 *
 * Activities, Fragments, or any component can implement this interface
 * to receive notifications when the theme changes. This enables reactive
 * UI updates without requiring activity recreation.
 *
 * Use cases:
 * - Update UI colors in real-time
 * - Refresh custom views
 * - Update icons or images
 * - Trigger animations
 *
 * @see ThemeManager.addThemeChangeListener
 * @see ThemeManager.removeThemeChangeListener
 */
interface ThemeChangeListener {

    /**
     * Called when the theme mode changes.
     *
     * This is invoked after the theme has been applied but before
     * any activity recreation (if recreation is enabled).
     *
     * @param oldMode The previous theme mode
     * @param newMode The newly applied theme mode
     */
    fun onThemeChanged(oldMode: ThemeMode, newMode: ThemeMode)

    /**
     * Called before the theme is about to change.
     *
     * This allows listeners to prepare for the theme change,
     * such as saving state or starting transition animations.
     *
     * @param newMode The theme mode that will be applied
     */
    fun onThemeChanging(newMode: ThemeMode) {
        // Default empty implementation - optional override
    }

    /**
     * Called when custom colors are updated.
     *
     * This is triggered when primary, secondary, or background colors
     * are modified at runtime.
     *
     * @param primaryColor The new primary color (or null if unchanged)
     * @param secondaryColor The new secondary color (or null if unchanged)
     * @param backgroundColor The new background color (or null if unchanged)
     */
    fun onColorsChanged(
        primaryColor: Int? = null,
        secondaryColor: Int? = null,
        backgroundColor: Int? = null
    ) {
        // Default empty implementation - optional override
    }
}