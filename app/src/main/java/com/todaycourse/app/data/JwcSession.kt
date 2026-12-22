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
    fun hasJwcSession(): Boolean = hasCookie(jwCookie, "JSESSIONID")

    /** Stable text form for [SecureStore]; fields are URL-encoded so newlines are safe separators. */
    fun encode(): String = listOf(authCookie, jwCookie, studentId)
        .joinToString("\n") { URLEncoder.encode(it, "UTF-8") }

    companion object {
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
            }.getOrNull()?.takeIf { it.hasJwcSession() }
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