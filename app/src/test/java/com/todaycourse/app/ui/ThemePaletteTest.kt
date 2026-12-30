package com.todaycourse.app.ui

import androidx.compose.ui.graphics.Color
import com.todaycourse.app.ui.theme.ScheduleThemes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

/** 主题目录与课程块可读性检查：十套主题、每套 7 个课程色位、课程文字对比度不低于 WCAG AA。 */
class ThemePaletteTest {
    private fun channel(v: Float): Double {
        val s = v.toDouble()
        return if (s <= 0.03928) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
    }

    private fun luminance(c: Color): Double =
        0.2126 * channel(c.red) + 0.7152 * channel(c.green) + 0.0722 * channel(c.blue)

    private fun contrast(a: Color, b: Color): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    @Test
    fun tenThemesEachWithSevenCourseColors() {
        assertEquals(10, ScheduleThemes.all.size)
        assertEquals(ScheduleThemes.all.size, ScheduleThemes.all.map { it.id }.toSet().size)
        ScheduleThemes.all.forEach { theme ->
            assertEquals(7, theme.light.courseColors.size)
            assertEquals(7, theme.dark.courseColors.size)
        }
        assertEquals(ScheduleThemes.NewYearId, ScheduleThemes.all.first().id)
    }

    @Test
    fun courseInkStaysReadableOnEveryTheme() {
        ScheduleThemes.all.forEach { theme ->
            theme.light.courseColors.forEach { c ->
                assertTrue(
                    "${theme.id} 浅色课程块文字对比度 ${contrast(c.ink, c.background)} 低于 4.5",
                    contrast(c.ink, c.background) >= 4.5,
                )
            }
            theme.dark.courseColors.forEach { c ->
                assertTrue(
                    "${theme.id} 深色课程块文字对比度 ${contrast(c.ink, c.background)} 低于 4.5",
                    contrast(c.ink, c.background) >= 4.5,
                )
            }
        }
    }

    @Test
    fun newYearThemeMatchesDesignTokens() {
        val theme = ScheduleThemes.byId(ScheduleThemes.NewYearId)
        assertEquals("新岁红", theme.name)
        assertEquals(Color(0xFFFDF8F5), theme.light.background)
        assertEquals(Color(0xFFFFFFFF), theme.light.surface)
        assertEquals(Color(0xFFC62828), theme.light.accent)
        assertEquals(Color(0xFFB4232A), theme.light.accentText)
        assertEquals(Color(0xFFFBEAE7), theme.light.accentSoft)
        assertEquals(Color(0xFFFAF0EB), theme.light.today)
        assertEquals(Color(0xFF171212), theme.dark.background)
        assertEquals(Color(0xFF211A1A), theme.dark.surface)
        assertEquals(Color(0xFFF06A62), theme.dark.accent)
        assertEquals(Color(0xFFFF9E96), theme.dark.accentText)
        // 朱砂课程位：纸面 / 文字 / 色条三层实值
        assertEquals(Color(0xFFFCE5E3), theme.light.courseColors[0].background)
        assertEquals(Color(0xFF8C2428), theme.light.courseColors[0].ink)
        assertEquals(Color(0xFFD94B44), theme.light.courseColors[0].bar)
        // 深色朱砂课程位
        assertEquals(Color(0xFF3A1D1E), theme.dark.courseColors[0].background)
        assertEquals(Color(0xFFF5CECA), theme.dark.courseColors[0].ink)
    }

    @Test
    fun defaultThemeStaysCobalt() {
        assertEquals("cobalt", ScheduleThemes.default.id)
    }
}