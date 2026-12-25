package com.todaycourse.app.data

import java.net.URLDecoder
import java.net.URLEncoder

/**
 * Cookies captured from the school CAS login WebView. Only the two school hosts are kept;
 * the encrypted blob never leaves the app's private storage.
 */
data class JwcSession(
    val authCookie: String = "",
    val jwCookie: String = "",
    val studentId: String = "",
) {
    /**
     * 正方教务不同部署使用的会话 Cookie 名称不一样（老版 JSESSIONID，部分版本 jwSessionId/JWT），
     * 只要命中其中一个就认为拿到了教务会话，避免登录成功后仍被判定为“未登录”。
     */
    fun hasJwcSession(): Boolean = JW_SESSION_COOKIE_NAMES.any { hasCookie(jwCookie, it) }

    /**
     * 统一身份认证（CAS）侧的票据。教务会话只有几个小时寿命，这张票通常能留好几天，
     * 教务会话过期后靠它免密换一张新的，所以过期时千万不能连它一起丢掉。
     */
    fun hasAuthCookie(): Boolean = authCookie.isNotBlank()

    /** 丢掉已经作废的教务会话，只留下统一身份认证票据。 */
    fun withoutJwcSession(): JwcSession = copy(jwCookie = "")

    /** Stable text form for [SecureStore]; fields are URL-encoded so newlines are safe separators. */
    fun encode(): String = listOf(authCookie, jwCookie, studentId)
        .joinToString("\n") { URLEncoder.encode(it, "UTF-8") }

    companion object {
        private val JW_SESSION_COOKIE_NAMES =
            listOf("JSESSIONID", "jwSessionId", "JWT", "SESSION")

        fun decode(raw: String?): JwcSession? {
            if (raw.isNullOrBlank()) return null
            val parts = raw.split('\n')
            if (parts.size != 3) return null
            return runCatching {
                JwcSession(
                    authCookie = URLDecoder.decode(parts[0], "UTF-8"),
                    jwCookie = URLDecoder.decode(parts[1], "UTF-8"),
                    studentId = URLDecoder.decode(parts[2], "UTF-8"),
                )
            }.getOrNull()?.takeIf { it.hasJwcSession() || it.hasAuthCookie() }
        }

        /** Merges cookie headers from HTTP and HTTPS CookieManager lookups, de-duplicating by name. */
        fun mergeCookieHeaders(vararg headers: String?): String {
            val values = LinkedHashMap<String, String>()
            for (header in headers) {
                if (header.isNullOrBlank()) continue
                for (part in header.split(';')) {
                    val trimmed = part.trim()
                    val equals = trimmed.indexOf('=')
                    if (equals <= 0) continue
                    val name = trimmed.substring(0, equals).trim()
                    val value = trimmed.substring(equals + 1).trim()
                    if (name.isNotEmpty()) values[name] = value
                }
            }
            return values.entries.joinToString("; ") { "${it.key}=${it.value}" }
        }

        fun hasCookie(header: String, cookieName: String): Boolean {
            if (header.isBlank()) return false
            return header.split(';').any { part ->
                val equals = part.indexOf('=')
                equals > 0 &&
                    part.substring(0, equals).trim().equals(cookieName, ignoreCase = true) &&
                    part.substring(equals + 1).trim().isNotEmpty()
            }
        }
    }
}