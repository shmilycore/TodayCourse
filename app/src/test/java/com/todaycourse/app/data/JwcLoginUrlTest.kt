package com.todaycourse.app.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.net.InetAddress

class JwcLoginUrlTest {
    @Test
    fun usesHttpForCampusPrivateAddress() {
        val campusAddress = InetAddress.getByAddress(byteArrayOf(10, 88, 83, 60))
        assertEquals(JwcClient.WEB_LOGIN_URL_HTTP, JwcClient.webLoginUrlFor(listOf(campusAddress)))
    }

    @Test
    fun usesHttpsForPublicAddress() {
        val publicAddress = InetAddress.getByAddress(byteArrayOf(222.toByte(), 217.toByte(), 36, 102))
        assertEquals(JwcClient.WEB_LOGIN_URL, JwcClient.webLoginUrlFor(listOf(publicAddress)))
    }

    @Test
    fun defaultsToHttpsWhenResolutionFails() {
        assertEquals(JwcClient.WEB_LOGIN_URL, JwcClient.webLoginUrlFor(emptyList()))
    }
}