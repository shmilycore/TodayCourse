package com.todaycourse.app.ui

import androidx.compose.animation.core.CubicBezierEasing

/** Shared motion curves: one decisive settle outward, one steady exit. */
object AppMotion {
    val EaseOut = CubicBezierEasing(0.22f, 0.9f, 0.24f, 1f)
    val EaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)

    const val OverlayEnterMs = 320
    const val OverlayExitMs = 240
    const val TabEnterMs = 280
    const val TabExitMs = 220
    const val DetailEnterMs = 300
    const val DetailExitMs = 220
}