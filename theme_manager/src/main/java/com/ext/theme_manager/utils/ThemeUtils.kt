package com.ext.theme_manager.utils

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.os.Build
import android.view.View
import android.view.Window
import android.view.WindowInsetsController
import androidx.annotation.ColorInt
import androidx.core.content.ContextCompat
import com.ext.theme_manager.core.ThemeMode

/**
 * Utility functions for theme operations.
 *
 * Provides helper methods for:
 * - Color manipulation
 * - Theme detection
 * - System bar styling
 * - Resource access
 */
object ThemeUtils {

    /**
     * Checks if the system is currently in dark mode.
     *
     * @param context Context to check configuration
     * @return True if system is in dark mode
     */
    fun isSystemInDarkMode(context: Context): Boolean {
        val nightMode = context.resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK
        return nightMode == Configuration.UI_MODE_NIGHT_YES
    }

    /**
     * Gets the appropriate text color for a background.
     * Returns white for dark backgrounds, black for light backgrounds.
     *
     * @param backgroundColor The background color
     * @return Appropriate text color (black or white)
     */
    @ColorInt
    fun getContrastingTextColor(@ColorInt backgroundColor: Int): Int {
        val luminance = calculateLuminance(backgroundColor)
        return if (luminance > 0.5) Color.BLACK else Color.WHITE
    }

    /**
     * Calculates the relative luminance of a color.
     * Used to determine if a color is "light" or "dark".
     *
     * Formula from WCAG 2.0 specification.
     *
     * @param color The color to analyze
     * @return Luminance value between 0 (darkest) and 1 (lightest)
     */
    private fun calculateLuminance(@ColorInt color: Int): Double {
        val red = Color.red(color) / 255.0
        val green = Color.green(color) / 255.0
        val blue = Color.blue(color) / 255.0

        val r = if (red <= 0.03928) red / 12.92 else Math.pow((red + 0.055) / 1.055, 2.4)
        val g = if (green <= 0.03928) green / 12.92 else Math.pow((green + 0.055) / 1.055, 2.4)
        val b = if (blue <= 0.03928) blue / 12.92 else Math.pow((blue + 0.055) / 1.055, 2.4)

        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    /**
     * Darkens a color by a given factor.
     *
     * @param color Original color
     * @param factor Darkening factor (0.0 to 1.0)
     * @return Darkened color
     */
    @ColorInt
    fun darkenColor(@ColorInt color: Int, factor: Float = 0.2f): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(color, hsv)
        hsv[2] *= (1f - factor)
        return Color.HSVToColor(hsv)
    }

    /**
     * Lightens a color by a given factor.
     *
     * @param color Original color
     * @param factor Lightening factor (0.0 to 1.0)
     * @return Lightened color
     */
    @ColorInt
    fun lightenColor(@ColorInt color: Int, factor: Float = 0.2f): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(color, hsv)
        hsv[2] = Math.min(hsv[2] * (1f + factor), 1f)
        return Color.HSVToColor(hsv)
    }

    /**
     * Sets the status bar color and appearance.
     *
     * @param window The window to modify
     * @param color Status bar color
     * @param isLight Whether to use light status bar (dark icons)
     */
    fun setStatusBarStyle(window: Window, @ColorInt color: Int, isLight: Boolean) {
        window.statusBarColor = color

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11+ (API 30+)
            window.insetsController?.setSystemBarsAppearance(
                if (isLight) WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS else 0,
                WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // Android 6.0+ (API 23+)
            @Suppress("DEPRECATION")
            if (isLight) {
                window.decorView.systemUiVisibility = window.decorView.systemUiVisibility or
                        View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            } else {
                window.decorView.systemUiVisibility = window.decorView.systemUiVisibility and
                        View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
            }
        }
    }

    /**
     * Sets the navigation bar color and appearance.
     *
     * @param window The window to modify
     * @param color Navigation bar color
     * @param isLight Whether to use light navigation bar (dark buttons)
     */
    fun setNavigationBarStyle(window: Window, @ColorInt color: Int, isLight: Boolean) {
        window.navigationBarColor = color

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Android 11+ (API 30+)
            window.insetsController?.setSystemBarsAppearance(
                if (isLight) WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS else 0,
                WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Android 8.0+ (API 26+)
            @Suppress("DEPRECATION")
            if (isLight) {
                window.decorView.systemUiVisibility = window.decorView.systemUiVisibility or
                        View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            } else {
                window.decorView.systemUiVisibility = window.decorView.systemUiVisibility and
                        View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR.inv()
            }
        }
    }

    /**
     * Converts dp to pixels.
     */
    fun dpToPx(context: Context, dp: Float): Int {
        return (dp * context.resources.displayMetrics.density).toInt()
    }

    /**
     * Converts pixels to dp.
     */
    fun pxToDp(context: Context, px: Int): Float {
        return px / context.resources.displayMetrics.density
    }

    /**
     * Gets a color from resources with proper theme context.
     */
    @ColorInt
    fun getColorFromAttr(context: Context, attrId: Int): Int {
        val typedValue = android.util.TypedValue()
        context.theme.resolveAttribute(attrId, typedValue, true)
        return if (typedValue.type >= android.util.TypedValue.TYPE_FIRST_COLOR_INT &&
            typedValue.type <= android.util.TypedValue.TYPE_LAST_COLOR_INT
        ) {
            typedValue.data
        } else {
            ContextCompat.getColor(context, typedValue.resourceId)
        }
    }

    /**
     * Blends two colors together.
     *
     * @param color1 First color
     * @param color2 Second color
     * @param ratio Blend ratio (0 = all color1, 1 = all color2)
     * @return Blended color
     */
    @ColorInt
    fun blendColors(@ColorInt color1: Int, @ColorInt color2: Int, ratio: Float): Int {
        val inverseRatio = 1f - ratio
        val r = Color.red(color1) * inverseRatio + Color.red(color2) * ratio
        val g = Color.green(color1) * inverseRatio + Color.green(color2) * ratio
        val b = Color.blue(color1) * inverseRatio + Color.blue(color2) * ratio
        val a = Color.alpha(color1) * inverseRatio + Color.alpha(color2) * ratio
        return Color.argb(a.toInt(), r.toInt(), g.toInt(), b.toInt())
    }
}