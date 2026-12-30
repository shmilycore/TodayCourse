package com.todaycourse.app.ui

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.todaycourse.app.ui.theme.AppTheme
import com.todaycourse.app.ui.theme.LocalScheduleThemeId
import com.todaycourse.app.ui.theme.NewYearBadge
import com.todaycourse.app.ui.theme.ScheduleThemes
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton

private const val CHAOXING_LOGIN_URL =
    "https://passport2.chaoxing.com/login?refer=https%3A%2F%2Fi.chaoxing.com%2Fbase&fid=0&newversion=true"

/**
 * Chaoxing's mobile login page sizes rem from `html { font-size: 100 * clientWidth / 750 }` via
 * ratio.js. Older WebViews run that script before applying the viewport meta tag, so it computes
 * the font size from the 980px fallback layout width and the page stays hugely zoomed-in. Re-run
 * the same calculation once the real layout width is known, and keep it in sync on resize.
 */
private const val FIX_CHAOXING_LOGIN_SCALE_JS = """
(function () {
  var el = document.documentElement;
  if (!el) return;
  var host = location.hostname || '';
  var usesRatioScript = document.querySelector('script[src*="ratio.js"]') !== null;
  var hasInlineFontSize = !!el.style.fontSize;
  if (!usesRatioScript && !(host === 'passport2.chaoxing.com' && hasInlineFontSize)) return;
  function fix() {
    var width = el.clientWidth || window.innerWidth;
    if (!width) return;
    var next = (100 * width / 750).toFixed(3) + 'px';
    if (el.style.fontSize !== next) el.style.fontSize = next;
  }
  fix();
  setTimeout(fix, 60);
  setTimeout(fix, 300);
  if (!window.__todayCourseRatioBound) {
    window.__todayCourseRatioBound = true;
    window.addEventListener('resize', fix);
    window.addEventListener('orientationchange', fix);
    window.addEventListener('load', fix);
    if (window.ResizeObserver) {
      window.__todayCourseRatioObserver = new ResizeObserver(fix);
      window.__todayCourseRatioObserver.observe(el);
    }
  }
})();
"""

/**
 * Local-only Chaoxing login sheet. The WebView talks directly to chaoxing.com; after login the
 * session cookies are collected and handed back to the controller for encrypted on-device storage.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ChaoxingLoginScreen(
    onClose: () -> Unit,
    onLoggedIn: (String) -> Boolean,
) {
    val colors = AppTheme.colors
    val context = LocalContext.current
    var hasSession by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var errorText by remember { mutableStateOf("") }
    val finished = remember { booleanArrayOf(false) }
    val webView = remember(context) { WebView(context) }

    val captureCookies: (CookieManager) -> String = { manager ->
        collectChaoxingCookies(manager)
    }

    val tryFinish: () -> Unit = {
        if (!finished[0]) {
            val manager = CookieManager.getInstance()
            val cookie = captureCookies(manager)
            if (!hasChaoxingSession(cookie)) {
                errorText = "还没有完成学习通登录，请先在页面中登录"
            } else {
                manager.flush()
                if (onLoggedIn(cookie)) {
                    finished[0] = true
                } else {
                    errorText = "无法在本机加密保存登录会话，请重试"
                }
            }
        }
    }

    DisposableEffect(webView) {
        onDispose {
            runCatching {
                webView.stopLoading()
                webView.loadUrl("about:blank")
                webView.removeAllViews()
                webView.destroy()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                text = "取消",
                onClick = onClose,
                minWidth = 56.dp,
                minHeight = 36.dp,
                insideMargin = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                colors = ButtonDefaults.textButtonColors(),
            )
            Text(
                text = "登录学习通",
                modifier = Modifier.weight(1f),
                color = colors.ink,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
            )
            TextButton(
                text = "完成",
                onClick = tryFinish,
                enabled = hasSession,
                minWidth = 56.dp,
                minHeight = 36.dp,
                insideMargin = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                colors = ButtonDefaults.textButtonColorsPrimary(),
            )
        }

        // 「新岁红」主题：标题行下方居中放一枚小签，不挤两侧按钮，其他主题不占位。
        if (LocalScheduleThemeId.current == ScheduleThemes.NewYearId) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.Center,
            ) {
                NewYearBadge()
            }
        }

        Text(
            text = when {
                errorText.isNotBlank() -> errorText
                loading -> "正在打开学习通登录页…"
                hasSession -> "已检测到登录状态，正在保存并读取成绩…"
                else -> "登录成功后会自动读取成绩；成功登录后也可点右上角“完成”。"
            },
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.card)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            color = if (errorText.isNotBlank()) colors.danger else colors.inkMuted,
            fontSize = 12.sp,
            lineHeight = 18.sp,
        )

        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            factory = { context ->
                CookieManager.getInstance().apply {
                    setAcceptCookie(true)
                    setAcceptThirdPartyCookies(webView, true)
                }
                webView.apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.databaseEnabled = true
                    settings.loadWithOverviewMode = true
                    settings.useWideViewPort = true
                    settings.setSupportMultipleWindows(false)
                    settings.javaScriptCanOpenWindowsAutomatically = true
                    webChromeClient = WebChromeClient()
                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                            loading = true
                        }

                        override fun onPageCommitVisible(view: WebView?, url: String?) {
                            view?.evaluateJavascript(FIX_CHAOXING_LOGIN_SCALE_JS, null)
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            loading = false
                            view?.evaluateJavascript(FIX_CHAOXING_LOGIN_SCALE_JS, null)
                            val manager = CookieManager.getInstance()
                            val cookie = captureCookies(manager)
                            hasSession = hasChaoxingSession(cookie)
                            if (
                                hasSession &&
                                !finished[0] &&
                                isChaoxingAuthenticatedLanding(url.orEmpty())
                            ) {
                                tryFinish()
                            }
                        }

                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: android.webkit.WebResourceRequest?,
                        ): Boolean = false
                    }
                    loadUrl(CHAOXING_LOGIN_URL)
                }
            },
            update = { webView ->
                CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)
            },
        )
        Text(
            text = "仅在本机读取并加密保存学习通会话，不上传云端。",
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.card)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            color = colors.inkMuted,
            fontSize = 11.5.sp,
            lineHeight = 17.sp,
        )
    }
}

private fun collectChaoxingCookies(manager: CookieManager): String {
    val urls = listOf(
        "https://mooc1.chaoxing.com/",
        "https://mooc1-api.chaoxing.com/",
        "https://i.chaoxing.com/",
        "https://mooc2-ans.chaoxing.com/",
        "https://passport2.chaoxing.com/",
    )
    val values = LinkedHashMap<String, String>()
    for (url in urls) {
        val raw = manager.getCookie(url) ?: continue
        for (part in raw.split(";")) {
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

private fun hasChaoxingSession(cookie: String): Boolean {
    if (cookie.isBlank()) return false
    val names = cookie.split(";")
        .mapNotNull { part ->
            val idx = part.indexOf('=')
            if (idx <= 0) null else part.substring(0, idx).trim()
        }
        .map { it.lowercase() }
        .toSet()
    return names.any { it in setOf("_uid", "uid", "uf", "_d", "vc3") } &&
        cookie.contains("=")
}

private fun isChaoxingAuthenticatedLanding(url: String): Boolean {
    if (url.isBlank()) return false
    val host = runCatching { Uri.parse(url).host }.getOrNull()?.lowercase().orEmpty()
    if (!host.endsWith("chaoxing.com")) return false
    if (host.startsWith("passport") || host.startsWith("passport2")) return false
    val lower = url.lowercase()
    if (lower.contains("passport2.chaoxing.com") || lower.contains("login")) return false
    return true
}