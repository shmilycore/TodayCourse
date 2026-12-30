package com.todaycourse.app.ui.glass

import androidx.compose.runtime.staticCompositionLocalOf
import com.kyant.backdrop.Backdrop

/**
 * 整页内容层的采样源（Backdrop 库的 LayerBackdrop）。
 * 悬浮底栏抽它，玻璃里折出来的是下面真实的课表内容；底栏本身在 Scaffold 的 bottomBar 槽位，
 * 不在这层内容里，因此不会采到自己。
 */
val LocalPageBackdrop = staticCompositionLocalOf<Backdrop?> { null }