package com.todaycourse.app.ui

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.todaycourse.app.data.JwcClient
import com.todaycourse.app.data.JwcSession
import com.todaycourse.app.ui.theme.AppTheme
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.symbol.toImageVector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicReference

private const val CAPTURE_JWC_USERNAME_JS = """
(function () {
  function report() {
    try {
      var el = document.querySelector('input[name="username"]') || document.querySelector('#username');
      if (el && el.value && window.AndroidJwcBridge) {
        window.AndroidJwcBridge.setStudentId(String(el.value));
      }
    } catch (e) {}
  }
  report();
  if (!window.__todayCourseJwcUserHook) {
    window.__todayCourseJwcUserHook = true;
    document.addEventListener('input', report, true);
    document.addEventListener('change', report, true);
    document.addEventListener('submit', report, true);
    document.addEventListener('click', report, true);
  }
})();
"""

/**
 * School CAS login via WebView. The school's WAF runs a JavaScript challenge on non-campus
 * networks; a browser-like WebView solves it automatically and gives us the resulting cookie
 * session, which is then handed to [JwcClient] for the native data requests.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LoginScreen(
    onClose: () -> Unit,
    onLoggedIn: (JwcSession) -> Boolean,
) {
    val colors = AppTheme.colors
    val context = LocalContext.current
    var loading by remember { mutableStateOf(true) }
    var hasSession by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf("") }
    val finished = remember { booleanArrayOf(false) }
    val loginUrlLoaded = remember { booleanArrayOf(false) }
    var loginUrl by remember { mutableStateOf<String?>(null) }
    val capturedStudentId = remember { AtomicReference("") }
    val webView = remember(context) { WebView(context) }
    val currentOnLoggedIn by rememberUpdatedState(onLoggedIn)
    val currentOnClose by rememberUpdatedState(onClose)

    LaunchedEffect(Unit) {
        loginUrl = withContext(Dispatchers.IO) { JwcClient.resolveWebLoginUrl() }
    }

    val collectSession: () -> JwcSession = {
        val manager = CookieManager.getInstance()
        JwcSession(
            authCookie = JwcSession.mergeCookieHeaders(
                manager.getCookie("https://${JwcClient.AUTH_HOST}/authserver/"),
                manager.getCookie("https://${JwcClient.AUTH_HOST}/"),
                manager.getCookie("http://${JwcClient.AUTH_HOST}/authserver/"),
                manager.getCookie("http://${JwcClient.AUTH_HOST}/"),
            ),
            jwCookie = JwcSession.mergeCookieHeaders(
                manager.getCookie("https://${JwcClient.JW_HOST}/"),
                manager.getCookie("http://${JwcClient.JW_HOST}/"),
            ),
            studentId = capturedStudentId.get(),
        )
    }

    val tryFinish: () -> Unit = {
        if (!finished[0]) {
            val manager = CookieManager.getInstance()
            val session = collectSession()
            if (!session.hasJwcSession()) {
                errorText = "还没有完成教务登录，请先在学校统一身份认证页面登录。"
            } else {
                manager.flush()
                hasSession = true
                if (currentOnLoggedIn(session)) {
                    finished[0] = true
                } else {
                    errorText = "无法在本机加密保存教务登录会话，请重试。"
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

    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = "教务登录",
                color = colors.background,
                titleColor = colors.ink,
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (!finished[0]) currentOnClose()
                        },
                    ) {
                        Icon(
                            imageVector = MiuixIcons.Symbol.Back.toImageVector(),
                            contentDescription = "返回",
                            tint = colors.inkSoft,
                        )
                    }
                },
            )
        },
        containerColor = colors.background,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .navigationBarsPadding(),
        ) {
            Text(
                text = when {
                    errorText.isNotBlank() -> errorText
                    loading -> "正在打开学校统一身份认证…"
                    hasSession -> "已检测到教务登录状态，正在保存会话并同步…"
                    else -> "请在页面中登录学校统一身份认证；登录成功后会自动读取课表、考试和成绩。"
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
                factory = {
                    CookieManager.getInstance().apply {
                        setAcceptCookie(true)
                        setAcceptThirdPartyCookies(webView, true)
                    }
                    webView.addJavascriptInterface(
                        object {
                            @JavascriptInterface
                            fun setStudentId(value: String?) {
                                capturedStudentId.set(value?.trim().orEmpty().take(32))
                            }
                        },
                        "AndroidJwcBridge",
                    )
                    webView.apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.databaseEnabled = true
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        settings.setSupportMultipleWindows(false)
                        settings.javaScriptCanOpenWindowsAutomatically = true
                        settings.cacheMode = WebSettings.LOAD_DEFAULT
                        webChromeClient = WebChromeClient()
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                                loading = true
                                if (isAuthHost(url.orEmpty()) || isJwcHost(url.orEmpty())) {
                                    errorText = ""
                                }
                            }

                            override fun onPageCommitVisible(view: WebView?, url: String?) {
                                if (isAuthHost(url.orEmpty())) {
                                    view?.evaluateJavascript(CAPTURE_JWC_USERNAME_JS, null)
                                }
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                loading = false
                                val currentUrl = url.orEmpty()
                                if (isAuthHost(currentUrl)) {
                                    view?.evaluateJavascript(CAPTURE_JWC_USERNAME_JS, null)
                                }
                                val session = collectSession()
                                hasSession = session.hasJwcSession()
                                if (!finished[0] && hasSession && isJwcAuthenticatedLanding(currentUrl)) {
                                    tryFinish()
                                }
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: android.webkit.WebResourceRequest?,
                                error: android.webkit.WebResourceError?,
                            ) {
                                if (request?.isForMainFrame == true) {
                                    loading = false
                                    errorText = "无法打开教务页面，请检查网络连接后重试。"
                                }
                            }

                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: android.webkit.WebResourceRequest?,
                            ): Boolean {
                                val uri = request?.url ?: return true
                                if (uri.scheme.equals("about", ignoreCase = true)) return false
                                val host = uri.host?.lowercase()
                                if (host == JwcClient.AUTH_HOST || host == JwcClient.JW_HOST) return false
                                errorText = "已阻止访问非学校教务页面。"
                                return true
                            }
                        }
                    }
                },
                update = { view ->
                    CookieManager.getInstance().setAcceptThirdPartyCookies(view, true)
                    loginUrl?.let { url ->
                        if (!loginUrlLoaded[0]) {
                            loginUrlLoaded[0] = true
                            view.loadUrl(url)
                        }
                    }
                },
            )

            Text(
                text = "登录页由学校统一身份认证提供；登录会话仅在本机加密保存，不上传云端。",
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
}

private fun isAuthHost(url: String): Boolean {
    if (url.isBlank()) return false
    val host = runCatching { Uri.parse(url).host }.getOrNull()?.lowercase()
    return host == JwcClient.AUTH_HOST
}

private fun isJwcHost(url: String): Boolean {
    if (url.isBlank()) return false
    val host = runCatching { Uri.parse(url).host }.getOrNull()?.lowercase()
    return host == JwcClient.JW_HOST
}

private fun isJwcAuthenticatedLanding(url: String): Boolean {
    if (url.isBlank()) return false
    val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return false
    val host = uri.host?.lowercase().orEmpty()
    if (host != JwcClient.JW_HOST) return false
    val path = uri.path.orEmpty().lowercase()
    return !path.contains("login")
}