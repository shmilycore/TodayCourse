package com.todaycourse.app.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.todaycourse.app.core.Course
import com.todaycourse.app.core.defaultTermStart
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime

data class SyncNotice(
    val ok: Boolean,
    val title: String,
    val detail: String,
)

class AppController(context: Context) {
    private val appContext = context.applicationContext
    private val store = AppStateStore(File(appContext.filesDir, "todaycourse-state.json"))
    private val secureStore = SecureStore(appContext)
    private val jwcClient = JwcClient()
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val initialSaved = secureStore.readCredentials()

    var state by mutableStateOf(store.load())
        private set

    var savedStudentId by mutableStateOf(initialSaved?.first.orEmpty())
        private set

    var hasSavedCredentials by mutableStateOf(initialSaved != null)
        private set

    var syncing by mutableStateOf(false)
        private set

    /** Result of a background "sync with saved account" run, consumed by the root dialog host. */
    var savedSyncNotice by mutableStateOf<SyncNotice?>(null)
        private set

    fun consumeSavedSyncNotice() {
        savedSyncNotice = null
    }

    private fun persist(next: AppState) {
        state = next
        runCatching { store.save(next) }
    }

    fun setThemeMode(mode: String) {
        val safe = if (mode == "light" || mode == "dark") mode else "system"
        if (safe != state.themeMode) persist(state.copy(themeMode = safe))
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

    fun setTerm(academicYear: Int, autumn: Boolean) {
        persist(state.copy(termYear = academicYear, termAutumn = autumn))
    }

    /** Sets week 1 Monday; any date within a week snaps back to that week's Monday. */
    fun setTermStart(dateIso: String) {
        val monday = normalizeToMonday(dateIso) ?: return
        persist(state.copy(termStart = monday))
    }

    fun shiftTermStart(weeks: Int) {
        val base = normalizeToMonday(state.termStart)
            ?: normalizeToMonday(defaultTermStart(LocalDate.now().toString()))
            ?: return
        val shifted = LocalDate.parse(base).plusWeeks(weeks.toLong())
        persist(state.copy(termStart = shifted.toString()))
    }

    fun resetTermStart() {
        val fallback = defaultTermStart(LocalDate.now().toString())
        if (fallback.isNotBlank()) persist(state.copy(termStart = fallback))
    }

    fun saveCourse(course: Course) {
        val normalized = course.copy(
            name = course.name.trim(),
            teacher = course.teacher.trim(),
            room = course.room.trim(),
            weeks = course.weeks.trim(),
            note = course.note.trim(),
            colorIndex = Math.floorMod(course.colorIndex, 6),
        )
        val next = state.courses.filterNot { it.id == normalized.id } + normalized
        persist(state.copy(courses = next.sortedWith(courseOrder)))
    }

    fun deleteCourse(id: String) {
        persist(state.copy(courses = state.courses.filterNot { it.id == id }))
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

    fun clearLoginInfo() {
        secureStore.clearCredentials()
        hasSavedCredentials = false
        savedStudentId = ""
        persist(state.copy(rememberCredentials = false))
    }

    fun clearAllData() {
        secureStore.wipeAll()
        hasSavedCredentials = false
        savedStudentId = ""
        val today = LocalDate.now()
        val (year, autumn) = autoTermFor(today)
        val fresh = AppState(
            termStart = defaultTermStart(today.toString()).ifBlank { AppStateStore.fallbackTermStart(today) },
            termYear = year,
            termAutumn = autumn,
            themeMode = "system",
            rememberCredentials = false,
        )
        store.wipe()
        state = fresh
        runCatching { store.save(fresh) }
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
            recordFailure(e.message ?: "请稍后重试")
        } catch (e: Exception) {
            recordFailure("同步时出现异常，请稍后重试。")
        } finally {
            syncing = false
        }
    }

    suspend fun syncSaved(): SyncNotice {
        if (syncing) return SyncNotice(false, "正在同步", "上一次同步还没有结束，请稍候。")
        val saved = secureStore.readCredentials()
            ?: return SyncNotice(false, "还没有保存登录信息", "请先登录教务并同步一次。")
        return sync(saved.first, saved.second, remember = true)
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

    private fun applyPayload(
        payload: SyncPayload,
        studentId: String,
        password: String,
        remember: Boolean,
    ): SyncNotice {
        val now = LocalDateTime.now().withNano(0).toString()
        val failed = ArrayList<Pair<String, String>>()
        val updatedLabels = ArrayList<String>()
        var next = state

        when (val part = payload.courses) {
            is PartResult.Ok -> {
                // Remote data replaces synced courses; courses added by hand stay untouched.
                val manual = next.courses.filter { it.source == "manual" && part.data.none { remote -> remote.id == it.id } }
                next = next.copy(courses = (part.data + manual).sortedWith(courseOrder))
                updatedLabels.add("课表 ${part.data.size} 门")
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

        next = next.copy(
            lastSyncAt = now,
            lastSyncMessage = message,
            lastSyncStatus = status,
            rememberCredentials = remember && saveWarning == null,
        )
        persist(next)

        val detail = buildString {
            append(message)
            if (saveWarning != null) append(" 另外，$saveWarning。")
        }
        return when {
            status == "success" && saveWarning == null -> SyncNotice(true, "同步完成", detail)
            status == "failed" -> SyncNotice(false, "同步未完成", detail)
            else -> SyncNotice(status == "partial", if (status == "partial") "部分同步完成" else "同步完成", detail)
        }
    }

    private fun recordFailure(message: String): SyncNotice {
        val now = LocalDateTime.now().withNano(0).toString()
        persist(state.copy(lastSyncAt = now, lastSyncMessage = message, lastSyncStatus = "failed"))
        return SyncNotice(false, "同步失败", message)
    }

    companion object {
        private val courseOrder = compareBy<Course>(
            { it.day }, { it.startPeriod }, { it.endPeriod }, { it.name }, { it.id }
        )
    }
}