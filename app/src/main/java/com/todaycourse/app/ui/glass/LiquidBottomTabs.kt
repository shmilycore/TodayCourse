package com.todaycourse.app.ui.glass

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.todaycourse.app.ui.theme.AppTheme
import com.todaycourse.app.ui.theme.NewYearBarOrnament
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.abs

/** 50% 圆角胶囊，lens 支持的 CornerBasedShape。 */
private val LiquidCapsuleShape: Shape = RoundedCornerShape(percent = 50)

private val LocalLiquidBottomTabScale =
    staticCompositionLocalOf { { 1f } }

/**
 * 底栏外框与高度对齐默认 Miuix 底栏（54dp），滑块静止 46dp 留出上下空隙，配色全部跟随当前主题：
 * - 图标与文字大小照抄 Miuix `GlassNavigationBar`：图标 `25dp`（`Icon` 的 `ContentScale.Fit`）、
 *   文字 `footnote2` 11dp 转 sp（系统字体放大 ≥1.6 时 16dp）、图标文字间距 `0dp`；
 * - 主题色：选中图标/文字用 `colors.accent`，外框玻璃底用 `colors.card` 40% 半透明，未选中图标文字在 GlassChrome 里用 `colors.inkSoft`；
 * - 静止滑块：46dp 高、50% 胶囊，表面铺主题色 11% 半透明（对应默认底栏 indicatorColor）；
 * - 按住/拖动水滴：70dp 高、横向 1.12 倍槽宽、图标保持 1.0 倍不放大——比原来小一档，且图标文字落在透镜中央清晰区不重影；
 * - 点击切换水滴：76dp 高、横向 78/56 倍槽宽、图标扩 1.12 倍——弹簧与收回时机 1:1 照官方示例：按下即鼓、边鼓边飞，落位（2.5% 阈值）就用同一组弹簧收回 46dp 静止胶囊，无额外停留；
 * - 滑块效果链：`lens(10dp*p, 12dp*p, chromaticAberration = true)` + `Highlight.Default` +
 *   默认 `Shadow` + `InnerShadow(8dp*p)` + 压下去后叠一层 `Black 0.03` 墨色，不加额外白描边。
 */
@Composable
internal fun LiquidBottomTabs(
    selectedTabIndex: () -> Int,
    onTabSelected: (index: Int) -> Unit,
    backdrop: Backdrop,
    tabsCount: Int,
    barHeight: Dp = 54.dp,
    indicatorHeight: Dp = 46.dp,
    horizontalPadding: Dp = 4.dp,
    decorateNewYear: Boolean = false,
    ornamentAlpha: Float = 1f,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    val themeColors = AppTheme.colors
    val accentColor = themeColors.accent
    val containerColor = themeColors.card.copy(alpha = 0.4f)
    // 按住态目标缩放：70dp 高（54dp 外框上下各鼓出 8dp），图标保持 1.0 倍不额外扩散，完整落在透镜中央清晰区内不重影。
    val holdScaleX = 1.12f
    val holdScaleY = 70.dp / indicatorHeight
    val holdIconScale = 1.0f

    val tabsBackdrop = rememberLayerBackdrop()
    val latestOnTabSelected by rememberUpdatedState(onTabSelected)

    BoxWithConstraints(
        modifier.height(barHeight),
        contentAlignment = Alignment.CenterStart
    ) {
        val density = LocalDensity.current
        val horizontalPaddingPx = with(density) { horizontalPadding.toPx() }
        val tabWidthPx = (constraints.maxWidth.toFloat() - 2f * horizontalPaddingPx) / tabsCount
        val tabWidth = with(density) { tabWidthPx.toDp() }
        val panelOffset = 0f

        val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
        val animationScope = rememberCoroutineScope()
        var currentIndex by remember(selectedTabIndex) {
            mutableIntStateOf(selectedTabIndex())
        }
        val dampedDragAnimation = remember(animationScope, tabWidthPx, indicatorHeight) {
            DampedDragAnimation(
                animationScope = animationScope,
                initialValue = selectedTabIndex().toFloat(),
                valueRange = 0f..(tabsCount - 1).toFloat(),
                visibilityThreshold = 0.001f,
                initialScale = 1f,
                // 默认（点击大水滴）缩放：横向 78/56 倍、纵向 76dp 高、图标放大 1.12 倍；
                // 比按住态 70dp 稍大一号，配合同弹簧同步涨落，飞行与收回全程文字都在清晰区内。
                pressedScale = 76f / 56f,
                pressedScaleX = 78f / 56f,
                pressedScaleY = 76.dp / indicatorHeight,
                iconScalePressed = 1.12f,
                onDragStarted = {},
                onDragStopped = {},
                onDrag = { _, _ -> }
            )
        }

        // 外部选中项变化（非手势直接发起）时，滑块像上一版一样先鼓起再滑到目标、到位后收回。
        var gestureActive by remember { mutableStateOf(false) }
        val lastFingerIndex = remember { floatArrayOf(0f) }
        val lastHandledIndex = remember { intArrayOf(selectedTabIndex()) }
        LaunchedEffect(selectedTabIndex, dampedDragAnimation) {
            snapshotFlow { selectedTabIndex() }
                .collectLatest { index ->
                    currentIndex = index
                    if (!gestureActive && lastHandledIndex[0] != index) {
                        lastHandledIndex[0] = index
                        dampedDragAnimation.animateToValue(index.toFloat())
                    }
                }
        }

        val interactiveHighlight = remember(animationScope) {
            InteractiveHighlight(
                animationScope = animationScope,
                position = { size, _ ->
                    val centerX = horizontalPaddingPx + (dampedDragAnimation.value + 0.5f) * tabWidthPx
                    Offset(
                        if (isLtr) centerX else size.width - centerX,
                        size.height / 2f
                    )
                }
            )
        }

        // 第 1 层：可见玻璃底栏，外框高 54dp，与默认底栏等高。
        // 「新岁红」的金线、方扣与卷角画在这一层里：压在玻璃表面之上、滑块之下，跟底栏是一体的。
        // 外框全宽画玻璃面，图标行内部再让出 4dp 内边距——底栏宽度与默认底栏一致。
        Box(
            Modifier
                .graphicsLayer { translationX = panelOffset }
                .height(barHeight)
                .fillMaxWidth()
        ) {
            Box(
                Modifier
                    .matchParentSize()
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { LiquidCapsuleShape },
                        effects = {
                            vibrancy()
                            blur(8f.dp.toPx())
                            lens(24f.dp.toPx(), 24f.dp.toPx())
                        },
                        layerBlock = {
                            val progress = dampedDragAnimation.pressProgress
                            val scale = lerp(1f, 1f + 16f.dp.toPx() / size.width, progress)
                            scaleX = scale
                            scaleY = scale
                        },
                        onDrawSurface = { drawRect(containerColor) }
                    )
                    .then(interactiveHighlight.modifier)
            )
            Row(
                Modifier
                    .matchParentSize()
                    .padding(horizontal = horizontalPadding),
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
            if (decorateNewYear && ornamentAlpha > 0.01f) {
                NewYearBarOrnament(Modifier.matchParentSize(), alpha = ornamentAlpha)
            }
        }

        // 第 2 层：隐藏主题色图标层（玻璃底片 + colors.accent 图标文字），只录进 tabsBackdrop 供滑块采样折射。
        // 装饰也录一份进来，滑块滑过时金线/方扣会一起被透镜折射，而不是被玻璃整块盖住。
        CompositionLocalProvider(
            LocalLiquidBottomTabScale provides {
                dampedDragAnimation.iconScale
            }
        ) {
            Box(
                Modifier
                    .clearAndSetSemantics {}
                    .alpha(0f)
                    .layerBackdrop(tabsBackdrop)
                    .graphicsLayer { translationX = panelOffset }
                    // 与上一版一致：隐藏蓝图标层高度等于滑块静止高度 indicatorHeight（46dp），居中于底栏。
                    // 注意这里不叠 interactiveHighlight.modifier：隐藏层只提供纯色图标像素，避免 Plus 混色冲白图标并减少离屏重绘。
                    .height(indicatorHeight)
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding)
            ) {
                // 注意：主题色 tint 必须挂在 drawBackdrop 同一个节点上（.drawBackdrop().graphicsLayer(tint)），
                // 不能把玻璃面再套进 tint 层里——那样录进 tabsBackdrop 的会是整块不透明的主题色，
                // 滑块透镜采样后就会糊成一枚实心色块，把图标和文字全盖住。
                Row(
                    Modifier
                        .matchParentSize()
                        .drawBackdrop(
                            backdrop = backdrop,
                            shape = { LiquidCapsuleShape },
                            effects = {
                                val progress = dampedDragAnimation.pressProgress
                                vibrancy()
                                blur(8f.dp.toPx())
                                lens(
                                    24f.dp.toPx() * progress,
                                    24f.dp.toPx() * progress
                                )
                            },
                            highlight = {
                                val progress = dampedDragAnimation.pressProgress
                                Highlight.Default.copy(alpha = progress)
                            },
                            onDrawSurface = { drawRect(containerColor) }
                        )
                        .graphicsLayer(colorFilter = ColorFilter.tint(accentColor)),
                    verticalAlignment = Alignment.CenterVertically,
                    content = content
                )
                if (decorateNewYear && ornamentAlpha > 0.01f) {
                    NewYearBarOrnament(
                        modifier = Modifier.matchParentSize(),
                        alpha = ornamentAlpha,
                        topOffset = -(barHeight - indicatorHeight) / 2,
                    )
                }
            }
        }

        // 第 3 层：液态玻璃滑块（静止 46dp 留出上下空隙；按住鼓起 70dp 水滴、点击切换鼓 76dp 大水滴滑向目标再收回）。
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .padding(horizontal = horizontalPadding),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                Modifier
                    .width(tabWidth)
                    .height(indicatorHeight)
                    // 滑块左右各内缩 4dp，离底栏边缘留出呼吸位（合计 8dp）；左右对称、不改变图标位置。
                    .padding(horizontal = 4.dp)
                    .graphicsLayer {
                        translationX =
                            (if (isLtr) {
                                dampedDragAnimation.value * tabWidthPx
                            } else {
                                (tabsCount - 1 - dampedDragAnimation.value) * tabWidthPx
                            }) + panelOffset
                    }
                    .drawBackdrop(
                        backdrop = rememberCombinedBackdrop(backdrop, tabsBackdrop),
                        shape = { LiquidCapsuleShape },
                        effects = {
                            val progress = dampedDragAnimation.pressProgress
                            lens(
                                10f.dp.toPx() * progress,
                                12f.dp.toPx() * progress,
                                chromaticAberration = true
                            )
                        },
                        highlight = {
                            val progress = dampedDragAnimation.pressProgress
                            Highlight.Default.copy(alpha = progress)
                        },
                        shadow = {
                            val progress = dampedDragAnimation.pressProgress
                            Shadow(alpha = progress)
                        },
                        innerShadow = {
                            val progress = dampedDragAnimation.pressProgress
                            InnerShadow(
                                radius = 8f.dp * progress,
                                alpha = progress
                            )
                        },
                        layerBlock = {
                            scaleX = dampedDragAnimation.scaleX
                            scaleY = dampedDragAnimation.scaleY
                            val velocity = dampedDragAnimation.velocity / 10f
                            // 横向随速度轻微拉伸；纵向几乎不压缩，防止移动时水滴变扁把文字挤进底部折射带。
                            scaleX /= 1f - (velocity * 0.5f).fastCoerceIn(-0.12f, 0.12f)
                            scaleY *= 1f - (velocity * 0.08f).fastCoerceIn(-0.05f, 0.06f)
                        },
                        onDrawSurface = {
                            val progress = dampedDragAnimation.pressProgress
                            // 静止时用主题 accent 的 11% 半透明铺底（随主题换色），按压鼓起成玻璃水滴后淡出。
                            drawRect(accentColor, alpha = 0.11f * (1f - progress))
                            drawRect(Color.Black.copy(alpha = 0.03f * progress))
                        }
                    )
            )
        }

        // 整栏透明手势层放在最上面：区分“按住/拖动”和“点击切换”。
        // - 按住超过 300ms 或移动超过 touchSlop：保持较小的按住态水滴，松手吸到最近一格并落稳收回；
        // - 轻点（未拖移且 <300ms）：点击不同 tab 时推成大水滴滑过去、落稳再收回；点已选中的 tab 不切页、温和收回。
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
                .then(interactiveHighlight.gestureModifier)
                .pointerInput(dampedDragAnimation, tabWidthPx, horizontalPaddingPx, tabsCount) {
                    val positionToFraction: (Float) -> Float = { x ->
                        if (isLtr) {
                            (x - horizontalPaddingPx - tabWidthPx * 0.5f) / tabWidthPx
                        } else {
                            (horizontalPaddingPx + tabsCount * tabWidthPx - tabWidthPx * 0.5f - x) / tabWidthPx
                        }.fastCoerceIn(0f, (tabsCount - 1).toFloat())
                    }
                    var downX = 0f
                    var downUptime = 0L
                    var movedBeyondSlop = false
                    val touchSlopPx = viewConfiguration.touchSlop
                    inspectDragGestures(
                        onDragStart = { down ->
                            gestureActive = true
                            downX = down.position.x
                            downUptime = down.uptimeMillis
                            movedBeyondSlop = false
                            val f = positionToFraction(down.position.x)
                            lastFingerIndex[0] = f
                            dampedDragAnimation.press(
                                scaleX = holdScaleX,
                                scaleY = holdScaleY,
                                iconScale = holdIconScale,
                            )
                            dampedDragAnimation.updateValue(f, gentle = true)
                        },
                        onDragEnd = { up ->
                            val durationMs = up.uptimeMillis - downUptime
                            gestureActive = false
                            if (!movedBeyondSlop && durationMs < 300L) {
                                val tapIndex = positionToFraction(up.position.x)
                                    .fastRoundToInt()
                                    .fastCoerceIn(0, tabsCount - 1)
                                currentIndex = tapIndex
                                lastFingerIndex[0] = tapIndex.toFloat()
                                lastHandledIndex[0] = tapIndex
                                if (tapIndex != selectedTabIndex()) {
                                    dampedDragAnimation.animateBigDropletTo(tapIndex.toFloat())
                                    latestOnTabSelected(tapIndex)
                                } else {
                                    dampedDragAnimation.updateValue(tapIndex.toFloat())
                                    dampedDragAnimation.release(tapIndex.toFloat())
                                }
                            } else {
                                val holdTarget = lastFingerIndex[0]
                                    .fastRoundToInt()
                                    .fastCoerceIn(0, tabsCount - 1)
                                currentIndex = holdTarget
                                lastFingerIndex[0] = holdTarget.toFloat()
                                lastHandledIndex[0] = holdTarget
                                dampedDragAnimation.updateValue(holdTarget.toFloat())
                                dampedDragAnimation.release(holdTarget.toFloat())
                                latestOnTabSelected(holdTarget)
                            }
                        },
                        onDragCancel = {
                            val targetIndex = selectedTabIndex().coerceIn(0, tabsCount - 1)
                            gestureActive = false
                            currentIndex = targetIndex
                            lastHandledIndex[0] = targetIndex
                            lastFingerIndex[0] = targetIndex.toFloat()
                            dampedDragAnimation.updateValue(targetIndex.toFloat())
                            dampedDragAnimation.release(targetIndex.toFloat())
                        }
                    ) { change, _ ->
                        if (abs(change.position.x - downX) > touchSlopPx) movedBeyondSlop = true
                        val f = positionToFraction(change.position.x)
                        lastFingerIndex[0] = f
                        // 未过系统 touchSlop 前用温和速度滑向手指，真正拖动时恢复 1000 刚度跟手。
                        dampedDragAnimation.updateValue(f, gentle = !movedBeyondSlop)
                    }
                }
        )
    }
}

/** 底栏单个 tab：图标文字居中，隐藏层里随 LocalLiquidBottomTabScale 在按下时放大 1.2 倍。 */
@Composable
internal fun RowScope.LiquidBottomTab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val scale = LocalLiquidBottomTabScale.current
    Column(
        modifier
            .semantics(mergeDescendants = true) {
                role = Role.Tab
                onClick { onClick(); true }
            }
            .fillMaxHeight()
            .weight(1f)
            .graphicsLayer {
                val s = scale()
                scaleX = s
                scaleY = s
            },
        // 图标与文字间距用 0dp，和 Miuix GlassNavigationBar 的 LabelSpacing(0.dp) 一致，
        // 加上图标 25dp、文字 footnote2 11dp，三者的字形像素位置与默认底栏对齐。
        verticalArrangement = Arrangement.spacedBy(0.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}