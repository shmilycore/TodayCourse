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

@Immutable
data class ScheduleTheme(
    val id: String,
    val name: String,
    val description: String,
    val light: List<CourseColor>,
    val dark: List<CourseColor>,
) {
    fun colors(darkMode: Boolean): List<CourseColor> = if (darkMode) dark else light
}

/**
 * Six local course palettes. Every palette keeps the card ink at 8:1 contrast or higher on its
 * paper tint in both modes, and the 3dp identity bar stays above 3:1 in light mode, so course
 * names stay crisp while the overall timetable still reads as fresh and calm.
 */
object ScheduleThemes {
    val all: List<ScheduleTheme> = listOf(
        ScheduleTheme(
            id = "sky",
            name = "晴空",
            description = "清爽蓝白 · 海蓝、薄荷、杏橙、玫瑰、麦金、鸢尾",
            light = listOf(
                CourseColor(Color(0xFFEEF6FF), Color(0xFF12365F), Color(0xFF2F7DF6)),
                CourseColor(Color(0xFFE9F8F1), Color(0xFF0E4637), Color(0xFF149270)),
                CourseColor(Color(0xFFFFF2E7), Color(0xFF6B3413), Color(0xFFE0712C)),
                CourseColor(Color(0xFFFFEDF2), Color(0xFF6D263D), Color(0xFFD25276)),
                CourseColor(Color(0xFFFBF5DE), Color(0xFF57460C), Color(0xFFAD8111)),
                CourseColor(Color(0xFFF3EFFF), Color(0xFF392B68), Color(0xFF7358D0)),
            ),
            dark = listOf(
                CourseColor(Color(0xFF16263B), Color(0xFFDCEBFF), Color(0xFF78ACFF)),
                CourseColor(Color(0xFF122E27), Color(0xFFD4F2E5), Color(0xFF62C8A7)),
                CourseColor(Color(0xFF352217), Color(0xFFFFE3D1), Color(0xFFF0A06E)),
                CourseColor(Color(0xFF341B24), Color(0xFFFBDEE6), Color(0xFFEA8CA4)),
                CourseColor(Color(0xFF2D2816), Color(0xFFF3EAC7), Color(0xFFD2B65F)),
                CourseColor(Color(0xFF242039), Color(0xFFE6DFFF), Color(0xFFA892EB)),
            ),
        ),
        ScheduleTheme(
            id = "forest",
            name = "森屿",
            description = "自然森系 · 新叶、湖水、苔绿、木色、岩灰、莓果",
            light = listOf(
                CourseColor(Color(0xFFECF7EF), Color(0xFF173F2A), Color(0xFF348F58)),
                CourseColor(Color(0xFFE7F6F5), Color(0xFF0C4444), Color(0xFF1E8F8F)),
                CourseColor(Color(0xFFF4F7E6), Color(0xFF3D4A12), Color(0xFF7C961F)),
                CourseColor(Color(0xFFFBF3E3), Color(0xFF5A3B10), Color(0xFFB57E26)),
                CourseColor(Color(0xFFEFEFEA), Color(0xFF343A36), Color(0xFF69766E)),
                CourseColor(Color(0xFFF7EEF1), Color(0xFF57283A), Color(0xFFA85673)),
            ),
            dark = listOf(
                CourseColor(Color(0xFF13291F), Color(0xFFD6F0DF), Color(0xFF6FC28E)),
                CourseColor(Color(0xFF112C2D), Color(0xFFD2F0EF), Color(0xFF5EC2C2)),
                CourseColor(Color(0xFF232814), Color(0xFFE9F0C8), Color(0xFFA9BF54)),
                CourseColor(Color(0xFF302416), Color(0xFFF7E5C8), Color(0xFFDCA85C)),
                CourseColor(Color(0xFF1E2422), Color(0xFFDDE4DF), Color(0xFF9EACA3)),
                CourseColor(Color(0xFF2E1A22), Color(0xFFF4DCE4), Color(0xFFD188A2)),
            ),
        ),
        ScheduleTheme(
            id = "sunset",
            name = "海盐日落",
            description = "暖调海风 · 珊瑚、蜜橘、沙金、玫瑰、暮紫、暖黄",
            light = listOf(
                CourseColor(Color(0xFFFFEEE9), Color(0xFF662418), Color(0xFFDF5E40)),
                CourseColor(Color(0xFFFFF1E3), Color(0xFF653910), Color(0xFFD9752E)),
                CourseColor(Color(0xFFFAF3E5), Color(0xFF51401F), Color(0xFFA9803D)),
                CourseColor(Color(0xFFFDEDF4), Color(0xFF652A45), Color(0xFFC95E91)),
                CourseColor(Color(0xFFF3EDFA), Color(0xFF423062), Color(0xFF7E62C2)),
                CourseColor(Color(0xFFFFF7DB), Color(0xFF564506), Color(0xFFAA8515)),
            ),
            dark = listOf(
                CourseColor(Color(0xFF351D17), Color(0xFFFFE2D9), Color(0xFFF38D75)),
                CourseColor(Color(0xFF352315), Color(0xFFFFE8D2), Color(0xFFEEA35F)),
                CourseColor(Color(0xFF2D281E), Color(0xFFEEE5D2), Color(0xFFC7A775)),
                CourseColor(Color(0xFF331C28), Color(0xFFFADCE8), Color(0xFFE48FB7)),
                CourseColor(Color(0xFF272035), Color(0xFFE9DFFA), Color(0xFFA894E0)),
                CourseColor(Color(0xFF302A14), Color(0xFFF6EBC0), Color(0xFFD3B759)),
            ),
        ),
        ScheduleTheme(
            id = "macaron",
            name = "马卡龙",
            description = "轻盈甜色 · 樱花粉、柠檬、薄荷、晴空、香芋、杏奶",
            light = listOf(
                CourseColor(Color(0xFFFFF0F5), Color(0xFF63213B), Color(0xFFD4628F)),
                CourseColor(Color(0xFFFFFAE3), Color(0xFF564507), Color(0xFFAE8A16)),
                CourseColor(Color(0xFFEAF9F2), Color(0xFF104838), Color(0xFF2F9E7D)),
                CourseColor(Color(0xFFECF5FF), Color(0xFF163A61), Color(0xFF4286DD)),
                CourseColor(Color(0xFFF5F0FF), Color(0xFF3B2B66), Color(0xFF8269D0)),
                CourseColor(Color(0xFFFFF2E0), Color(0xFF66380E), Color(0xFFD77A25)),
            ),
            dark = listOf(
                CourseColor(Color(0xFF341E29), Color(0xFFFADDE8), Color(0xFFEB92B3)),
                CourseColor(Color(0xFF2E2914), Color(0xFFF4EABB), Color(0xFFD7BC5F)),
                CourseColor(Color(0xFF132D26), Color(0xFFD4F2E5), Color(0xFF6FC7AB)),
                CourseColor(Color(0xFF16273A), Color(0xFFDBEAFF), Color(0xFF7EB1F2)),
                CourseColor(Color(0xFF242038), Color(0xFFE5DDFA), Color(0xFFA796E3)),
                CourseColor(Color(0xFF332214), Color(0xFFFFE5CB), Color(0xFFF1A567)),
            ),
        ),
        ScheduleTheme(
            id = "morandi",
            name = "莫兰迪",
            description = "低饱和灰调 · 雾蓝、鼠尾草、陶土、豆沙、灰紫、燕麦",
            light = listOf(
                CourseColor(Color(0xFFEEF0F2), Color(0xFF2F3A44), Color(0xFF627685)),
                CourseColor(Color(0xFFEEF2EC), Color(0xFF344430), Color(0xFF708A67)),
                CourseColor(Color(0xFFF6EDEA), Color(0xFF57352D), Color(0xFFA97463)),
                CourseColor(Color(0xFFF3ECEF), Color(0xFF543442), Color(0xFF986A7D)),
                CourseColor(Color(0xFFF1EEF6), Color(0xFF3F3457), Color(0xFF7F6E9A)),
                CourseColor(Color(0xFFF4F0E6), Color(0xFF49402A), Color(0xFF9C875D)),
            ),
            dark = listOf(
                CourseColor(Color(0xFF1C2228), Color(0xFFDEE5EB), Color(0xFF93A5B4)),
                CourseColor(Color(0xFF1E261C), Color(0xFFDDE8D9), Color(0xFF9DB294)),
                CourseColor(Color(0xFF2B1F1B), Color(0xFFF1DED8), Color(0xFFC99B8B)),
                CourseColor(Color(0xFF2A1D23), Color(0xFFF0DCE4), Color(0xFFBF93A4)),
                CourseColor(Color(0xFF23202E), Color(0xFFE7E1F2), Color(0xFFAB9CC4)),
                CourseColor(Color(0xFF28251B), Color(0xFFEEE8D8), Color(0xFFC1B08A)),
            ),
        ),
        ScheduleTheme(
            id = "ink",
            name = "黛青墨韵",
            description = "东方雅色 · 黛青、竹青、赭石、胭脂、秋香、黛蓝",
            light = listOf(
                CourseColor(Color(0xFFEAF3F5), Color(0xFF16353D), Color(0xFF337988)),
                CourseColor(Color(0xFFEEF3E8), Color(0xFF2D3F1D), Color(0xFF658248)),
                CourseColor(Color(0xFFF8EEE8), Color(0xFF573220), Color(0xFFAA6F4B)),
                CourseColor(Color(0xFFF5ECEF), Color(0xFF4E2A38), Color(0xFF945E74)),
                CourseColor(Color(0xFFF4F0DF), Color(0xFF4B4018), Color(0xFF948037)),
                CourseColor(Color(0xFFEFEFF5), Color(0xFF30334F), Color(0xFF696B9D)),
            ),
            dark = listOf(
                CourseColor(Color(0xFF16262B), Color(0xFFD8E9ED), Color(0xFF6EA7B4)),
                CourseColor(Color(0xFF1F2819), Color(0xFFDDE8D3), Color(0xFF95AD79)),
                CourseColor(Color(0xFF2B2019), Color(0xFFF1DFD4), Color(0xFFCC9B7C)),
                CourseColor(Color(0xFF2A1D23), Color(0xFFF0DBE3), Color(0xFFBC8A9E)),
                CourseColor(Color(0xFF2A2617), Color(0xFFEFE8C9), Color(0xFFC3B069)),
                CourseColor(Color(0xFF202130), Color(0xFFE1E3F4), Color(0xFF9C9ED0)),
            ),
        ),
    )

    val default: ScheduleTheme = all.first()

    fun byId(id: String): ScheduleTheme = all.firstOrNull { it.id == id } ?: default
}

/**
 * "蓝白课表" palette: clean neutral surfaces + one cobalt blue accent.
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
    courseColors = ScheduleThemes.default.light,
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
    courseColors = ScheduleThemes.default.dark,
    isDark = true,
)

val LocalAppColors = staticCompositionLocalOf { lightAppColors }

object AppTheme {
    val colors: AppColors
        @Composable @ReadOnlyComposable
        get() = LocalAppColors.current
}

@Composable
fun TodayCourseTheme(
    themeMode: String,
    scheduleTheme: String = ScheduleThemes.default.id,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }
    val palette = ScheduleThemes.byId(scheduleTheme)
    val base = if (dark) darkAppColors else lightAppColors
    val c = base.copy(courseColors = palette.colors(dark))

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