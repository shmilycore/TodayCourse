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
 * "蓝白课表" palette: clean neutral surfaces + one cobalt blue accent. The six course colors were
 * refreshed for 1.0.0.4.Beta: cool-to-warm hues (海蓝、薄荷、杏橙、玫瑰、稻金、鸢尾) with softer
 * paper tints, deeper readable ink and a clear 3dp identity bar in both light and dark mode.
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
    background = Color(0xFFFAFAFA),
    card = Color(0xFFFFFFFF),
    raised = Color(0xFFF1F4F8),
    pressed = Color(0xFFE4EAF2),
    ink = Color(0xFF141A24),
    inkSoft = Color(0xFF4A5666),
    inkMuted = Color(0xFF748091),
    hairline = Color(0xFFE4E9F0),
    accent = Color(0xFF2563EB),
    onAccent = Color(0xFFFFFFFF),
    accentSoft = Color(0xFFE8F0FE),
    accentLine = Color(0xFFC2D6FA),
    todayTint = Color(0xFFEEF4FF),
    nowLine = Color(0xFF2563EB),
    danger = Color(0xFFC9372C),
    dangerSoft = Color(0xFFFDECEA),
    success = Color(0xFF1E8A5A),
    courseColors = listOf(
        CourseColor(Color(0xFFE4F0FF), Color(0xFF143B6B), Color(0xFF3B82F6)),
        CourseColor(Color(0xFFDDF4EC), Color(0xFF0F4D3F), Color(0xFF1F9D7A)),
        CourseColor(Color(0xFFFFE8DA), Color(0xFF753611), Color(0xFFE2762F)),
        CourseColor(Color(0xFFFDE3E9), Color(0xFF74283E), Color(0xFFD65A7A)),
        CourseColor(Color(0xFFF6EFCF), Color(0xFF5B4A0B), Color(0xFFB8931C)),
        CourseColor(Color(0xFFECE4FC), Color(0xFF3E2E6E), Color(0xFF7B61CC)),
    ),
    isDark = false,
)

private val darkAppColors = AppColors(
    background = Color(0xFF0F1218),
    card = Color(0xFF171C24),
    raised = Color(0xFF1E2530),
    pressed = Color(0xFF27313E),
    ink = Color(0xFFEEF2F8),
    inkSoft = Color(0xFFB8C2D0),
    inkMuted = Color(0xFF8592A3),
    hairline = Color(0xFF28313E),
    accent = Color(0xFF8AB4FF),
    onAccent = Color(0xFF0A1D3F),
    accentSoft = Color(0xFF1A2A44),
    accentLine = Color(0xFF35547F),
    todayTint = Color(0xFF17263D),
    nowLine = Color(0xFF8AB4FF),
    danger = Color(0xFFF08A84),
    dangerSoft = Color(0xFF3A1E1E),
    success = Color(0xFF7FD0A3),
    courseColors = listOf(
        CourseColor(Color(0xFF172840), Color(0xFFD7E6FF), Color(0xFF77A9FF)),
        CourseColor(Color(0xFF123029), Color(0xFFCFEEE2), Color(0xFF63C7A6)),
        CourseColor(Color(0xFF372318), Color(0xFFFFE0CD), Color(0xFFF0A06E)),
        CourseColor(Color(0xFF361D26), Color(0xFFFADBE4), Color(0xFFE88BA3)),
        CourseColor(Color(0xFF302A17), Color(0xFFF1E8C2), Color(0xFFD1B764)),
        CourseColor(Color(0xFF26213D), Color(0xFFE4DBFC), Color(0xFFA992EB)),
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