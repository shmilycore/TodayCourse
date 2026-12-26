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
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.style.TextAlign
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
import kotlinx.coroutines.delay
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
 * 统一身份认证默认不勾“7 天内免登录”，勾上后 CAS 才会发一张长期票据，
 * 教务会话过期时就用它免密换新的。学校的页面是自绘勾选框，只改 checked 属性框架不认，
 * 必须真的点一下，所以这里先按名字找、找不到就按“页面上唯一的勾选框”兜底。
 */
private const val KEEP_CAS_SESSION_JS = """
(function () {
  function isChecked(el) {
    if (!el) return true;
    if (typeof el.checked === 'boolean') return el.checked;
    return el.getAttribute('aria-checked') === 'true';
  }
  function click(el) {
    try { el.click(); } catch (e) {}
    var box = el.getBoundingClientRect ? el.getBoundingClientRect() : null;
    if (box && box.width > 0) {
      try {
        ['pointerdown', 'mousedown', 'pointerup', 'mouseup'].forEach(function (type) {
          el.dispatchEvent(new MouseEvent(type, { bubbles: true, cancelable: true, clientX: box.left + 4, clientY: box.top + 4 }));
        });
      } catch (e) {}
    }
  }
  function targets() {
    var list = document.querySelectorAll('input[type="checkbox"], [role="checkbox"]');
    var named = [];
    var visible = [];
    for (var i = 0; i < list.length; i++) {
      var el = list[i];
      var key = ((el.name || '') + ' ' + (el.id || '') + ' ' + (el.className || '')).toLowerCase();
      if (/remember|keep|autologin/.test(key)) named.push(el);
      var rect = el.getBoundingClientRect ? el.getBoundingClientRect() : null;
      if (rect && rect.width > 0 && rect.height > 0) visible.push(el);
    }
    if (named.length) return named;
    return visible.length === 1 ? visible : [];
  }
  function tick() {
    var list = targets();
    for (var i = 0; i < list.length; i++) {
      var el = list[i];
      if (isChecked(el)) continue;
      click(el);
      var label = el.closest ? el.closest('label') : null;
      if (!isChecked(el) && label) click(label);
    }
  }
  tick();
  [300, 900, 1800, 3000, 5000].forEach(function (t) { setTimeout(tick, t); });
  if (window.MutationObserver && document.body) {
    new MutationObserver(tick).observe(document.body, { childList: true, subtree: true });
  }
})();
"""

/** 读出页面前 300 字，用来识别教务的“访问受限 / 登录已超时”页面。 */
private const val DETECT_BLOCKED_PAGE_JS = """
(function () {
  try { return document.body ? document.body.innerText.slice(0, 300) : ''; } catch (e) { return ''; }
})();
"""

private val BLOCKED_PAGE_MARKERS = listOf("访问受限", "未授权的访问", "登录已超时", "请重新登录")

/** 学校把这次登录停用后给出的提示，别让用户以为是自己网络坏了。 */
private const val NOTICE_SESSION_INACTIVATED = "学校已停用上一次的登录状态，请重新输入账号密码登录。"

private val AUTH_COOKIE_PATHS = listOf("/", "/authserver/")

/**
 * 正方教务的 JSESSIONID 通常挂在 /jwglxt 或 /jsxsd 等子路径上，只查根路径会取不到，
 * 这里把所有可能的分支都问一遍再合并。
 */
private val JW_COOKIE_PATHS = listOf(
    "/", "/jwglxt/", "/jwglxt", "/jsxsd/", "/jsxsd",
    "/xtgl/", "/sso/", "/kbcx/", "/kwgl/", "/cjcx/",
)

private fun collectJwcSession(studentId: String): JwcSession {
    val manager = CookieManager.getInstance()
    fun gather(host: String, paths: List<String>): String {
        val headers = ArrayList<String?>()
        for (path in paths) {
            headers.add(manager.getCookie("https://$host$path"))
            headers.add(manager.getCookie("http://$host$path"))
        }
        return JwcSession.mergeCookieHeaders(*headers.toTypedArray())
    }
    return JwcSession(
        authCookie = gather(JwcClient.AUTH_HOST, AUTH_COOKIE_PATHS),
        jwCookie = gather(JwcClient.JW_HOST, JW_COOKIE_PATHS),
        studentId = studentId,
    )
}

/**
 * WebView 的会话 Cookie（统一身份认证票据、教务 JSESSIONID）在进程被回收时会一起消失，
 * 光靠 WebView 自己是记不住的。这里把上次登录保存的 Cookie 写回 WebView，再打开登录页：
 * 只要统一身份认证还认这张票，页面就会自己跳过去，不需要用户重新输密码。
 *
 * 只回填统一身份认证那一侧：教务侧那张会话已经作废，带上它教务会直接回“访问受限”，
 * 反而不给 CAS 发跳转的机会，等于把自己堵死。
 */
private fun restoreSessionCookies(session: JwcSession?) {
    if (session == null) return
    val manager = CookieManager.getInstance()
    manager.setAcceptCookie(true)
    clearJwcCookies(manager)
    if (!session.hasAuthCookie()) return
    val cookies = session.authCookie.split(';')
        .map { it.trim() }
        .filter { it.contains('=') && !it.startsWith("=") }
    if (cookies.isEmpty()) return
    for (base in listOf("https://${JwcClient.AUTH_HOST}/", "http://${JwcClient.AUTH_HOST}/")) {
        for (cookie in cookies) {
            runCatching { manager.setCookie(base, cookie) }
        }
    }
    manager.flush()
}

/** 清掉 WebView 里残留的教务会话，避免拿一个已作废的 JSESSIONID 去撞“访问受限”。 */
private fun clearJwcCookies(manager: CookieManager) {
    for (path in JW_COOKIE_PATHS) {
        for (scheme in listOf("https", "http")) {
            for (name in listOf("JSESSIONID", "jwSessionId", "JWT", "SESSION")) {
                runCatching { manager.setCookie("$scheme://${JwcClient.JW_HOST}$path", "$name=; Max-Age=0") }
            }
        }
    }
    manager.flush()
}

/**
 * School CAS login via WebView. The school's WAF runs a JavaScript challenge on non-campus
 * networks; a browser-like WebView solves it automatically and gives us the resulting cookie
 * session, which is then handed to [JwcClient] for the native data requests.
 *
 * [autoLogin] is the launch-time flow: the overlay opens on its own when the saved session has
 * expired and completes silently whenever the school still remembers the account.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LoginScreen(
    onClose: () -> Unit,
    onLoggedIn: (JwcSession) -> Boolean,
    autoLogin: Boolean = false,
    savedSession: JwcSession? = null,
    onSessionRejected: () -> Unit = {},
) {
    val colors = AppTheme.colors
    val context = LocalContext.current
    var loading by remember { mutableStateOf(true) }
    var hasSession by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf("") }
    var currentUrl by remember { mutableStateOf("") }
    var landedOnJwc by remember { mutableStateOf(false) }
    var authFormVisible by remember { mutableStateOf(false) }
    var showManualContinue by remember { mutableStateOf(false) }
    val finished = remember { booleanArrayOf(false) }
    val loginUrlLoaded = remember { booleanArrayOf(false) }
    // 教务对失效会话会回“访问受限 / 未授权的访问”的页面（HTTP 200），这种页面里的会话是假的。
    var blockedPage by remember { mutableStateOf(false) }
    val bounceCount = remember { intArrayOf(0) }
    val forbiddenCount = remember { intArrayOf(0) }
    // 被学校踢下线后要一直提示“请重新登录”，别让页面跳转把它冲掉。
    var keepNotice by remember { mutableStateOf(false) }
    var loginUrl by remember { mutableStateOf<String?>(null) }
    // 教务入口有两个（HTTPS 公网、HTTP 校内），探活选出来的那个打不开时自动换另一个再试一次。
    val loginCandidates = remember { mutableStateOf<List<String>>(emptyList()) }
    val loginAttempt = remember { intArrayOf(0) }
    val fellBackToBackup = remember { booleanArrayOf(false) }
    val capturedStudentId = remember { AtomicReference("") }
    val webView = remember(context) { WebView(context) }
    val currentOnLoggedIn by rememberUpdatedState(onLoggedIn)
    val currentOnClose by rememberUpdatedState(onClose)
    val currentOnRejected by rememberUpdatedState(onSessionRejected)

    LaunchedEffect(Unit) {
        val candidates = withContext(Dispatchers.IO) { JwcClient.webLoginCandidates() }
        loginCandidates.value = candidates
        loginUrl = candidates.firstOrNull() ?: JwcClient.WEB_LOGIN_URL
    }

    val collectSession: () -> JwcSession = {
        collectJwcSession(capturedStudentId.get())
    }

    val tryFinish: () -> Unit = {
        if (!finished[0] && !blockedPage) {
            val manager = CookieManager.getInstance()
            val session = collectSession()
            if (!session.hasJwcSession()) {
                errorText = if (autoLogin) {
                    "还没读到教务登录状态，请在这个页面完成学校统一身份认证。"
                } else {
                    "还没有完成教务登录，请先在学校统一身份认证页面登录。"
                }
            } else {
                manager.flush()
                hasSession = true
                keepNotice = false
                if (currentOnLoggedIn(session)) {
                    finished[0] = true
                } else {
                    errorText = "无法在本机加密保存教务登录会话，请重试。"
                }
            }
        }
    }

    // Fallback for pages that keep loading resources and never report onPageFinished: poll the
    // cookie jar so a successful login is always detected within a second.
    LaunchedEffect(webView) {
        while (!finished[0]) {
            delay(600)
            val session = collectJwcSession(capturedStudentId.get())
            if (session.hasJwcSession()) {
                hasSession = true
                // 只有确认落在真正的教务页（不是“访问受限”）才收尾，否则会在坏会话上打转。
                if (landedOnJwc && !blockedPage) tryFinish()
            }
        }
    }

    LaunchedEffect(Unit) {
        delay(12_000)
        if (!finished[0]) showManualContinue = true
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
                title = if (autoLogin) "自动登录" else "教务登录",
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
                    hasSession -> "已检测到教务登录状态，正在保存会话并同步…"
                    authFormVisible && autoLogin ->
                        "教务登录已过期，请在此页面重新登录；登录成功后会自动继续同步。"
                    authFormVisible ->
                        "请在页面中登录学校统一身份认证；登录成功后会自动读取课表、考试和成绩。"
                    autoLogin -> "正在自动登录教务…若学校要求重新认证，请在此页面完成登录。"
                    loading -> "正在打开学校统一身份认证…"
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
                                val target = url.orEmpty()
                                currentUrl = target
                                if (isAuthHost(target) || isJwcHost(target)) {
                                    if (!keepNotice) errorText = ""
                                }
                            }

                            override fun onPageCommitVisible(view: WebView?, url: String?) {
                                if (isAuthHost(url.orEmpty())) {
                                    view?.evaluateJavascript(CAPTURE_JWC_USERNAME_JS, null)
                                    view?.evaluateJavascript(KEEP_CAS_SESSION_JS, null)
                                }
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                loading = false
                                val target = url.orEmpty()
                                currentUrl = target
                                if (isAuthHost(target)) {
                                    // 学校统一身份认证把这次会话停用了（同一账号在别处登录、或学校踢下线），
                                    // 会直接甩一张 /iam/forbidden?reason=SessionInactivated。这时旧票据已经作废，
                                    // 必须把两边的 Cookie 都清掉，才会回到真正的账号密码表单。
                                    if (isAuthForbiddenPage(target)) {
                                        hasSession = false
                                        blockedPage = false
                                        landedOnJwc = false
                                        if (forbiddenCount[0] < 2) {
                                            forbiddenCount[0] += 1
                                            keepNotice = true
                                            currentOnRejected()
                                            CookieManager.getInstance().let { manager ->
                                                clearHostCookies(manager, JwcClient.AUTH_HOST, AUTH_COOKIE_PATHS)
                                                clearHostCookies(manager, JwcClient.JW_HOST, JW_COOKIE_PATHS)
                                            }
                                            errorText = NOTICE_SESSION_INACTIVATED
                                            view?.loadUrl(loginUrl ?: JwcClient.WEB_LOGIN_URL)
                                        } else {
                                            keepNotice = true
                                            errorText = NOTICE_SESSION_INACTIVATED
                                        }
                                        return
                                    }
                                    view?.evaluateJavascript(CAPTURE_JWC_USERNAME_JS, null)
                                    view?.evaluateJavascript(KEEP_CAS_SESSION_JS, null)
                                    authFormVisible = isAuthLoginPage(target)
                                    blockedPage = false
                                    return
                                }
                                authFormVisible = false
                                if (!isJwcHost(target)) return
                                // 教务对失效会话常直接回“访问受限 / 未授权的访问”的 200 页面，
                                // 这种时候页面上其实没登录，必须退回统一身份认证重新换票。
                                view?.evaluateJavascript(DETECT_BLOCKED_PAGE_JS) { raw ->
                                    val text = raw.orEmpty()
                                    val blocked = BLOCKED_PAGE_MARKERS.any { text.contains(it) }
                                    blockedPage = blocked
                                    if (blocked) {
                                        hasSession = false
                                        landedOnJwc = false
                                        if (bounceCount[0] < 2) {
                                            bounceCount[0] += 1
                                            view?.loadUrl(loginUrl ?: JwcClient.WEB_LOGIN_URL)
                                        } else {
                                            errorText = "教务会话已失效，请点“登录并同步”重新登录。"
                                        }
                                    } else {
                                        landedOnJwc = true
                                        val session = collectSession()
                                        hasSession = session.hasJwcSession()
                                        if (!finished[0] && hasSession) tryFinish()
                                    }
                                }
                            }

                            override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
                                currentUrl = url.orEmpty()
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: android.webkit.WebResourceRequest?,
                                error: android.webkit.WebResourceError?,
                            ) {
                                if (request?.isForMainFrame == true) {
                                    // 入口选错时别把用户丢在超时页：换另一个入口再试一次。
                                    val candidates = loginCandidates.value
                                    if (!fellBackToBackup[0] && candidates.size > 1) {
                                        fellBackToBackup[0] = true
                                        val next = candidates[1]
                                        loginUrl = next
                                        loading = true
                                        errorText = ""
                                        view?.loadUrl(next)
                                        return
                                    }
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
                            // 先把上次登录的 Cookie 放回 WebView，统一身份认证认这张票就会直接放行。
                            restoreSessionCookies(savedSession)
                            view.loadUrl(url)
                        }
                    }
                },
            )

            if (showManualContinue && !finished[0]) {
                Text(
                    text = "已经登录成功但页面停在这里？点这里继续",
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.card)
                        .clickable { tryFinish() }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    color = colors.accent,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center,
                )
            }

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

/** 统一身份认证的登录表单页（而不是已经跳回教务的落地页）。 */
private fun isAuthLoginPage(url: String): Boolean {
    if (!isAuthHost(url)) return false
    val path = runCatching { Uri.parse(url).path }.getOrNull().orEmpty().lowercase()
    return path.contains("login")
}

/** 学校统一身份认证的“会话已停用 / 无权限”页面，旧票据在服务端已经失效。 */
private fun isAuthForbiddenPage(url: String): Boolean {
    if (!isAuthHost(url)) return false
    val path = runCatching { Uri.parse(url).path }.getOrNull().orEmpty().lowercase()
    return path.contains("forbidden") || path.contains("iam/")
}

/** 把某个学校域名下的 Cookie 逐条作废（不用 removeAllCookies，学习通的登录状态得留着）。 */
private fun clearHostCookies(manager: CookieManager, host: String, paths: List<String>) {
    val names = LinkedHashSet<String>()
    for (path in paths) {
        for (scheme in listOf("https", "http")) {
            val header = runCatching { manager.getCookie("$scheme://$host$path") }.getOrNull().orEmpty()
            for (part in header.split(';')) {
                val name = part.substringBefore('=').trim()
                if (name.isNotEmpty()) names.add(name)
            }
        }
    }
    // 学校可能用主机名 Cookie，也可能用 .lzzy.net 的域 Cookie，两种写法都要删干净。
    val variants = listOf("", "; Domain=.lzzy.net", "; Path=/", "; Path=/; Domain=.lzzy.net")
    for (name in names) {
        for (suffix in variants) {
            runCatching { manager.setCookie("https://$host/", "$name=; Max-Age=0$suffix") }
            runCatching { manager.setCookie("http://$host/", "$name=; Max-Age=0$suffix") }
        }
    }
    manager.flush()
}