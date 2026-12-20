package com.todaycourse.app.core

import org.json.JSONArray
import org.json.JSONObject

data class TimetableParse(val ok: Boolean, val courses: List<Course>, val message: String)
data class ExamParse(val ok: Boolean, val exams: List<Exam>, val message: String)
data class GradeParse(val ok: Boolean, val grades: List<Grade>, val message: String)

data class CasForm(
    val ok: Boolean,
    val action: String,
    val fields: Map<String, String>,
    val hasCaptcha: Boolean,
    val message: String,
)

data class LoginVerdict(val status: String, val message: String) {
    val isSuccess: Boolean get() = status == "success"
}

data class GradeBucket(val label: String, val count: Int)

data class GradeInsights(
    val ok: Boolean,
    val count: Int,
    val numericCount: Int,
    val weightedAverage: Double?,
    val simpleAverage: Double?,
    val averagePoint: Double?,
    val totalCredits: Double,
    val passedCredits: Double,
    val passedCount: Int,
    val failedCount: Int,
    val distribution: List<GradeBucket>,
)

data class ScheduleEvent(
    val course: Course,
    val date: String,
    val day: Int,
    val week: Int,
    val startTime: String,
    val endTime: String,
    val isToday: Boolean,
    val isTomorrow: Boolean,
    val minutesLeft: Int?,
    val minutesUntil: Int?,
    val progress: Float,
    val state: String,
)

data class ScheduleSnapshot(
    val ok: Boolean,
    val message: String,
    val currentWeek: Int,
    val viewedWeek: Int,
    val thisMonday: String,
    val viewedMonday: String,
    val weekDates: List<String>,
    val weekLabel: String,
    val isCurrentWeek: Boolean,
    val occurrences: List<Course>,
    val live: ScheduleEvent?,
    val next: ScheduleEvent?,
)

fun parseTimetablePayload(payload: String): TimetableParse {
    val obj = JSONObject(SafeNative.parseTimetable(payload))
    val list = obj.optJSONArray("courses") ?: JSONArray()
    val courses = ArrayList<Course>(list.length())
    for (i in 0 until list.length()) {
        list.optJSONObject(i)?.let { courses.add(Course.fromJson(it)) }
    }
    return TimetableParse(obj.optBoolean("ok"), courses, obj.optString("message"))
}

fun parseExamsPayload(payload: String): ExamParse {
    val obj = JSONObject(SafeNative.parseExams(payload))
    val list = obj.optJSONArray("exams") ?: JSONArray()
    val exams = ArrayList<Exam>(list.length())
    for (i in 0 until list.length()) {
        list.optJSONObject(i)?.let { exams.add(Exam.fromJson(it)) }
    }
    return ExamParse(obj.optBoolean("ok"), exams, obj.optString("message"))
}

fun parseGradesPayload(payload: String): GradeParse {
    val obj = JSONObject(SafeNative.parseGrades(payload))
    val list = obj.optJSONArray("grades") ?: JSONArray()
    val grades = ArrayList<Grade>(list.length())
    for (i in 0 until list.length()) {
        list.optJSONObject(i)?.let { grades.add(Grade.fromJson(it)) }
    }
    return GradeParse(obj.optBoolean("ok"), grades, obj.optString("message"))
}

fun parseCasFormHtml(html: String): CasForm {
    val obj = JSONObject(SafeNative.parseCasForm(html))
    val fields = LinkedHashMap<String, String>()
    obj.optJSONObject("fields")?.let { map ->
        val keys = map.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            fields[key] = map.optString(key)
        }
    }
    return CasForm(
        ok = obj.optBoolean("ok"),
        action = obj.optString("action"),
        fields = fields,
        hasCaptcha = obj.optBoolean("hasCaptcha"),
        message = obj.optString("message"),
    )
}

fun classifyLogin(html: String, finalUrl: String): LoginVerdict {
    val obj = JSONObject(SafeNative.classifyLoginResponse(html, finalUrl))
    return LoginVerdict(obj.optString("status"), obj.optString("message"))
}

fun gradeInsightsOf(grades: List<Grade>): GradeInsights {
    val array = JSONArray()
    grades.forEach { array.put(it.toJson()) }
    val obj = JSONObject(SafeNative.gradeInsights(array.toString()))
    val buckets = ArrayList<GradeBucket>()
    obj.optJSONArray("distribution")?.let { list ->
        for (i in 0 until list.length()) {
            val b = list.optJSONObject(i) ?: continue
            buckets.add(GradeBucket(b.optString("label"), b.optInt("count")))
        }
    }
    return GradeInsights(
        ok = obj.optBoolean("ok"),
        count = obj.optInt("count"),
        numericCount = obj.optInt("numericCount"),
        weightedAverage = obj.optNullableDouble("weightedAverage"),
        simpleAverage = obj.optNullableDouble("simpleAverage"),
        averagePoint = obj.optNullableDouble("averagePoint"),
        totalCredits = obj.optDouble("totalCredits", 0.0),
        passedCredits = obj.optDouble("passedCredits", 0.0),
        passedCount = obj.optInt("passedCount"),
        failedCount = obj.optInt("failedCount"),
        distribution = buckets,
    )
}

fun scheduleSnapshotOf(
    courses: List<Course>,
    termStart: String,
    todayIso: String,
    nowMinutes: Int,
    viewedMonday: String,
): ScheduleSnapshot {
    val array = JSONArray()
    courses.forEach { array.put(it.toJson()) }
    val obj = JSONObject(
        SafeNative.scheduleSnapshot(array.toString(), termStart, todayIso, nowMinutes, viewedMonday)
    )
    val dates = ArrayList<String>()
    obj.optJSONArray("weekDates")?.let { arr ->
        for (i in 0 until arr.length()) dates.add(arr.optString(i))
    }
    val occurrences = ArrayList<Course>()
    obj.optJSONArray("occurrences")?.let { arr ->
        for (i in 0 until arr.length()) {
            arr.optJSONObject(i)?.optJSONObject("course")?.let { occurrences.add(Course.fromJson(it)) }
        }
    }
    return ScheduleSnapshot(
        ok = obj.optBoolean("ok"),
        message = obj.optString("message"),
        currentWeek = obj.optInt("currentWeek", 1),
        viewedWeek = obj.optInt("viewedWeek", 1),
        thisMonday = obj.optString("thisMonday"),
        viewedMonday = obj.optString("viewedMonday"),
        weekDates = dates,
        weekLabel = obj.optString("weekLabel"),
        isCurrentWeek = obj.optBoolean("isCurrentWeek", true),
        occurrences = occurrences,
        live = obj.optJSONObject("live")?.toScheduleEvent(),
        next = obj.optJSONObject("next")?.toScheduleEvent(),
    )
}

private fun JSONObject.toScheduleEvent(): ScheduleEvent? {
    val courseObj = optJSONObject("course") ?: return null
    return ScheduleEvent(
        course = Course.fromJson(courseObj),
        date = optString("date"),
        day = optInt("day"),
        week = optInt("week"),
        startTime = optString("startTime"),
        endTime = optString("endTime"),
        isToday = optBoolean("isToday"),
        isTomorrow = optBoolean("isTomorrow"),
        minutesLeft = if (has("minutesLeft") && !isNull("minutesLeft")) optInt("minutesLeft") else null,
        minutesUntil = if (has("minutesUntil") && !isNull("minutesUntil")) optInt("minutesUntil") else null,
        progress = optDouble("progress", 0.0).toFloat(),
        state = optString("state"),
    )
}

fun JSONObject.optNullableDouble(key: String): Double? {
    if (!has(key) || isNull(key)) return null
    val value = optDouble(key, Double.NaN)
    return if (value.isFinite()) value else null
}

/**
 * Keeps JNI failures contained so the app can show a readable error instead of crashing.
 */
private object SafeNative {
    private fun call(block: () -> String): String = try {
        block()
    } catch (t: Throwable) {
        JSONObject().put("ok", false).put("message", "本地计算模块不可用：${t.javaClass.simpleName}").toString()
    }

    fun parseTimetable(payload: String) = call { NativeCore.parseTimetable(payload) }
    fun parseExams(payload: String) = call { NativeCore.parseExams(payload) }
    fun parseGrades(payload: String) = call { NativeCore.parseGrades(payload) }
    fun parseCasForm(html: String) = call { NativeCore.parseCasForm(html) }
    fun classifyLoginResponse(html: String, url: String) = call { NativeCore.classifyLoginResponse(html, url) }
    fun gradeInsights(json: String) = call { NativeCore.gradeInsights(json) }
    fun scheduleSnapshot(
        courses: String,
        termStart: String,
        todayIso: String,
        nowMinutes: Int,
        viewedMonday: String,
    ) = call { NativeCore.scheduleSnapshot(courses, termStart, todayIso, nowMinutes, viewedMonday) }
    fun defaultTermStart(todayIso: String) = try {
        NativeCore.defaultTermStart(todayIso)
    } catch (t: Throwable) {
        ""
    }
}

fun defaultTermStart(todayIso: String): String = SafeNative.defaultTermStart(todayIso)