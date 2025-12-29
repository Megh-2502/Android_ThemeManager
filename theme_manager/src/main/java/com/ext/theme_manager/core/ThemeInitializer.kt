package com.ext.theme_manager.core

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri

/**
 * Automatic initializer for the Theme Manager library.
 *
 * This ContentProvider is used for "zero-configuration" initialization.
 * ContentProviders are initialized before Application.onCreate(), making
 * them perfect for library setup that must happen before any Activity.
 *
 * How it works:
 * 1. Android creates ContentProviders during app startup
 * 2. onCreate() is called before Application.onCreate()
 * 3. We initialize ThemeManager here
 * 4. Theme is applied before any UI is shown
 *
 * Why ContentProvider?
 * - Runs automatically (no manual setup needed)
 * - Executes early in app lifecycle
 * - Has access to Context
 * - Standard Android pattern for library initialization
 *
 * This pattern is used by many libraries like:
 * - Firebase
 * - WorkManager
 * - Lifecycle components
 *
 * Manifest registration (done automatically by library):
 * <provider
 *     android:name=".core.ThemeInitializer"
 *     android:authorities="${applicationId}.theme_initializer"
 *     android:exported="false" />
 */
class ThemeInitializer : ContentProvider() {

    /**
     * Called when the provider is being created.
     * This runs before Application.onCreate().
     *
     * @return True to indicate successful initialization
     */
    override fun onCreate(): Boolean {
        // Get context (guaranteed to be non-null here)
        val context = context ?: return false

        // Initialize ThemeManager
        try {
            ThemeManager.getInstance(context).initialize()
            return true
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
    }

    // Below methods are not used but must be implemented
    // for ContentProvider interface. We return null/0 for all.

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? = null

    override fun getType(uri: Uri): String? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = 0
}