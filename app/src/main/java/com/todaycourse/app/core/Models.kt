package com.todaycourse.app.core

import org.json.JSONArray
import org.json.JSONObject

data class Course(
    val id: String,
    val name: String,
    val teacher: String,
    val room: String,
    val day: Int,
    val startPeriod: Int,
    val endPeriod: Int,
    val weeks: String,
    val colorIndex: Int,
    val note: String = "",
    val source: String = "manual",
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("name", name)
        .put("teacher", teacher)
        .put("room", room)
        .put("day", day)
        .put("startPeriod", startPeriod)
        .put("endPeriod", endPeriod)
        .put("weeks", weeks)
        .put("colorIndex", colorIndex)
        .put("note", note)
        .put("source", source)

    companion object {
        fun fromJson(obj: JSONObject): Course = Course(
            id = obj.optString("id"),
            name = obj.optString("name"),
            teacher = obj.optString("teacher"),
            room = obj.optString("room"),
            day = obj.optInt("day"),
            startPeriod = obj.optInt("startPeriod"),
            endPeriod = obj.optInt("endPeriod"),
            weeks = obj.optString("weeks"),
            colorIndex = obj.optInt("colorIndex").coerceIn(0, 5),
            note = obj.optString("note"),
            source = obj.optString("source").ifBlank { "manual" },
        )
    }
}

data class Exam(
    val id: String,
    val name: String,
    val date: String,
    val startTime: String,
    val endTime: String,
    val rawTime: String,
    val room: String,
    val seat: String,
    val kind: String,
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("name", name)
        .put("date", date)
        .put("startTime", startTime)
        .put("endTime", endTime)
        .put("rawTime", rawTime)
        .put("room", room)
        .put("seat", seat)
        .put("kind", kind)

    companion object {
        fun fromJson(obj: JSONObject): Exam = Exam(
            id = obj.optString("id"),
            name = obj.optString("name"),
            date = obj.optString("date"),
            startTime = obj.optString("startTime"),
            endTime = obj.optString("endTime"),
            rawTime = obj.optString("rawTime"),
            room = obj.optString("room"),
            seat = obj.optString("seat"),
            kind = obj.optString("kind"),
        )
    }
}

data class Grade(
    val id: String,
    val name: String,
    val score: String,
    val credit: String,
    val point: String,
    val kind: String,
    val term: String,
    val source: String = "jwc",
    val detail: String = "",
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("name", name)
        .put("score", score)
        .put("credit", credit)
        .put("point", point)
        .put("kind", kind)
        .put("term", term)
        .put("source", source)
        .put("detail", detail)

    companion object {
        fun fromJson(obj: JSONObject): Grade = Grade(
            id = obj.optString("id"),
            name = obj.optString("name"),
            score = obj.optString("score"),
            credit = obj.optString("credit"),
            point = obj.optString("point"),
            kind = obj.optString("kind"),
            term = obj.optString("term"),
            source = obj.optString("source").ifBlank { "jwc" },
            detail = obj.optString("detail"),
        )
    }
}

fun JSONArray.toCourseList(): List<Course> {
    val out = ArrayList<Course>(length())
    for (i in 0 until length()) optJSONObject(i)?.let { out.add(Course.fromJson(it)) }
    return out
}

fun JSONArray.toExamList(): List<Exam> {
    val out = ArrayList<Exam>(length())
    for (i in 0 until length()) optJSONObject(i)?.let { out.add(Exam.fromJson(it)) }
    return out
}

fun JSONArray.toGradeList(): List<Grade> {
    val out = ArrayList<Grade>(length())
    for (i in 0 until length()) optJSONObject(i)?.let { out.add(Grade.fromJson(it)) }
    return out
}