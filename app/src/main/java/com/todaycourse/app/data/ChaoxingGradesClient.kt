package com.todaycourse.app.data

import com.todaycourse.app.core.Grade
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

data class ChaoxingGradeSyncResult(
    val ok: Boolean,
    val grades: List<Grade>,
    val message: String,
    val sessionExpired: Boolean = false,
)

/**
 * Reads the student's current Chaoxing study scores straight from chaoxing.com using the
 * WebView session cookie. Everything happens on the phone: no TodayCourse server is involved.
 */
class ChaoxingGradesClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(22, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private data class HttpResult(
        val code: Int,
        val finalUrl: String,
        val body: String,
    )

    private data class CourseRef(
        val courseId: String,
        val classId: String,
        val cpi: String,
        val name: String,
        val className: String,
    )

    private data class ScoreHit(val score: String, val note: String = "")

    fun fetchGrades(cookie: String): ChaoxingGradeSyncResult {
        if (cookie.isBlank()) {
            return ChaoxingGradeSyncResult(false, emptyList(), "还没有登录学习通", sessionExpired = true)
        }
        val courseResponse = get(
            "https://mooc1-api.chaoxing.com/mycourse/backclazzdata?view=json&rss=1&mcode=",
            cookie,
            referer = "https://mooc1.chaoxing.com/",
        ) ?: return ChaoxingGradeSyncResult(false, emptyList(), "无法连接学习通，请检查网络后重试")
        if (isLoginRedirect(courseResponse)) {
            return ChaoxingGradeSyncResult(false, emptyList(), "学习通登录已失效，请重新登录", sessionExpired = true)
        }
        if (courseResponse.code !in 200..299) {
            return ChaoxingGradeSyncResult(false, emptyList(), "读取学习通课程失败，请稍后重试")
        }
        val courses = parseCourses(courseResponse.body)
        if (courses.isEmpty()) {
            val loginHint = courseResponse.body.contains("passport2.chaoxing.com") ||
                courseResponse.body.contains("用户登录")
            return if (loginHint) {
                ChaoxingGradeSyncResult(false, emptyList(), "学习通登录已失效，请重新登录", sessionExpired = true)
            } else {
                ChaoxingGradeSyncResult(false, emptyList(), "没有找到学习通课程，请确认账号已加入课程")
            }
        }

        val pool = Executors.newFixedThreadPool(4)
        var sessionExpired = false
        val grades = ArrayList<Grade>()
        val misses = ArrayList<String>()
        try {
            val tasks = courses.take(MaxCourses).map { course ->
                Callable {
                    val (hit, expired) = fetchCourseScore(course, cookie)
                    Triple(course, hit, expired)
                }
            }
            val futures = pool.invokeAll(tasks)
            for (future in futures) {
                val result = runCatching { future.get() }.getOrNull() ?: continue
                val course = result.first
                val hit = result.second
                if (result.third) sessionExpired = true
                if (hit == null) {
                    misses.add(course.name)
                } else {
                    grades.add(
                        Grade(
                            id = "cx-${course.courseId}-${course.classId}",
                            name = course.name,
                            score = hit.score,
                            credit = "",
                            point = "",
                            kind = "学习通",
                            term = "",
                            source = "chaoxing",
                            detail = hit.note.ifBlank {
                                course.className.takeIf { it.isNotBlank() && it != course.name }.orEmpty()
                            },
                        )
                    )
                }
            }
        } finally {
            pool.shutdownNow()
        }

        if (grades.isEmpty()) {
            return if (sessionExpired) {
                ChaoxingGradeSyncResult(false, emptyList(), "学习通登录已失效，请重新登录", sessionExpired = true)
            } else {
                ChaoxingGradeSyncResult(
                    false,
                    emptyList(),
                    "没有读取到学习通已公布的成绩（${courses.size} 门课程暂未开放成绩查看）",
                )
            }
        }
        grades.sortBy { it.name }
        val suffix = if (misses.isNotEmpty()) "，另有 ${misses.size} 门暂未公布" else ""
        return ChaoxingGradeSyncResult(
            ok = true,
            grades = grades,
            message = "已读取 ${grades.size} 门学习通课程成绩$suffix",
        )
    }

    private fun parseCourses(body: String): List<CourseRef> {
        val root = runCatching { JSONObject(body) }.getOrNull() ?: return emptyList()
        val channels = root.optJSONArray("channelList") ?: return emptyList()
        val out = LinkedHashMap<String, CourseRef>()
        for (i in 0 until channels.length()) {
            val channel = channels.optJSONObject(i) ?: continue
            val cataName = channel.optString("cataName")
            if (cataName.isNotBlank() && cataName != "课程") continue
            val content = channel.optJSONObject("content") ?: continue
            val roleType = content.optString("roletype")
            if (roleType.isNotBlank() && roleType != "3" && roleType != "0") continue
            val state = content.optString("state", "0")
            if (state.isNotBlank() && state != "0") continue
            if (content.optString("isdelete", "0") == "1") continue
            val classId = content.optString("id").ifBlank { content.optString("clazzid") }.ifBlank { content.optString("classId") }
            if (classId.isBlank()) continue
            val cpi = channel.optString("cpi").ifBlank { content.optString("cpi") }
            val className = content.optString("name").trim()
            val courseArray = content.optJSONObject("course")?.optJSONArray("data") ?: continue
            for (j in 0 until courseArray.length()) {
                val item = courseArray.optJSONObject(j) ?: continue
                if (item.optString("isstart", "1") == "0" && item.optString("state", "0") == "1") continue
                val courseId = item.optString("id").ifBlank { item.optString("courseId") }
                if (courseId.isBlank()) continue
                val key = "$courseId:$classId"
                if (out.containsKey(key)) continue
                val name = cleanText(item.optString("name")).ifBlank { cleanText(className) }.ifBlank { "未命名课程" }
                out[key] = CourseRef(courseId, classId, cpi, name, cleanText(className))
            }
        }
        // Also support a direct "courseList" style response used by a few school nodes.
        val direct = root.optJSONArray("courseList")
        if (out.isEmpty() && direct != null) {
            for (i in 0 until direct.length()) {
                val item = direct.optJSONObject(i) ?: continue
                val courseId = item.optString("courseId").ifBlank { item.optString("courseid") }.ifBlank { item.optString("id") }
                val classId = item.optString("classId").ifBlank { item.optString("clazzid") }.ifBlank { item.optString("clazzId") }
                if (courseId.isBlank() || classId.isBlank()) continue
                val name = cleanText(item.optString("courseName").ifBlank { item.optString("name") }).ifBlank { "未命名课程" }
                out["$courseId:$classId"] = CourseRef(courseId, classId, item.optString("cpi"), name, "")
            }
        }
        return out.values.toList()
    }

    /** Returns (score hit, login redirected). */
    private fun fetchCourseScore(course: CourseRef, cookie: String): Pair<ScoreHit?, Boolean> {
        val referer = "https://mooc1.chaoxing.com/visit/stucoursemiddle?courseid=${course.courseId}&clazzid=${course.classId}&cpi=${course.cpi}&ismooc2=1&v=2"
        val escapedCourse = encode(course.courseId)
        val escapedClass = encode(course.classId)
        val endpoints = listOf(
            "https://mooc1-api.chaoxing.com/phone/moocAnalysis/analysisScore_new?courseId=$escapedCourse&classId=$escapedClass",
            "https://mooc1-api.chaoxing.com/phone/moocAnalysis/statistics-std?courseId=$escapedCourse&classId=$escapedClass",
            "https://mooc1-api.chaoxing.com/phone/moocAnalysis/stu/study-record-v3?courseId=$escapedCourse&classId=$escapedClass",
        )
        for (url in endpoints) {
            val response = get(url, cookie, referer) ?: continue
            if (isLoginRedirect(response)) return null to true
            if (response.code !in 200..299) continue
            if (looksLikeLoginPage(response.body)) return null to true
            val hit = parseScorePayload(response.body)
            if (hit != null) return hit to false
        }

        // Last resort: follow the "统计" tab on the course home page and read its rendered text.
        val middle = get(referer, cookie, "https://mooc1.chaoxing.com/") ?: return null to false
        if (isLoginRedirect(middle)) return null to true
        if (middle.code !in 200..299) return null to false
        val statUrl = extractStatisticsUrl(middle.body, middle.finalUrl)
        if (statUrl != null) {
            val stat = get(statUrl, cookie, middle.finalUrl) ?: return null to false
            if (isLoginRedirect(stat)) return null to true
            val hit = parseScorePayload(stat.body)
            if (hit != null) return hit to false
        }
        return null to false
    }

    private fun parseScorePayload(body: String): ScoreHit? {
        val trimmed = body.trim()
        if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
            val json = runCatching { JSONObject(trimmed) }.getOrNull()
            if (json != null) {
                findScoreInJson(json)?.let { return ScoreHit(it) }
            }
            val array = runCatching { JSONArray(trimmed) }.getOrNull()
            if (array != null) {
                findScoreInJson(array)?.let { return ScoreHit(it) }
            }
            // Some endpoints return JSON wrapped inside a string field ("data" / "html").
            recursiveStringScore(json)?.let { return it }
        }
        parseScoreFromHtml(body)?.let { return it }
        // A JSONP or JS snippet can still be parsed with the generic patterns below.
        return parseScoreFromScript(body)
    }

    private fun recursiveStringScore(value: Any?, depth: Int = 0): ScoreHit? {
        if (depth > 5 || value == null) return null
        when (value) {
            is JSONObject -> {
                val keys = value.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val child = value.opt(key)
                    if (child is String && child.length > 20) {
                        val parsed = parseScorePayload(child)
                        if (parsed != null) return parsed
                    } else {
                        recursiveStringScore(child, depth + 1)?.let { return it }
                    }
                }
            }
            is JSONArray -> {
                for (i in 0 until value.length()) {
                    recursiveStringScore(value.opt(i), depth + 1)?.let { return it }
                }
            }
        }
        return null
    }

    private fun findScoreInJson(root: Any?, depth: Int = 0): String? {
        if (depth > 7) return null
        var best: Pair<Int, String>? = null

        fun consider(key: String, value: Any?) {
            val lower = key.lowercase(Locale.ROOT)
            val exactScoreKey = lower in setOf(
                "totalscore", "total_score", "finalscore", "final_score", "currentscore", "current_score",
                "zonghescore", "zonghe_score", "zonghefenshu", "score", "grade", "myscore", "my_score",
                "stuscore", "studentscore", "student_score", "综合成绩", "总评成绩", "总评", "当前分数",
                "当前成绩", "总成绩", "总得分", "综合得分", "最终成绩", "成绩", "分数",
            )
            val isScoreKey = exactScoreKey ||
                lower.contains("total") && (lower.contains("score") || lower.contains("fraction")) ||
                lower.contains("zonghe") && (lower.contains("score") || lower.contains("fenshu")) ||
                lower.contains("score") || key.contains("成绩") || key.contains("分数")
            if (!isScoreKey) return
            val blocked = listOf(
                "weight", "ratio", "rate", "percent", "proportion", "count", "id", "time", "status",
                "type", "chapter", "homework", "quiz", "exam", "test", "task", "mission", "video",
                "discuss", "item", "detail", "章节", "作业", "考试", "任务", "讨论", "明细",
            )
            if (blocked.any { lower.contains(it) }) return
            val raw = value?.toString()?.trim() ?: return
            val number = raw.toDoubleOrNull()
                ?: Regex("-?[0-9]+(?:\\.[0-9]+)?").find(raw)?.value?.toDoubleOrNull()
                ?: return
            if (!number.isFinite() || number < 0.0 || number > 100.0) return
            val priority = when {
                lower == "totalscore" || lower == "total_score" || lower == "综合成绩" ||
                    lower == "总成绩" || lower == "总评成绩" || lower == "总评" -> 100
                lower == "currentscore" || lower == "current_score" || lower == "当前分数" ||
                    lower == "当前成绩" -> 95
                lower == "finalscore" || lower == "final_score" || lower == "最终成绩" -> 90
                lower == "zonghescore" || lower == "zonghe_score" || lower == "zonghefenshu" ||
                    lower == "综合得分" || lower == "总得分" -> 88
                lower == "score" || lower == "grade" || lower == "成绩" || lower == "分数" -> 70
                lower == "myscore" || lower == "my_score" || lower == "studentscore" ||
                    lower == "student_score" || lower == "stuscore" -> 65
                lower.contains("total") || lower.contains("zonghe") -> 80
                lower.contains("score") || key.contains("成绩") || key.contains("分数") -> 50
                else -> 40
            }
            if (best == null || priority > best!!.first) {
                best = priority to formatScore(number)
            }
        }

        fun visit(node: Any?, currentKey: String, currentDepth: Int) {
            if (node == null || currentDepth > 7) return
            when (node) {
                is JSONObject -> {
                    val keys = node.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        val child = node.opt(key)
                        if (child is Number || child is String) consider(key, child)
                        if (child is JSONObject || child is JSONArray) visit(child, key, currentDepth + 1)
                    }
                }
                is JSONArray -> {
                    for (i in 0 until node.length()) {
                        visit(node.opt(i), currentKey, currentDepth + 1)
                    }
                }
            }
        }
        visit(root, "", depth)
        return best?.second
    }

    private fun parseScoreFromHtml(html: String): ScoreHit? {
        val text = htmlToText(html)
        // Prefer explicit score labels in visible text.
        val labels = listOf("综合成绩", "当前分数", "当前成绩", "总成绩", "课程成绩", "最终成绩", "我的成绩", "成绩")
        val numberPattern = "([0-9]{1,3}(?:\\.[0-9]{1,2})?)"
        for (label in labels) {
            val regex = Regex(Regex.escape(label) + "\\s*[:：]?\\s*" + numberPattern + "(?:\\s*分)?(?![0-9.])")
            val match = regex.find(text) ?: continue
            val value = match.groupValues[1].toDoubleOrNull() ?: continue
            if (value in 0.0..100.0) return ScoreHit(formatScore(value))
        }
        // Also inspect class names that commonly hold the total score.
        val classRegex = Regex(
            "(?:class|id)=[\"'][^\"']*(?:totalScore|total-score|total_score|finalScore|final-score|currentScore|current-score|zonghe|score-num|scoreNum)[^\"']*[\"'][^>]*>\\s*" +
                numberPattern,
            RegexOption.IGNORE_CASE,
        )
        classRegex.find(html)?.let { match ->
            val value = match.groupValues[1].toDoubleOrNull()
            if (value != null && value in 0.0..100.0) return ScoreHit(formatScore(value))
        }
        return parseScoreFromScript(html)
    }

    private fun parseScoreFromScript(html: String): ScoreHit? {
        val patterns = listOf(
            "\"(?:totalScore|finalScore|currentScore|zongheScore|zongHeScore|stuScore)\"\\s*:\\s*\"?([0-9]{1,3}(?:\\.[0-9]{1,2})?)",
            "'(?:totalScore|finalScore|currentScore|zongheScore|zongHeScore|stuScore)'\\s*:\\s*'?([0-9]{1,3}(?:\\.[0-9]{1,2})?)",
            "(?:totalScore|finalScore|currentScore|zongheScore)\\s*[:=]\\s*\"?([0-9]{1,3}(?:\\.[0-9]{1,2})?)",
        )
        for (pattern in patterns) {
            val match = Regex(pattern, RegexOption.IGNORE_CASE).find(html) ?: continue
            val value = match.groupValues[1].toDoubleOrNull() ?: continue
            if (value in 0.0..100.0) return ScoreHit(formatScore(value))
        }
        return null
    }

    private fun extractStatisticsUrl(html: String, baseUrl: String): String? {
        val anchor = Regex("<a\\b[^>]*href=[\"']([^\"']+)[\"'][^>]*>(.*?)</a>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        for (match in anchor.findAll(html)) {
            val href = match.groupValues[1].replace("&amp;", "&").trim()
            val label = htmlToText(match.groupValues[2])
            if (!(label.contains("统计") || label.contains("成绩") || label.contains("学习记录"))) continue
            if (href.isBlank() || href.startsWith("javascript:", ignoreCase = true) || href.startsWith("#")) continue
            val absolute = when {
                href.startsWith("http://") || href.startsWith("https://") -> href
                href.startsWith("//") -> "https:$href"
                href.startsWith("/") -> "https://mooc1.chaoxing.com$href"
                else -> "https://mooc1.chaoxing.com/$href"
            }
            if (absolute.contains("chaoxing.com")) return absolute
        }
        return null
    }

    private fun get(url: String, cookie: String, referer: String? = null): HttpResult? {
        return try {
            val builder = Request.Builder()
                .url(url)
                .header("User-Agent", DESKTOP_UA)
                .header("Accept", "application/json,text/html,application/xhtml+xml,text/plain,*/*")
                .header("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.6")
                .header("Cookie", cookie)
            if (referer != null) builder.header("Referer", referer)
            client.newCall(builder.build()).execute().use { response ->
                HttpResult(
                    code = response.code,
                    finalUrl = response.request.url.toString(),
                    body = response.body?.string().orEmpty(),
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun isLoginRedirect(response: HttpResult): Boolean {
        val url = response.finalUrl.lowercase(Locale.ROOT)
        return url.contains("passport2.chaoxing.com") || url.contains("passport.chaoxing.com") ||
            url.contains("/login?") && url.contains("refer=") ||
            looksLikeLoginPage(response.body) && response.body.length < 60000 && response.body.contains("passport2.chaoxing.com")
    }

    private fun looksLikeLoginPage(body: String): Boolean {
        return (body.contains("passport2.chaoxing.com/login") || body.contains("用户登录")) &&
            (body.contains("loginName") || body.contains("pwdLogin") || body.contains("用户登录") && body.contains("id=\"phone\""))
    }

    private fun htmlToText(html: String): String {
        var s = html.replace(Regex("(?is)<(script|style)[^>]*>.*?</\\1>"), " ")
        s = s.replace(Regex("(?is)<[^>]+>"), " ")
        s = decodeEntities(s)
        return s.replace(Regex("\\s+"), " ").trim()
    }

    private fun cleanText(text: String): String = decodeEntities(text).replace(Regex("\\s+"), " ").trim()

    private fun decodeEntities(text: String): String {
        var out = text
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&#x27;", "'")
        out = Regex("&#(\\d+);").replace(out) { match ->
            val code = match.groupValues[1].toIntOrNull()
            if (code != null && code in 1..0xFFFF) code.toChar().toString() else match.value
        }
        out = Regex("&#x([0-9a-fA-F]+);").replace(out) { match ->
            val code = match.groupValues[1].toIntOrNull(16)
            if (code != null && code in 1..0xFFFF) code.toChar().toString() else match.value
        }
        return out
    }

    private fun encode(value: String): String = java.net.URLEncoder.encode(value, "UTF-8")

    private fun formatScore(value: Double): String {
        val rounded = Math.round(value * 10.0) / 10.0
        return if (rounded == rounded.toLong().toDouble()) rounded.toLong().toString() else rounded.toString()
    }

    companion object {
        private const val MaxCourses = 30
        private const val DESKTOP_UA =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
    }
}