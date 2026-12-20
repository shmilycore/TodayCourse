package com.todaycourse.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

@Immutable
data class CourseColor(val background: Color, val ink: Color, val bar: Color)

/**
 * "松墨纸页" palette: warm paper neutrals + one pine-ink accent, with six low-saturation
 * course colors that keep their identity in light and dark mode.
 */
@Immutable
data class AppColors(
    val background: Color,
    val card: Color,
    val raised: Color,
    val pressed: Color,
    val ink: Color,
    val inkSoft: Color,
    val inkMuted: Color,
    val hairline: Color,
    val accent: Color,
    val onAccent: Color,
    val accentSoft: Color,
    val accentLine: Color,
    val todayTint: Color,
    val nowLine: Color,
    val danger: Color,
    val dangerSoft: Color,
    val success: Color,
    val courseColors: List<CourseColor>,
    val isDark: Boolean,
)

private val lightAppColors = AppColors(
    background = Color(0xFFF6F2EA),
    card = Color(0xFFFDFBF7),
    raised = Color(0xFFEFE9DF),
    pressed = Color(0xFFE7DFD3),
    ink = Color(0xFF1F1B16),
    inkSoft = Color(0xFF5E554A),
    inkMuted = Color(0xFF7B7266),
    hairline = Color(0xFFE3DBCF),
    accent = Color(0xFF2D5B47),
    onAccent = Color(0xFFFFFFFF),
    accentSoft = Color(0xFFE3ECE4),
    accentLine = Color(0xFFB9CEC0),
    todayTint = Color(0xFFEEF3EC),
    nowLine = Color(0xFF2D5B47),
    danger = Color(0xFFB3261E),
    dangerSoft = Color(0xFFF6E3E0),
    success = Color(0xFF2F6B48),
    courseColors = listOf(
        CourseColor(Color(0xFFDCE8DD), Color(0xFF234A37), Color(0xFF3F7257)),
        CourseColor(Color(0xFFF1DDD2), Color(0xFF6B3524), Color(0xFFA65B3F)),
        CourseColor(Color(0xFFDCE3EE), Color(0xFF2C405C), Color(0xFF48638C)),
        CourseColor(Color(0xFFEFE5C7), Color(0xFF5D4B17), Color(0xFF99803A)),
        CourseColor(Color(0xFFE8DDEC), Color(0xFF51375B), Color(0xFF7D5A89)),
        CourseColor(Color(0xFFD8E7E8), Color(0xFF254D50), Color(0xFF477D80)),
    ),
    isDark = false,
)

private val darkAppColors = AppColors(
    background = Color(0xFF141310),
    card = Color(0xFF1C1A17),
    raised = Color(0xFF25221E),
    pressed = Color(0xFF2F2B25),
    ink = Color(0xFFEDE7DC),
    inkSoft = Color(0xFFC3BAAC),
    inkMuted = Color(0xFF92897C),
    hairline = Color(0xFF2E2A24),
    accent = Color(0xFF8FBCA4),
    onAccent = Color(0xFF102018),
    accentSoft = Color(0xFF22342A),
    accentLine = Color(0xFF3F5E4D),
    todayTint = Color(0xFF1D2A22),
    nowLine = Color(0xFF8FBCA4),
    danger = Color(0xFFE68A84),
    dangerSoft = Color(0xFF38211F),
    success = Color(0xFF8FBCA4),
    courseColors = listOf(
        CourseColor(Color(0xFF24382E), Color(0xFFD7E8DC), Color(0xFF7FB89A)),
        CourseColor(Color(0xFF3B2B24), Color(0xFFF1D9CD), Color(0xFFD39A7E)),
        CourseColor(Color(0xFF262F3F), Color(0xFFD8E1F1), Color(0xFF93ADDA)),
        CourseColor(Color(0xFF3A3420), Color(0xFFEFE3C0), Color(0xFFCDB56B)),
        CourseColor(Color(0xFF33293A), Color(0xFFE6D8ED), Color(0xFFB89BC7)),
        CourseColor(Color(0xFF21383A), Color(0xFFD2E8E9), Color(0xFF86BFC2)),
    ),
    isDark = true,
)

val LocalAppColors = staticCompositionLocalOf { lightAppColors }

object AppTheme {
    val colors: AppColors
        @Composable @ReadOnlyComposable
        get() = LocalAppColors.current
}

@Composable
fun TodayCourseTheme(themeMode: String, content: @Composable () -> Unit) {
    val dark = when (themeMode) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }
    val c = if (dark) darkAppColors else lightAppColors

    val scheme = if (dark) {
        darkColorScheme(
            primary = c.accent,
            onPrimary = c.onAccent,
            primaryVariant = c.accent,
            onPrimaryVariant = c.accentSoft,
            error = c.danger,
            onError = Color(0xFF3B0907),
            errorContainer = c.dangerSoft,
            onErrorContainer = c.danger,
            disabledPrimary = c.accent.copy(alpha = 0.32f),
            disabledOnPrimary = c.onAccent.copy(alpha = 0.65f),
            disabledPrimaryButton = c.accent.copy(alpha = 0.32f),
            disabledOnPrimaryButton = c.onAccent.copy(alpha = 0.65f),
            disabledPrimarySlider = c.accent.copy(alpha = 0.32f),
            primaryContainer = c.accentSoft,
            onPrimaryContainer = c.accent,
            secondary = c.raised,
            onSecondary = c.ink,
            secondaryVariant = c.raised,
            onSecondaryVariant = c.ink,
            disabledSecondary = c.raised.copy(alpha = 0.6f),
            disabledOnSecondary = c.inkMuted,
            disabledSecondaryVariant = c.raised.copy(alpha = 0.6f),
            disabledOnSecondaryVariant = c.inkMuted,
            secondaryContainer = c.raised,
            onSecondaryContainer = c.inkSoft,
            secondaryContainerVariant = c.raised,
            onSecondaryContainerVariant = c.inkMuted,
            tertiaryContainer = c.accentSoft,
            onTertiaryContainer = c.accent,
            tertiaryContainerVariant = c.accentSoft,
            background = c.background,
            onBackground = c.ink,
            onBackgroundVariant = c.inkMuted,
            surface = c.background,
            onSurface = c.ink,
            surfaceVariant = c.raised,
            onSurfaceSecondary = c.inkSoft,
            onSurfaceVariantSummary = c.inkMuted,
            onSurfaceVariantActions = c.inkMuted,
            disabledOnSurface = c.inkMuted.copy(alpha = 0.55f),
            surfaceContainer = c.card,
            onSurfaceContainer = c.ink,
            onSurfaceContainerVariant = c.inkMuted,
            surfaceContainerHigh = c.raised,
            onSurfaceContainerHigh = c.inkSoft,
            surfaceContainerHighest = c.pressed,
            onSurfaceContainerHighest = c.ink,
            outline = c.hairline,
            dividerLine = c.hairline,
            windowDimming = Color.Black.copy(alpha = 0.5f),
        )
    } else {
        lightColorScheme(
            primary = c.accent,
            onPrimary = c.onAccent,
            primaryVariant = c.accent,
            onPrimaryVariant = c.accentSoft,
            error = c.danger,
            onError = Color.White,
            errorContainer = c.dangerSoft,
            onErrorContainer = c.danger,
            disabledPrimary = c.accent.copy(alpha = 0.32f),
            disabledOnPrimary = Color.White.copy(alpha = 0.7f),
            disabledPrimaryButton = c.accent.copy(alpha = 0.32f),
            disabledOnPrimaryButton = Color.White.copy(alpha = 0.75f),
            disabledPrimarySlider = c.accent.copy(alpha = 0.32f),
            primaryContainer = c.accentSoft,
            onPrimaryContainer = c.accent,
            secondary = c.raised,
            onSecondary = c.ink,
            secondaryVariant = c.raised,
            onSecondaryVariant = c.ink,
            disabledSecondary = c.raised.copy(alpha = 0.6f),
            disabledOnSecondary = c.inkMuted,
            disabledSecondaryVariant = c.raised.copy(alpha = 0.6f),
            disabledOnSecondaryVariant = c.inkMuted,
            secondaryContainer = c.raised,
            onSecondaryContainer = c.inkSoft,
            secondaryContainerVariant = c.raised,
            onSecondaryContainerVariant = c.inkMuted,
            tertiaryContainer = c.accentSoft,
            onTertiaryContainer = c.accent,
            tertiaryContainerVariant = c.accentSoft,
            background = c.background,
            onBackground = c.ink,
            onBackgroundVariant = c.inkMuted,
            surface = c.background,
            onSurface = c.ink,
            surfaceVariant = c.raised,
            onSurfaceSecondary = c.inkSoft,
            onSurfaceVariantSummary = c.inkMuted,
            onSurfaceVariantActions = c.inkMuted,
            disabledOnSurface = c.inkMuted.copy(alpha = 0.55f),
            surfaceContainer = c.card,
            onSurfaceContainer = c.ink,
            onSurfaceContainerVariant = c.inkMuted,
            surfaceContainerHigh = c.raised,
            onSurfaceContainerHigh = c.inkSoft,
            surfaceContainerHighest = c.pressed,
            onSurfaceContainerHighest = c.ink,
            outline = c.hairline,
            dividerLine = c.hairline,
            windowDimming = Color.Black.copy(alpha = 0.35f),
        )
    }

    androidx.compose.runtime.CompositionLocalProvider(LocalAppColors provides c) {
        MiuixTheme(colors = scheme, content = content)
    }
}