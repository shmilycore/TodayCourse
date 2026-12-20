package com.todaycourse.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.todaycourse.app.core.Course
import com.todaycourse.app.core.ScheduleEvent
import com.todaycourse.app.core.ScheduleSnapshot
import com.todaycourse.app.core.scheduleSnapshotOf
import com.todaycourse.app.data.AppController
import com.todaycourse.app.ui.theme.AppTheme
import kotlinx.coroutines.delay
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import top.yukonga.miuix.kmp.symbol.toImageVector
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.math.abs

private val CellGap = 3.dp
private val SectionGap = 10.dp
private val LabelTop = 14.dp
private val PeriodColumnWidth = 34.dp
private val ScreenHorizontalPadding = 10.dp
private val CardInsideHorizontal = 4.dp
private val CardInsideVertical = 6.dp
private val DayHeaderHeight = 34.dp
private val DayHeaderSpacing = 2.dp
private const val MaxViewedWeek = 60

private data class TimetableMetrics(
    val cellHeight: Dp,
    val courseTextWidth: Dp,
) {
    fun periodTop(period: Int): Dp {
        val p = period.coerceIn(1, 12)
        val extra = (if (p > 4) 1 else 0) + (if (p > 8) 1 else 0)
        return LabelTop + (cellHeight + CellGap) * (p - 1).toFloat() + SectionGap * extra.toFloat()
    }

    fun blockHeight(startPeriod: Int, endPeriod: Int): Dp {
        val count = (endPeriod - startPeriod + 1).coerceAtLeast(1)
        return cellHeight * count.toFloat() + CellGap * (count - 1).toFloat()
    }

    val gridHeight: Dp
        get() = LabelTop + cellHeight * 12f + CellGap * 11f + SectionGap * 2f

    /** Maps the wall-clock minute onto the timetable's vertical axis (null outside 08:20–21:40). */
    fun nowLineOffset(nowMinutes: Int): Dp? {
        val pStart = 1
        val pEnd = 12
        if (nowMinutes < TimeSlots.startMinutes(pStart) || nowMinutes > TimeSlots.endMinutes(pEnd)) return null
        for (p in pStart..pEnd) {
            val s = TimeSlots.startMinutes(p)
            val e = TimeSlots.endMinutes(p)
            if (nowMinutes in s..e) {
                val fraction = (nowMinutes - s).toFloat() / (e - s).coerceAtLeast(1).toFloat()
                return periodTop(p) + cellHeight * fraction
            }
        }
        // In a break or lunch/dinner gap: sit at the bottom of the preceding period.
        var last: Int? = null
        for (p in pStart..pEnd) {
            if (TimeSlots.endMinutes(p) <= nowMinutes) last = p
        }
        return last?.let { periodTop(it) + cellHeight }
    }
}

private data class BlockTextFit(
    val nameSp: Float,
    val detailSp: Float,
    val nameLineSp: Float,
    val detailLineSp: Float,
)

private fun mondayOf(date: LocalDate): String =
    date.minusDays((date.dayOfWeek.value - 1).toLong()).toString()

private fun shiftMonday(mondayIso: String, weeks: Long): String? =
    runCatching { LocalDate.parse(mondayIso).plusWeeks(weeks).toString() }.getOrNull()

@Composable
fun ScheduleScreen(
    controller: AppController,
    scaffoldPadding: PaddingValues,
    onOpenLogin: () -> Unit,
) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            now = LocalDateTime.now()
        }
    }
    val haptics = LocalAppHaptics.current
    val todayIso = now.toLocalDate().toString()
    val nowMinutes = now.hour * 60 + now.minute
    var viewedMonday by rememberSaveable { mutableStateOf(mondayOf(LocalDate.now())) }
    var selectedCourse by remember { mutableStateOf<Course?>(null) }
    val currentMonday = mondayOf(now.toLocalDate())

    val state = controller.state
    val colors = AppTheme.colors
    val snapshot = remember(state.courses, state.termStart, todayIso, nowMinutes, viewedMonday) {
        scheduleSnapshotOf(state.courses, state.termStart, todayIso, nowMinutes, viewedMonday)
    }
    val canGoPrevious = snapshot.viewedWeek > 1
    val canGoNext = snapshot.viewedWeek < MaxViewedWeek

    var dragging by remember { mutableStateOf(false) }
    var dragPx by remember { mutableFloatStateOf(0f) }
    val settledDragOffset by animateFloatAsState(
        targetValue = if (dragging) dragPx else 0f,
        animationSpec = if (dragging) snap() else tween(200, easing = AppMotion.EaseOut),
        label = "weekDragOffset",
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .pointerInput(viewedMonday, canGoPrevious, canGoNext, haptics) {
                val threshold = 56.dp.toPx()
                val maxDrag = 96.dp.toPx()
                var dragTotal = 0f
                var thresholdFelt = false
                detectHorizontalDragGestures(
                    onDragStart = {
                        dragTotal = 0f
                        thresholdFelt = false
                        dragging = true
                        dragPx = 0f
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        dragTotal += dragAmount
                        dragPx = (dragPx + dragAmount).coerceIn(-maxDrag, maxDrag)
                        if (!thresholdFelt && abs(dragTotal) >= threshold) {
                            val allowed = (dragTotal < 0f && canGoNext) || (dragTotal > 0f && canGoPrevious)
                            if (allowed) {
                                thresholdFelt = true
                                haptics.threshold()
                            }
                        }
                    },
                    onDragEnd = {
                        val moved = dragTotal
                        dragTotal = 0f
                        thresholdFelt = false
                        dragging = false
                        dragPx = 0f
                        if (moved <= -threshold && canGoNext) {
                            shiftMonday(viewedMonday, 1)?.let {
                                haptics.tick()
                                viewedMonday = it
                            }
                        } else if (moved >= threshold && canGoPrevious) {
                            shiftMonday(viewedMonday, -1)?.let {
                                haptics.tick()
                                viewedMonday = it
                            }
                        }
                    },
                    onDragCancel = {
                        dragTotal = 0f
                        thresholdFelt = false
                        dragging = false
                        dragPx = 0f
                    },
                )
            },
    ) {
        val topInset = scaffoldPadding.calculateTopPadding()
        val bottomInset = scaffoldPadding.calculateBottomPadding()
        val outerTop = topInset + 4.dp
        // The add button now lives in the header, so the timetable can use the old FAB strip.
        val outerBottom = bottomInset + 8.dp
        val usableHeight = maxHeight - outerTop - outerBottom

        val spacing = 8.dp
        val headerHeight = 50.dp
        val bannerHeight = 60.dp
        val cardChrome = DayHeaderHeight + DayHeaderSpacing + CardInsideVertical * 2
        val showBanner = usableHeight >= 540.dp
        val fixedGrid = LabelTop + CellGap * 11f + SectionGap * 2f
        val reserved = headerHeight +
            (if (showBanner) bannerHeight + spacing * 2 else spacing) +
            cardChrome + fixedGrid + 4.dp
        val rawCellHeight = (usableHeight - reserved) / 12f
        val cellHeight = rawCellHeight.coerceIn(22.dp, 48.dp)

        val cardContentWidth = maxWidth - ScreenHorizontalPadding * 2 - CardInsideHorizontal * 2
        val dayColumnWidth = (cardContentWidth - PeriodColumnWidth) / 7f
        // 2dp block padding + 3dp color bar + 3dp inner text padding.
        val courseTextWidth = (dayColumnWidth - 8.dp).coerceAtLeast(24.dp)
        val metrics = remember(cellHeight, courseTextWidth) { TimetableMetrics(cellHeight, courseTextWidth) }
        val textMeasurer = rememberTextMeasurer()
        val density = LocalDensity.current
        val gapPx = with(density) { 1.dp.roundToPx() }

        AnimatedContent(
            targetState = viewedMonday,
            transitionSpec = {
                val forward = targetState > initialState
                val enter = slideInHorizontally(
                    animationSpec = tween(300, easing = AppMotion.EaseOut),
                    initialOffsetX = { fullWidth -> if (forward) fullWidth else -fullWidth },
                ) + fadeIn(animationSpec = tween(180))
                val exit = slideOutHorizontally(
                    animationSpec = tween(240, easing = AppMotion.EaseIn),
                    targetOffsetX = { fullWidth -> if (forward) -fullWidth / 3 else fullWidth / 3 },
                ) + fadeOut(animationSpec = tween(170))
                enter togetherWith exit
            },
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { translationX = settledDragOffset * 0.25f }
                .padding(
                    start = ScreenHorizontalPadding,
                    end = ScreenHorizontalPadding,
                    top = outerTop,
                    bottom = outerBottom,
                ),
            label = "weekPage",
        ) { pageMonday ->
            val pageSnapshot = remember(state.courses, state.termStart, todayIso, nowMinutes, pageMonday) {
                scheduleSnapshotOf(state.courses, state.termStart, todayIso, nowMinutes, pageMonday)
            }
            val pageTodayIndex = pageSnapshot.weekDates.indexOf(todayIso)
            val pageCanPrevious = pageSnapshot.viewedWeek > 1
            val pageCanNext = pageSnapshot.viewedWeek < MaxViewedWeek

            Column(modifier = Modifier.fillMaxSize()) {
                WeekHeader(
                    snapshot = pageSnapshot,
                    termStart = state.termStart,
                    emptyWeek = pageSnapshot.ok && state.courses.isNotEmpty() && pageSnapshot.occurrences.isEmpty(),
                    canGoPrevious = pageCanPrevious,
                    canGoNext = pageCanNext,
                    onPrevious = {
                        if (viewedMonday == pageMonday) {
                            shiftMonday(pageMonday, -1)?.let {
                                haptics.tick()
                                viewedMonday = it
                            }
                        }
                    },
                    onNext = {
                        if (viewedMonday == pageMonday) {
                            shiftMonday(pageMonday, 1)?.let {
                                haptics.tick()
                                viewedMonday = it
                            }
                        }
                    },
                    onBackToCurrent = {
                        if (viewedMonday != currentMonday) {
                            haptics.tick()
                            viewedMonday = currentMonday
                        }
                    },
                )

                when {
                    !pageSnapshot.ok -> {
                        Spacer(modifier = Modifier.height(10.dp))
                        EmptyStateCard(
                            title = "课表暂时显示不出来",
                            body = pageSnapshot.message.ifBlank { "本地计算模块返回了异常，请重试。" },
                            actionLabel = "重试",
                            onAction = { viewedMonday = currentMonday },
                        )
                    }

                    state.courses.isEmpty() -> {
                        Spacer(modifier = Modifier.height(10.dp))
                        EmptyStateCard(
                            title = "还没有课表",
                            body = "从教务同步本学期的课程。课表只保存在这台设备上，也可以在设置的“数据与隐私”里清空本地数据。",
                            actionLabel = "从教务同步",
                            onAction = onOpenLogin,
                        )
                    }

                    else -> {
                        if (showBanner) {
                            Spacer(modifier = Modifier.height(spacing))
                            NextClassBanner(snapshot = pageSnapshot, showDetails = state.showCourseDetails)
                        }
                        Spacer(modifier = Modifier.height(spacing))
                        TimetableCard(
                            snapshot = pageSnapshot,
                            todayIndex = pageTodayIndex,
                            nowMinutes = nowMinutes,
                            metrics = metrics,
                            showDetails = state.showCourseDetails,
                            textMeasurer = textMeasurer,
                            gapPx = gapPx,
                            onCourseClick = { course ->
                                haptics.tap()
                                selectedCourse = course
                            },
                        )
                    }
                }
            }
        }
        CourseDetailSheet(
            course = selectedCourse,
            onDismiss = {
                haptics.tap()
                selectedCourse = null
            },
        )
    }
}

@Composable
private fun WeekHeader(
    snapshot: ScheduleSnapshot,
    termStart: String,
    emptyWeek: Boolean,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onBackToCurrent: () -> Unit,
) {
    val colors = AppTheme.colors
    val range = formatWeekRange(snapshot.viewedMonday, snapshot.weekDates.lastOrNull() ?: snapshot.viewedMonday)
    val weekTitle = if (snapshot.viewedWeek < 1) "学期前" else "第 ${snapshot.viewedWeek} 周"
    val baseSubtitle = if (range.isBlank()) termShortFromStart(termStart) else "${termShortFromStart(termStart)} · $range"
    val subtitle = when {
        snapshot.viewedWeek < 1 -> "学期未开始 · 第 1 周从 ${formatMonthDay(snapshot.thisMonday)} 起"
        emptyWeek -> "$baseSubtitle · 本周无课"
        else -> baseSubtitle
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = weekTitle,
                color = colors.ink,
                fontSize = 22.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = subtitle,
                    modifier = Modifier.weight(1f, fill = false),
                    color = colors.inkMuted,
                    fontSize = 10.5.sp,
                    lineHeight = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!snapshot.isCurrentWeek) {
                    Text(
                        text = "回到本周",
                        modifier = Modifier
                            .padding(start = 6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(colors.accentSoft)
                            .clickable(onClick = onBackToCurrent)
                            .padding(horizontal = 5.dp, vertical = 2.dp),
                        color = colors.accent,
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                    )
                }
            }
        }
        Row(
            modifier = Modifier.padding(start = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            WeekChevron(
                icon = MiuixIcons.Symbol.ChevronBackward.toImageVector(),
                description = "上一周",
                enabled = canGoPrevious,
                onClick = onPrevious,
            )
            WeekChevron(
                icon = MiuixIcons.Symbol.ChevronForward.toImageVector(),
                description = "下一周",
                enabled = canGoNext,
                onClick = onNext,
            )
        }
    }
}

@Composable
private fun WeekChevron(
    icon: ImageVector,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = AppTheme.colors
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(36.dp)) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            modifier = Modifier.size(22.dp),
            tint = if (enabled) colors.inkSoft else colors.inkMuted.copy(alpha = 0.35f),
        )
    }
}

private fun nextCaption(event: ScheduleEvent): String {
    if (event.isToday) {
        val minutes = event.minutesUntil
        return when {
            minutes == null -> "下一节"
            minutes < 60 -> "下一节 · 还有 $minutes 分钟"
            else -> {
                val h = minutes / 60
                val m = minutes % 60
                "下一节 · 还有 ${h} 小时" + if (m > 0) " $m 分" else ""
            }
        }
    }
    if (event.isTomorrow) return "明天 · ${event.startTime}"
    val dayLabel = weekdayNames.getOrElse(event.day - 1) { "" }
    val wait = event.minutesUntil
    val waitText = when {
        wait == null -> ""
        wait < 24 * 60 -> " · 还有 ${wait / 60} 小时"
        else -> " · 还有 ${wait / (24 * 60)} 天"
    }
    return "$dayLabel ${formatMonthDay(event.date)}$waitText"
}

private fun classMeta(course: Course, startTime: String, endTime: String, showDetails: Boolean): String {
    val parts = ArrayList<String>()
    if (showDetails) {
        course.room.takeIf { it.isNotBlank() }?.let { parts.add(it) }
        course.teacher.takeIf { it.isNotBlank() }?.let { parts.add(it) }
    }
    parts.add("$startTime–$endTime")
    return parts.joinToString(" · ")
}

@Composable
private fun NextClassBanner(snapshot: ScheduleSnapshot, showDetails: Boolean) {
    val colors = AppTheme.colors
    val live = snapshot.live
    val next = snapshot.next
    val caption: String
    val title: String
    val meta: String
    if (live != null) {
        caption = if (live.minutesLeft != null) "正在上 · 还剩 ${live.minutesLeft} 分钟" else "正在上"
        title = live.course.name
        meta = classMeta(live.course, live.startTime, live.endTime, showDetails)
    } else if (next != null) {
        caption = nextCaption(next)
        title = next.course.name
        meta = classMeta(next.course, next.startTime, next.endTime, showDetails)
    } else {
        caption = "课表"
        title = "近两周没有课程"
        meta = "学期开始后，下一节课会显示在这里。"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 14.dp,
        insideMargin = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        colors = CardDefaults.defaultColors(color = colors.card, contentColor = colors.ink),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(30.dp)
                    .background(colors.accent, RoundedCornerShape(2.dp)),
            )
            Column(
                modifier = Modifier
                    .padding(start = 11.dp)
                    .weight(1f),
            ) {
                Text(
                    text = caption,
                    color = colors.accent,
                    fontSize = 11.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = title,
                    modifier = Modifier.padding(top = 1.dp),
                    color = colors.ink,
                    fontSize = 15.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = meta,
                    modifier = Modifier.padding(top = 1.dp),
                    color = colors.inkSoft,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun TimetableCard(
    snapshot: ScheduleSnapshot,
    todayIndex: Int,
    nowMinutes: Int,
    metrics: TimetableMetrics,
    showDetails: Boolean,
    textMeasurer: TextMeasurer,
    gapPx: Int,
    onCourseClick: (Course) -> Unit,
) {
    val colors = AppTheme.colors
    Card(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        insideMargin = PaddingValues(horizontal = CardInsideHorizontal, vertical = CardInsideVertical),
        colors = CardDefaults.defaultColors(color = colors.card, contentColor = colors.ink),
    ) {
        // Day header
        Row(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.width(PeriodColumnWidth))
            for (day in 1..7) {
                val dateIso = snapshot.weekDates.getOrNull(day - 1).orEmpty()
                val isToday = day - 1 == todayIndex
                val date = runCatching { LocalDate.parse(dateIso) }.getOrNull()
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 1.dp)
                        .height(DayHeaderHeight)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isToday) colors.accentSoft else Color.Transparent),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = weekdayShortNames[day - 1],
                        color = if (isToday) colors.accent else colors.inkMuted,
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                    )
                    Text(
                        text = date?.dayOfMonth?.toString().orEmpty(),
                        color = if (isToday) colors.accent else colors.ink,
                        fontSize = 14.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(DayHeaderSpacing))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(metrics.gridHeight),
        ) {
            // Period guides and faint day separators.
            Canvas(modifier = Modifier.fillMaxSize()) {
                val left = PeriodColumnWidth.toPx()
                val colW = (size.width - left) / 7f
                val hairline = colors.hairline
                for (p in 1..12) {
                    val y = metrics.periodTop(p).toPx()
                    drawLine(
                        color = hairline.copy(alpha = 0.8f),
                        start = Offset(left + 1.dp.toPx(), y),
                        end = Offset(size.width - 1.dp.toPx(), y),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
                for (i in 1..6) {
                    val x = left + colW * i
                    drawLine(
                        color = hairline.copy(alpha = 0.4f),
                        start = Offset(x, LabelTop.toPx()),
                        end = Offset(x, size.height),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
            }

            // Left rail: start and end time for every period instead of a period number.
            Box(
                modifier = Modifier
                    .width(PeriodColumnWidth)
                    .fillMaxHeight(),
            ) {
                Text(
                    text = "上午",
                    modifier = Modifier
                        .width(PeriodColumnWidth)
                        .height(LabelTop)
                        .wrapTextCenter(),
                    color = colors.inkMuted,
                    fontSize = 8.sp,
                    lineHeight = 10.sp,
                    textAlign = TextAlign.Center,
                )
                SectionLabel("下午", metrics.periodTop(5) - SectionGap + 1.dp)
                SectionLabel("晚间", metrics.periodTop(9) - SectionGap + 1.dp)
                val compactRail = metrics.cellHeight < 30.dp
                for (period in 1..12) {
                    Column(
                        modifier = Modifier
                            .offset(y = metrics.periodTop(period))
                            .width(PeriodColumnWidth)
                            .height(metrics.cellHeight),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = TimeSlots.startTime(period),
                            color = colors.inkSoft,
                            fontSize = if (compactRail) 7.2.sp else 8.sp,
                            lineHeight = if (compactRail) 8.2.sp else 9.4.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                        )
                        Text(
                            text = TimeSlots.endTime(period),
                            color = colors.inkMuted,
                            fontSize = if (compactRail) 6.8.sp else 7.4.sp,
                            lineHeight = if (compactRail) 7.8.sp else 8.8.sp,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Seven day columns with highlight, empty cells and course blocks.
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = PeriodColumnWidth),
            ) {
                for (day in 1..7) {
                    val dayCourses = snapshot.occurrences
                        .filter { it.day == day }
                        .sortedWith(compareBy({ it.startPeriod }, { it.endPeriod }))
                    val covered = HashSet<Int>()
                    dayCourses.forEach { c -> for (p in c.startPeriod..c.endPeriod) covered.add(p) }
                    val isToday = day - 1 == todayIndex

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    ) {
                        if (isToday) {
                            Box(
                                modifier = Modifier
                                    .offset(y = LabelTop)
                                    .padding(horizontal = 1.dp)
                                    .fillMaxWidth()
                                    .height(metrics.gridHeight - LabelTop)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(colors.todayTint),
                            )
                        }
                        for (period in 1..12) {
                            if (period !in covered) {
                                Box(
                                    modifier = Modifier
                                        .offset(y = metrics.periodTop(period))
                                        .padding(horizontal = 1.dp)
                                        .fillMaxWidth()
                                        .height(metrics.cellHeight),
                                )
                            }
                        }
                        dayCourses.forEach { course ->
                            CourseBlock(
                                course = course,
                                metrics = metrics,
                                showDetails = showDetails,
                                textMeasurer = textMeasurer,
                                gapPx = gapPx,
                                onClick = { onCourseClick(course) },
                            )
                        }
                    }
                }
            }

            // Signature: the "now" line and dot in today's column.
            if (todayIndex in 0..6) {
                val lineOffset = metrics.nowLineOffset(nowMinutes)
                if (lineOffset != null) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val left = PeriodColumnWidth.toPx()
                        val colW = (size.width - left) / 7f
                        val x0 = left + colW * todayIndex + 4.dp.toPx()
                        val x1 = left + colW * (todayIndex + 1) - 4.dp.toPx()
                        val y = lineOffset.toPx()
                        val dotX = x0 + 2.5.dp.toPx()
                        drawLine(
                            color = colors.nowLine,
                            start = Offset(dotX, y),
                            end = Offset(x1, y),
                            strokeWidth = 1.5.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        drawCircle(
                            color = colors.nowLine,
                            radius = 3.5.dp.toPx(),
                            center = Offset(dotX, y),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CourseBlock(
    course: Course,
    metrics: TimetableMetrics,
    showDetails: Boolean,
    textMeasurer: TextMeasurer,
    gapPx: Int,
    onClick: () -> Unit,
) {
    val colors = AppTheme.colors
    val palette = colors.courseColors[Math.floorMod(course.colorIndex, 6)]
    val duration = (course.endPeriod - course.startPeriod + 1).coerceAtLeast(1)
    val blockHeight = metrics.blockHeight(course.startPeriod, course.endPeriod)
    val compactCells = metrics.cellHeight < 30.dp

    val details = remember(course.teacher, course.room, showDetails, duration) {
        if (!showDetails) {
            emptyList()
        } else if (duration <= 1) {
            listOf(
                listOf(course.teacher, course.room)
                    .filter { it.isNotBlank() }
                    .joinToString(" "),
            ).filter { it.isNotBlank() }
        } else {
            listOfNotNull(
                course.teacher.takeIf { it.isNotBlank() },
                course.room.takeIf { it.isNotBlank() },
            )
        }
    }

    val widthPx = with(LocalDensity.current) { metrics.courseTextWidth.roundToPx().coerceAtLeast(1) }
    val heightPx = with(LocalDensity.current) {
        (blockHeight - 5.dp).roundToPx().coerceAtLeast(1)
    }
    val fit = remember(course.name, details, widthPx, heightPx, compactCells, textMeasurer) {
        fitCourseText(
            measurer = textMeasurer,
            name = course.name,
            details = details,
            widthPx = widthPx,
            heightPx = heightPx,
            gapPx = gapPx,
            compact = compactCells,
        )
    }

    Row(
        modifier = Modifier
            .offset(y = metrics.periodTop(course.startPeriod))
            .padding(horizontal = 1.dp)
            .fillMaxWidth()
            .height(blockHeight)
            .clip(RoundedCornerShape(8.dp))
            .background(palette.background)
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(palette.bar),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 2.dp, end = 1.dp, top = 2.dp, bottom = 2.dp),
        ) {
            Text(
                text = course.name,
                color = palette.ink,
                fontSize = fit.nameSp.sp,
                lineHeight = fit.nameLineSp.sp,
                fontWeight = FontWeight.Medium,
            )
            details.forEach { detail ->
                Text(
                    text = detail,
                    modifier = Modifier.padding(top = 1.dp),
                    color = palette.ink.copy(alpha = 0.82f),
                    fontSize = fit.detailSp.sp,
                    lineHeight = fit.detailLineSp.sp,
                )
            }
        }
    }
}

/**
 * Picks the largest type scale that fits the entire course name plus every visible detail line
 * inside the fixed-height block. Text is never ellipsized; tight single-period blocks shrink a
 * little instead of dropping characters.
 */
private fun fitCourseText(
    measurer: TextMeasurer,
    name: String,
    details: List<String>,
    widthPx: Int,
    heightPx: Int,
    gapPx: Int,
    compact: Boolean,
): BlockTextFit {
    val maxNameSp = if (compact) 9.4f else 10.2f
    val minNameSp = 5.2f
    val step = 0.25f
    val steps = ((maxNameSp - minNameSp) / step).toInt().coerceAtLeast(1)
    val constraints = Constraints(maxWidth = widthPx)

    fun totalHeight(nameSp: Float): Int {
        val detailSp = nameSp * 0.80f
        val nameLayout = measurer.measure(
            text = AnnotatedString(name),
            style = TextStyle(
                fontSize = nameSp.sp,
                lineHeight = (nameSp * 1.16f).sp,
                fontWeight = FontWeight.Medium,
            ),
            constraints = constraints,
            softWrap = true,
            maxLines = Int.MAX_VALUE,
        )
        var total = nameLayout.size.height
        val detailStyle = TextStyle(
            fontSize = detailSp.sp,
            lineHeight = (detailSp * 1.22f).sp,
            fontWeight = FontWeight.Normal,
        )
        for (detail in details) {
            val layout = measurer.measure(
                text = AnnotatedString(detail),
                style = detailStyle,
                constraints = constraints,
                softWrap = true,
                maxLines = Int.MAX_VALUE,
            )
            total += gapPx + layout.size.height
        }
        return total
    }

    var low = 0
    var high = steps
    var best = steps
    while (low <= high) {
        val mid = (low + high) / 2
        val candidate = maxNameSp - mid * step
        if (totalHeight(candidate) <= heightPx) {
            best = mid
            high = mid - 1
        } else {
            low = mid + 1
        }
    }
    val nameSp = maxNameSp - best * step
    val detailSp = nameSp * 0.80f
    return BlockTextFit(
        nameSp = nameSp,
        detailSp = detailSp,
        nameLineSp = nameSp * 1.16f,
        detailLineSp = detailSp * 1.22f,
    )
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.SectionLabel(text: String, top: Dp) {
    Text(
        text = text,
        modifier = Modifier
            .offset(y = top)
            .width(PeriodColumnWidth)
            .height(10.dp)
            .wrapTextCenter(),
        color = AppTheme.colors.inkMuted,
        fontSize = 8.sp,
        lineHeight = 9.5.sp,
        textAlign = TextAlign.Center,
    )
}

private fun Modifier.wrapTextCenter(): Modifier = this.then(
    Modifier.wrapContentHeight(Alignment.CenterVertically),
)