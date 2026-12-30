package com.todaycourse.app.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class FormattingTest {
    @Test
    fun periodTimesMatchSchoolSchedule() {
        assertEquals(12, TimeSlots.starts.size)
        assertEquals(12, TimeSlots.ends.size)
        assertEquals(8 * 60 + 20, TimeSlots.minutesOf("08:20"))
        assertEquals(500, TimeSlots.startMinutes(1))
        assertEquals(540, TimeSlots.endMinutes(1))
        assertEquals(21 * 60 + 40, TimeSlots.endMinutes(12))
        assertNull(TimeSlots.minutesOf("25:00"))
    }

    @Test
    fun periodLabelIsCompact() {
        assertEquals("1–2 节", TimeSlots.periodLabel(1, 2))
        assertEquals("3 节", TimeSlots.periodLabel(3, 3))
    }

    @Test
    fun manualWeekValidationAcceptsSupportedForms() {
        assertTrue(isValidWeeksInput(""))
        assertTrue(isValidWeeksInput("   "))
        assertTrue(isValidWeeksInput("1-16周"))
        assertTrue(isValidWeeksInput("1-16周(单)"))
        assertTrue(isValidWeeksInput("1-8,10-16周"))
        assertTrue(isValidWeeksInput("1–8周、10–16周"))
        assertTrue(isValidWeeksInput("2-10周(双)"))
    }

    @Test
    fun manualWeekValidationRejectsGarbage() {
        assertFalse(isValidWeeksInput("abc"))
        assertFalse(isValidWeeksInput("周"))
        assertFalse(isValidWeeksInput("1-16周<script>"))
        assertFalse(isValidWeeksInput("-"))
    }

    @Test
    fun afternoonSectionStartsAfter1215() {
        // “下午”分隔要落在 12:15（第 5 节结束）之后，也就是第 6 节 14:30 起。
        assertEquals(6, TimetableSections.AfternoonStartPeriod)
        assertEquals(12 * 60 + 15, TimeSlots.endMinutes(TimetableSections.AfternoonStartPeriod - 1))
        assertTrue(
            TimeSlots.startMinutes(TimetableSections.AfternoonStartPeriod) >
                TimeSlots.minutesOf("12:15")!!,
        )
    }

    @Test
    fun eveningSectionStartsAfter1740() {
        assertEquals(10, TimetableSections.EveningStartPeriod)
        assertEquals(17 * 60 + 40, TimeSlots.endMinutes(TimetableSections.EveningStartPeriod - 1))
        assertTrue(
            TimeSlots.startMinutes(TimetableSections.EveningStartPeriod) >
                TimeSlots.minutesOf("17:40")!!,
        )
    }

    @Test
    fun colorIndexIsStableAndBounded() {
        val first = courseColorIndex("计算机网络技术", "张老师", 1, 1)
        val second = courseColorIndex("计算机网络技术", "张老师", 1, 1)
        assertEquals(first, second)
        assertTrue(first in 0..6)
        assertTrue(courseColorIndex("高等数学", "李老师", 3, 5) in 0..6)
    }

    @Test
    fun dateFormattingIsChineseAndReadable() {
        assertEquals("12月20日 周日", formatDateWithWeekday("2026-12-20"))
        assertEquals("12月20日", formatMonthDay("2026-12-20"))
        assertEquals("12月14日 – 12月20日", formatWeekRange("2026-12-14", "2026-12-20"))
        assertEquals("2026年12月28日 – 2027年1月3日", formatWeekRange("2026-12-28", "2027-01-03"))
        assertEquals("2026 秋", termShortFromStart("2026-08-31"))
        assertEquals("2026 春", termShortFromStart("2026-03-02"))
        assertEquals("2026–2027 学年 · 秋季学期", termDisplayName(2026, true))
        assertEquals("2025–2026 学年 · 春季学期", termDisplayName(2025, false))
    }

    @Test
    fun syncTimestampFormatting() {
        assertEquals("尚未同步", formatSyncTimestamp(""))
        assertEquals("12月20日 09:05", formatSyncTimestamp("2026-12-20T09:05:00"))
    }

    @Test
    fun examCountdownUsesCalendarDays() {
        val today = LocalDate.now()
        assertEquals("还有 3 天", examCountdownLabel(today.plusDays(3).toString(), "09:00"))
        assertEquals("明天", examCountdownLabel(today.plusDays(1).toString(), "09:00"))
        assertEquals("已结束", examCountdownLabel(today.minusDays(1).toString(), "09:00"))
        assertEquals("时间待定", examCountdownLabel("", "09:00"))
        assertEquals(3L, daysUntil(today.plusDays(3).toString()))
    }

    @Test
    fun weekPagerMappingUsesMondayAndClampsEdges() {
        assertEquals("2026-08-31", mondayForWeekPage(0, "2026-08-31"))
        assertEquals("2026-12-21", mondayForWeekPage(16, "2026-08-31"))
        assertEquals(16, weekPageForMonday("2026-12-21", "2026-08-31"))
        assertEquals(0, weekPageForMonday("2026-08-01", "2026-08-31"))
        assertEquals(MaxScheduleWeek - 1, weekPageForMonday("2030-01-01", "2026-08-31"))
        assertEquals(0, weekPageForMonday("bad-date", "2026-08-31"))
    }

    @Test
    fun examScheduleMapsDateAndTimeToTimetablePeriods() {
        val exams = listOf(
            com.todaycourse.app.core.Exam(
                id = "e1",
                name = "思想道德与法治",
                date = "2026-12-22",
                startTime = "15:00",
                endTime = "16:00",
                rawTime = "",
                room = "博闻楼 301",
                seat = "12",
                kind = "笔试",
            ),
            com.todaycourse.app.core.Exam(
                id = "e2",
                name = "电工电子技术基础",
                date = "2026-12-24",
                startTime = "09:00",
                endTime = "11:00",
                rawTime = "",
                room = "博闻楼 208",
                seat = "",
                kind = "笔试",
            ),
            com.todaycourse.app.core.Exam(
                id = "e3",
                name = "无日期考试",
                date = "",
                startTime = "09:00",
                endTime = "11:00",
                rawTime = "",
                room = "",
                seat = "",
                kind = "",
            ),
            com.todaycourse.app.core.Exam(
                id = "e4",
                name = "无时间考试",
                date = "2026-12-23",
                startTime = "",
                endTime = "",
                rawTime = "",
                room = "",
                seat = "",
                kind = "",
            ),
        )
        val week = listOf(
            "2026-12-21", "2026-12-22", "2026-12-23", "2026-12-24",
            "2026-12-25", "2026-12-26", "2026-12-27",
        )
        val blocks = examScheduleCoursesForWeek(exams, week)
        assertEquals(2, blocks.size)
        val first = blocks.first()
        assertEquals("exam:e1", first.id)
        assertEquals(2, first.day)
        assertEquals(6, first.startPeriod)
        assertEquals(7, first.endPeriod)
        assertEquals("考试 · 15:00–16:00", first.note)
        assertEquals("exam", first.source)
        val second = blocks[1]
        assertEquals(4, second.day)
        assertEquals(2, second.startPeriod)
        assertEquals(4, second.endPeriod)
        assertTrue(examScheduleCoursesForWeek(exams, emptyList()).isEmpty())
    }

    @Test
    fun weeksDisplayFallsBackToEveryWeek() {
        assertEquals("每周", weeksDisplay(""))
        assertEquals("每周", weeksDisplay("   "))
        assertEquals("1-16周(单)", weeksDisplay(" 1-16周(单) "))
        assertNotNull(weeksDisplay("1-8周"))
    }
}