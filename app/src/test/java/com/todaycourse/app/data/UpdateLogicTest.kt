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
}