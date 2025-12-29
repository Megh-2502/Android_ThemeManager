package com.ext.theme

import android.app.Application
import com.ext.theme_manager.core.ThemeManager

/**
 * Application class for the main app.
 *
 * FIXED: Ensures theme is properly initialized and applied
 *
 * The ThemeManager initializes automatically via ContentProvider,
 * but we also initialize here to ensure it's ready before any Activity.
 */
class ThemeApplication : Application() {

    lateinit var themeManager: ThemeManager
        private set

    override fun onCreate() {
        super.onCreate()

        // Get the ThemeManager instance
        // It's already initialized by ThemeInitializer ContentProvider
        themeManager = ThemeManager.getInstance(this)

        // Ensure the saved theme is applied
        // This is redundant but ensures theme is correct
        themeManager.initialize()

        // Optional: Enable animations by default
        themeManager.setAnimationEnabled(true)
    }
}