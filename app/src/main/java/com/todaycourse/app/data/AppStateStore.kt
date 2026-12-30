package com.todaycourse.app.data

import com.todaycourse.app.core.Course
import com.todaycourse.app.core.Exam
import com.todaycourse.app.core.Grade
import com.todaycourse.app.core.defaultTermStart
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.YearMonth

object ScheduleThemeCatalog {
    const val DefaultId = "cobalt"
    const val CatalogVersion = 1
    val Ids = setOf("new_year_2027", "cobalt", "mist", "sea", "bamboo", "oat", "sakura", "mint", "sky", "forest")

    fun normalize(id: String): String = id.takeIf { it in Ids } ?: DefaultId

    /** Moves a state saved before 1.0.2.9 from the old default sky to the new default cobalt. */
    fun migrate(id: String, savedCatalogVersion: Int): String =
        if (savedCatalogVersion < CatalogVersion && id == "sky") DefaultId else normalize(id)
}

object EffectModeKeys {
    const val Default = "default"
    const val Liquid = "liquid"

    fun normalize(key: String?): String = if (key == Liquid) Liquid else Default
}

/** 桌面应用图标：default 是原来的蓝色课表图标，new_year 是可选的红底羊角章「新岁」图标。 */
object AppIconKeys {
    const val Default = "default"
    const val NewYear = "new_year"

    fun normalize(key: String?): String = if (key == NewYear) NewYear else Default
}

data class AppState(
    val courses: List<Course> = emptyList(),
    val exams: List<Exam> = emptyList(),
    val grades: List<Grade> = emptyList(),
    val termStart: String = "",
    val termStartSource: String = "local",
    val jwcClockYear: Int = 0,
    val jwcClockAutumn: Boolean = true,
    val jwcClockWeek: Int = 0,
    val jwcTermStart: String = "",
    val jwcFirstWeekEnd: String = "",
    val termYear: Int = 0,
    val termAutumn: Boolean = true,
    val themeMode: String = "system",
    val scheduleTheme: String = ScheduleThemeCatalog.DefaultId,
    val rememberCredentials: Boolean = true,
    val showCourseDetails: Boolean = false,
    val showCourseBar: Boolean = false,
    val showCourseBorder: Boolean = false,
    val courseDetailPromptSeen: Boolean = false,
    val showExamsInSchedule: Boolean = false,
    val examSchedulePromptSeen: Boolean = false,
    val hapticFeedbackEnabled: Boolean = false,
    val autoSyncEnabled: Boolean = true,
    val autoLoginEnabled: Boolean = true,
    val autoUpdateCheckEnabled: Boolean = true,
    val lastUpdateCheckAt: String = "",
    val lastSyncAt: String = "",
    val lastSyncMessage: String = "",
    val lastSyncStatus: String = "",
    val chaoxingGradesUpdatedAt: String = "",
    val effectMode: String = EffectModeKeys.Default,
    val appIcon: String = AppIconKeys.Default,
)

/** Academic year + term used by the JWC APIs (xnm = autumn year, xqm = 3 autumn / 12 spring). */
fun autoTermFor(date: LocalDate): Pair<Int, Boolean> {
    val y = date.year
    return when (date.monthValue) {
        1 -> (y - 1) to true
        in 2..7 -> (y - 1) to false
        else -> y to true
    }
}

fun jwcTermCode(academicYear: Int, autumn: Boolean): Pair<String, String> =
    academicYear.toString() to if (autumn) "3" else "12"

object AppStateCodec {
    fun encode(state: AppState): String {
        val root = JSONObject()
        root.put("schemaVersion", 1)
        root.put("courses", JSONArray().apply { state.courses.forEach { put(it.toJson()) } })
        root.put("exams", JSONArray().apply { state.exams.forEach { put(it.toJson()) } })
        root.put("grades", JSONArray().apply { state.grades.forEach { put(it.toJson()) } })
        root.put("termStart", state.termStart)
        root.put("termStartSource", state.termStartSource)
        root.put("jwcClockYear", state.jwcClockYear)
        root.put("jwcClockAutumn", state.jwcClockAutumn)
        root.put("jwcClockWeek", state.jwcClockWeek)
        root.put("jwcTermStart", state.jwcTermStart)
        root.put("jwcFirstWeekEnd", state.jwcFirstWeekEnd)
        root.put("termYear", state.termYear)
        root.put("termAutumn", state.termAutumn)
        root.put("themeMode", state.themeMode)
        root.put("themeCatalogVersion", ScheduleThemeCatalog.CatalogVersion)
        root.put("scheduleTheme", ScheduleThemeCatalog.normalize(state.scheduleTheme))
        root.put("effectMode", EffectModeKeys.normalize(state.effectMode))
        root.put("appIcon", AppIconKeys.normalize(state.appIcon))
        root.put("rememberCredentials", state.rememberCredentials)
        root.put("showCourseDetails", state.showCourseDetails)
        root.put("showCourseBar", state.showCourseBar)
        root.put("showCourseBorder", state.showCourseBorder)
        root.put("courseDetailPromptSeen", state.courseDetailPromptSeen)
        root.put("showExamsInSchedule", state.showExamsInSchedule)
        root.put("examSchedulePromptSeen", state.examSchedulePromptSeen)
        root.put("hapticFeedbackEnabled", state.hapticFeedbackEnabled)
        root.put("autoSyncEnabled", state.autoSyncEnabled)
        root.put("autoLoginEnabled", state.autoLoginEnabled)
        root.put("autoUpdateCheckEnabled", state.autoUpdateCheckEnabled)
        root.put("lastUpdateCheckAt", state.lastUpdateCheckAt)
        root.put("lastSyncAt", state.lastSyncAt)
        root.put("lastSyncMessage", state.lastSyncMessage)
        root.put("lastSyncStatus", state.lastSyncStatus)
        root.put("chaoxingGradesUpdatedAt", state.chaoxingGradesUpdatedAt)
        return root.toString()
    }

    fun decode(text: String): AppState {
        val root = JSONObject(text)
        val savedCatalogVersion = root.optInt("themeCatalogVersion", 0)
        return AppState(
            courses = root.optJSONArray("courses").toCourses(),
            exams = root.optJSONArray("exams").toExams(),
            grades = root.optJSONArray("grades").toGrades(),
            termStart = root.optString("termStart"),
            termStartSource = root.optString("termStartSource", "local"),
            jwcClockYear = root.optInt("jwcClockYear", 0),
            jwcClockAutumn = root.optBoolean("jwcClockAutumn", true),
            jwcClockWeek = root.optInt("jwcClockWeek", 0),
            jwcTermStart = root.optString("jwcTermStart"),
            jwcFirstWeekEnd = root.optString("jwcFirstWeekEnd"),
            termYear = root.optInt("termYear", 0),
            termAutumn = root.optBoolean("termAutumn", true),
            themeMode = root.optString("themeMode", "system").let {
                if (it == "light" || it == "dark") it else "system"
            },
            scheduleTheme = ScheduleThemeCatalog.migrate(root.optString("scheduleTheme"), savedCatalogVersion),
            effectMode = EffectModeKeys.normalize(root.optString("effectMode", EffectModeKeys.Default)),
            appIcon = AppIconKeys.normalize(root.optString("appIcon", AppIconKeys.Default)),
            rememberCredentials = root.optBoolean("rememberCredentials", true),
            showCourseDetails = root.optBoolean("showCourseDetails", false),
            showCourseBar = root.optBoolean("showCourseBar", false),
            showCourseBorder = root.optBoolean("showCourseBorder", false),
            courseDetailPromptSeen = root.optBoolean("courseDetailPromptSeen", false),
            showExamsInSchedule = root.optBoolean("showExamsInSchedule", false),
            examSchedulePromptSeen = root.optBoolean("examSchedulePromptSeen", false),
            hapticFeedbackEnabled = root.optBoolean("hapticFeedbackEnabled", false),
            autoSyncEnabled = root.optBoolean("autoSyncEnabled", true),
            autoLoginEnabled = root.optBoolean("autoLoginEnabled", true),
            autoUpdateCheckEnabled = root.optBoolean("autoUpdateCheckEnabled", true),
            lastUpdateCheckAt = root.optString("lastUpdateCheckAt"),
            lastSyncAt = root.optString("lastSyncAt"),
            lastSyncMessage = root.optString("lastSyncMessage"),
            lastSyncStatus = root.optString("lastSyncStatus"),
            chaoxingGradesUpdatedAt = root.optString("chaoxingGradesUpdatedAt"),
        )
    }

    private fun JSONArray?.toCourses(): List<Course> {
        val out = ArrayList<Course>()
        if (this == null) return out
        for (i in 0 until length()) optJSONObject(i)?.let { out.add(Course.fromJson(it)) }
        return out
    }

    private fun JSONArray?.toExams(): List<Exam> {
        val out = ArrayList<Exam>()
        if (this == null) return out
        for (i in 0 until length()) optJSONObject(i)?.let { out.add(Exam.fromJson(it)) }
        return out
    }

    private fun JSONArray?.toGrades(): List<Grade> {
        val out = ArrayList<Grade>()
        if (this == null) return out
        for (i in 0 until length()) optJSONObject(i)?.let { out.add(Grade.fromJson(it)) }
        return out
    }
}

/**
 * Single local state file under the app's private files directory.
 * No cloud sync, no backup, no external storage permission.
 */
class AppStateStore(
    private val file: File,
    private val defaultTerm: (String) -> String = { defaultTermStart(it) },
) {
    fun load(today: LocalDate = LocalDate.now()): AppState {
        val loaded = if (file.exists()) {
            runCatching { AppStateCodec.decode(file.readText()) }.getOrElse {
                // Keep an unreadable file aside instead of silently destroying it.
                runCatching { file.copyTo(File(file.parentFile, "todaycourse-state.unreadable.json"), overwrite = true) }
                null
            }
        } else {
            null
        }
        var state = loaded ?: AppState()
        val todayIso = today.toString()
        if (!isIsoDate(state.termStart)) {
            state = state.copy(termStart = defaultTerm(todayIso).ifBlank { fallbackTermStart(today) })
        }
        if (state.termYear <= 2000 || state.termYear > 2100) {
            val (year, autumn) = autoTermFor(today)
            state = state.copy(termYear = year, termAutumn = autumn)
        }
        return state
    }

    /** Removes the state file, its atomic-write temp file, and any unreadable backup copy. */
    fun wipe() {
        runCatching { file.delete() }
        runCatching { File(file.parentFile, "${file.name}.tmp").delete() }
        runCatching { File(file.parentFile, "todaycourse-state.unreadable.json").delete() }
    }

    fun save(state: AppState) {
        file.parentFile?.mkdirs()
        val tmp = File(file.parentFile, "${file.name}.tmp")
        FileOutputStream(tmp).use { out ->
            out.write(AppStateCodec.encode(state).toByteArray(Charsets.UTF_8))
            out.flush()
            out.fd.sync()
        }
        if (!tmp.renameTo(file)) {
            file.delete()
            if (!tmp.renameTo(file)) {
                file.writeText(AppStateCodec.encode(state))
                tmp.delete()
            }
        }
    }

    companion object {
        fun isIsoDate(text: String): Boolean = runCatching {
            LocalDate.parse(text)
            text.length == 10
        }.getOrDefault(false)

        fun fallbackTermStart(today: LocalDate): String {
            val year = if (today.monthValue == 1) today.year - 1 else today.year
            return if (today.monthValue in 2..7) {
                // Spring term: first Monday on/after March 1.
                val mar1 = LocalDate.of(year, 3, 1)
                mar1.plusDays(((8 - mar1.dayOfWeek.value) % 7).toLong()).toString()
            } else {
                // Autumn term (including January): the Monday of the week containing September 1.
                val sep1 = LocalDate.of(year, 9, 1)
                sep1.minusDays((sep1.dayOfWeek.value - 1).toLong()).toString()
            }
        }
    }
}

fun addMonthsIso(termStart: String, months: Long): String? {
    return runCatching {
        YearMonth.from(LocalDate.parse(termStart)).plusMonths(months).atDay(1).toString()
    }.getOrNull()
}