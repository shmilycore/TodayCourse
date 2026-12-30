package com.todaycourse.app.ui

import com.todaycourse.app.core.Course
import com.todaycourse.app.core.Exam
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import java.util.Locale

object TimeSlots {
    val starts = listOf(
        "08:20", "09:05", "10:05", "10:50", "11:35", "14:30",
        "15:15", "16:15", "17:00", "19:30", "20:15", "21:00",
    )
    val ends = listOf(
        "09:00", "09:45", "10:45", "11:30", "12:15", "15:10",
        "15:55", "16:55", "17:40", "20:10", "20:55", "21:40",
    )

    fun minutesOf(hhmm: String): Int? {
        val parts = hhmm.split(':')
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return h * 60 + m
    }

    fun startMinutes(period: Int): Int = minutesOf(starts[period.coerceIn(1, 12) - 1]) ?: 0
    fun endMinutes(period: Int): Int = minutesOf(ends[period.coerceIn(1, 12) - 1]) ?: 0

    fun periodLabel(start: Int, end: Int): String =
        if (start == end) "$start 节" else "$start–$end 节"

    fun startTime(period: Int): String = starts[period.coerceIn(1, 12) - 1]
    fun endTime(period: Int): String = ends[period.coerceIn(1, 12) - 1]
}

object TimetableSections {
    // 上午到第 5 节（11:35–12:15）为止，第 6 节（14:30）起算下午：
    // 分隔行因此落在 12:15 下面，而不是把 11:35 那节划到下午。
    const val AfternoonStartPeriod = 6
    const val EveningStartPeriod = 10
}

val weekdayNames = listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")
val weekdayShortNames = listOf("一", "二", "三", "四", "五", "六", "日")

fun formatMonthDay(iso: String): String {
    val d = runCatching { LocalDate.parse(iso) }.getOrNull() ?: return iso
    return "${d.monthValue}月${d.dayOfMonth}日"
}

fun formatDateWithWeekday(iso: String): String {
    val d = runCatching { LocalDate.parse(iso) }.getOrNull() ?: return iso
    return "${d.monthValue}月${d.dayOfMonth}日 ${weekdayNames[d.dayOfWeek.value - 1]}"
}

fun formatWeekRange(startIso: String, endIso: String): String {
    val s = runCatching { LocalDate.parse(startIso) }.getOrNull() ?: return ""
    val e = runCatching { LocalDate.parse(endIso) }.getOrNull() ?: return ""
    return if (s.year == e.year) {
        "${s.monthValue}月${s.dayOfMonth}日 – ${e.monthValue}月${e.dayOfMonth}日"
    } else {
        "${s.year}年${s.monthValue}月${s.dayOfMonth}日 – ${e.year}年${e.monthValue}月${e.dayOfMonth}日"
    }
}

fun termDisplayName(academicYear: Int, autumn: Boolean): String =
    "$academicYear–${academicYear + 1} 学年 · ${if (autumn) "秋季" else "春季"}学期"

fun termShortFromStart(termStart: String): String {
    val d = runCatching { LocalDate.parse(termStart) }.getOrNull() ?: return "本学期"
    return when {
        d.monthValue >= 8 -> "${d.year} 秋"
        d.monthValue == 1 -> "${d.year - 1} 秋"
        else -> "${d.year} 春"
    }
}

fun formatSyncTimestamp(isoDateTime: String): String {
    if (isoDateTime.isBlank()) return "尚未同步"
    val dt = runCatching { LocalDateTime.parse(isoDateTime) }.getOrNull() ?: return isoDateTime
    return "${dt.monthValue}月${dt.dayOfMonth}日 ${String.format(Locale.ROOT, "%02d:%02d", dt.hour, dt.minute)}"
}

/** FNV-1a 32-bit hash → one of seven course colors. Stable for the same manual course. */
fun courseColorIndex(name: String, teacher: String, day: Int, startPeriod: Int): Int {
    var hash = 0x811C9DC5.toInt()
    val input = "$name|$teacher|$day|$startPeriod"
    for (byte in input.toByteArray(Charsets.UTF_8)) {
        hash = hash xor (byte.toInt() and 0xFF)
        hash *= 16777619
    }
    return (hash.toUInt() % 7u).toInt()
}

private val weeksAllowed = Regex("^[0-9\\s\\-–—~～,，、周()（）单双]+$")

fun isValidWeeksInput(text: String): Boolean {
    val value = text.trim()
    if (value.isEmpty()) return true
    if (!weeksAllowed.matches(value)) return false
    return value.any { it.isDigit() }
}

fun weeksDisplay(weeks: String): String = weeks.trim().ifEmpty { "每周" }

fun daysUntil(isoDate: String): Long? {
    val date = runCatching { LocalDate.parse(isoDate) }.getOrNull() ?: return null
    return ChronoUnit.DAYS.between(LocalDate.now(), date)
}

fun examCountdownLabel(dateIso: String, startTime: String): String {
    val date = runCatching { LocalDate.parse(dateIso) }.getOrNull() ?: return "时间待定"
    val now = LocalDateTime.now()
    val days = ChronoUnit.DAYS.between(now.toLocalDate(), date)
    return when {
        days < 0 -> "已结束"
        days == 0L -> {
            val startMin = TimeSlots.minutesOf(startTime)
            if (startMin != null && startMin >= now.hour * 60 + now.minute) "今天" else "今天 · 已开考"
        }
        days == 1L -> "明天"
        else -> "还有 $days 天"
    }
}

const val MaxScheduleWeek = 60

/** Zero-based pager page (0 = week 1) to the Monday ISO date of that week. */
fun mondayForWeekPage(page: Int, termStart: String): String {
    val base = runCatching { LocalDate.parse(termStart) }.getOrNull() ?: LocalDate.now()
    val monday = base.minusDays((base.dayOfWeek.value - 1).toLong())
    return monday.plusWeeks(page.coerceAtLeast(0).toLong()).toString()
}

/** Maps a Monday ISO date back to the zero-based week page, clamped to the available pages. */
fun weekPageForMonday(
    mondayIso: String,
    termStart: String,
    maxPages: Int = MaxScheduleWeek,
): Int {
    val safePages = maxPages.coerceAtLeast(1)
    val monday = runCatching { LocalDate.parse(mondayIso) }.getOrNull() ?: return 0
    val base = runCatching { LocalDate.parse(termStart) }.getOrNull() ?: return 0
    val baseMonday = base.minusDays((base.dayOfWeek.value - 1).toLong())
    val weekOffset = ChronoUnit.DAYS.between(baseMonday, monday) / 7
    return weekOffset.coerceIn(0L, (safePages - 1).toLong()).toInt()
}

/** 1-based week number that contains [todayIso] for the given week-1 Monday; 0 or less means before week 1. */
fun weekNumberFor(todayIso: String, termStart: String): Int {
    val today = runCatching { LocalDate.parse(todayIso) }.getOrNull() ?: return 0
    val base = runCatching { LocalDate.parse(termStart) }.getOrNull() ?: return 0
    // 教务给的第 1 周可能从周中开始（例如 9 月 3 日周四），开学前那几天不算任何一周。
    if (today < base) return 0
    val todayMonday = today.minusDays((today.dayOfWeek.value - 1).toLong())
    val baseMonday = base.minusDays((base.dayOfWeek.value - 1).toLong())
    return (ChronoUnit.DAYS.between(baseMonday, todayMonday) / 7).toInt() + 1
}

fun examTimeRange(exam: Exam): String {
    return when {
        exam.startTime.isNotBlank() && exam.endTime.isNotBlank() -> "${exam.startTime}–${exam.endTime}"
        exam.startTime.isNotBlank() -> exam.startTime
        exam.rawTime.isNotBlank() -> exam.rawTime
        else -> "时间待定"
    }
}

private fun examStartPeriod(minute: Int): Int {
    for (period in 1..12) {
        if (minute < TimeSlots.endMinutes(period)) return period
    }
    return 12
}

private fun examEndPeriod(minute: Int): Int {
    var result = 1
    for (period in 1..12) {
        if (minute > TimeSlots.startMinutes(period)) result = period else break
    }
    return result
}

/**
 * Turns dated exams into synthetic timetable blocks for the visible week. Exams without a
 * parseable start time are left on the exam page rather than guessed into a period.
 */
fun examScheduleCoursesForWeek(exams: List<Exam>, weekDates: List<String>): List<Course> {
    if (weekDates.isEmpty()) return emptyList()
    val result = ArrayList<Course>()
    for (exam in exams) {
        val dayIndex = weekDates.indexOf(exam.date)
        if (dayIndex < 0) continue
        val startMinute = TimeSlots.minutesOf(exam.startTime) ?: continue
        val startPeriod = examStartPeriod(startMinute)
        val endMinute = TimeSlots.minutesOf(exam.endTime)
        val endPeriod = if (endMinute != null && endMinute >= startMinute) {
            examEndPeriod(endMinute).coerceAtLeast(startPeriod)
        } else {
            startPeriod
        }
        result.add(
            Course(
                id = "exam:${exam.id}",
                name = exam.name.ifBlank { "考试" },
                teacher = "",
                room = exam.room,
                day = dayIndex + 1,
                startPeriod = startPeriod,
                endPeriod = endPeriod.coerceIn(startPeriod, 12),
                weeks = "考试",
                colorIndex = 0,
                note = "考试 · ${examTimeRange(exam)}",
                source = "exam",
            )
        )
    }
    return result
}

fun examDateTime(exam: Exam, end: Boolean): LocalDateTime? {
    val date = runCatching { LocalDate.parse(exam.date) }.getOrNull() ?: return null
    val time = if (end) exam.endTime else exam.startTime
    val minutes = TimeSlots.minutesOf(time) ?: return null
    return date.atTime(LocalTime.of(minutes / 60, minutes % 60))
}

fun isExamUpcoming(exam: Exam, now: LocalDateTime = LocalDateTime.now()): Boolean {
    if (exam.date.isBlank()) return true
    val end = examDateTime(exam, end = true) ?: examDateTime(exam, end = false)
    if (end != null) return !end.isBefore(now)
    val date = runCatching { LocalDate.parse(exam.date) }.getOrNull() ?: return true
    return !date.isBefore(now.toLocalDate())
}

fun courseTimeText(course: Course): String =
    "${TimeSlots.startTime(course.startPeriod)}–${TimeSlots.endTime(course.endPeriod)}"