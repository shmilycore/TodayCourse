package com.todaycourse.app.core

/**
 * JNI facade for the Rust core crate (`rust-core`).
 *
 * Every method is a pure function: Kotlin keeps ownership of Android storage and networking,
 * while Rust owns week/period math, schedules, grade statistics and payload parsing.
 */
object NativeCore {
    init {
        System.loadLibrary("todaycourse_core")
    }

    external fun parseTimetable(payload: String): String
    external fun parseExams(payload: String): String
    external fun parseGrades(payload: String): String
    external fun parseCasForm(html: String): String
    external fun classifyLoginResponse(html: String, finalUrl: String): String
    external fun gradeInsights(gradesJson: String): String
    external fun scheduleSnapshot(
        coursesJson: String,
        termStart: String,
        todayIso: String,
        nowMinutes: Int,
        viewedMonday: String,
    ): String

    external fun defaultTermStart(todayIso: String): String
}