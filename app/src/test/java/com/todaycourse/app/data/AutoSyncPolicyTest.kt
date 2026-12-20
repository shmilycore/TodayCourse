package com.todaycourse.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class AutoSyncPolicyTest {
    private val now = LocalDateTime.of(2026, 12, 20, 12, 0)

    @Test
    fun requiresEnabledSavedCredentialsAndIdleState() {
        assertFalse(AutoSyncPolicy.shouldSync(false, true, false, "", now))
        assertFalse(AutoSyncPolicy.shouldSync(true, false, false, "", now))
        assertFalse(AutoSyncPolicy.shouldSync(true, true, true, "", now))
        assertTrue(AutoSyncPolicy.shouldSync(true, true, false, "", now))
    }

    @Test
    fun throttlesAutoSyncForThirtyMinutes() {
        assertFalse(AutoSyncPolicy.shouldSync(true, true, false, "2026-12-20T11:31:00", now))
        assertTrue(AutoSyncPolicy.shouldSync(true, true, false, "2026-12-20T11:30:00", now))
        assertTrue(AutoSyncPolicy.shouldSync(true, true, false, "2026-12-20T13:00:00", now))
        assertTrue(AutoSyncPolicy.shouldSync(true, true, false, "not-a-time", now))
    }
}