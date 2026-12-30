package com.todaycourse.app.ui.glass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.android.awaitFrame
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * 移植自官方示例 DampedDragAnimation.kt（Kyant0/AndroidLiquidGlass，Apache-2.0）。
 * 弹簧取值与官方**逐项一致**（1:1）：
 * - 位置 spring(1f, 1000f)：跟手，也用于点击飞行（跨 3 格约 130ms，与官方录屏节奏一致）；
 * - 按压进度 spring(1f, 1000f)：按下瞬间立起、松手迅速退去，玻璃折射/高光/阴影都跟它走；
 * - 横向缩放 spring(0.6f, 250f)、纵向缩放 spring(0.7f, 250f)：欠阻尼，鼓起时有轻微过冲、收回是“起步快尾巴软”；
 * - 图标缩放复用纵向缩放那条 250 弹簧（官方是跟按压进度 1000，改成同一条仅为保证 iconScale-1 与 scaleY-1 等比、防文字重影，观感一致）。
 *
 * 收回时机也与官方一致：release 不额外停表，只等位置落进 2.5% 阈值就立刻用同一组弹簧收回，
 * 所以点击切换是“按下瞬间鼓成水滴 → 边鼓边飞 → 落位马上缩回胶囊”，没有额外的悬停。
 */
class DampedDragAnimation(
    private val animationScope: CoroutineScope,
    val initialValue: Float,
    val valueRange: ClosedRange<Float>,
    val visibilityThreshold: Float,
    val initialScale: Float,
    val pressedScale: Float,
    val pressedScaleX: Float = pressedScale,
    val pressedScaleY: Float = pressedScale,
    val iconScalePressed: Float = 1f,
    val onDragStarted: DampedDragAnimation.(position: Offset) -> Unit,
    val onDragStopped: DampedDragAnimation.() -> Unit,
    val onDrag: DampedDragAnimation.(size: IntSize, dragAmount: Offset) -> Unit,
) {

    private val valueAnimationSpec =
        spring(1f, 1000f, visibilityThreshold)
    // 按住未过 touchSlop 时的位置弹簧（温和滑向手指）。
    private val gentleValueAnimationSpec =
        spring(0.92f, 300f, visibilityThreshold)
    private val velocityAnimationSpec =
        spring(0.5f, 300f, visibilityThreshold * 10f)
    // 下面三条是官方示例 DampedDragAnimation 的原版弹簧（1:1 照抄，未做任何改动）：
    // - 按压进度 spring(1f, 1000f)：按下瞬间立起、松开迅速退去，是“玻璃感”的主要来源；
    // - 横向缩放 spring(0.6f, 250f) 欠阻尼，鼓起时略微过冲一点；
    // - 纵向缩放 spring(0.7f, 250f) 欠阻尼，鼓起/收回都是“起步快、尾巴软”，不是匀速滑。
    private val pressProgressAnimationSpec =
        spring(1f, 1000f, 0.001f)
    private val scaleXAnimationSpec =
        spring(0.6f, 250f, 0.001f)
    private val scaleYAnimationSpec =
        spring(0.7f, 250f, 0.001f)
    // 官方是让图标跟着 pressProgress(1000) 放大到 1.2；这里改成跟纵向缩放共用同一条 250 弹簧：
    // 两者在 ~90ms 内都到位、观感几乎一致，但能保证 iconScale-1 与 scaleY-1 严格等比，
    // 文字永远不会比水滴先长大而伸进折射带（这是我们小尺寸底栏上必须的防重影处理）。
    private val iconScaleAnimationSpec =
        scaleYAnimationSpec

    private val valueAnimation =
        Animatable(initialValue, visibilityThreshold)
    private val velocityAnimation =
        Animatable(0f, 5f)
    private val pressProgressAnimation =
        Animatable(0f, 0.001f)
    private val scaleXAnimation =
        Animatable(initialScale, 0.001f)
    private val scaleYAnimation =
        Animatable(initialScale, 0.001f)
    // 隐藏图标层缩放独立控制：按住水滴较小，图标少放大防止挤到透镜边缘；点击大水滴再放大到 1.2。
    private val iconScaleAnimation =
        Animatable(1f, 0.001f)

    private val velocityTracker = VelocityTracker()

    val value: Float get() = valueAnimation.value
    val progress: Float get() = (value - valueRange.start) / (valueRange.endInclusive - valueRange.start)
    val targetValue: Float get() = valueAnimation.targetValue
    val pressProgress: Float get() = pressProgressAnimation.value
    val scaleX: Float get() = scaleXAnimation.value
    val scaleY: Float get() = scaleYAnimation.value
    val iconScale: Float get() = iconScaleAnimation.value
    val velocity: Float get() = velocityAnimation.value

    val modifier: Modifier = Modifier.pointerInput(Unit) {
        inspectDragGestures(
            onDragStart = { down ->
                onDragStarted(down.position)
                press()
            },
            onDragEnd = {
                onDragStopped()
                release()
            },
            onDragCancel = {
                onDragStopped()
                release()
            }
        ) { change, dragAmount ->
            onDrag(size, dragAmount)
        }
    }

    // 只追踪 press/release/点击飞行这几个离散状态切换的 Job，新动作会取消未执行完的旧收回；
    // value 位置动画由 Animatable 自带 MutatorMutex 调度，保持官方弹簧速度连续性。
    private var pressJob: Job? = null
    private var releaseJob: Job? = null
    private var animateJob: Job? = null

    private fun startPressAnimations(
        targetScaleX: Float,
        targetScaleY: Float,
        targetIconScale: Float,
    ) {
        releaseJob?.cancel()
        pressJob?.cancel()
        velocityTracker.resetTracking()
        pressJob = animationScope.launch {
            coroutineScope {
                launch { pressProgressAnimation.animateTo(1f, pressProgressAnimationSpec) }
                launch { scaleXAnimation.animateTo(targetScaleX, scaleXAnimationSpec) }
                launch { scaleYAnimation.animateTo(targetScaleY, scaleYAnimationSpec) }
                launch { iconScaleAnimation.animateTo(targetIconScale, iconScaleAnimationSpec) }
            }
        }
    }

    fun press(
        scaleX: Float = pressedScaleX,
        scaleY: Float = pressedScaleY,
        iconScale: Float = iconScalePressed,
    ) {
        animateJob?.cancel()
        startPressAnimations(scaleX, scaleY, iconScale)
    }

    private fun scheduleRelease(expectedTarget: Float) {
        releaseJob?.cancel()
        releaseJob = animationScope.launch {
            awaitFrame()
            val threshold = (valueRange.endInclusive - valueRange.start) * 0.025f
            if (abs(value - expectedTarget) >= threshold) {
                snapshotFlow { valueAnimation.value }
                    .filter { abs(it - expectedTarget) < threshold }
                    .first()
            }
            // 官方做法：位置落到位就直接用同一组弹簧收回（不回退成匀速动画，也没有额外停留）。
            pressJob?.cancel()
            coroutineScope {
                launch { pressProgressAnimation.animateTo(0f, pressProgressAnimationSpec) }
                launch { scaleXAnimation.animateTo(initialScale, scaleXAnimationSpec) }
                launch { scaleYAnimation.animateTo(initialScale, scaleYAnimationSpec) }
                launch { iconScaleAnimation.animateTo(1f, iconScaleAnimationSpec) }
            }
        }
    }

    fun release(expectedTarget: Float = targetValue) {
        animateJob?.cancel()
        scheduleRelease(expectedTarget)
    }

    /**
     * 点击切换 / 外部切页：1:1 照官方 `animateToValue` 的流程——
     * 1. `press()` 立刻鼓起（按压进度 1000 弹簧、横纵缩放 250 欠阻尼弹簧），水滴在同一时刻开始变大；
     * 2. 位置用 `spring(1f, 1000f)` 飞向目标（跨 3 格约 130ms，途中折射掠过中间图标）；
     * 3. `release()` 内部等到位置进入 2.5% 阈值就立刻用同一组弹簧收回，落位即缩、没有额外停留。
     */
    fun animateBigDropletTo(value: Float) {
        animateJob?.cancel()
        val target = value.coerceIn(valueRange)
        animateJob = animationScope.launch {
            startPressAnimations(pressedScaleX, pressedScaleY, iconScalePressed)
            updateValue(target, gentle = false)
            scheduleRelease(target)
        }
    }

    fun updateValue(value: Float, gentle: Boolean = false) {
        val spec: FiniteAnimationSpec<Float> = if (gentle) gentleValueAnimationSpec else valueAnimationSpec
        updateValueWithSpec(value, spec)
    }

    private fun updateValueWithSpec(value: Float, spec: AnimationSpec<Float>) {
        val targetValue = value.coerceIn(valueRange)
        animationScope.launch {
            valueAnimation.animateTo(targetValue, spec) { updateVelocity() }
        }
    }

    fun animateToValue(value: Float) {
        animateBigDropletTo(value)
    }

    private fun updateVelocity() {
        velocityTracker.addPosition(
            android.os.SystemClock.uptimeMillis(),
            Offset(value, 0f)
        )
        val targetVelocity = velocityTracker.calculateVelocity().x / (valueRange.endInclusive - valueRange.start)
        animationScope.launch { velocityAnimation.animateTo(targetVelocity, velocityAnimationSpec) }
    }
}
