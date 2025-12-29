package com.ext.theme_manager.ui

import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.widget.FrameLayout
import androidx.core.content.ContextCompat
import com.ext.theme_manager.R
import com.ext.theme_manager.core.ThemeManager
import com.ext.theme_manager.core.ThemeMode
import com.ext.theme_manager.listener.ThemeChangeListener
import com.ext.theme_manager.utils.ThemeUtils

/**
 * Custom layout that supports theme-aware attributes from XML.
 *
 * FIXED: Now properly respects user theme choices and doesn't auto-apply on every layout pass
 */
class ThemeLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr), ThemeChangeListener {

    private val themeManager: ThemeManager = ThemeManager.getInstance(context)

    // Configuration from XML attributes
    private var enableDarkMode: Boolean = true
    private var initialThemeMode: ThemeMode = ThemeMode.SYSTEM
    private var primaryColor: Int = Color.BLUE
    private var secondaryColor: Int = Color.CYAN
    private var customBackgroundColor: Int = Color.WHITE
    private var animationEnabled: Boolean = true
    private var statusBarColor: Int? = null
    private var navigationBarColor: Int? = null
    private var forceDarkAllowed: Boolean = true
    private var autoApplyTheme: Boolean = false  // Changed to false by default

    private var hasAppliedInitialTheme = false  // Track if we've applied theme once

    init {
        // Read XML attributes
        attrs?.let {
            val typedArray = context.obtainStyledAttributes(it, R.styleable.ThemeLayout)

            try {
                // Read theme configuration
                enableDarkMode = typedArray.getBoolean(
                    R.styleable.ThemeLayout_enableDarkMode,
                    true
                )

                // Read theme mode (0=light, 1=dark, 2=system)
                val themeModeValue = typedArray.getInt(
                    R.styleable.ThemeLayout_themeMode,
                    2 // Default to SYSTEM
                )
                initialThemeMode = ThemeMode.fromValue(themeModeValue)

                // Read colors
                primaryColor = typedArray.getColor(
                    R.styleable.ThemeLayout_primaryColor,
                    ContextCompat.getColor(context, android.R.color.holo_blue_dark)
                )

                secondaryColor = typedArray.getColor(
                    R.styleable.ThemeLayout_secondaryColor,
                    ContextCompat.getColor(context, android.R.color.holo_blue_light)
                )

                customBackgroundColor = typedArray.getColor(
                    R.styleable.ThemeLayout_backgroundColor,
                    Color.WHITE
                )

                // Read animation setting
                animationEnabled = typedArray.getBoolean(
                    R.styleable.ThemeLayout_themeAnimationEnabled,
                    true
                )

                // Read system bar colors
                if (typedArray.hasValue(R.styleable.ThemeLayout_statusBarColor)) {
                    statusBarColor = typedArray.getColor(
                        R.styleable.ThemeLayout_statusBarColor,
                        Color.TRANSPARENT
                    )
                }

                if (typedArray.hasValue(R.styleable.ThemeLayout_navigationBarColor)) {
                    navigationBarColor = typedArray.getColor(
                        R.styleable.ThemeLayout_navigationBarColor,
                        Color.TRANSPARENT
                    )
                }

                // Read force dark setting
                forceDarkAllowed = typedArray.getBoolean(
                    R.styleable.ThemeLayout_forceDarkAllowed,
                    true
                )

                // Read auto-apply setting - IMPORTANT: Default is FALSE
                autoApplyTheme = typedArray.getBoolean(
                    R.styleable.ThemeLayout_autoApplyTheme,
                    false
                )

            } finally {
                typedArray.recycle()
            }
        }

        // Apply initial configuration ONLY ONCE
        applyConfiguration()

        // Register as theme listener
        themeManager.addThemeChangeListener(this)
    }

    /**
     * Applies the configuration from XML attributes.
     * FIXED: Only applies theme if autoApplyTheme is true AND hasn't been applied yet
     */
    private fun applyConfiguration() {
        // Don't override already set theme unless explicitly requested
        if (autoApplyTheme && !hasAppliedInitialTheme) {
            hasAppliedInitialTheme = true
            themeManager.applyTheme(
                mode = initialThemeMode,
                savePreference = true,
                recreateActivity = false,
                notifyListeners = false
            )
        }

        // Always apply the current background color based on active theme
        updateBackgroundForCurrentTheme()

        // Save colors to theme manager (but don't override theme mode)
        themeManager.saveColors(
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
            backgroundColor = customBackgroundColor
        )

        // Set force dark allowed
        themeManager.setForceDarkAllowed(forceDarkAllowed)

        // Set animation enabled
        themeManager.setAnimationEnabled(animationEnabled)

        // Apply system bar colors if specified
        applySystemBarColors()
    }

    /**
     * Updates background based on current active theme
     */
    private fun updateBackgroundForCurrentTheme() {
        val currentMode = themeManager.getCurrentTheme()
        val bgColor = getThemeBackgroundColor(currentMode)
        setBackgroundColor(bgColor)
    }

    /**
     * Applies custom system bar colors to the window.
     */
    private fun applySystemBarColors() {
        val activity = context as? android.app.Activity ?: return
        val window = activity.window ?: return

        statusBarColor?.let { color ->
            val isDark = !ThemeUtils.isSystemInDarkMode(context)
            ThemeUtils.setStatusBarStyle(window, color, isDark)
        }

        navigationBarColor?.let { color ->
            val isDark = !ThemeUtils.isSystemInDarkMode(context)
            ThemeUtils.setNavigationBarStyle(window, color, isDark)
        }
    }

    override fun onThemeChanged(oldMode: ThemeMode, newMode: ThemeMode) {
        // Update background color with animation if enabled
        val newBgColor = getThemeBackgroundColor(newMode)

        if (animationEnabled) {
            val currentBgColor = (background as? android.graphics.drawable.ColorDrawable)?.color
                ?: customBackgroundColor
            animateBackgroundColor(currentBgColor, newBgColor)
        } else {
            setBackgroundColor(newBgColor)
        }

        // Update system bar colors
        applySystemBarColors()
    }

    /**
     * Animates background color change.
     */
    private fun animateBackgroundColor(fromColor: Int, toColor: Int) {
        val colorAnimator = ValueAnimator.ofObject(ArgbEvaluator(), fromColor, toColor)
        colorAnimator.duration = 300 // 300ms animation
        colorAnimator.addUpdateListener { animator ->
            setBackgroundColor(animator.animatedValue as Int)
        }
        colorAnimator.start()
    }

    /**
     * Gets appropriate background color for theme mode.
     */
    private fun getThemeBackgroundColor(mode: ThemeMode): Int {
        return when (mode) {
            ThemeMode.LIGHT -> Color.WHITE
            ThemeMode.DARK -> Color.parseColor("#121212")
            ThemeMode.SYSTEM -> {
                if (ThemeUtils.isSystemInDarkMode(context)) {
                    Color.parseColor("#121212")
                } else {
                    Color.WHITE
                }
            }
        }
    }

    override fun onColorsChanged(
        primaryColor: Int?,
        secondaryColor: Int?,
        backgroundColor: Int?
    ) {
        primaryColor?.let { this.primaryColor = it }
        secondaryColor?.let { this.secondaryColor = it }
        backgroundColor?.let {
            this.customBackgroundColor = it
            if (animationEnabled) {
                val currentBgColor = (background as? android.graphics.drawable.ColorDrawable)?.color
                    ?: this.customBackgroundColor
                animateBackgroundColor(currentBgColor, it)
            } else {
                setBackgroundColor(it)
            }
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        // Remove listener to prevent memory leaks
        themeManager.removeThemeChangeListener(this)
    }

    /**
     * Programmatically sets the theme mode.
     */
    fun setThemeMode(mode: ThemeMode) {
        this.initialThemeMode = mode
        themeManager.applyTheme(mode)
    }

    /**
     * Programmatically sets whether animations are enabled.
     */
    fun setAnimationEnabled(enabled: Boolean) {
        this.animationEnabled = enabled
        themeManager.setAnimationEnabled(enabled)
    }

    /**
     * Gets the current primary color.
     */
    fun getPrimaryColor(): Int = primaryColor

    /**
     * Gets the current secondary color.
     */
    fun getSecondaryColor(): Int = secondaryColor
}