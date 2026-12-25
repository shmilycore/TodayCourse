package com.todaycourse.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JwcSessionTest {
    @Test
    fun encodesAndDecodesSchoolSession() {
        val session = JwcSession(
            authCookie = "CASTGC=TGT-123; _shmat=abc",
            jwCookie = "JSESSIONID=ABC123; route=node-1",
            studentId = "20250001",
        )
        val decoded = JwcSession.decode(session.encode())
        assertEquals(session, decoded)
        assertTrue(session.hasJwcSession())
    }

    @Test
    fun rejectsSessionWithoutJwcCookie() {
        assertFalse(JwcSession(jwCookie = "route=only").hasJwcSession())
        assertNull(JwcSession.decode("not-a-session"))
        assertNull(JwcSession.decode(JwcSession(jwCookie = "route=only").encode()))
    }

    @Test
    fun acceptsAlternateJwcSessionCookieNames() {
        assertTrue(JwcSession(jwCookie = "jwSessionId=abc123").hasJwcSession())
        assertTrue(JwcSession(jwCookie = "JWT=token-value").hasJwcSession())
        assertFalse(JwcSession(jwCookie = "JSESSIONID=").hasJwcSession())
        assertFalse(JwcSession(jwCookie = "route=node-1").hasJwcSession())
    }

    @Test
    fun keepsAuthTicketAfterJwcSessionExpires() {
        val session = JwcSession(
            authCookie = "CASTGC=TGT-123",
            jwCookie = "JSESSIONID=ABC123",
            studentId = "20250001",
        )
        val expired = session.withoutJwcSession()
        assertFalse(expired.hasJwcSession())
        assertTrue(expired.hasAuthCookie())
        // 只剩统一身份认证票据时也要能读回来，否则免密续期就没有凭据了。
        val decoded = JwcSession.decode(expired.encode())
        assertEquals(expired, decoded)
    }

    @Test
    fun mergesHttpAndHttpsCookiesWithoutDuplicates() {
        val merged = JwcSession.mergeCookieHeaders(
            "JSESSIONID=old; route=a",
            "JSESSIONID=new; _shmat=xyz",
            null,
        )
        assertEquals("JSESSIONID=new; route=a; _shmat=xyz", merged)
        assertTrue(JwcSession.hasCookie(merged, "jsessionid"))
        assertFalse(JwcSession.hasCookie(merged, "CASTGC"))
    }
}