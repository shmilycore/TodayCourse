package com.todaycourse.app.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.Text
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * 「新岁红」的几何小篆羊符号（方案甲）。
 *
 * 源矢量是 7 段圆头线段：一条竖身、两条向上收拢的羊角、两条外展的角尖、两道横线；
 * viewBox 144.38×179.18、描边 13.32、round cap/join。这里按等比缩放画到任意绘制框里，
 * 顶栏小签与底栏方扣用的是同一份几何数据，保证上下呼应。
 */
private object YangGlyph {
    const val ViewWidth = 144.38f
    const val ViewHeight = 179.18f
    const val StrokeWidth = 13.32f

    /** 每段是 x1, y1, x2, y2。 */
    val segments: List<FloatArray> = listOf(
        floatArrayOf(72.19f, 169.19f, 72.19f, 53.19f),
        floatArrayOf(72.19f, 53.19f, 41.19f, 9.99f),
        floatArrayOf(72.19f, 53.19f, 103.19f, 9.99f),
        floatArrayOf(50.38f, 22.79f, 9.99f, 43.29f),
        floatArrayOf(94.00f, 22.79f, 134.39f, 43.29f),
        floatArrayOf(18.49f, 86.29f, 125.89f, 86.29f),
        floatArrayOf(18.49f, 122.29f, 125.89f, 122.29f),
    )
}

/** 在 [bounds] 内等比居中画一枚羊，保持矢量原始比例。 */
private fun DrawScope.drawYangGlyph(color: Color, bounds: Rect) {
    val scale = min(bounds.width / YangGlyph.ViewWidth, bounds.height / YangGlyph.ViewHeight)
    val dx = bounds.left + (bounds.width - YangGlyph.ViewWidth * scale) / 2f
    val dy = bounds.top + (bounds.height - YangGlyph.ViewHeight * scale) / 2f
    val stroke = YangGlyph.StrokeWidth * scale
    YangGlyph.segments.forEach { s ->
        drawLine(
            color = color,
            start = Offset(dx + s[0] * scale, dy + s[1] * scale),
            end = Offset(dx + s[2] * scale, dy + s[3] * scale),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

/**
 * 「2027 新岁」小签：只在「新岁红」主题下出现在顶栏，是这套主题的跨页装饰。
 *
 * 规格按方案甲定稿：高 32dp、圆角 10dp、左右内边距 8dp、1dp 细描边；左侧红羊绘制框 18×22dp，
 * 与「2027」间距 6dp；2027 用 16sp/20sp 衬线粗体，分隔线 1×14dp，两侧各 6dp，「新岁」11sp/15sp。
 * 切回其他主题时整枚小签不渲染；[forceVisible] 只用于外观页的选项卡预览。
 */
@Composable
fun NewYearBadge(
    modifier: Modifier = Modifier,
    forceVisible: Boolean = false,
    compact: Boolean = false,
) {
    if (!forceVisible && LocalScheduleThemeId.current != ScheduleThemes.NewYearId) return
    val dark = AppTheme.colors.isDark
    val fill = if (dark) Color(0xFF382022) else Color(0xFFFFF2EE)
    val stroke = if (dark) Color(0xFF6B3836) else Color(0xFFF2C7C2)
    val mark = if (dark) Color(0xFFFF8A80) else Color(0xFFB4232A)
    val labelColor = if (dark) Color(0xFFF0C987) else Color(0xFF8A5A18)
    val shape = RoundedCornerShape(if (compact) 8.dp else 10.dp)
    Row(
        modifier = modifier
            .height(if (compact) 24.dp else 32.dp)
            .clip(shape)
            .background(fill)
            .border(1.dp, stroke, shape)
            .padding(horizontal = if (compact) 6.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(
            modifier = Modifier.size(
                width = if (compact) 13.dp else 18.dp,
                height = if (compact) 16.dp else 22.dp,
            ),
        ) {
            drawYangGlyph(mark, Rect(Offset.Zero, size))
        }
        Spacer(Modifier.width(if (compact) 4.dp else 6.dp))
        Text(
            text = "2027",
            color = mark,
            fontSize = if (compact) 12.sp else 16.sp,
            lineHeight = if (compact) 15.sp else 20.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
        )
        Spacer(Modifier.width(if (compact) 4.dp else 6.dp))
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(if (compact) 10.dp else 14.dp)
                .background(stroke),
        )
        Spacer(Modifier.width(if (compact) 4.dp else 6.dp))
        Text(
            text = "新岁",
            color = labelColor,
            fontSize = if (compact) 10.sp else 11.sp,
            lineHeight = if (compact) 13.sp else 15.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

/**
 * 底栏 A 的背景装饰：上缘两段暖金细线 + 中央红方扣里的金色小篆羊 + 两侧小卷角。
 *
 * 画在底栏自己的绘制层里（先画组件再叠装饰），不拦触摸；只在新岁红主题下挂载，
 * 设置二级页隐藏底栏时用 160ms 淡出，避免装饰比底栏晚消失。
 */
@Composable
fun rememberNewYearBarArt(visible: Boolean): Modifier {
    val alpha = remember { Animatable(if (visible) 1f else 0f) }
    LaunchedEffect(visible) {
        alpha.animateTo(if (visible) 1f else 0f, tween(durationMillis = 160))
    }
    val dark = AppTheme.colors.isDark
    return remember(dark) {
        Modifier.drawWithContent {
            drawContent()
            val a = alpha.value
            if (a > 0.01f) drawNewYearBarArt(alpha = a, dark = dark)
        }
    }
}

/**
 * 底栏装饰的「画进底栏」版本：由玻璃底栏自己把它摆在玻璃表面之上、滑块之下，
 * 并同时录进滑块的采样层，滑块滑过时金线与方扣会被镜片一起折射。
 *
 * [topOffset] 用来把坐标对齐到底栏外框：采样层只有滑块那么高，需要上移 (外框高 - 滑块高) / 2。
 */
@Composable
fun NewYearBarOrnament(
    modifier: Modifier = Modifier,
    alpha: Float = 1f,
    topOffset: androidx.compose.ui.unit.Dp = 0.dp,
) {
    val dark = AppTheme.colors.isDark
    Canvas(modifier) {
        translate(top = topOffset.toPx()) {
            drawNewYearBarArt(alpha = alpha, dark = dark)
        }
    }
}

private fun DrawScope.drawNewYearBarArt(alpha: Float, dark: Boolean) {
    val cx = size.width / 2f

    // 中央小红方扣：15×15dp、圆角 3dp、中心在底栏上沿下方 2.5dp（骑在边框上）。
    val seal = 15.dp.toPx()
    val centerY = 2.5.dp.toPx()
    val sealTop = centerY - seal / 2f
    val sealLeft = cx - seal / 2f
    drawRoundRect(
        color = (if (dark) Color(0xFFC83232) else Color(0xFFB4232A)).copy(alpha = alpha),
        topLeft = Offset(sealLeft, sealTop),
        size = Size(seal, seal),
        cornerRadius = CornerRadius(3.dp.toPx()),
    )
    // 方扣里的金色小篆羊，绘制区 11.2×11.2dp。
    val glyph = 11.2.dp.toPx()
    drawYangGlyph(
        color = Color(0xFFF6DAA4).copy(alpha = alpha),
        bounds = Rect(
            left = cx - glyph / 2f,
            top = sealTop + (seal - glyph) / 2f,
            right = cx + glyph / 2f,
            bottom = sealTop + (seal + glyph) / 2f,
        ),
    )

    // 两侧小卷角：8×10dp，贴方扣左右各留 1dp，垂直居中；右侧镜像。
    val hornHalf = 4.dp.toPx()
    val leftCenter = Offset(sealLeft - 1.dp.toPx() - hornHalf, centerY)
    drawRamCurl(leftCenter, dark, alpha)
    val rightCenter = Offset(sealLeft + seal + 1.dp.toPx() + hornHalf, centerY)
    withTransform({ scale(scaleX = -1f, scaleY = 1f, pivot = rightCenter) }) {
        drawRamCurl(rightCenter, dark, alpha)
    }
}

/** 小卷角：朱砂主线绕成一只羊角（外圈留口 + 向内收的小钩），配两道暖金节纹。 */
private fun DrawScope.drawRamCurl(center: Offset, dark: Boolean, alpha: Float) {
    val red = (if (dark) Color(0xFFC83232) else Color(0xFFB4232A)).copy(alpha = alpha)
    val gold = (if (dark) Color(0xFFD8AD5C) else Color(0xFFC9932B)).copy(alpha = alpha)
    val rx = 3.2.dp.toPx()
    val ry = 4.0.dp.toPx()
    val innerR = 1.55.dp.toPx()
    val outer = Rect(center.x - rx, center.y - ry, center.x + rx, center.y + ry)
    // 内钩略偏向方扣一侧，形成“角尖往里卷”的收口。
    val inner = Rect(
        center.x - innerR + 0.55.dp.toPx(),
        center.y - innerR,
        center.x + innerR + 0.55.dp.toPx(),
        center.y + innerR,
    )
    val path = Path().apply {
        addArc(outer, startAngleDegrees = 330f, sweepAngleDegrees = 300f)
        addArc(inner, startAngleDegrees = 270f, sweepAngleDegrees = 200f)
    }
    drawPath(path, red, style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round))

    // 暖金节纹：沿外圈的法向画两小段短划。
    listOf(25f, 155f).forEach { deg ->
        val a = Math.toRadians(deg.toDouble())
        val px = center.x + (rx * cos(a)).toFloat()
        val py = center.y + (ry * sin(a)).toFloat()
        val nx0 = cos(a) / rx
        val ny0 = sin(a) / ry
        val norm = kotlin.math.sqrt((nx0 * nx0 + ny0 * ny0).toFloat()).coerceAtLeast(0.0001f)
        val nx = (nx0 / norm).toFloat()
        val ny = (ny0 / norm).toFloat()
        val half = 1.8.dp.toPx()
        drawLine(
            color = gold,
            start = Offset(px - nx * half, py - ny * half),
            end = Offset(px + nx * half, py + ny * half),
            strokeWidth = 1.2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}