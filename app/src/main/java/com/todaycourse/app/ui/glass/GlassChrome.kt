package com.todaycourse.app.ui.glass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.todaycourse.app.ui.theme.AppTheme
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 底栏一项：沿用应用自己的四个 tab 图标与名称。 */
data class GlassTabItem(
    val icon: ImageVector,
    val label: String,
)

/**
 * 液态玻璃悬浮底栏：
 * - 底栏外框大小、高度与默认悬浮底栏一致（左右 20dp、高 54dp、底部 max(24dp, 底部 Insets)）；
 * - 底栏里面的滑块静止高 46dp（与默认底栏选中块实测 45.7dp 同高，上下各留约 4dp 空隙）；
 * - 配色跟随主题：选中态为 colors.accent、未选中图标文字为 colors.inkSoft（与默认 Miuix 底栏参数一致）；
 * - 按住水滴缩小一档（70dp 高、1.12 倍宽），点击切换鼓成 76dp 大水滴滑到目标后立即收回静止胶囊。
 */
@Composable
fun GlassBottomBar(
    items: List<GlassTabItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    decorateNewYear: Boolean = false,
) {
    val backdrop = LocalPageBackdrop.current ?: return
    val colors = AppTheme.colors
    val contentColor = colors.inkSoft

    // 图标 25dp、文字 11dp 转 sp（系统字体放大 ≥1.6 时切 16dp），整套文字样式取 footnote2，
    // 与默认 Miuix GlassNavigationBar 的 IconSize / LabelSize / footnote2 完全一致。
    val density = LocalDensity.current
    val labelTextSize = with(density) {
        if (fontScale >= 1.6f) 16.dp.toSp() else 11.dp.toSp()
    }

    val latestSelectedState = rememberUpdatedState(selectedIndex)
    val latestOnSelectState = rememberUpdatedState(onSelect)
    val lastDispatched = remember { intArrayOf(selectedIndex) }
    SideEffect { lastDispatched[0] = selectedIndex }
    val dispatchSelect: (Int) -> Unit = { index ->
        val target = index.coerceIn(0, (items.size - 1).coerceAtLeast(0))
        if (target != lastDispatched[0] && items.isNotEmpty()) {
            lastDispatched[0] = target
            latestOnSelectState.value(target)
        }
    }
    val selectedTabIndex: () -> Int = remember { { latestSelectedState.value } }

    val reveal = remember { Animatable(if (visible) 1f else 0f) }
    LaunchedEffect(visible) {
        reveal.animateTo(
            if (visible) 1f else 0f,
            spring(dampingRatio = 0.8f, stiffness = 380f, visibilityThreshold = 0.001f),
        )
    }

    // 底栏进场时它自己还在缩放 / 淡入，装饰如果跟着一起出现会被玻璃表面压住半截，
    // 所以等底栏落稳（reveal 到位）再用 140ms 单独淡入；退出时先快速淡掉再让底栏收缩。
    val ornamentAlpha = remember { Animatable(0f) }
    val revealed by remember { derivedStateOf { reveal.value > 0.995f } }
    LaunchedEffect(decorateNewYear, revealed) {
        ornamentAlpha.animateTo(
            targetValue = if (decorateNewYear && revealed) 1f else 0f,
            animationSpec = tween(durationMillis = if (decorateNewYear && revealed) 140 else 80),
        )
    }

    val bottomInsets = WindowInsets.navigationBars.union(WindowInsets.displayCutout)
    val bottomInsetPx = with(density) { bottomInsets.getBottom(density).coerceAtLeast(24.dp.roundToPx()) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(bottomInsets.only(WindowInsetsSides.Horizontal))
            .padding(horizontal = 20.dp)
            .padding(bottom = with(density) { bottomInsetPx.toDp() })
            .graphicsLayer {
                alpha = reveal.value
                translationY = (1f - reveal.value) * 24.dp.toPx()
                scaleX = 0.92f + 0.08f * reveal.value
                scaleY = 0.92f + 0.08f * reveal.value
            },
    ) {
        LiquidBottomTabs(
            selectedTabIndex = selectedTabIndex,
            onTabSelected = { index -> dispatchSelect(index) },
            backdrop = backdrop,
            tabsCount = items.size,
            barHeight = 54.dp,
            indicatorHeight = 46.dp,
            horizontalPadding = 4.dp,
            // 新岁红的底栏装饰由 LiquidBottomTabs 自己画进玻璃层，滑块滑过时会跟着折射。
            decorateNewYear = decorateNewYear,
            ornamentAlpha = ornamentAlpha.value,
            modifier = Modifier.fillMaxWidth(),
        ) {
            items.forEachIndexed { index, item ->
                LiquidBottomTab(onClick = { dispatchSelect(index) }) {
                    val painter = rememberVectorPainter(item.icon)
                    // 与 Miuix GlassNavigationBar 同一条绘制路径：Icon 内部是 25dp + ContentScale.Fit，
                    // 而直接 paint() 默认 ContentScale.Inside 不会把 24dp 原始矢量放大，图标会小约 4%。
                    Icon(
                        painter = painter,
                        contentDescription = null,
                        modifier = Modifier.size(25.dp),
                        tint = contentColor,
                    )
                    Text(
                        text = item.label,
                        style = MiuixTheme.textStyles.footnote2.copy(fontSize = labelTextSize),
                        color = contentColor,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}