package com.example.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class AppThemeMode {
    LIGHT_SOFT,
    DARK_SOFT,
}

@Immutable
data class SoftAccentColors(
    val softShadow: Color,
    val cardBorder: Color,
    val toastBackground: Color,
    val toastContent: Color,
    val headerGlowStart: Color,
    val headerGlowEnd: Color,
    val themeToggleBg: Color,
    val themeToggleIcon: Color,
    val copySuccessBg: Color,
    val copySuccessContent: Color,
    val splashGlow: Color,
    val isDarkSoft: Boolean,
)

val LocalSoftColors = staticCompositionLocalOf {
    SoftAccentColors(
        softShadow = LightSoftShadow,
        cardBorder = LightSoftCardBorder,
        toastBackground = LightSoftSuccessBg,
        toastContent = LightSoftSuccessText,
        headerGlowStart = Color(0xFFE7F0FF),
        headerGlowEnd = LightSoftBackground,
        themeToggleBg = Color(0x2464748B),
        themeToggleIcon = Color(0xFF334155),
        copySuccessBg = Color(0xFF16A34A),
        copySuccessContent = Color(0xFFFFFFFF),
        splashGlow = Color(0x4D2A80F7),
        isDarkSoft = false,
    )
}

private val LightSoftColorScheme = lightColorScheme(
    primary = LightSoftPrimary,
    onPrimary = LightSoftOnPrimary,
    primaryContainer = LightSoftPrimaryContainer,
    onPrimaryContainer = LightSoftOnPrimaryContainer,
    secondary = LightSoftSecondary,
    onSecondary = LightSoftOnSecondary,
    secondaryContainer = LightSoftSecondaryContainer,
    onSecondaryContainer = LightSoftOnSecondaryContainer,
    tertiary = LightSoftTertiary,
    background = LightSoftBackground,
    onBackground = LightSoftOnBackground,
    surface = LightSoftSurface,
    onSurface = LightSoftOnSurface,
    surfaceVariant = LightSoftSurfaceVariant,
    onSurfaceVariant = LightSoftOnSurfaceVariant,
    outline = LightSoftOutline,
    outlineVariant = LightSoftOutlineVariant,
)

private val DarkSoftColorScheme = darkColorScheme(
    primary = DarkSoftPrimary,
    onPrimary = DarkSoftOnPrimary,
    primaryContainer = DarkSoftPrimaryContainer,
    onPrimaryContainer = DarkSoftOnPrimaryContainer,
    secondary = DarkSoftSecondary,
    onSecondary = DarkSoftOnSecondary,
    secondaryContainer = DarkSoftSecondaryContainer,
    onSecondaryContainer = DarkSoftOnSecondaryContainer,
    tertiary = DarkSoftTertiary,
    background = DarkSoftBackground,
    onBackground = DarkSoftOnBackground,
    surface = DarkSoftSurface,
    onSurface = DarkSoftOnSurface,
    surfaceVariant = DarkSoftSurfaceVariant,
    onSurfaceVariant = DarkSoftOnSurfaceVariant,
    outline = DarkSoftOutline,
    outlineVariant = DarkSoftOutlineVariant,
)

val StylishShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun StylishTextTheme(
    themeMode: AppThemeMode,
    content: @Composable () -> Unit,
) {
    val isDark = themeMode == AppThemeMode.DARK_SOFT
    val targetScheme = if (isDark) DarkSoftColorScheme else LightSoftColorScheme

    val animSpec = tween<Color>(durationMillis = 240)
    val animatedScheme = targetScheme.copy(
        primary = animateColorAsState(targetScheme.primary, animSpec, label = "primary").value,
        onPrimary = animateColorAsState(targetScheme.onPrimary, animSpec, label = "onPrimary").value,
        primaryContainer = animateColorAsState(targetScheme.primaryContainer, animSpec, label = "primaryContainer").value,
        onPrimaryContainer = animateColorAsState(targetScheme.onPrimaryContainer, animSpec, label = "onPrimaryContainer").value,
        secondary = animateColorAsState(targetScheme.secondary, animSpec, label = "secondary").value,
        secondaryContainer = animateColorAsState(targetScheme.secondaryContainer, animSpec, label = "secondaryContainer").value,
        onSecondaryContainer = animateColorAsState(targetScheme.onSecondaryContainer, animSpec, label = "onSecondaryContainer").value,
        background = animateColorAsState(targetScheme.background, animSpec, label = "background").value,
        onBackground = animateColorAsState(targetScheme.onBackground, animSpec, label = "onBackground").value,
        surface = animateColorAsState(targetScheme.surface, animSpec, label = "surface").value,
        onSurface = animateColorAsState(targetScheme.onSurface, animSpec, label = "onSurface").value,
        surfaceVariant = animateColorAsState(targetScheme.surfaceVariant, animSpec, label = "surfaceVariant").value,
        onSurfaceVariant = animateColorAsState(targetScheme.onSurfaceVariant, animSpec, label = "onSurfaceVariant").value,
        outline = animateColorAsState(targetScheme.outline, animSpec, label = "outline").value,
        outlineVariant = animateColorAsState(targetScheme.outlineVariant, animSpec, label = "outlineVariant").value,
    )

    val softColors = if (isDark) {
        SoftAccentColors(
            softShadow = DarkSoftShadow,
            cardBorder = DarkSoftCardBorder,
            toastBackground = DarkSoftSuccessBg,
            toastContent = DarkSoftSuccessText,
            headerGlowStart = Color(0xFF212D40),
            headerGlowEnd = DarkSoftBackground,
            themeToggleBg = Color(0xFF2F3A4C),
            themeToggleIcon = Color(0xFFFDE68A),
            copySuccessBg = Color(0xFF22C55E),
            copySuccessContent = Color(0xFFFFFFFF),
            splashGlow = Color(0x5948AA77),
            isDarkSoft = true,
        )
    } else {
        SoftAccentColors(
            softShadow = LightSoftShadow,
            cardBorder = LightSoftCardBorder,
            toastBackground = LightSoftSuccessBg,
            toastContent = LightSoftSuccessText,
            headerGlowStart = Color(0xFFE6F0FF),
            headerGlowEnd = LightSoftBackground,
            themeToggleBg = Color(0x2264748B),
            themeToggleIcon = Color(0xFF334155),
            copySuccessBg = Color(0xFF16A34A),
            copySuccessContent = Color(0xFFFFFFFF),
            splashGlow = Color(0x472A80F7),
            isDarkSoft = false,
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(LocalSoftColors provides softColors) {
        MaterialTheme(
            colorScheme = animatedScheme,
            typography = StylishTypography,
            shapes = StylishShapes,
            content = content,
        )
    }
}
