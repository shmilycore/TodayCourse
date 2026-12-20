package com.todaycourse.app.data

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
    }
}