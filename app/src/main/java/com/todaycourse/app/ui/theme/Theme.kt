package com.todaycourse.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

@Immutable
data class CourseColor(val background: Color, val ink: Color, val bar: Color)

/**
 * Full theme palette. Every app surface (page background, cards, top bar, floating navigation,
 * switches and pressed states) derives from these tokens, so choosing a theme repaints the whole
 * app rather than only the timetable panel.
 */
@Immutable
data class SchedulePalette(
    val background: Color,
    val surface: Color,
    val text: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val line: Color,
    val accent: Color,
    val accentSoft: Color,
    val accentText: Color,
    val today: Color,
    val courseColors: List<CourseColor>,
)

@Immutable
data class ScheduleTheme(
    val id: String,
    val name: String,
    val englishName: String,
    val description: String,
    val light: SchedulePalette,
    val dark: SchedulePalette,
) {
    fun palette(darkMode: Boolean): SchedulePalette = if (darkMode) dark else light

    fun colors(darkMode: Boolean): List<CourseColor> = palette(darkMode).courseColors
}

private fun palette(
    background: Long,
    surface: Long,
    text: Long,
    textSecondary: Long,
    textMuted: Long,
    line: Long,
    accent: Long,
    accentSoft: Long,
    accentText: Long,
    today: Long,
    vararg courses: Pair<Long, Long>,
): SchedulePalette = SchedulePalette(
    background = Color(background),
    surface = Color(surface),
    text = Color(text),
    textSecondary = Color(textSecondary),
    textMuted = Color(textMuted),
    line = Color(line),
    accent = Color(accent),
    accentSoft = Color(accentSoft),
    accentText = Color(accentText),
    today = Color(today),
    courseColors = courses.map { (paper, ink) ->
        CourseColor(background = Color(paper), ink = Color(ink), bar = Color(ink))
    },
)

/** Same as [palette], for cobalt's coloured-paper courses with one shared ink and a bar colour each. */
private fun barPalette(
    background: Long,
    surface: Long,
    text: Long,
    textSecondary: Long,
    textMuted: Long,
    line: Long,
    accent: Long,
    accentSoft: Long,
    accentText: Long,
    today: Long,
    courseInk: Long,
    vararg courses: Pair<Long, Long>,
): SchedulePalette = SchedulePalette(
    background = Color(background),
    surface = Color(surface),
    text = Color(text),
    textSecondary = Color(textSecondary),
    textMuted = Color(textMuted),
    line = Color(line),
    accent = Color(accent),
    accentSoft = Color(accentSoft),
    accentText = Color(accentText),
    today = Color(today),
    courseColors = courses.map { (paper, bar) ->
        CourseColor(background = Color(paper), ink = Color(courseInk), bar = Color(bar))
    },
)

/** Same as [palette], but every course block carries its own bar colour as well. */
private fun tripletPalette(
    background: Long,
    surface: Long,
    text: Long,
    textSecondary: Long,
    textMuted: Long,
    line: Long,
    accent: Long,
    accentSoft: Long,
    accentText: Long,
    today: Long,
    vararg courses: Triple<Long, Long, Long>,
): SchedulePalette = SchedulePalette(
    background = Color(background),
    surface = Color(surface),
    text = Color(text),
    textSecondary = Color(textSecondary),
    textMuted = Color(textMuted),
    line = Color(line),
    accent = Color(accent),
    accentSoft = Color(accentSoft),
    accentText = Color(accentText),
    today = Color(today),
    courseColors = courses.map { (paper, ink, bar) ->
        CourseColor(background = Color(paper), ink = Color(ink), bar = Color(bar))
    },
)

/**
 * Ten themes used across the whole app. Light tokens follow the supplied design one-to-one
 * (tinted page backdrop → white cards → tinted course blocks); dark palettes keep the same hue
 * family with lifted surfaces and bright pastel ink so every course title stays above 9:1 contrast.
 */
object ScheduleThemes {
    /** 新岁红（New Year 2027）— 第 10 套主题，也是唯一带顶栏小签的主题。 */
    const val NewYearId: String = "new_year_2027"

    val all: List<ScheduleTheme> = listOf(
        ScheduleTheme(
            id = NewYearId,
            name = "新岁红",
            englishName = "New Year 2027",
            description = "朱砂暖岁，七色有序。暖米纸底配纯白卡片，朱砂只落在按钮、选中态、顶栏红羊小签与底栏中央红方扣上；七色课程块由朱砂、桂金、松绿、黛蓝、紫棠、绛粉与青瓷青组成。",
            light = tripletPalette(
                0xFFFDF8F5, 0xFFFFFFFF, 0xFF261B1B, 0xFF665655, 0xFF958381, 0xFFF1E3DF,
                0xFFC62828, 0xFFFBEAE7, 0xFFB4232A, 0xFFFAF0EB,
                Triple(0xFFFCE5E3, 0xFF8C2428, 0xFFD94B44),
                Triple(0xFFFBF0D4, 0xFF7A5410, 0xFFC9932B),
                Triple(0xFFE1F1E5, 0xFF205C3B, 0xFF3F8C5D),
                Triple(0xFFE2ECF8, 0xFF274E7D, 0xFF4B79B0),
                Triple(0xFFEEE8F8, 0xFF5A4278, 0xFF8266A6),
                Triple(0xFFFAE6EC, 0xFF8A354D, 0xFFC4637B),
                Triple(0xFFDEF1EF, 0xFF1E6262, 0xFF3D8E8C),
            ),
            dark = tripletPalette(
                0xFF171212, 0xFF211A1A, 0xFFF5ECEC, 0xFFCBB9B8, 0xFF9B8380, 0xFF3B2B2B,
                0xFFF06A62, 0xFF3B2022, 0xFFFF9E96, 0xFF2A1B1B,
                Triple(0xFF3A1D1E, 0xFFF5CECA, 0xFFF5CECA),
                Triple(0xFF362B19, 0xFFF2DFB7, 0xFFF2DFB7),
                Triple(0xFF1B3326, 0xFFCCEAD6, 0xFFCCEAD6),
                Triple(0xFF1D2B3D, 0xFFCBDDF3, 0xFFCBDDF3),
                Triple(0xFF2D233D, 0xFFDED2F2, 0xFFDED2F2),
                Triple(0xFF3A2029, 0xFFF3CFDB, 0xFFF3CFDB),
                Triple(0xFF183233, 0xFFC7EBE9, 0xFFC7EBE9),
            ),
        ),
        ScheduleTheme(
            id = "cobalt",
            name = "钴蓝",
            englishName = "Cobalt Blue",
            description = "清亮钴蓝主色，蓝白界面干净直接；课程块以海蓝、湖水青、鼠尾草、靛蓝、雾紫、暖砂与雾玫瑰低饱和搭配，统一深蓝文字。",
            light = barPalette(
                0xFFF3F7FF, 0xFFFFFFFF, 0xFF14243B, 0xFF4B5D76, 0xFF7E8DA4, 0xFFE1E9F4,
                0xFF2563EB, 0xFFE4EEFF, 0xFF245FEA, 0xFFEAF2FF,
                0xFF17325C,
                0xFFDCEAFF to 0xFF4C7FE5,
                0xFFD6EEF2 to 0xFF3F8B9A,
                0xFFDCEFE3 to 0xFF4F8B6E,
                0xFFE0E5FB to 0xFF6F7BC4,
                0xFFEBE3F8 to 0xFF7F6FAA,
                0xFFF5EADB to 0xFF957A54,
                0xFFF7E3EA to 0xFFA06B7D,
            ),
            dark = barPalette(
                0xFF0F1420, 0xFF171D2B, 0xFFEAF0FA, 0xFFB2BFD4, 0xFF8695AD, 0xFF273247,
                0xFF6B9BFF, 0xFF1A2B48, 0xFF90B7FF, 0xFF162338,
                0xFFEAF2FF,
                0xFF16263B to 0xFF7EA6EA,
                0xFF142E34 to 0xFF68B4C2,
                0xFF1A3027 to 0xFF78B497,
                0xFF1F2440 to 0xFF8E9AE0,
                0xFF28233B to 0xFFA797CE,
                0xFF30291F to 0xFFC1A279,
                0xFF32222B to 0xFFC98FA2,
            ),
        ),
        ScheduleTheme(
            id = "mist",
            name = "晨雾青",
            englishName = "Mist Sage",
            description = "鼠尾草绿为主色，课程色偏冷。最中性耐看的一版，适合长时间盯屏。",
            light = palette(
                0xFFF4F7F4, 0xFFFFFFFF, 0xFF1E2A26, 0xFF5A6B64, 0xFF8C9B95, 0xFFE3EAE6,
                0xFF3E8E7E, 0xFFE2F1ED, 0xFF2C6E61, 0xFFF1F7F4,
                0xFFE4F2EA to 0xFF24684C, 0xFFE3EEF8 to 0xFF24578A, 0xFFECEAF8 to 0xFF514A8C,
                0xFFFAF0DC to 0xFF8A5A14, 0xFFDEF1F1 to 0xFF1F6C70, 0xFFFAE8EA to 0xFF8E3A48,
                0xFFEEF1E4 to 0xFF5C6626,
            ),
            dark = palette(
                0xFF121912, 0xFF1B231B, 0xFFE8EDEC, 0xFFA5B6B0, 0xFF829790, 0xFF313F31,
                0xFF7CC0B3, 0xFF21453E, 0xFFABD9CF, 0xFF1D2F2C,
                0xFF1C3828 to 0xFFCDEADE, 0xFF182B3C to 0xFFCADBEC, 0xFF1D183C to 0xFFD2CFE7,
                0xFF3C3018 to 0xFFEEDFC9, 0xFF1A3A3A to 0xFFCBEAEC, 0xFF3C181C to 0xFFE8CFD3,
                0xFF31371D to 0xFFE5E9CE,
            ),
        ),
        ScheduleTheme(
            id = "sea",
            name = "海盐蓝",
            englishName = "Sea Salt",
            description = "海盐蓝 + 薄荷青，最「清爽」的组合，蓝绿课程色区分度高、辨识快。",
            light = palette(
                0xFFF3F7FB, 0xFFFFFFFF, 0xFF1B2733, 0xFF556678, 0xFF8A9AAB, 0xFFE1EAF2,
                0xFF3B82C4, 0xFFE1EEF9, 0xFF2563A8, 0xFFF1F6FC,
                0xFFE2EEFA to 0xFF215C96, 0xFFDDF1F0 to 0xFF1C6A6C, 0xFFE8E9FA to 0xFF4348A0,
                0xFFE3F3E8 to 0xFF236B45, 0xFFFBF1DD to 0xFF8A5B15, 0xFFFBE9EC to 0xFF963D4E,
                0xFFEEF3E4 to 0xFF4C6627,
            ),
            dark = palette(
                0xFF121619, 0xFF1B1F23, 0xFFE8EBED, 0xFFA5ADB6, 0xFF828C97, 0xFF31383F,
                0xFF6FA0CD, 0xFF213445, 0xFFA3C3E1, 0xFF1D272F,
                0xFF182A3C to 0xFFC9DBEE, 0xFF193B39 to 0xFFCAECED, 0xFF181A3C to 0xFFCFD0E7,
                0xFF1A3A24 to 0xFFCCEADA, 0xFF3C3018 to 0xFFEEDFC9, 0xFF3C181E to 0xFFE8CFD4,
                0xFF2F391B to 0xFFDEE8CE,
            ),
        ),
        ScheduleTheme(
            id = "bamboo",
            name = "竹影",
            englishName = "Bamboo",
            description = "竹叶绿配暖米黄，自然感最强。适合想弱化「工具感」的校园/生活类定位。",
            light = palette(
                0xFFF5F8F1, 0xFFFFFFFF, 0xFF1F2A1C, 0xFF5C6B55, 0xFF8E9C87, 0xFFE4EBDF,
                0xFF5C9A4A, 0xFFE6F2E0, 0xFF3C752E, 0xFFF3F8EE,
                0xFFE6F3E0 to 0xFF2F6B27, 0xFFF8F0D9 to 0xFF80601A, 0xFFDDF0EC to 0xFF1B655C,
                0xFFE3EDF7 to 0xFF275783, 0xFFEDEBF8 to 0xFF554C8E, 0xFFFAEAE8 to 0xFF8C3F42,
                0xFFF0F2E2 to 0xFF5E6524,
            ),
            dark = palette(
                0xFF161912, 0xFF1F231B, 0xFFE9EDE8, 0xFFA9B6A5, 0xFF869782, 0xFF393F31,
                0xFF8DBD80, 0xFF294521, 0xFFB7D6AD, 0xFF212F1D,
                0xFF243C18 to 0xFFD1E9CE, 0xFF3C3318 to 0xFFEEE2C9, 0xFF1B3A33 to 0xFFCAECE8,
                0xFF182A3C to 0xFFCBDCEB, 0xFF1E183C to 0xFFD2CFE7, 0xFF3C1C18 to 0xFFE7CFD0,
                0xFF35391B to 0xFFE6E9CD,
            ),
        ),
        ScheduleTheme(
            id = "oat",
            name = "燕麦米",
            englishName = "Oat Cream",
            description = "暖米底 + 焦糖主题色，护眼柔和。课程色整体降饱和，夜间使用不刺眼。",
            light = palette(
                0xFFFAF7F1, 0xFFFFFFFF, 0xFF2A251E, 0xFF6B6357, 0xFF9C9486, 0xFFEBE5DA,
                0xFFB07C4A, 0xFFF6EBDB, 0xFF8C5E2E, 0xFFFBF6EC,
                0xFFF8EBD8 to 0xFF85581C, 0xFFE6F1E2 to 0xFF2F6A3A, 0xFFE4EDF5 to 0xFF2B5A80,
                0xFFFAE8E4 to 0xFF8F4238, 0xFFEEEBF6 to 0xFF54498A, 0xFFDDF0EE to 0xFF1D6660,
                0xFFF1EFE2 to 0xFF66602A,
            ),
            dark = palette(
                0xFF191712, 0xFF23201B, 0xFFEDEBE8, 0xFFB6AFA5, 0xFF978E82, 0xFF3F3A31,
                0xFFC29D7B, 0xFF453321, 0xFFDAC1AA, 0xFF2F261D,
                0xFF3C2D18 to 0xFFEEDEC9, 0xFF24381C to 0xFFCFE7D4, 0xFF182B3C to 0xFFCDDDEA,
                0xFF3C1F18 to 0xFFE8D1CF, 0xFF231B39 to 0xFFD3CFE7, 0xFF1B3A36 to 0xFFCBECE9,
                0xFF38341C to 0xFFE7E5CF,
            ),
        ),
        ScheduleTheme(
            id = "sakura",
            name = "樱粉雾",
            englishName = "Sakura Mist",
            description = "雾感樱粉，甜而不腻。粉/紫/蓝/绿四色位区分清楚，偏年轻活泼。",
            light = palette(
                0xFFFBF6F7, 0xFFFFFFFF, 0xFF2B2124, 0xFF6E5F64, 0xFFA0929A, 0xFFF0E4E7,
                0xFFD4708C, 0xFFFBE6EC, 0xFFA64B67, 0xFFFCF3F6,
                0xFFFBE5EA to 0xFF9A3555, 0xFFEDE9F8 to 0xFF534A92, 0xFFE3EEF8 to 0xFF27598C,
                0xFFE4F2E8 to 0xFF2A6B47, 0xFFFBF0DB to 0xFF8A5A18, 0xFFDEF1F0 to 0xFF1E6B6C,
                0xFFF3F1E2 to 0xFF6B6229,
            ),
            dark = palette(
                0xFF191214, 0xFF231B1C, 0xFFEDE8E9, 0xFFB6A5AA, 0xFF978288, 0xFF3F3134,
                0xFFCD6F89, 0xFF45212B, 0xFFE1A3B4, 0xFF2F1D22,
                0xFF3C1820 to 0xFFEACDD6, 0xFF22183C to 0xFFD2CFE7, 0xFF182B3C to 0xFFCBDBEC,
                0xFF1C3824 to 0xFFCFE8DA, 0xFF3C3018 to 0xFFEEDEC9, 0xFF1A3A39 to 0xFFCBEBEC,
                0xFF3B371A to 0xFFE8E5CE,
            ),
        ),
        ScheduleTheme(
            id = "mint",
            name = "薄荷风",
            englishName = "Mint Breeze",
            description = "薄荷青绿贯穿全局，课程色以青蓝绿为主，视觉最统一、最「透气」。",
            light = palette(
                0xFFF2FAF8, 0xFFFFFFFF, 0xFF16292A, 0xFF506B6C, 0xFF88A3A4, 0xFFDDEEEC,
                0xFF17A398, 0xFFD9F3F0, 0xFF0D766E, 0xFFEFFAF8,
                0xFFD9F2EF to 0xFF0F6E66, 0xFFE1EEF9 to 0xFF215D94, 0xFFE2F4E6 to 0xFF226B3F,
                0xFFFBF1DC to 0xFF87590F, 0xFFEAE9F9 to 0xFF4A469A, 0xFFFBE8EC to 0xFF933B52,
                0xFFEEF4E3 to 0xFF4E6B2A,
            ),
            dark = palette(
                0xFF121917, 0xFF1B2321, 0xFFE8EDED, 0xFFA5B5B6, 0xFF829697, 0xFF313F3B,
                0xFF64D8CF, 0xFF214542, 0xFFA0E3DE, 0xFF1D2F2E,
                0xFF183C38 to 0xFFC9EEEB, 0xFF182C3C to 0xFFC9DCEE, 0xFF183C20 to 0xFFCCEAD8,
                0xFF3C3018 to 0xFFEEE0C9, 0xFF1B183C to 0xFFD0CFE7, 0xFF3C1820 to 0xFFE8CFD5,
                0xFF2F3B19 to 0xFFDDE8CF,
            ),
        ),
        ScheduleTheme(
            id = "sky",
            name = "晴空",
            englishName = "Clear Sky",
            description = "淡紫蓝主色，气质干净冷静。紫/蓝/青相邻色位靠明度拉开，不会糊成一片。",
            light = palette(
                0xFFF4F6FC, 0xFFFFFFFF, 0xFF1C2233, 0xFF565E78, 0xFF8C93AB, 0xFFE3E6F1,
                0xFF6B7BD8, 0xFFE6E9FA, 0xFF4C5BBF, 0xFFF2F4FD,
                0xFFE6E8FB to 0xFF3F4AA8, 0xFFE1EEFA to 0xFF1F5E97, 0xFFDCF1F1 to 0xFF1A6A6D,
                0xFFE3F3E9 to 0xFF266B49, 0xFFFBF1DD to 0xFF875B17, 0xFFFBE9EE to 0xFF953C58,
                0xFFEDF2E6 to 0xFF4A6A33,
            ),
            dark = palette(
                0xFF121419, 0xFF1B1D23, 0xFFE8E9ED, 0xFFA5A9B6, 0xFF828797, 0xFF31353F,
                0xFF7382DD, 0xFF212645, 0xFFA0AAE3, 0xFF1D202F,
                0xFF181C3C to 0xFFCED1E9, 0xFF182B3C to 0xFFC9DCEE, 0xFF193B3B to 0xFFC9ECED,
                0xFF1A3A26 to 0xFFCDE9DC, 0xFF3C3018 to 0xFFEEDFC9, 0xFF3C1822 to 0xFFE8CFD7,
                0xFF2C371D to 0xFFD9E7CF,
            ),
        ),
        ScheduleTheme(
            id = "forest",
            name = "森呼吸",
            englishName = "Forest Breath",
            description = "墨绿主题色，底色最沉静，课程色块对比最强，密集课表下最好扫读。",
            light = palette(
                0xFFF1F5EF, 0xFFFFFFFF, 0xFF1A2418, 0xFF56654F, 0xFF87957F, 0xFFDFE7DB,
                0xFF2F7D4F, 0xFFDDEEDE, 0xFF1F6238, 0xFFEEF5EC,
                0xFFDFEFDF to 0xFF1F6235, 0xFFF6EED7 to 0xFF7C5A15, 0xFFE2ECF6 to 0xFF27557E,
                0xFFDBEFEB to 0xFF17645B, 0xFFEAE9F6 to 0xFF4C4690, 0xFFF9E8E6 to 0xFF8A3D3B,
                0xFFEAEFE0 to 0xFF4E6024,
            ),
            dark = palette(
                0xFF151912, 0xFF1D231B, 0xFFE9EDE8, 0xFFA8B6A5, 0xFF859782, 0xFF363F31,
                0xFF77C697, 0xFF214530, 0xFFA7DCBD, 0xFF1D2F25,
                0xFF1D371D to 0xFFCCEBD6, 0xFF3C3318 to 0xFFEEE2C9, 0xFF182A3C to 0xFFCCDCEB,
                0xFF1B3933 to 0xFFC9EEE9, 0xFF1C193B to 0xFFD1CFE7, 0xFF3C1C18 to 0xFFE7D0CF,
                0xFF2E371D to 0xFFE1E9CE,
            ),
        ),
    )

    val default: ScheduleTheme = all.first { it.id == "cobalt" }

    fun byId(id: String): ScheduleTheme = all.firstOrNull { it.id == id } ?: default
}

/**
 * App-wide palette derived from the active theme. The tinted backgrounds, text roles, accent,
 * switch track and pressed-state colours all follow the chosen palette so the chrome stays quiet
 * while still belonging to the same world as the timetable.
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
    val schedule: SchedulePalette,
    val isDark: Boolean,
)

private fun appColorsFrom(palette: SchedulePalette, dark: Boolean): AppColors {
    val accent = palette.accentText
    val danger = if (dark) Color(0xFFF08A84) else Color(0xFFC9372C)
    return AppColors(
        background = palette.background,
        card = palette.surface,
        raised = lerp(palette.background, palette.accentSoft, if (dark) 0.60f else 0.55f),
        pressed = lerp(palette.surface, accent, if (dark) 0.18f else 0.14f),
        ink = palette.text,
        inkSoft = palette.textSecondary,
        // Light-theme muted tokens are tuned for large timetable captions; lift them a little so
        // small settings copy keeps readable contrast on the lighter global surfaces.
        inkMuted = if (dark) palette.textMuted else lerp(palette.textMuted, palette.text, 0.32f),
        hairline = palette.line,
        accent = accent,
        onAccent = if (dark) palette.background else Color.White,
        accentSoft = palette.accentSoft,
        accentLine = lerp(palette.accent, palette.background, 0.45f),
        todayTint = palette.today,
        nowLine = palette.accent,
        danger = danger,
        dangerSoft = lerp(palette.surface, danger, if (dark) 0.20f else 0.10f),
        success = if (dark) Color(0xFF7FD0A3) else Color(0xFF1E8A5A),
        schedule = palette,
        isDark = dark,
    )
}

// 延迟到第一次读取时才解析默认主题：主题目录初始化过程中会回调本文件的 palette 构造函数，
// 若在类初始化阶段就取 ScheduleThemes.default 会形成循环初始化（单测里第一次访问目录即触发）。
private val lightAppColors: AppColors by lazy {
    appColorsFrom(ScheduleThemes.default.light, dark = false)
}

val LocalAppColors = staticCompositionLocalOf { lightAppColors }

/** 当前生效的主题 ID，供只在特定主题下出现的装饰件（如新岁红顶栏小签）判断显隐。 */
val LocalScheduleThemeId = staticCompositionLocalOf { ScheduleThemes.default.id }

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
    val c = appColorsFrom(palette.palette(dark), dark)

    val scheme = if (dark) {
        darkColorScheme(
            primary = c.accent,
            onPrimary = c.onAccent,
            primaryVariant = c.accent,
            onPrimaryVariant = c.onAccent,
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
            onPrimaryVariant = c.onAccent,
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

    androidx.compose.runtime.CompositionLocalProvider(
        LocalAppColors provides c,
        LocalScheduleThemeId provides palette.id,
    ) {
        MiuixTheme(colors = scheme, content = content)
    }
}