package com.todaycourse.app.data

import com.todaycourse.app.BuildConfig
import com.todaycourse.app.core.Course
import com.todaycourse.app.core.Exam
import com.todaycourse.app.core.Grade
import okhttp3.FormBody
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import java.io.IOException
import java.net.InetAddress
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

sealed interface PartResult<out T> {
    data class Ok<T>(val data: T) : PartResult<T>
    data class Failed(val message: String) : PartResult<Nothing>
}

data class SyncPayload(
    val courses: PartResult<List<Course>>,
    val exams: PartResult<List<Exam>>,
    val grades: PartResult<List<Grade>>,
)

class JwcException(message: String) : Exception(message)

/** 保存的教务会话当前是否还能用；网络异常单独区分，避免误判为过期。 */
enum class JwcSessionState { ALIVE, EXPIRED, UNKNOWN }

/**
 * Talks only to the two school hosts used for the LZPU JWC sync:
 * `authserver.lzzy.net` (CAS login) and `zfjw.lzzy.net` (schedule / exams / grades).
 * No other network endpoint is contacted, and nothing is logged.
 */
class JwcClient {
    private val client = OkHttpClient.Builder()
        .followRedirects(false)
        .followSslRedirects(false)
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    fun sync(studentId: String, password: String, academicYear: Int, autumn: Boolean): SyncPayload {
        val cookies = SessionCookies()
        login(studentId, password, cookies)
        return fetchPayload(cookies, academicYear, autumn)
    }

    /** Uses the session cookies captured from the CAS login WebView; no native password login. */
    fun syncWithSession(session: JwcSession, academicYear: Int, autumn: Boolean): SyncPayload {
        if (!session.hasJwcSession()) throw JwcException("教务登录会话无效，请重新登录")
        val cookies = SessionCookies()
        cookies.seed(AUTH_HOST, session.authCookie)
        cookies.seed(JW_HOST, session.jwCookie)
        return fetchPayload(cookies, academicYear, autumn)
    }

    /**
     * 打开教务首页探测会话：被重定向回统一身份认证或返回登录页即视为过期。
     * 只发一个请求，用于每次启动应用时决定是否需要自动重新登录。
     */
    fun checkSession(session: JwcSession): JwcSessionState {
        if (!session.hasJwcSession()) return JwcSessionState.EXPIRED
        val cookies = SessionCookies()
        cookies.seed(AUTH_HOST, session.authCookie)
        cookies.seed(JW_HOST, session.jwCookie)
        return try {
            val result = execute(
                "$JW_ORIGIN/jwglxt/xtgl/index_initMenu.html".toHttpUrl(),
                "GET", null, cookies, "$JW_ORIGIN/", emptyMap(),
            )
            val body = result.body
            when {
                result.finalUrl.contains(AUTH_HOST, ignoreCase = true) -> JwcSessionState.EXPIRED
                body.contains("authserver/login", ignoreCase = true) -> JwcSessionState.EXPIRED
                body.contains("统一身份认证") -> JwcSessionState.EXPIRED
                body.isBlank() -> JwcSessionState.UNKNOWN
                else -> JwcSessionState.ALIVE
            }
        } catch (e: JwcException) {
            val message = e.message.orEmpty()
            if (message.contains("重新登录") || message.contains("失效")) {
                JwcSessionState.EXPIRED
            } else {
                JwcSessionState.UNKNOWN
            }
        } catch (e: Exception) {
            JwcSessionState.UNKNOWN
        }
    }

    private fun fetchPayload(
        cookies: SessionCookies,
        academicYear: Int,
        autumn: Boolean,
    ): SyncPayload {
        val (xnm, xqm) = jwcTermCode(academicYear, autumn)

        val courses = runPart {
            val form = linkedMapOf(
                "xnm" to xnm,
                "xqm" to xqm,
                "kzlx" to "ck",
                "kbmc" to "",
            )
            val endpoints = listOf(
                "/jwglxt/kbcx/xskbcx_cxXsKb.html?gnmkdm=N2151",
                "/kbcx/xskbcx_cxXsKb.html?gnmkdm=N2151",
                "/jwglxt/kbcx/xskbcxZccx_cxXsKb.html?gnmkdm=N2154",
            )
            val last = fetchFirstJson(
                cookies, endpoints, form,
                referer = "$JW_ORIGIN/jwglxt/kbcx/xskbcx_cxXsKb.html?gnmkdm=N2151",
            ) { body ->
                val parsed = com.todaycourse.app.core.parseTimetablePayload(body)
                if (parsed.ok) PartResult.Ok(parsed.courses) else PartResult.Failed(parsed.message)
            }
            last
        }
        val exams = runPart {
            val form = linkedMapOf(
                "xnm" to xnm,
                "xqm" to xqm,
                "kcmc" to "",
                "_search" to "false",
                "nd" to System.currentTimeMillis().toString(),
                "queryModel.showCount" to "100",
                "queryModel.currentPage" to "1",
                "queryModel.sortName" to "",
                "queryModel.sortOrder" to "asc",
                "time" to "1",
            )
            val endpoints = listOf(
                "/jwglxt/kwgl/kscx_cxXsksxxIndex.html?doType=query&gnmkdm=N358105",
                "/kwgl/kscx_cxXsksxxIndex.html?doType=query&gnmkdm=N358105",
            )
            fetchFirstJson(
                cookies, endpoints, form,
                referer = "$JW_ORIGIN/jwglxt/kwgl/kscx_cxXsksxxIndex.html?gnmkdm=N358105",
            ) { body ->
                val parsed = com.todaycourse.app.core.parseExamsPayload(body)
                if (parsed.ok) PartResult.Ok(parsed.exams) else PartResult.Failed(parsed.message)
            }
        }
        val grades = runPart {
            val form = linkedMapOf(
                "xnm" to xnm,
                "xqm" to xqm,
                "kcmc" to "",
                "_search" to "false",
                "nd" to System.currentTimeMillis().toString(),
                "queryModel.showCount" to "200",
                "queryModel.currentPage" to "1",
                "queryModel.sortName" to "",
                "queryModel.sortOrder" to "asc",
                "time" to "1",
            )
            val endpoints = listOf(
                "/jwglxt/cjcx/cjcx_cxDgXscj.html?doType=query&gnmkdm=N305005",
                "/cjcx/cjcx_cxDgXscj.html?doType=query&gnmkdm=N305005",
            )
            fetchFirstJson(
                cookies, endpoints, form,
                referer = "$JW_ORIGIN/jwglxt/cjcx/cjcx_cxDgXscj.html?gnmkdm=N305005",
            ) { body ->
                val parsed = com.todaycourse.app.core.parseGradesPayload(body)
                if (parsed.ok) PartResult.Ok(parsed.grades) else PartResult.Failed(parsed.message)
            }
        }
        return SyncPayload(courses, exams, grades)
    }

    private fun login(studentId: String, password: String, cookies: SessionCookies) {
        val startUrl = LOGIN_PAGE.toHttpUrl()
        val first = execute(startUrl, "GET", null, cookies, referer = "$AUTH_ORIGIN/", extraHeaders = emptyMap())
        val form = com.todaycourse.app.core.parseCasFormHtml(first.body)
        if (!form.ok) throw JwcException(form.message.ifBlank { "统一身份认证页面结构异常" })
        if (form.hasCaptcha) throw JwcException("教务本次要求验证码，请稍后再试")

        val action = startUrl.resolve(form.action.ifBlank { LOGIN_PAGE }) ?: startUrl
        if (action.host !in ALLOWED_HOSTS || action.scheme != "http") {
            throw JwcException("教务登录表单指向了不受信任的地址")
        }

        val fields = LinkedHashMap(form.fields)
        fields["username"] = studentId
        fields["password"] = password
        fields["_eventId"] = "submit"
        fields["rememberMe"] = "on"
        if (fields["dllt"].isNullOrBlank()) fields["dllt"] = "userNamePasswordLogin"
        if (fields["rmShown"].isNullOrBlank()) fields["rmShown"] = "1"
        val body = FormBody.Builder().apply {
            fields.forEach { (key, value) -> add(key, value) }
        }.build()

        val result = execute(action, "POST", body, cookies, referer = startUrl.toString(), extraHeaders = emptyMap())
        val verdict = com.todaycourse.app.core.classifyLogin(result.body, result.finalUrl)
        if (!verdict.isSuccess) throw JwcException(verdict.message.ifBlank { "登录没有完成，请稍后重试" })

        // Touch the JWC home page so the session cookie is definitely issued.
        if (cookies.header(JW_HOST).isNullOrBlank()) {
            runCatching {
                execute("$JW_ORIGIN/xtgl/index_initMenu.html".toHttpUrl(), "GET", null, cookies, "$JW_ORIGIN/", emptyMap())
            }
        }
        if (cookies.header(JW_HOST).isNullOrBlank()) {
            throw JwcException("登录成功但教务没有返回会话，请重试")
        }
    }

    private fun <T> runPart(block: () -> PartResult<T>): PartResult<T> {
        return try {
            block()
        } catch (e: JwcException) {
            PartResult.Failed(e.message ?: "教务请求失败")
        } catch (e: Exception) {
            PartResult.Failed(friendlyNetworkMessage(e))
        }
    }

    private fun <T> fetchFirstJson(
        cookies: SessionCookies,
        endpoints: List<String>,
        form: Map<String, String>,
        referer: String,
        parse: (String) -> PartResult<T>,
    ): PartResult<T> {
        var lastMessage = "教务接口暂时不可用，请稍后重试"
        for (endpoint in endpoints) {
            try {
                val url = (JW_ORIGIN + endpoint).toHttpUrl()
                val body = FormBody.Builder().apply {
                    form.forEach { (k, v) -> add(k, v) }
                }.build()
                val result = execute(
                    url, "POST", body, cookies, referer,
                    mapOf(
                        "Accept" to "application/json, text/javascript, */*; q=0.01",
                        "X-Requested-With" to "XMLHttpRequest",
                    ),
                )
                val text = result.body.trim()
                if (text.startsWith("{") || text.startsWith("[")) {
                    when (val parsed = parse(text)) {
                        is PartResult.Ok -> return parsed
                        is PartResult.Failed -> lastMessage = parsed.message
                    }
                } else if (text.contains("请登录") || text.contains("login", ignoreCase = true) || text.startsWith("<")) {
                    lastMessage = "登录状态已失效，请重新登录"
                } else if (text.isEmpty()) {
                    lastMessage = "教务返回了空内容，请稍后重试"
                } else {
                    lastMessage = "教务返回的数据无法解析"
                }
            } catch (e: JwcException) {
                lastMessage = e.message ?: "教务请求失败"
            } catch (e: Exception) {
                lastMessage = friendlyNetworkMessage(e)
            }
        }
        return PartResult.Failed(lastMessage)
    }

    private fun execute(
        initialUrl: HttpUrl,
        initialMethod: String,
        initialBody: RequestBody?,
        cookies: SessionCookies,
        referer: String?,
        extraHeaders: Map<String, String>,
    ): HttpResult {
        var url = initialUrl
        var method = initialMethod
        var body = initialBody
        var currentReferer = referer
        var redirects = 0

        while (true) {
            if (url.scheme != "http" || url.host !in ALLOWED_HOSTS) {
                throw JwcException("已阻止访问非学校教务地址")
            }
            val builder = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENT)
                .header("Accept-Language", "zh-CN,zh;q=0.9")
            extraHeaders.forEach { (k, v) -> builder.header(k, v) }
            if (currentReferer != null) builder.header("Referer", currentReferer)
            cookies.header(url.host)?.let { builder.header("Cookie", it) }
            builder.method(method, body)

            val response = try {
                client.newCall(builder.build()).execute()
            } catch (e: UnknownHostException) {
                throw JwcException("找不到教务服务器，请检查网络连接后重试")
            } catch (e: SocketTimeoutException) {
                throw JwcException("连接教务超时，请检查网络后重试")
            } catch (e: IOException) {
                throw JwcException("连接教务失败，请检查网络后重试")
            }

            val code = response.code
            cookies.store(url.host, response.headers("Set-Cookie"))
            if (code in 300..399) {
                val location = response.header("Location")
                response.close()
                if (location.isNullOrBlank()) throw JwcException("教务跳转缺少地址")
                val next = url.resolve(location) ?: throw JwcException("教务跳转地址无效")
                if (next.scheme != "http" || next.host !in ALLOWED_HOSTS) {
                    throw JwcException("教务返回了不受信任的跳转地址")
                }
                if (url.host == JW_HOST && next.host == AUTH_HOST) {
                    throw JwcException("教务登录状态已失效，请重新登录")
                }
                redirects += 1
                if (redirects > 8) throw JwcException("教务跳转次数过多，请稍后重试")
                if (code == 307 || code == 308) {
                    // Preserve method and body for temporary redirects.
                } else {
                    method = "GET"
                    body = null
                }
                currentReferer = url.toString()
                url = next
                continue
            }

            val text = try {
                response.body?.string().orEmpty()
            } finally {
                response.close()
            }
            if (code == 901) throw JwcException("登录状态已失效，请重新登录")
            if (code >= 400) throw JwcException("教务服务返回 $code，请稍后重试")
            return HttpResult(text, url.toString())
        }
    }

    private fun friendlyNetworkMessage(error: Exception): String = when (error) {
        is UnknownHostException -> "找不到教务服务器，请检查网络连接后重试"
        is SocketTimeoutException -> "连接教务超时，请检查网络后重试"
        else -> "连接教务失败，请检查网络后重试"
    }

    private data class HttpResult(val body: String, val finalUrl: String)

    private class SessionCookies {
        private val byHost = mutableMapOf<String, MutableMap<String, String>>()

        fun header(host: String): String? {
            val map = byHost[host.lowercase()] ?: return null
            if (map.isEmpty()) return null
            return map.entries.joinToString("; ") { "${it.key}=${it.value}" }
        }

        fun seed(host: String, header: String) {
            if (header.isBlank()) return
            val map = byHost.getOrPut(host.lowercase()) { linkedMapOf() }
            for (part in header.split(';')) {
                val trimmed = part.trim()
                val equals = trimmed.indexOf('=')
                if (equals <= 0) continue
                val name = trimmed.substring(0, equals).trim()
                val value = trimmed.substring(equals + 1).trim()
                if (name.isNotEmpty()) map[name] = value
            }
        }

        fun store(host: String, setCookies: List<String>) {
            val map = byHost.getOrPut(host.lowercase()) { linkedMapOf() }
            for (raw in setCookies) {
                val parts = raw.split(';').map { it.trim() }
                val first = parts.firstOrNull() ?: continue
                val eq = first.indexOf('=')
                if (eq <= 0) continue
                val name = first.substring(0, eq).trim()
                val value = first.substring(eq + 1).trim()
                val expired = value.isEmpty() || value.equals("DELETE", ignoreCase = true) ||
                    parts.any { it.equals("Max-Age=0", ignoreCase = true) }
                if (expired) map.remove(name) else map[name] = value
            }
        }
    }

    companion object {
        const val AUTH_HOST = "authserver.lzzy.net"
        const val JW_HOST = "zfjw.lzzy.net"
        private val ALLOWED_HOSTS = setOf(AUTH_HOST, JW_HOST)
        private const val AUTH_ORIGIN = "http://$AUTH_HOST"
        private const val JW_ORIGIN = "http://$JW_HOST"
        private const val SERVICE = "$JW_ORIGIN/sso/jziotlogin"
        private const val LOGIN_PAGE =
            "$AUTH_ORIGIN/authserver/login?service=http%3A%2F%2Fzfjw.lzzy.net%2Fsso%2Fjziotlogin"

        /**
         * Preferred HTTPS login page for the WebView. Off campus the WAF's shmat.js sets Secure
         * cookies, so loading over HTTPS avoids a challenge loop. Some campus networks instead
         * resolve AUTH_HOST to an internal server that only listens on HTTP, so [resolveWebLoginUrl]
         * checks the resolved addresses and selects [WEB_LOGIN_URL_HTTP] for campus-only addresses.
         */
        const val WEB_LOGIN_URL =
            "https://$AUTH_HOST/authserver/login?service=http%3A%2F%2Fzfjw.lzzy.net%2Fsso%2Fjziotlogin"
        const val WEB_LOGIN_URL_HTTP = LOGIN_PAGE

        fun webLoginUrlFor(addresses: List<InetAddress>): String {
            val campusOnly = addresses.isNotEmpty() && addresses.all {
                it.isSiteLocalAddress || it.isLoopbackAddress || it.isLinkLocalAddress || it.isAnyLocalAddress
            }
            return if (campusOnly) WEB_LOGIN_URL_HTTP else WEB_LOGIN_URL
        }

        fun resolveWebLoginUrl(): String {
            val addresses = runCatching { InetAddress.getAllByName(AUTH_HOST).toList() }.getOrDefault(emptyList())
            return webLoginUrlFor(addresses)
        }
        private val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 15; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36 TodayCourse/${BuildConfig.VERSION_NAME}"
    }
}