package com.todaycourse.app.data

import com.todaycourse.app.core.Grade
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class AppStateLogicTest {
    @Test
    fun termRulesMatchTheJwcConvention() {
        assertEquals(2026 to true, autoTermFor(LocalDate.of(2027, 1, 8)))
        assertEquals(2025 to false, autoTermFor(LocalDate.of(2026, 4, 10)))
        assertEquals(2025 to false, autoTermFor(LocalDate.of(2026, 7, 31)))
        assertEquals(2026 to true, autoTermFor(LocalDate.of(2026, 8, 1)))
        assertEquals(2026 to true, autoTermFor(LocalDate.of(2026, 12, 20)))
    }

    @Test
    fun termCodesMapAutumnTo3AndSpringTo12() {
        assertEquals("2026" to "3", jwcTermCode(2026, true))
        assertEquals("2026" to "12", jwcTermCode(2026, false))
    }

    @Test
    fun fallbackTermStartMatchesDefaultMonday() {
        assertEquals("2026-08-31", AppStateStore.fallbackTermStart(LocalDate.of(2026, 12, 20)))
        assertEquals("2026-03-02", AppStateStore.fallbackTermStart(LocalDate.of(2026, 4, 10)))
        assertEquals("2026-08-31", AppStateStore.fallbackTermStart(LocalDate.of(2027, 1, 8)))
    }

    @Test
    fun isoDateValidation() {
        assertTrue(AppStateStore.isIsoDate("2026-12-20"))
        assertFalse(AppStateStore.isIsoDate("2026-13-40"))
        assertFalse(AppStateStore.isIsoDate("2026-12-20T00:00"))
        assertFalse(AppStateStore.isIsoDate(""))
    }

    @Test
    fun addMonthsForDistributionHeader() {
        assertEquals("2027-01-01", addMonthsIso("2026-12-20", 1))
        assertEquals("2026-08-01", addMonthsIso("2026-12-20", -4))
        assertEquals(null, addMonthsIso("not-a-date", 1))
    }

    @Test
    fun hapticFeedbackIsOffByDefault() {
        assertFalse(AppState().hapticFeedbackEnabled)
        assertTrue(AppState().autoSyncEnabled)
        assertFalse(AppState().showCourseDetails)
        assertFalse(AppState().showCourseBar)
        assertFalse(AppState().showCourseBorder)
        assertEquals(EffectModeKeys.Default, AppState().effectMode)
    }

    @Test
    fun effectModeOnlyAcceptsLiquidElseDefault() {
        assertEquals(EffectModeKeys.Liquid, EffectModeKeys.normalize("liquid"))
        assertEquals(EffectModeKeys.Default, EffectModeKeys.normalize("default"))
        assertEquals(EffectModeKeys.Default, EffectModeKeys.normalize("unknown"))
        assertEquals(EffectModeKeys.Default, EffectModeKeys.normalize(null))
    }

    @Test
    fun appIconDefaultsToOriginalAndAcceptsNewYear() {
        assertEquals(AppIconKeys.Default, AppState().appIcon)
        assertEquals(AppIconKeys.NewYear, AppIconKeys.normalize("new_year"))
        assertEquals(AppIconKeys.Default, AppIconKeys.normalize("default"))
        assertEquals(AppIconKeys.Default, AppIconKeys.normalize("unknown"))
        assertEquals(AppIconKeys.Default, AppIconKeys.normalize(null))
        // 默认选项只启用原来的别名；新岁只启用新岁别名，桌面上始终只有一个入口。
        assertEquals(true to false, AppIconSwitcher.targetStates(AppIconKeys.Default))
        assertEquals(false to true, AppIconSwitcher.targetStates(AppIconKeys.NewYear))
        assertEquals(false to true, AppIconSwitcher.targetStates("new_year"))
    }

    @Test
    fun examSchedulePreferencesDefaultOff() {
        val defaults = AppState()
        assertFalse(defaults.showExamsInSchedule)
        assertFalse(defaults.examSchedulePromptSeen)
        val changed = defaults.copy(showExamsInSchedule = true, examSchedulePromptSeen = true)
        assertTrue(changed.showExamsInSchedule)
        assertTrue(changed.examSchedulePromptSeen)
    }

    @Test
    fun scheduleThemeCatalogDefaultsToCobaltAndMigratesLegacySky() {
        assertEquals("cobalt", ScheduleThemeCatalog.normalize(""))
        assertEquals("cobalt", ScheduleThemeCatalog.normalize("unknown-theme"))
        assertEquals("cobalt", ScheduleThemeCatalog.normalize("sunset"))
        assertEquals("sky", ScheduleThemeCatalog.normalize("sky"))
        assertEquals("cobalt", ScheduleThemeCatalog.normalize("cobalt"))
        assertEquals("forest", ScheduleThemeCatalog.normalize("forest"))
        assertEquals("mist", ScheduleThemeCatalog.normalize("mist"))
        assertEquals("cobalt", ScheduleThemeCatalog.migrate("sky", savedCatalogVersion = 0))
        assertEquals("sky", ScheduleThemeCatalog.migrate("sky", savedCatalogVersion = 1))
        assertEquals("forest", ScheduleThemeCatalog.migrate("forest", savedCatalogVersion = 0))
        assertEquals(10, ScheduleThemeCatalog.Ids.size)
        assertEquals(
            setOf(
                "new_year_2027",
                "cobalt",
                "mist",
                "sea",
                "bamboo",
                "oat",
                "sakura",
                "mint",
                "sky",
                "forest",
            ),
            ScheduleThemeCatalog.Ids,
        )
        assertEquals("cobalt", AppState().scheduleTheme)
    }

    @Test
    fun gradesDefaultToJwcSourceAndKeepLocalChaoxingSource() {
        val legacy = Grade("1", "数学", "90", "2", "4.0", "考试", "2026秋")
        assertEquals("jwc", legacy.source)
        assertEquals("", legacy.detail)
        val local = legacy.copy(id = "cx-1-2", source = "chaoxing", kind = "学习通")
        assertEquals("chaoxing", local.source)
    }
}