package com.ext.theme_manager.utils

import android.graphics.Color
import androidx.annotation.ColorInt

/**
 * Advanced color utilities for theme customization.
 *
 * Provides sophisticated color manipulation functions
 * for creating dynamic, adaptive color schemes.
 */
object ColorUtils {

    /**
     * Generates a complete color palette from a single primary color.
     * Creates light, normal, and dark variants.
     *
     * @param primaryColor The base color
     * @return Map of color variants
     */
    fun generateColorPalette(@ColorInt primaryColor: Int): Map<String, Int> {
        return mapOf(
            "primary" to primaryColor,
            "primaryLight" to ThemeUtils.lightenColor(primaryColor, 0.3f),
            "primaryDark" to ThemeUtils.darkenColor(primaryColor, 0.3f),
            "primaryVeryLight" to ThemeUtils.lightenColor(primaryColor, 0.6f),
            "primaryVeryDark" to ThemeUtils.darkenColor(primaryColor, 0.6f)
        )
    }

    /**
     * Creates an accent color that complements the primary color.
     * Uses color theory to find a harmonious complementary color.
     *
     * @param primaryColor The primary color
     * @return Complementary accent color
     */
    @ColorInt
    fun generateAccentColor(@ColorInt primaryColor: Int): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(primaryColor, hsv)

        // Shift hue by 180 degrees for complementary color
        hsv[0] = (hsv[0] + 180) % 360

        // Slightly increase saturation for accent
        hsv[1] = Math.min(hsv[1] * 1.2f, 1f)

        return Color.HSVToColor(hsv)
    }

    /**
     * Creates a triadic color scheme (three colors evenly spaced on color wheel).
     *
     * @param baseColor The base color
     * @return List of three harmonious colors
     */
    fun generateTriadicColors(@ColorInt baseColor: Int): List<Int> {
        val hsv = FloatArray(3)
        Color.colorToHSV(baseColor, hsv)

        val color1 = baseColor

        hsv[0] = (hsv[0] + 120) % 360
        val color2 = Color.HSVToColor(hsv)

        hsv[0] = (hsv[0] + 120) % 360
        val color3 = Color.HSVToColor(hsv)

        return listOf(color1, color2, color3)
    }

    /**
     * Adjusts color saturation.
     *
     * @param color Original color
     * @param saturation New saturation (0.0 to 1.0)
     * @return Color with adjusted saturation
     */
    @ColorInt
    fun adjustSaturation(@ColorInt color: Int, saturation: Float): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(color, hsv)
        hsv[1] = saturation.coerceIn(0f, 1f)
        return Color.HSVToColor(hsv)
    }

    /**
     * Adjusts color hue.
     *
     * @param color Original color
     * @param hueDelta Change in hue (-360 to 360)
     * @return Color with adjusted hue
     */
    @ColorInt
    fun adjustHue(@ColorInt color: Int, hueDelta: Float): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(color, hsv)
        hsv[0] = (hsv[0] + hueDelta) % 360
        if (hsv[0] < 0) hsv[0] += 360
        return Color.HSVToColor(hsv)
    }

    /**
     * Converts color to grayscale.
     *
     * @param color Original color
     * @return Grayscale version
     */
    @ColorInt
    fun toGrayscale(@ColorInt color: Int): Int {
        val gray = (Color.red(color) * 0.299 +
                Color.green(color) * 0.587 +
                Color.blue(color) * 0.114).toInt()
        return Color.rgb(gray, gray, gray)
    }

    /**
     * Adds transparency to a color.
     *
     * @param color Original color
     * @param alpha Alpha value (0 = transparent, 255 = opaque)
     * @return Color with applied alpha
     */
    @ColorInt
    fun withAlpha(@ColorInt color: Int, alpha: Int): Int {
        return Color.argb(
            alpha.coerceIn(0, 255),
            Color.red(color),
            Color.green(color),
            Color.blue(color)
        )
    }

    /**
     * Checks if a color is considered "dark".
     * Useful for determining text color.
     *
     * @param color Color to check
     * @return True if dark
     */
    fun isDark(@ColorInt color: Int): Boolean {
        val darkness = 1 - (0.299 * Color.red(color) +
                0.587 * Color.green(color) +
                0.114 * Color.blue(color)) / 255
        return darkness >= 0.5
    }

    /**
     * Parses a hex color string to integer.
     * Supports formats: #RGB, #ARGB, #RRGGBB, #AARRGGBB
     *
     * @param hexColor Hex color string
     * @return Color integer, or null if invalid
     */
    @ColorInt
    fun parseHexColor(hexColor: String): Int? {
        return try {
            Color.parseColor(hexColor)
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    /**
     * Converts color to hex string.
     *
     * @param color Color integer
     * @param includeAlpha Whether to include alpha channel
     * @return Hex string (e.g., "#FF5733" or "#80FF5733")
     */
    fun toHexString(@ColorInt color: Int, includeAlpha: Boolean = false): String {
        return if (includeAlpha) {
            String.format("#%08X", color)
        } else {
            String.format("#%06X", 0xFFFFFF and color)
        }
    }
}