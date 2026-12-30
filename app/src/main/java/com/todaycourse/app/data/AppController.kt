package com.todaycourse.app.data

import android.content.Context
import android.webkit.CookieManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.todaycourse.app.BuildConfig
import com.todaycourse.app.core.Course
import com.todaycourse.app.core.Grade
import com.todaycourse.app.core.defaultTermStart
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

data class SyncNotice(
    val ok: Boolean,
    val title: String,
    val detail: String,
)

/** Throttles silent auto syncs so opening the app repeatedly does not hammer the school portal. */
object AutoSyncPolicy {
    const val MinIntervalMinutes = 30L

    fun shouldSync(
        enabled: Boolean,
        hasSavedCredentials: Boolean,
        syncing: Boolean,
        lastSyncAt: String,
        now: LocalDateTime = LocalDateTime.now(),
    ): Boolean {
        if (!enabled || !hasSavedCredentials || syncing) return false
        val last = runCatching { LocalDateTime.parse(lastSyncAt) }.getOrNull() ?: return true
        val elapsed = Duration.between(last, now).toMinutes()
        return elapsed >= MinIntervalMinutes || elapsed < 0
    }
}

class AppController(context: Context) {
    private val appContext = context.applicationContext
    private val store = AppStateStore(File(appContext.filesDir, "todaycourse-state.json"))
    private val secureStore = SecureStore(appContext)
    private val jwcClient = JwcClient()
    private val chaoxingClient = ChaoxingGradesClient()
    private val updateClient = UpdateClient()
    private val updateDownloader = UpdateDownloader(appContext)
    private val updateInstaller = UpdateInstaller(appContext)
    private val updateDownloadStore = UpdateDownloadStore(File(appContext.filesDir, "todaycourse-update.json"))
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var updateDownloadJob: Job? = null
    private var updateDownloadId: Long? = null
    private var pendingUpdateFile: File? = null
    private var chaoxingJob: Job? = null

    private val initialSaved = secureStore.readCredentials()
    private val initialChaoxingCookie = secureStore.readChaoxingCookies()
    private val initialJwcSession = secureStore.readJwcSession()

    var state by mutableStateOf(store.load())
        private set

    var savedStudentId by mutableStateOf(
        initialJwcSession?.studentId?.takeIf { it.isNotBlank() } ?: initialSaved?.first.orEmpty()
    )
        private set

    var hasSavedCredentials by mutableStateOf(initialSaved != null)
        private set

    var hasJwcSession by mutableStateOf(initialJwcSession?.hasJwcSession() == true)
        private set

    /** 上次登录留下的 Cookie（可能只剩统一身份认证票据），用于登录页免密恢复。 */
    fun savedJwcSession(): JwcSession? = secureStore.readJwcSession()

    val hasJwcAccount: Boolean
        get() = hasJwcSession || hasSavedCredentials

    var hasChaoxingSession by mutableStateOf(!initialChaoxingCookie.isNullOrBlank())
        private set

    var chaoxingSyncing by mutableStateOf(false)
        private set

    /** Set after a successful timetable sync; the root shows the teacher/classroom prompt once. */
    var courseDetailPromptRequest by mutableStateOf(false)
        private set

    fun consumeCourseDetailPromptRequest() {
        courseDetailPromptRequest = false
    }

    /** Latest local-only Chaoxing sync status shown on the grades page. */
    var chaoxingMessage by mutableStateOf("")
        private set

    var syncing by mutableStateOf(false)
        private set

    /** Result of a background "sync with saved account" run, consumed by the root dialog host. */
    var savedSyncNotice by mutableStateOf<SyncNotice?>(null)
        private set

    fun consumeSavedSyncNotice() {
        savedSyncNotice = null
    }

    /**
     * Set when the saved JWC session is no longer valid. The root screen watches this and opens
     * the login overlay by itself, so the user never has to hunt for the "登录并同步" button.
     */
    var autoLoginRequest by mutableStateOf(false)
        private set

    fun consumeAutoLoginRequest() {
        autoLoginRequest = false
    }

    /** Update check / download state shared by the About page and the Miuix update dialog. */
    var updateState by mutableStateOf(UpdateUiState())
        private set

    /** Result of a manual check (up to date / failure), consumed by the root dialog host. */
    var manualUpdateNotice by mutableStateOf<UpdateNotice?>(null)
        private set

    fun consumeManualUpdateNotice() {
        manualUpdateNotice = null
    }

    init {
        restoreUpdateDownload()
        // 启动时让桌面别名与本地保存的图标选项保持一致（正常一致时不会触发任何系统调用）。
        runCatching { AppIconSwitcher.apply(appContext, state.appIcon) }
    }

    private fun persist(next: AppState) {
        state = next
        runCatching { store.save(next) }
    }

    fun setThemeMode(mode: String) {
        val safe = if (mode == "light" || mode == "dark") mode else "system"
        if (safe != state.themeMode) persist(state.copy(themeMode = safe))
    }

    fun setScheduleTheme(id: String) {
        val safe = ScheduleThemeCatalog.normalize(id)
        if (safe != state.scheduleTheme) persist(state.copy(scheduleTheme = safe))
    }

    /** 底栏界面效果：default 走原 Miuix 底栏，liquid 走 Liquid Glass 底栏。 */
    fun setEffectMode(key: String) {
        val safe = EffectModeKeys.normalize(key)
        if (safe != state.effectMode) persist(state.copy(effectMode = safe))
    }

    /** 桌面应用图标：default 保留原来的蓝色课表图标，new_year 换成红底羊角章的「新岁」图标。 */
    fun setAppIcon(key: String) {
        val safe = AppIconKeys.normalize(key)
        if (safe == state.appIcon) return
        runCatching { AppIconSwitcher.apply(appContext, safe) }
        persist(state.copy(appIcon = safe))
    }

    /** Stores the WebView cookie encrypted on device after the user finishes Chaoxing login. */
    fun saveChaoxingCookie(cookie: String): Boolean {
        val trimmed = cookie.trim()
        if (trimmed.isEmpty()) {
            chaoxingMessage = "没有取得学习通登录会话，请重新登录"
            return false
        }
        if (!secureStore.saveChaoxingCookies(trimmed)) {
            chaoxingMessage = "无法在本机加密保存学习通会话，请重试"
            return false
        }
        hasChaoxingSession = true
        chaoxingMessage = ""
        return true
    }

    /**
     * Pulls Chaoxing study scores with the locally saved session cookie. Results stay in the
     * app's private state file; nothing is uploaded anywhere.
     */
    fun refreshChaoxingGrades() {
        if (chaoxingSyncing) return
        val cookie = secureStore.readChaoxingCookies()
        if (cookie.isNullOrBlank()) {
            hasChaoxingSession = false
            chaoxingMessage = "请先登录学习通"
            return
        }
        chaoxingSyncing = true
        chaoxingMessage = "正在读取学习通成绩…"
        chaoxingJob?.cancel()
        chaoxingJob = appScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { chaoxingClient.fetchGrades(cookie) }.getOrElse {
                    ChaoxingGradeSyncResult(false, emptyList(), "读取学习通成绩失败，请检查网络后重试")
                }
            }
            chaoxingSyncing = false
            if (result.sessionExpired) {
                secureStore.clearChaoxingCookies()
                hasChaoxingSession = false
            }
            chaoxingMessage = result.message
            if (result.ok) {
                val now = LocalDateTime.now().withNano(0).toString()
                val jwcGrades = state.grades.filter { it.source != "chaoxing" }
                persist(
                    state.copy(
                        grades = (result.grades + jwcGrades).sortedWith(gradeOrder),
                        chaoxingGradesUpdatedAt = now,
                    )
                )
            }
        }
    }

    fun clearChaoxingSession() {
        chaoxingJob?.cancel()
        chaoxingJob = null
        chaoxingSyncing = false
        secureStore.clearChaoxingCookies()
        hasChaoxingSession = false
        chaoxingMessage = "已退出学习通"
        persist(
            state.copy(
                grades = state.grades.filter { it.source != "chaoxing" },
                chaoxingGradesUpdatedAt = "",
            )
        )
    }

    fun setShowCourseDetails(enabled: Boolean) {
        if (state.showCourseDetails == enabled && state.courseDetailPromptSeen) return
        persist(state.copy(showCourseDetails = enabled, courseDetailPromptSeen = true))
    }

    fun setShowCourseBar(enabled: Boolean) {
        if (state.showCourseBar == enabled) return
        persist(state.copy(showCourseBar = enabled))
    }

    fun setShowCourseBorder(enabled: Boolean) {
        if (state.showCourseBorder == enabled) return
        persist(state.copy(showCourseBorder = enabled))
    }

    fun dismissCourseDetailPrompt() {
        if (!state.courseDetailPromptSeen) persist(state.copy(courseDetailPromptSeen = true))
    }

    fun setShowExamsInSchedule(enabled: Boolean) {
        if (state.showExamsInSchedule == enabled && state.examSchedulePromptSeen) return
        persist(state.copy(showExamsInSchedule = enabled, examSchedulePromptSeen = true))
    }

    fun dismissExamSchedulePrompt() {
        if (!state.examSchedulePromptSeen) persist(state.copy(examSchedulePromptSeen = true))
    }

    fun setAutoSync(enabled: Boolean) {
        if (state.autoSyncEnabled == enabled) return
        persist(state.copy(autoSyncEnabled = enabled))
        if (enabled) maybeAutoSync()
    }

    fun setAutoLogin(enabled: Boolean) {
        if (state.autoLoginEnabled == enabled) return
        persist(state.copy(autoLoginEnabled = enabled))
    }

    /**
     * 教务会话作废时只丢掉它，统一身份认证票据继续留着——那张票才是下次免密登录的凭据。
     * 只有登录页真的需要重新输密码时，才会被新票据覆盖。
     */
    private fun keepAuthTicket(session: JwcSession) {
        if (session.hasAuthCookie()) {
            secureStore.saveJwcSession(session.withoutJwcSession(), requireJwcSession = false)
        } else {
            secureStore.clearJwcSession()
        }
    }

    /** 免密续期：用保存的统一身份认证票据换一张新的教务会话，成功则直接落盘。 */
    private fun renewSavedSession(expired: JwcSession): JwcSession? {
        val renewed = runCatching { jwcClient.renewSession(expired) }.getOrNull() ?: return null
        secureStore.saveJwcSession(renewed)
        hasJwcSession = true
        if (renewed.studentId.isNotBlank()) savedStudentId = renewed.studentId
        return renewed
    }

    /** Motor feedback is opt-in and stays off until the user turns it on in settings. */
    fun setHapticFeedbackEnabled(enabled: Boolean) {
        if (state.hapticFeedbackEnabled == enabled) return
        persist(state.copy(hapticFeedbackEnabled = enabled))
    }

    fun setAutoUpdateCheckEnabled(enabled: Boolean) {
        if (state.autoUpdateCheckEnabled == enabled) return
        persist(state.copy(autoUpdateCheckEnabled = enabled))
        if (enabled) maybeAutoCheckUpdate()
    }

    /** Silent once-per-day check on launch/resume; never shows a dialog unless an update exists. */
    fun maybeAutoCheckUpdate() {
        if (isUpdateBusy() ||
            updateState.phase == UpdatePhase.Available ||
            updateState.phase == UpdatePhase.NeedsPermission ||
            updateState.phase == UpdatePhase.ReadyToInstall
        ) return
        if (!UpdatePolicy.shouldAutoCheck(
                enabled = state.autoUpdateCheckEnabled,
                lastCheckAt = state.lastUpdateCheckAt,
            )
        ) return
        launchUpdateCheck(manual = false)
    }

    fun checkForUpdate(manual: Boolean = true) {
        if (isUpdateBusy()) return
        if (manual) launchUpdateCheck(manual = true) else maybeAutoCheckUpdate()
    }

    private fun isUpdateBusy(): Boolean =
        updateState.phase == UpdatePhase.Checking ||
            updateState.phase == UpdatePhase.Downloading ||
            updateState.phase == UpdatePhase.Verifying

    private fun launchUpdateCheck(manual: Boolean) {
        if (isUpdateBusy()) return
        updateState = updateState.copy(
            phase = UpdatePhase.Checking,
            message = null,
            progress = null,
            promptVisible = false,
        )
        appScope.launch {
            val latest = withContext(Dispatchers.IO) { updateClient.fetchLatest() }
            val now = LocalDateTime.now().withNano(0).toString()
            persist(state.copy(lastUpdateCheckAt = now))

            if (latest != null && UpdatePolicy.isNewer(latest.versionCode, BuildConfig.VERSION_CODE)) {
                updateState = UpdateUiState(
                    phase = UpdatePhase.Available,
                    info = latest,
                    promptVisible = true,
                )
            } else if (latest != null) {
                updateState = UpdateUiState(phase = UpdatePhase.UpToDate)
                if (manual) {
                    manualUpdateNotice = UpdateNotice(
                        ok = true,
                        title = "已是最新版本",
                        detail = "当前版本 ${BuildConfig.VERSION_NAME} 已是最新。",
                    )
                }
            } else if (manual) {
                updateState = UpdateUiState(
                    phase = UpdatePhase.Failed,
                    message = "无法连接更新服务，请检查网络后重试。",
                )
                manualUpdateNotice = UpdateNotice(
                    ok = false,
                    title = "检查更新失败",
                    detail = "无法连接更新服务，请检查网络后重试。",
                )
            } else {
                updateState = UpdateUiState(phase = UpdatePhase.Idle)
            }
        }
    }

    fun showUpdatePrompt() {
        if (updateState.info != null) updateState = updateState.copy(promptVisible = true)
    }

    private fun restoreUpdateDownload() {
        val record = updateDownloadStore.load() ?: return
        val info = record.info
        val file = updateDownloader.fileFor(info.versionName)
        val snapshot = updateDownloader.snapshot(record.downloadId)
        if (snapshot == null) {
            updateDownloadStore.clear()
            runCatching { file.delete() }
            return
        }
        if (snapshot.status == android.app.DownloadManager.STATUS_FAILED) {
            updateDownloadStore.clear()
            runCatching { file.delete() }
            updateState = UpdateUiState(
                phase = UpdatePhase.Failed,
                info = info,
                message = updateDownloader.failureMessage(snapshot.reason),
                promptVisible = true,
            )
            return
        }
        val completed = snapshot.status == android.app.DownloadManager.STATUS_SUCCESSFUL
        updateDownloadId = record.downloadId
        updateState = UpdateUiState(
            phase = if (completed) UpdatePhase.Verifying else UpdatePhase.Downloading,
            info = info,
            progress = if (completed) 1f else snapshot.progress(info.size),
            promptVisible = !record.background,
            background = record.background,
        )
        launchDownloadJob(info, file, existingId = record.downloadId, autoInstallOnSuccess = false)
    }

    fun dismissUpdatePrompt() {
        when (updateState.phase) {
            UpdatePhase.Downloading, UpdatePhase.Verifying -> moveUpdateDownloadToBackground()
            else -> if (!isUpdateBusy()) updateState = updateState.copy(promptVisible = false)
        }
    }

    fun startUpdateDownload() {
        beginUpdateDownload(background = false)
    }

    /** Starts the DownloadManager task without keeping the update dialog on screen. */
    fun startUpdateDownloadInBackground() {
        beginUpdateDownload(background = true)
    }

    /** Hides the update dialog while the DownloadManager task (and verification) keeps running. */
    fun moveUpdateDownloadToBackground() {
        val info = updateState.info ?: return
        val phase = updateState.phase
        if (phase != UpdatePhase.Downloading && phase != UpdatePhase.Verifying) return
        updateState = updateState.copy(promptVisible = false, background = true)
        updateDownloadId?.let { id ->
            updateDownloadStore.save(UpdateDownloadRecord(id, info, background = true))
        }
    }

    private fun beginUpdateDownload(background: Boolean) {
        val info = updateState.info ?: return
        if (isUpdateBusy()) return

        updateDownloadJob?.cancel()
        updateDownloadId?.let { updateDownloader.cancel(it) }
        updateDownloadId = null
        pendingUpdateFile = null
        updateDownloadStore.clear()
        updateDownloader.cleanup()
        updateState = UpdateUiState(
            phase = UpdatePhase.Downloading,
            info = info,
            progress = 0f,
            promptVisible = !background,
            background = background,
        )

        val file = updateDownloader.fileFor(info.versionName)
        launchDownloadJob(info, file, existingId = null, autoInstallOnSuccess = !background)
    }

    private fun launchDownloadJob(
        info: UpdateInfo,
        file: File,
        existingId: Long?,
        autoInstallOnSuccess: Boolean,
    ) {
        updateDownloadJob = appScope.launch {
            var pendingId = existingId
            for (url in info.apkUrls) {
                var activeId: Long? = pendingId
                try {
                    val id = pendingId ?: updateDownloader.enqueue(url, file).also { newId ->
                        activeId = newId
                        updateDownloadId = newId
                        updateDownloadStore.save(
                            UpdateDownloadRecord(newId, info, background = updateState.background)
                        )
                    }
                    pendingId = null
                    activeId = id
                    updateDownloadId = id
                    updateDownloader.await(id, file, info.size) { progress ->
                        if (updateState.phase == UpdatePhase.Downloading) {
                            updateState = updateState.copy(progress = progress)
                        }
                    }
                    updateState = updateState.copy(phase = UpdatePhase.Verifying, progress = 1f)

                    val verifyError = withContext(Dispatchers.IO) {
                        updateInstaller.verifyArchive(file, info, BuildConfig.VERSION_CODE)
                    }
                    val stayInBackground = updateState.background
                    updateDownloadId = null
                    updateDownloadStore.clear()
                    if (verifyError != null) {
                        runCatching { file.delete() }
                        pendingUpdateFile = null
                        updateState = UpdateUiState(
                            phase = UpdatePhase.Failed,
                            info = info,
                            message = verifyError,
                            promptVisible = true,
                        )
                        return@launch
                    }
                    pendingUpdateFile = file
                    if (autoInstallOnSuccess && !stayInBackground) {
                        installDownloadedUpdate()
                    } else {
                        updateState = UpdateUiState(
                            phase = UpdatePhase.ReadyToInstall,
                            info = info,
                            promptVisible = true,
                            background = stayInBackground,
                        )
                    }
                    return@launch
                } catch (e: CancellationException) {
                    activeId?.let { updateDownloader.cancel(it) }
                    throw e
                } catch (_: Exception) {
                    activeId?.let { updateDownloader.cancel(it) }
                    updateDownloadId = null
                    updateDownloadStore.clear()
                    runCatching { file.delete() }
                }
            }
            updateDownloadStore.clear()
            updateState = UpdateUiState(
                phase = UpdatePhase.Failed,
                info = info,
                message = "下载失败，请检查网络或稍后重试。",
                promptVisible = true,
            )
        }
    }

    fun cancelUpdateDownload() {
        val info = updateState.info ?: return
        val id = updateDownloadId
        updateDownloadId = null
        updateDownloadJob?.cancel()
        updateDownloadJob = null
        id?.let { updateDownloader.cancel(it) }
        updateDownloadStore.clear()
        runCatching { updateDownloader.fileFor(info.versionName).delete() }
        pendingUpdateFile = null
        updateState = UpdateUiState(
            phase = UpdatePhase.Available,
            info = info,
            promptVisible = true,
        )
    }

    /** Called after a download is verified, from the About page or the update dialog. */
    fun installDownloadedUpdate() {
        val info = updateState.info ?: return
        val file = pendingUpdateFile
        if (file == null || !file.exists()) {
            pendingUpdateFile = null
            updateState = UpdateUiState(
                phase = UpdatePhase.Failed,
                info = info,
                message = "安装包不存在，请重新下载。",
                promptVisible = true,
            )
            return
        }
        if (!updateInstaller.canInstall()) {
            updateState = updateState.copy(
                phase = UpdatePhase.NeedsPermission,
                message = "需要允许 TodayCourse 安装未知来源应用。",
                promptVisible = true,
            )
            return
        }
        val error = updateInstaller.install(file)
        if (error != null) {
            updateState = UpdateUiState(
                phase = UpdatePhase.Failed,
                info = info,
                message = error,
                promptVisible = true,
            )
        } else {
            updateState = updateState.copy(
                phase = UpdatePhase.ReadyToInstall,
                message = null,
                promptVisible = false,
                background = false,
            )
        }
    }

    fun openInstallPermission() {
        if (updateState.info == null) return
        updateState = updateState.copy(
            phase = UpdatePhase.NeedsPermission,
            message = "需要允许 TodayCourse 安装未知来源应用。",
            promptVisible = false,
        )
        updateInstaller.openInstallSettings()
    }

    /** When returning from the system "install unknown apps" screen, continue if granted. */
    fun resumePendingInstall() {
        if (updateState.phase != UpdatePhase.NeedsPermission) return
        if (updateInstaller.canInstall()) installDownloadedUpdate()
    }

    fun setRememberCredentials(remember: Boolean) {
        if (remember) {
            persist(state.copy(rememberCredentials = true))
        } else {
            secureStore.clearCredentials()
            hasSavedCredentials = false
            savedStudentId = ""
            persist(state.copy(rememberCredentials = false))
        }
    }

    /** Stores the CAS/JWC session cookies captured by the school login WebView. */
    fun saveJwcSession(session: JwcSession): Boolean {
        val student = session.studentId.trim().ifBlank { savedStudentId }.take(32)
        val next = session.copy(studentId = student)
        if (!next.hasJwcSession()) return false
        if (!secureStore.saveJwcSession(next)) return false
        hasJwcSession = true
        savedStudentId = student
        // The new WebView flow no longer needs the encrypted password.
        secureStore.clearCredentials()
        hasSavedCredentials = false
        persist(state.copy(rememberCredentials = false))
        return true
    }

    fun setTerm(academicYear: Int, autumn: Boolean) {
        // 教务给过这一学期的第 1 周就沿用教务的，没给过才退回本地推算。
        val fromJwc = jwcTermStartFor(academicYear, autumn)
        val start = fromJwc ?: runCatching { defaultTermStartFor(academicYear, autumn) }.getOrNull()
        persist(
            state.copy(
                termYear = academicYear,
                termAutumn = autumn,
                termStart = start ?: state.termStart,
                termStartSource = if (fromJwc != null) "jwc" else "local",
            )
        )
    }

    /** Sets week 1 Monday; any date within a week snaps back to that week's Monday. */
    fun setTermStart(dateIso: String) {
        val monday = normalizeToMonday(dateIso) ?: return
        persist(state.copy(termStart = monday, termStartSource = "local"))
    }

    fun shiftTermStart(weeks: Int) {
        val base = normalizeToMonday(state.termStart)
            ?: normalizeToMonday(defaultTermStart(LocalDate.now().toString()))
            ?: return
        val shifted = LocalDate.parse(base).plusWeeks(weeks.toLong())
        persist(state.copy(termStart = shifted.toString(), termStartSource = "local"))
    }

    fun resetTermStart() {
        val fromJwc = jwcTermStartFor(state.termYear, state.termAutumn)
        val selected = fromJwc ?: runCatching { defaultTermStartFor(state.termYear, state.termAutumn) }.getOrNull()
        val fallback = selected?.takeIf { it.isNotBlank() }
            ?: defaultTermStart(LocalDate.now().toString())
        if (fallback.isNotBlank()) {
            persist(state.copy(termStart = fallback, termStartSource = if (fromJwc != null) "jwc" else "local"))
        }
    }

    /** 教务上次同步给出的、该学期的第 1 周周一；学期或学年对不上就返回 null。 */
    private fun jwcTermStartFor(year: Int, autumn: Boolean): String? {
        if (state.jwcClockYear != year || state.jwcClockAutumn != autumn) return null
        return state.jwcTermStart.takeIf { it.isNotBlank() }
    }

    /**
     * Week-1 Monday for an academic term: the Monday on or before 9/1 (autumn) or 3/1 of the
     * following year (spring), matching the school calendar closely enough to land "this week" right.
     */
    private fun defaultTermStartFor(year: Int, autumn: Boolean): String {
        if (year <= 0) error("invalid academic year")
        val anchor = if (autumn) LocalDate.of(year, 9, 1) else LocalDate.of(year + 1, 3, 1)
        return anchor.minusDays((anchor.dayOfWeek.value - 1).toLong()).toString()
    }

    fun deleteAllCourses() {
        persist(state.copy(courses = emptyList()))
    }

    fun deleteAllExams() {
        persist(state.copy(exams = emptyList()))
    }

    fun deleteAllGrades() {
        persist(state.copy(grades = emptyList()))
    }

    /**
     * 学校把这次会话停用了（同一账号在别处登录、或被踢下线）时调用：
     * 只丢掉本机保存的教务会话，课程、考试、成绩等本地数据一律不动。
     */
    fun forgetJwcSession() {
        secureStore.clearJwcSession()
        hasJwcSession = false
    }

    fun clearLoginInfo() {
        secureStore.clearCredentials()
        secureStore.clearJwcSession()
        hasSavedCredentials = false
        hasJwcSession = false
        savedStudentId = ""
        runCatching {
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
        }
        persist(state.copy(rememberCredentials = false))
    }

    fun clearAllData() {
        updateDownloadJob?.cancel()
        updateDownloadJob = null
        updateDownloadId?.let { updateDownloader.cancel(it) }
        updateDownloadId = null
        pendingUpdateFile = null
        updateDownloadStore.clear()
        updateDownloader.cleanup()
        updateState = UpdateUiState()
        manualUpdateNotice = null
        courseDetailPromptRequest = false
        chaoxingJob?.cancel()
        chaoxingJob = null

        secureStore.wipeAll()
        runCatching {
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
        }
        hasSavedCredentials = false
        hasJwcSession = false
        savedStudentId = ""
        hasChaoxingSession = false
        chaoxingSyncing = false
        chaoxingMessage = ""
        val today = LocalDate.now()
        val (year, autumn) = autoTermFor(today)
        val fresh = AppState(
            termStart = defaultTermStart(today.toString()).ifBlank { AppStateStore.fallbackTermStart(today) },
            termYear = year,
            termAutumn = autumn,
            themeMode = "system",
            scheduleTheme = ScheduleThemeCatalog.DefaultId,
            rememberCredentials = false,
        )
        store.wipe()
        state = fresh
        runCatching { store.save(fresh) }
        // 清除本地数据也把桌面图标还原成默认样式。
        runCatching { AppIconSwitcher.apply(appContext, AppIconKeys.Default) }
    }

    private fun normalizeToMonday(dateIso: String): String? {
        return runCatching {
            val date = LocalDate.parse(dateIso)
            date.minusDays((date.dayOfWeek.value - 1).toLong()).toString()
        }.getOrNull()
    }

    suspend fun sync(studentIdInput: String, passwordInput: String, remember: Boolean): SyncNotice {
        if (syncing) return SyncNotice(false, "正在同步", "上一次同步还没有结束，请稍候。")

        val studentId = studentIdInput.trim()
        val password = passwordInput.ifEmpty {
            val saved = secureStore.readCredentials()
            if (saved != null && saved.first == studentId) saved.second else ""
        }
        if (studentId.isEmpty()) return SyncNotice(false, "请填写学号", "请输入教务系统的学号。")
        if (password.isEmpty()) {
            val detail = if (hasSavedCredentials && savedStudentId.isNotEmpty() && studentId != savedStudentId) {
                "更换学号后需要重新输入密码。"
            } else {
                "请输入教务系统的密码。"
            }
            return SyncNotice(false, "请填写密码", detail)
        }

        syncing = true
        return try {
            val payload = withContext(Dispatchers.IO) {
                jwcClient.sync(studentId, password, state.termYear, state.termAutumn)
            }
            applyPayload(payload, studentId, password, remember)
        } catch (e: CancellationException) {
            throw e
        } catch (e: JwcException) {
            val message = e.message.orEmpty()
            if (message.contains("412")) {
                recordFailure("教务登录入口需要网页校验，请点“登录并同步”通过学校统一身份认证登录。")
            } else {
                recordFailure(message.ifBlank { "请稍后重试" })
            }
        } catch (e: Exception) {
            recordFailure("同步时出现异常，请稍后重试。")
        } finally {
            syncing = false
        }
    }

    suspend fun syncWithSession(session: JwcSession? = null): SyncNotice {
        if (syncing) return SyncNotice(false, "正在同步", "上一次同步还没有结束，请稍候。")
        val active = session ?: secureStore.readJwcSession()
            ?: return SyncNotice(false, "还没有登录教务", "请先点“登录并同步”通过学校统一身份认证登录。")
        syncing = true
        return try {
            val payload = withContext(Dispatchers.IO) {
                jwcClient.syncWithSession(active, state.termYear, state.termAutumn)
            }
            val parts = listOf(payload.courses, payload.exams, payload.grades)
            val loginExpired = parts.all { it is PartResult.Failed && it.message.contains("重新登录") }
            if (loginExpired) {
                // 教务会话过期：先用统一身份认证票据免密换一张，换到了就接着把这次同步做完。
                val renewed = withContext(Dispatchers.IO) { renewSavedSession(active) }
                val retried = renewed?.let { fresh ->
                    withContext(Dispatchers.IO) {
                        runCatching { jwcClient.syncWithSession(fresh, state.termYear, state.termAutumn) }.getOrNull()
                    }
                }
                val retriedParts = retried?.let { listOf(it.courses, it.exams, it.grades) }
                if (retried != null && retriedParts?.any { it is PartResult.Ok } == true) {
                    applySessionPayload(retried)
                } else {
                    keepAuthTicket(renewed ?: active)
                    hasJwcSession = false
                    autoLoginRequest = state.autoLoginEnabled
                    recordFailure("教务登录会话已过期，正在自动重新登录。")
                }
            } else {
                applySessionPayload(payload)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: JwcException) {
            recordFailure(e.message ?: "请稍后重试")
        } catch (e: Exception) {
            recordFailure("同步时出现异常，请稍后重试。")
        } finally {
            syncing = false
        }
    }

    suspend fun syncSaved(): SyncNotice {
        if (syncing) return SyncNotice(false, "正在同步", "上一次同步还没有结束，请稍候。")
        val session = secureStore.readJwcSession()
        if (session != null && session.hasJwcSession()) return syncWithSession(session)
        val saved = secureStore.readCredentials()
        if (saved != null) return sync(saved.first, saved.second, remember = true)
        if (session?.hasAuthCookie() == true) {
            autoLoginRequest = state.autoLoginEnabled
            return SyncNotice(false, "正在自动登录", "教务会话已过期，正在用上次的登录凭据自动重新登录。")
        }
        return SyncNotice(false, "还没有登录教务", "请先点“登录并同步”通过学校统一身份认证登录。")
    }

    /**
     * Runs in an app-scoped coroutine so switching tabs or rotating does not cancel the sync.
     * The result is surfaced through [savedSyncNotice].
     */
    fun startSavedSync() {
        if (syncing) return
        appScope.launch {
            savedSyncNotice = syncSaved()
        }
    }

    /**
     * Silent auto sync when the app opens or returns to the foreground.
     * Runs at most once every [AutoSyncPolicy.MinIntervalMinutes] and only with saved credentials.
     * The result is written to the local state and surfaced in Settings instead of a dialog.
     */
    fun maybeAutoSync() {
        if (!AutoSyncPolicy.shouldSync(
                enabled = state.autoSyncEnabled,
                hasSavedCredentials = hasJwcAccount,
                syncing = syncing,
                lastSyncAt = state.lastSyncAt,
            )
        ) return
        appScope.launch {
            if (!AutoSyncPolicy.shouldSync(
                    enabled = state.autoSyncEnabled,
                    hasSavedCredentials = hasJwcAccount,
                    syncing = syncing,
                    lastSyncAt = state.lastSyncAt,
                )
            ) return@launch
            syncSaved()
        }
    }

    /**
     * Runs once per app launch. 先用一次请求探活教务会话；过期了就尝试用统一身份认证票据
     * 免密换新会话（成功则完全不打扰用户），实在换不到才把登录页弹出来。
     */
    fun ensureLaunchSession() {
        if (!state.autoLoginEnabled) return
        if (syncing) return
        val session = secureStore.readJwcSession() ?: return
        if (!session.hasJwcSession()) {
            // 上次只留下了统一身份认证票据：直接走免密续期，成功就不用打扰用户。
            appScope.launch {
                val renewed = withContext(Dispatchers.IO) {
                    runCatching { jwcClient.renewSession(session) }.getOrNull()
                }
                if (renewed != null) {
                    secureStore.saveJwcSession(renewed)
                    hasJwcSession = true
                    if (renewed.studentId.isNotBlank()) savedStudentId = renewed.studentId
                    startSavedSync()
                } else {
                    autoLoginRequest = true
                }
            }
            return
        }
        appScope.launch {
            val probe = withContext(Dispatchers.IO) { jwcClient.checkSession(session) }
            if (probe == JwcSessionState.EXPIRED) {
                val renewed = withContext(Dispatchers.IO) {
                    runCatching { jwcClient.renewSession(session) }.getOrNull()
                }
                if (renewed != null) {
                    secureStore.saveJwcSession(renewed)
                    hasJwcSession = true
                    if (renewed.studentId.isNotBlank()) savedStudentId = renewed.studentId
                    startSavedSync()
                } else {
                    keepAuthTicket(session)
                    hasJwcSession = false
                    autoLoginRequest = true
                }
            }
        }
    }

    /** 仅调试包使用：模拟教务会话过期，验证“免密自动登录”是否真的能接上。 */
    fun debugExpireJwcSession(): String {
        val session = secureStore.readJwcSession() ?: return "no-session"
        keepAuthTicket(session)
        hasJwcSession = false
        autoLoginRequest = state.autoLoginEnabled
        return "expired authCookie=${session.hasAuthCookie()}"
    }

    /** 仅调试包使用：只报告已保存的 Cookie 名称（不含值），确认统一身份认证票据有没有被拿到。 */
    fun debugCookieNames(): String {
        val session = secureStore.readJwcSession() ?: return "no-session"
        fun names(header: String) = header.split(';')
            .map { it.trim().substringBefore('=') }
            .filter { it.isNotBlank() }
            .joinToString(",")
        return "auth=[${names(session.authCookie)}] jw=[${names(session.jwCookie)}]"
    }

    private data class MergedPayload(
        val next: AppState,
        val status: String,
        val message: String,
        val coursesSynced: Boolean,
    )

    private fun mergePayload(payload: SyncPayload): MergedPayload {
        val failed = ArrayList<Pair<String, String>>()
        val updatedLabels = ArrayList<String>()
        var next = state

        var coursesSynced = false
        when (val part = payload.courses) {
            is PartResult.Ok -> {
                // Remote data replaces synced courses; courses added by hand stay untouched.
                val manual = next.courses.filter { it.source == "manual" && part.data.none { remote -> remote.id == it.id } }
                next = next.copy(courses = (part.data + manual).sortedWith(courseOrder))
                updatedLabels.add("课表 ${part.data.size} 门")
                coursesSynced = part.data.isNotEmpty()
            }
            is PartResult.Failed -> failed.add("课表" to part.message)
        }
        when (val part = payload.exams) {
            is PartResult.Ok -> {
                next = next.copy(exams = part.data)
                updatedLabels.add("考试 ${part.data.size} 场")
            }
            is PartResult.Failed -> failed.add("考试" to part.message)
        }
        when (val part = payload.grades) {
            is PartResult.Ok -> {
                next = next.copy(grades = part.data)
                updatedLabels.add("成绩 ${part.data.size} 条")
            }
            is PartResult.Failed -> failed.add("成绩" to part.message)
        }

        // 教务「按周次课表」页直接给了每周的起止日期，第 1 周从哪天开始就照抄教务；
        // 页面没给日期表时，才退回按当前第 N 周反推。
        payload.clock?.let { clock ->
            if (clock.year == next.termYear && clock.autumn == next.termAutumn) {
                val fallback = run {
                    val today = LocalDate.now()
                    val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
                    monday.minusWeeks((clock.currentWeek - 1).toLong()).toString()
                }
                val start = clock.firstWeekStart.takeIf { it.isNotBlank() } ?: fallback
                next = next.copy(
                    termStart = start,
                    termStartSource = "jwc",
                    jwcClockYear = clock.year,
                    jwcClockAutumn = clock.autumn,
                    jwcClockWeek = clock.currentWeek,
                    jwcTermStart = start,
                    jwcFirstWeekEnd = clock.firstWeekEnd,
                )
            }
        }

        val status = when {
            failed.isEmpty() -> "success"
            updatedLabels.isEmpty() -> "failed"
            else -> "partial"
        }
        val message = when {
            failed.isEmpty() -> "已更新${updatedLabels.joinToString("、")}。"
            updatedLabels.isEmpty() -> "本次没有更新数据：${failed.joinToString("；") { "${it.first}：${it.second}" }}"
            else -> "已更新${updatedLabels.joinToString("、")}；" +
                failed.joinToString("；") { "${it.first}未更新：${it.second}" }
        }
        return MergedPayload(next, status, message, coursesSynced)
    }

    private fun commitPayload(
        merged: MergedPayload,
        rememberCredentials: Boolean,
        saveWarning: String? = null,
    ): SyncNotice {
        val now = LocalDateTime.now().withNano(0).toString()
        val next = merged.next.copy(
            lastSyncAt = now,
            lastSyncMessage = merged.message,
            lastSyncStatus = merged.status,
            rememberCredentials = rememberCredentials && saveWarning == null,
        )
        persist(next)
        if (merged.coursesSynced && !next.courseDetailPromptSeen) {
            courseDetailPromptRequest = true
        }

        val detail = buildString {
            append(merged.message)
            if (saveWarning != null) append(" 另外，$saveWarning。")
        }
        return when {
            merged.status == "success" && saveWarning == null -> SyncNotice(true, "同步完成", detail)
            merged.status == "failed" -> SyncNotice(false, "同步未完成", detail)
            else -> SyncNotice(
                merged.status == "partial",
                if (merged.status == "partial") "部分同步完成" else "同步完成",
                detail,
            )
        }
    }

    private fun applyPayload(
        payload: SyncPayload,
        studentId: String,
        password: String,
        remember: Boolean,
    ): SyncNotice {
        val merged = mergePayload(payload)

        // Credentials were accepted by CAS. Persist or forget them according to the user's choice.
        var saveWarning: String? = null
        if (remember) {
            try {
                secureStore.saveCredentials(studentId, password)
                hasSavedCredentials = true
                savedStudentId = studentId
            } catch (e: SecureStoreException) {
                secureStore.clearCredentials()
                hasSavedCredentials = false
                savedStudentId = ""
                saveWarning = e.message ?: "登录信息未能保存"
            }
        } else {
            secureStore.clearCredentials()
            hasSavedCredentials = false
            savedStudentId = ""
        }
        return commitPayload(merged, rememberCredentials = remember, saveWarning = saveWarning)
    }

    private fun applySessionPayload(payload: SyncPayload): SyncNotice =
        commitPayload(mergePayload(payload), rememberCredentials = false)

    private fun recordFailure(message: String): SyncNotice {
        val now = LocalDateTime.now().withNano(0).toString()
        persist(state.copy(lastSyncAt = now, lastSyncMessage = message, lastSyncStatus = "failed"))
        return SyncNotice(false, "同步失败", message)
    }

    companion object {
        private val courseOrder = compareBy<Course>(
            { it.day }, { it.startPeriod }, { it.endPeriod }, { it.name }, { it.id }
        )
        private val gradeOrder = compareBy<Grade>(
            { if (it.source == "chaoxing") 1 else 0 },
            { it.name },
            { it.id },
        )
    }
}