package com.todaycourse.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JwcWeekTableTest {
    private val page = """
        <select name="zs" id="zs" class="form-control chosen-select">
            <option value="1">1(2026-09-03至2026-09-06)</option>
            <option value="2">2(2026-09-07至2026-09-13)</option>
            <option value="17" selected="selected">17(2026-12-21至2026-12-27)</option>
            <option value="26">26(2027-02-22至2027-02-28)</option>
        </select>
        <select name="xnm" id="xnm">
            <option value="2026" selected="selected">2026-2027</option>
        </select>
    """.trimIndent()

    @Test
    fun readsWeekRangesFromWeekSelector() {
        val weeks = parseJwcWeekTable(page)
        assertEquals(4, weeks.size)
        assertEquals(JwcWeek(1, "2026-09-03", "2026-09-06"), weeks.first())
        assertEquals(JwcWeek(17, "2026-12-21", "2026-12-27"), weeks[2])
        assertEquals("2027-02-22", weeks.last().start)
    }

    @Test
    fun ignoresAcademicYearOptionsAndBadRanges() {
        val html = """
            <option value="2026" selected="selected">2026-2027</option>
            <option value="3">3(2026-09-20至2026-09-14)</option>
            <option value="4">4(2026-09-21 至 2026-09-27)</option>
        """.trimIndent()
        val weeks = parseJwcWeekTable(html)
        assertEquals(listOf(4), weeks.map { it.week })
        assertEquals("2026-09-21", weeks.single().start)
    }

    @Test
    fun emptyPageGivesNoWeeks() {
        assertTrue(parseJwcWeekTable("<html><body>登录</body></html>").isEmpty())
    }

    @Test
    fun clockExposesFirstWeekBounds() {
        val clock = JwcTermClock(2026, true, 17, parseJwcWeekTable(page))
        assertEquals("2026-09-03", clock.firstWeekStart)
        assertEquals("2026-09-06", clock.firstWeekEnd)
    }
}