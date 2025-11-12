package com.example.nganyaexpress.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf

data class ThemeController(
    val isDark: Boolean,
    val setDark: (Boolean) -> Unit
)

val LocalThemeController = staticCompositionLocalOf {
    ThemeController(
        isDark = false,
        setDark = {}
    )
}


