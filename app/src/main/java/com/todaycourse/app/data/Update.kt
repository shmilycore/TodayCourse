package com.todaycourse.app.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.todaycourse.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.time.Duration
import java.time.LocalDateTime
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Zero-backend update sources. The static manifest lives in the repository root and is served
 * by Gitee raw (primary for mainland networks), GitHub raw and jsDelivr; the GitHub Releases API
 * is a last-resort fallback when the manifest has not been published yet. Nothing is uploaded
 * and no device identifier is sent.
 */
object UpdateConfig {
    const val GiteeManifestUrl = "https://gitee.com/starrycore/today-course/raw/main/update.json"
    const val GiteeManifestMasterUrl = "https://gitee.com/starrycore/today-course/raw/master/update.json"
    const val ManifestUrl = "https://raw.githubusercontent.com/shmilycore/TodayCourse/main/update.json"
    const val ManifestMirrorUrl = "https://cdn.jsdelivr.net/gh/shmilycore/TodayCourse@main/update.json"
    const val LatestReleasesApi = "https://api.github.com/repos/shmilycore/TodayCourse/releases?per_page=1"
    const val ReleasePageUrl = "https://github.com/shmilycore/TodayCourse/releases/latest"

    /** Manifest probe order: Gitee first (main + master), then GitHub raw, then jsDelivr. */
    val ManifestUrls = listOf(
        GiteeManifestUrl,
        GiteeManifestMasterUrl,
        ManifestUrl,
        ManifestMirrorUrl,
    )
}

data class UpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrls: List<String>,
    val sha256: String?,
    val size: Long?,
    val changelog: List<String>,
    val publishedAt: String = "",
)

data class UpdateNotice(
    val ok: Boolean,
    val title: String,
    val detail: String,
)

enum class UpdatePhase {
    Idle,
    Checking,
    UpToDate,
    Available,
    Downloading,
    Verifying,
    NeedsPermission,
    ReadyToInstall,
    Failed,
}

data class UpdateUiState(
    val phase: UpdatePhase = UpdatePhase.Idle,
    val info: UpdateInfo? = null,
    val progress: Float? = null,
    val message: String? = null,
    val promptVisible: Boolean = false,
    val background: Boolean = false,
)

/** Persisted DownloadManager task so a background update survives process death. */
data class UpdateDownloadRecord(
    val downloadId: Long,
    val info: UpdateInfo,
    val background: Boolean,
)

object UpdateDownloadRecordCodec {
    fun encode(record: UpdateDownloadRecord): String {
        val info = record.info
        val root = JSONObject()
        root.put("downloadId", record.downloadId)
        root.put("background", record.background)
        root.put("versionCode", info.versionCode)
        root.put("versionName", info.versionName)
        root.put("apkUrls", JSONArray().apply { info.apkUrls.forEach { put(it) } })
        root.put("sha256", info.sha256 ?: "")
        root.put("size", info.size ?: 0L)
        root.put("changelog", JSONArray().apply { info.changelog.forEach { put(it) } })
        root.put("publishedAt", info.publishedAt)
        return root.toString()
    }

    fun decode(text: String): UpdateDownloadRecord? {
        return try {
            val root = JSONObject(text)
            val downloadId = root.optLong("downloadId", 0L)
            val versionCode = root.optInt("versionCode", 0)
            val versionName = root.optString("versionName").trim()
            if (downloadId <= 0L || versionCode <= 0 || versionName.isEmpty()) return null
            val urls = ArrayList<String>()
            root.optJSONArray("apkUrls")?.let { array ->
                for (i in 0 until array.length()) {
                    val url = array.optString(i).trim()
                    if (url.startsWith("https://")) urls.add(url)
                }
            }
            if (urls.isEmpty()) return null
            val info = UpdateInfo(
                versionCode = versionCode,
                versionName = versionName,
                apkUrls = urls,
                sha256 = root.optString("sha256").trim().lowercase().takeIf { it.isNotEmpty() },
                size = root.optLong("size", 0L).takeIf { it > 0L },
                changelog = UpdateManifestParser.parseManifestChangelog(root.opt("changelog")),
                publishedAt = root.optString("publishedAt").trim(),
            )
            UpdateDownloadRecord(
                downloadId = downloadId,
                info = info,
                background = root.optBoolean("background", false),
            )
        } catch (_: Exception) {
            null
        }
    }
}

class UpdateDownloadStore(private val file: File) {
    fun load(): UpdateDownloadRecord? =
        if (file.exists()) runCatching { UpdateDownloadRecordCodec.decode(file.readText()) }.getOrNull() else null

    fun save(record: UpdateDownloadRecord) {
        runCatching {
            file.parentFile?.mkdirs()
            val tmp = File(file.parentFile, "${file.name}.tmp")
            tmp.writeText(UpdateDownloadRecordCodec.encode(record))
            if (!tmp.renameTo(file)) {
                file.delete()
                if (!tmp.renameTo(file)) {
                    file.writeText(UpdateDownloadRecordCodec.encode(record))
                    tmp.delete()
                }
            }
        }
    }

    fun clear() {
        runCatching { file.delete() }
        runCatching { File(file.parentFile, "${file.name}.tmp").delete() }
    }
}

object UpdateVersion {
    // 1.0.0.4 -> 10004, 1.0.1.0 -> 10100. Keep this aligned with app/build.gradle.kts versionCode.
    private val tagPattern = Regex("^[vV]?(\\d+)\\.(\\d+)\\.(\\d+)(?:\\.(\\d+))?(?:[-+.].*)?$")

    fun versionCodeFromTag(tag: String): Int? {
        val match = tagPattern.matchEntire(tag.trim()) ?: return null
        val major = match.groupValues[1].toIntOrNull() ?: return null
        val minor = match.groupValues[2].toIntOrNull() ?: return null
        val patch = match.groupValues[3].toIntOrNull() ?: return null
        val fourth = match.groupValues[4].toIntOrNull() ?: 0
        return major * 10000 + minor * 1000 + patch * 100 + fourth
    }
}

object UpdatePolicy {
    const val MinIntervalHours = 24L

    fun shouldAutoCheck(
        enabled: Boolean,
        lastCheckAt: String,
        now: LocalDateTime = LocalDateTime.now(),
    ): Boolean {
        if (!enabled) return false
        val last = runCatching { LocalDateTime.parse(lastCheckAt) }.getOrNull() ?: return true
        val elapsed = Duration.between(last, now).toMinutes()
        return elapsed >= MinIntervalHours * 60 || elapsed < 0
    }

    fun isNewer(remoteVersionCode: Int, currentVersionCode: Int): Boolean =
        remoteVersionCode > currentVersionCode
}

fun formatUpdateSize(bytes: Long?): String? {
    if (bytes == null || bytes <= 0L) return null
    return String.format(Locale.ROOT, "%.1f MB", bytes / (1024.0 * 1024.0))
}

object UpdateManifestParser {
    fun parseManifest(text: String): UpdateInfo? {
        return try {
            val root = JSONObject(text)
            val versionCode = root.optInt("versionCode", 0)
            val versionName = root.optString("versionName").trim()
            if (versionCode <= 0 || versionName.isEmpty()) return null

            val urls = ArrayList<String>()
            val rawUrls = root.optJSONArray("apkUrls")
            if (rawUrls != null) {
                for (i in 0 until rawUrls.length()) {
                    val url = rawUrls.optString(i).trim()
                    // Only HTTPS downloads are accepted so a manifest cannot downgrade transport.
                    if (url.startsWith("https://")) urls.add(url)
                }
            }
            if (urls.isEmpty()) return null

            val sha256 = root.optString("sha256").trim().lowercase().takeIf { it.isNotEmpty() }
            val size = root.optLong("size", 0L).takeIf { it > 0L }
            UpdateInfo(
                versionCode = versionCode,
                versionName = versionName,
                apkUrls = urls,
                sha256 = sha256,
                size = size,
                changelog = parseChangelog(root.opt("changelog")),
                publishedAt = root.optString("publishedAt").trim(),
            )
        } catch (_: Exception) {
            null
        }
    }

    fun parseReleaseList(text: String): UpdateInfo? {
        return try {
            val releases = JSONArray(text)
            if (releases.length() == 0) return null
            val root = releases.optJSONObject(0) ?: return null
            if (root.optBoolean("draft", false)) return null

            val tag = root.optString("tag_name").trim()
            val versionCode = UpdateVersion.versionCodeFromTag(tag) ?: return null
            val versionName = tag.removePrefix("v").removePrefix("V").ifBlank {
                root.optString("name").trim()
            }
            if (versionName.isEmpty()) return null

            val assets = root.optJSONArray("assets")
            var apkUrl: String? = null
            var size: Long? = null
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name")
                    if (!name.endsWith(".apk", ignoreCase = true)) continue
                    val url = asset.optString("browser_download_url").trim()
                    if (url.startsWith("https://")) {
                        apkUrl = url
                        size = asset.optLong("size", 0L).takeIf { it > 0L }
                        break
                    }
                }
            }
            val url = apkUrl ?: return null
            UpdateInfo(
                versionCode = versionCode,
                versionName = versionName,
                apkUrls = listOf(url),
                sha256 = null,
                size = size,
                changelog = parseChangelog(root.opt("body")),
                publishedAt = root.optString("published_at").trim(),
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun parseChangelog(value: Any?): List<String> = parseManifestChangelog(value)

    internal fun parseManifestChangelog(value: Any?): List<String> = when (value) {
        is JSONArray -> (0 until value.length()).mapNotNull { index ->
            value.optString(index).trim().takeIf { it.isNotEmpty() }
        }
        is String -> value.lines().mapNotNull { raw ->
            raw.trim().removePrefix("- ").removePrefix("* ").trim().takeIf { it.isNotEmpty() }
        }
        else -> emptyList()
    }
}

class UpdateClient(
    private val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .callTimeout(15, TimeUnit.SECONDS)
        .build(),
) {
    suspend fun fetchLatest(): UpdateInfo? = withContext(Dispatchers.IO) {
        for (url in UpdateConfig.ManifestUrls) {
            val info = fetchManifest(url)
            if (info != null) return@withContext info
        }
        fetchReleaseList()
    }

    private fun fetchManifest(url: String): UpdateInfo? {
        val body = get(url, "application/json") ?: return null
        return UpdateManifestParser.parseManifest(body)
    }

    private fun fetchReleaseList(): UpdateInfo? {
        val body = get(UpdateConfig.LatestReleasesApi, "application/vnd.github+json") ?: return null
        return UpdateManifestParser.parseReleaseList(body)
    }

    private fun get(url: String, accept: String): String? {
        return runCatching {
            val request = Request.Builder()
                .url(url)
                .header("Accept", accept)
                .header("User-Agent", "TodayCourse/${BuildConfig.VERSION_NAME}")
                .build()
            http.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val body = response.body?.string() ?: return@use null
                if (body.length > 512 * 1024) null else body
            }
        }.getOrNull()
    }
}

data class DownloadSnapshot(
    val status: Int,
    val downloadedBytes: Long,
    val totalBytes: Long,
    val reason: Int,
) {
    fun progress(fallbackTotal: Long?): Float? {
        val expected = totalBytes.takeIf { it > 0L } ?: fallbackTotal
        return expected?.takeIf { it > 0L }?.let {
            (downloadedBytes.toFloat() / it.toFloat()).coerceIn(0f, 1f)
        }
    }
}

class UpdateDownloader(private val context: Context) {
    private val manager: android.app.DownloadManager? =
        context.getSystemService(android.app.DownloadManager::class.java)

    fun fileFor(versionName: String): File {
        val safeName = versionName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: File(context.filesDir, "updates").also { it.mkdirs() }
        return File(dir, "TodayCourse-$safeName.apk")
    }

    fun enqueue(url: String, file: File): Long {
        val dm = manager ?: throw IOException("系统下载服务不可用")
        file.parentFile?.mkdirs()
        runCatching { if (file.exists()) file.delete() }

        val request = android.app.DownloadManager.Request(url.toUri())
            .setTitle("TodayCourse 更新")
            .setDescription(file.name)
            .setMimeType("application/vnd.android.package-archive")
            .setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)
        if (context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) != null) {
            request.setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, file.name)
        } else {
            request.setDestinationUri(Uri.fromFile(file))
        }
        return dm.enqueue(request)
    }

    fun snapshot(id: Long): DownloadSnapshot? {
        val dm = manager ?: return null
        dm.query(android.app.DownloadManager.Query().setFilterById(id))?.use { cursor ->
            if (!cursor.moveToFirst()) return null
            val status = cursor.getInt(cursor.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_STATUS))
            val downloaded = cursor.getLong(
                cursor.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
            )
            val total = cursor.getLong(
                cursor.getColumnIndexOrThrow(android.app.DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
            )
            var reason = -1
            val reasonIndex = cursor.getColumnIndex(android.app.DownloadManager.COLUMN_REASON)
            if (reasonIndex >= 0) reason = cursor.getInt(reasonIndex)
            return DownloadSnapshot(status, downloaded, total, reason)
        }
        return null
    }

    fun failureMessage(reason: Int): String = when (reason) {
        android.app.DownloadManager.ERROR_INSUFFICIENT_SPACE -> "存储空间不足"
        android.app.DownloadManager.ERROR_DEVICE_NOT_FOUND -> "存储设备不可用"
        else -> "下载失败"
    }

    suspend fun await(
        id: Long,
        file: File,
        fallbackTotal: Long?,
        onProgress: (Float?) -> Unit,
    ): File {
        val startedAt = System.currentTimeMillis()
        while (true) {
            delay(350)
            if (System.currentTimeMillis() - startedAt > 15 * 60 * 1000L) {
                cancel(id)
                throw IOException("下载超时，请稍后重试。")
            }

            val snapshot = snapshot(id) ?: throw IOException("下载任务不存在")
            when (snapshot.status) {
                android.app.DownloadManager.STATUS_SUCCESSFUL -> {
                    if (!file.exists()) throw IOException("下载文件不存在")
                    onProgress(1f)
                    return file
                }
                android.app.DownloadManager.STATUS_FAILED -> {
                    throw IOException(failureMessage(snapshot.reason))
                }
                else -> onProgress(snapshot.progress(fallbackTotal))
            }
        }
    }

    fun cancel(id: Long) {
        runCatching { manager?.remove(id) }
    }

    fun cleanup() {
        val dirs = listOfNotNull(
            context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
            File(context.filesDir, "updates").takeIf { it.exists() },
        )
        dirs.forEach { dir ->
            dir.listFiles()?.forEach { file ->
                if (file.isFile && file.name.startsWith("TodayCourse-") && file.name.endsWith(".apk")) {
                    runCatching { file.delete() }
                }
            }
        }
    }
}

class UpdateInstaller(private val context: Context) {
    /**
     * Validates the downloaded APK before the system installer is opened.
     * Returns null when valid, otherwise a user-facing reason.
     */
    fun verifyArchive(
        file: File,
        info: UpdateInfo,
        currentVersionCode: Int = BuildConfig.VERSION_CODE,
    ): String? {
        if (!file.exists() || file.length() <= 0L) return "更新包不完整，请重新下载。"
        if (info.size != null && info.size > 0L && file.length() != info.size) {
            return "安装包大小与更新清单不一致，请重新下载。"
        }
        if (!info.sha256.isNullOrBlank()) {
            val actual = sha256Hex(file)
            if (actual == null || !actual.equals(info.sha256.trim(), ignoreCase = true)) {
                return "安装包校验失败，请重新下载。"
            }
        }

        val pm = context.packageManager
        val archive = packageArchiveInfo(pm, file.absolutePath) ?: return "无法读取安装包信息。"
        if (archive.packageName != context.packageName) return "安装包不是 TodayCourse。"
        val archiveCode = archive.longVersionCode
        if (archiveCode != info.versionCode.toLong()) return "安装包版本与更新清单不一致。"
        if (archiveCode <= currentVersionCode.toLong()) return "安装包版本不高于当前版本。"

        val current = packageInfo(pm, context.packageName) ?: return "无法读取当前应用签名。"
        val currentDigests = signerDigests(current)
        val archiveDigests = signerDigests(archive)
        if (currentDigests.isEmpty() || archiveDigests.isEmpty() || currentDigests != archiveDigests) {
            return "安装包签名与当前应用不一致，已拒绝安装。"
        }
        return null
    }

    fun canInstall(): Boolean = context.packageManager.canRequestPackageInstalls()

    fun openInstallSettings() {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            "package:${context.packageName}".toUri(),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }

    fun install(file: File): String? {
        return try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            null
        } catch (_: Exception) {
            "无法打开系统安装器。"
        }
    }

    private fun packageArchiveInfo(pm: PackageManager, path: String): PackageInfo? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageArchiveInfo(path, PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageArchiveInfo(path, PackageManager.GET_SIGNING_CERTIFICATES)
        }

    private fun packageInfo(pm: PackageManager, packageName: String): PackageInfo? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        }

    private fun signerDigests(info: PackageInfo): Set<String> {
        val signingInfo = info.signingInfo ?: return emptySet()
        val signatures = if (signingInfo.hasMultipleSigners()) {
            signingInfo.apkContentsSigners
        } else {
            signingInfo.signingCertificateHistory
        }
        return signatures?.mapNotNull { signature -> sha256Hex(signature.toByteArray()) }?.toSet() ?: emptySet()
    }

    private fun sha256Hex(file: File): String? = runCatching {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(32 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        }
        digest.digest().toHex()
    }.getOrNull()

    private fun sha256Hex(bytes: ByteArray): String? = runCatching {
        MessageDigest.getInstance("SHA-256").digest(bytes).toHex()
    }.getOrNull()

    private fun ByteArray.toHex(): String = joinToString("") { byte ->
        (byte.toInt() and 0xFF).toString(16).padStart(2, '0')
    }
}