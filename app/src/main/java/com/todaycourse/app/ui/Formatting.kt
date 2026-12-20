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

/** FNV-1a 32-bit hash → one of six course colors. Stable for the same manual course. */
fun courseColorIndex(name: String, teacher: String, day: Int, startPeriod: Int): Int {
    var hash = 0x811C9DC5.toInt()
    val input = "$name|$teacher|$day|$startPeriod"
    for (byte in input.toByteArray(Charsets.UTF_8)) {
        hash = hash xor (byte.toInt() and 0xFF)
        hash *= 16777619
    }
    return (hash.toUInt() % 6u).toInt()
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