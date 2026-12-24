package com.todaycourse.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class UpdateLogicTest {
    @Test
    fun autoUpdateCheckIsEnabledByDefault() {
        assertTrue(AppState().autoUpdateCheckEnabled)
        assertEquals("", AppState().lastUpdateCheckAt)
    }

    @Test
    fun autoUpdateCheckIsThrottledToOncePerDay() {
        val last = LocalDateTime.of(2026, 12, 20, 10, 0)
        assertTrue(UpdatePolicy.shouldAutoCheck(true, "", last))
        assertFalse(UpdatePolicy.shouldAutoCheck(false, "", last))
        assertFalse(UpdatePolicy.shouldAutoCheck(true, last.minusHours(23).toString(), last))
        assertTrue(UpdatePolicy.shouldAutoCheck(true, last.minusHours(24).toString(), last))
        assertTrue(UpdatePolicy.shouldAutoCheck(true, "not-a-time", last))
        assertTrue(UpdatePolicy.shouldAutoCheck(true, last.plusHours(1).toString(), last))
    }

    @Test
    fun releaseTagsMapToMonotonicVersionCodes() {
        assertEquals(10000, UpdateVersion.versionCodeFromTag("v1.0.0.0"))
        assertEquals(10002, UpdateVersion.versionCodeFromTag("1.0.0.2.Beta"))
        assertEquals(10004, UpdateVersion.versionCodeFromTag("v1.0.0.4.Beta"))
        assertEquals(10100, UpdateVersion.versionCodeFromTag("v1.0.1.0"))
        assertEquals(10104, UpdateVersion.versionCodeFromTag("v1.0.1.4.Beta"))
        assertEquals(10108, UpdateVersion.versionCodeFromTag("v1.0.1.8.Beta"))
        assertEquals(10109, UpdateVersion.versionCodeFromTag("v1.0.1.9.Beta"))
        assertEquals(10110, UpdateVersion.versionCodeFromTag("v1.0.1.10.Beta"))
        assertEquals(10111, UpdateVersion.versionCodeFromTag("v1.0.1.11.Beta"))
        assertEquals(10112, UpdateVersion.versionCodeFromTag("v1.0.1.12.Beta"))
        assertEquals(10113, UpdateVersion.versionCodeFromTag("v1.0.1.13.Beta"))
        assertEquals(10114, UpdateVersion.versionCodeFromTag("v1.0.1.14.Beta"))
        assertEquals(10200, UpdateVersion.versionCodeFromTag("v1.0.2.0"))
        assertEquals(10201, UpdateVersion.versionCodeFromTag("v1.0.2.1"))
        assertEquals(10201, UpdateVersion.versionCodeFromTag("v1.0.2.1.Beta"))
        assertEquals(10202, UpdateVersion.versionCodeFromTag("v1.0.2.2"))
        assertEquals(10202, UpdateVersion.versionCodeFromTag("v1.0.2.2.Beta"))
        assertEquals(10203, UpdateVersion.versionCodeFromTag("v1.0.2.3"))
        assertEquals(10203, UpdateVersion.versionCodeFromTag("1.0.2.3.Beta"))
        assertEquals(10204, UpdateVersion.versionCodeFromTag("v1.0.2.4"))
        assertEquals(10205, UpdateVersion.versionCodeFromTag("1.0.2.5.Beta"))
        assertEquals(10206, UpdateVersion.versionCodeFromTag("1.0.2.6.Beta"))
        assertEquals(10207, UpdateVersion.versionCodeFromTag("1.0.2.7.Beta"))
        assertEquals(10208, UpdateVersion.versionCodeFromTag("1.0.2.8.Beta"))
        assertEquals(10209, UpdateVersion.versionCodeFromTag("1.0.2.9.Beta"))
        assertEquals(10210, UpdateVersion.versionCodeFromTag("1.0.2.10.Beta"))
        assertEquals(10300, UpdateVersion.versionCodeFromTag("v1.0.3.0"))
        assertEquals(10301, UpdateVersion.versionCodeFromTag("1.0.3.1"))
        assertEquals(10302, UpdateVersion.versionCodeFromTag("v1.0.3.2"))
        assertEquals(null, UpdateVersion.versionCodeFromTag("latest"))
        assertEquals(null, UpdateVersion.versionCodeFromTag("v1.0"))
    }

    @Test
    fun newerUpdateRequiresHigherVersionCode() {
        assertTrue(UpdatePolicy.isNewer(10005, 10004))
        assertFalse(UpdatePolicy.isNewer(10004, 10004))
        assertFalse(UpdatePolicy.isNewer(10000, 10004))
    }

    @Test
    fun updateManifestSourcesPreferGiteeThenGithub() {
        assertEquals(
            listOf(
                UpdateConfig.GiteeManifestUrl,
                UpdateConfig.GiteeManifestMasterUrl,
                UpdateConfig.ManifestUrl,
                UpdateConfig.ManifestMirrorUrl,
            ),
            UpdateConfig.ManifestUrls,
        )
        assertTrue(UpdateConfig.ManifestUrls.first().startsWith("https://gitee.com/starrycore/today-course/raw/"))
        assertTrue(UpdateConfig.ManifestUrls.all { it.startsWith("https://") && it.endsWith("/update.json") })
    }

    @Test
    fun downloadSnapshotComputesProgressWithManifestFallback() {
        val snapshot = DownloadSnapshot(status = 2, downloadedBytes = 50L, totalBytes = 200L, reason = -1)
        assertEquals(0.25f, snapshot.progress(null) ?: -1f, 0.0001f)
        val unknownTotal = DownloadSnapshot(status = 2, downloadedBytes = 50L, totalBytes = -1L, reason = -1)
        assertEquals(0.5f, unknownTotal.progress(100L) ?: -1f, 0.0001f)
        assertEquals(null, unknownTotal.progress(null))
        val oversized = DownloadSnapshot(status = 2, downloadedBytes = 300L, totalBytes = 200L, reason = -1)
        assertEquals(1f, oversized.progress(null) ?: -1f, 0.0001f)
    }
}