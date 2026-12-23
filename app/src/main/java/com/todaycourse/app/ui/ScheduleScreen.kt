package com.todaycourse.app.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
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
import com.todaycourse.app.core.Exam
import com.todaycourse.app.core.ScheduleEvent
import com.todaycourse.app.core.ScheduleSnapshot
import com.todaycourse.app.core.scheduleSnapshotOf
import com.todaycourse.app.data.AppController
import com.todaycourse.app.ui.theme.AppTheme
import com.todaycourse.app.ui.theme.CourseColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import top.yukonga.miuix.kmp.squircle.squircleBorder
import top.yukonga.miuix.kmp.symbol.toImageVector
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

private val CellGap = 3.dp
private val SectionGap = 10.dp
private val LabelTop = 14.dp
private val PeriodColumnWidth = 34.dp
private val ScreenHorizontalPadding = 10.dp
private val CardInsideHorizontal = 4.dp
private val CardInsideVertical = 6.dp
private val DayHeaderHeight = 34.dp
private val DayHeaderSpacing = 2.dp
private const val WeekSlideMs = 280
private const val WeekSettleMinMs = 110
// Release speed (in pages per second) above which a drag flings to the neighbouring week.
private const val FlingPagesPerSecond = 0.55f

private data class TimetableMetrics(
    val cellHeight: Dp,
    val courseTextWidth: Dp,
) {
    fun periodTop(period: Int): Dp {
        val p = period.coerceIn(1, 12)
        val extra = (if (p >= TimetableSections.AfternoonStartPeriod) 1 else 0) +
            (if (p >= TimetableSections.EveningStartPeriod) 1 else 0)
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

private fun ScheduleSnapshot.withScheduledExams(exams: List<Exam>, enabled: Boolean): ScheduleSnapshot =
    if (!enabled) this else copy(occurrences = occurrences + examScheduleCoursesForWeek(exams, weekDates))

@Composable
fun ScheduleScreen(
    controller: AppController,
    scaffoldPadding: PaddingValues,
    onOpenLogin: () -> Unit,
    onScrollActiveChange: (Boolean) -> Unit = {},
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
    var selectedCourse by remember { mutableStateOf<Course?>(null) }
    val currentMonday = mondayOf(now.toLocalDate())

    val state = controller.state
    val colors = AppTheme.colors
    val scope = rememberCoroutineScope()
    val initialPage = weekPageForMonday(currentMonday, state.termStart).coerceIn(0, MaxScheduleWeek - 1)
    // The weeks are driven by one fractional page position instead of a lazy pager. Only the
    // pages around `anchorPage` are composed, and `anchorPage` moves once a gesture settles, so
    // the week that is about to slide in is already built before an arrow animation starts.
    // A lazy pager builds it on the main thread halfway through the animation, which is what
    // made switching weeks with the arrows stutter.
    val pagePosition = remember(state.termStart) { Animatable(initialPage.toFloat()) }
    var anchorPage by remember(state.termStart) { mutableIntStateOf(initialPage) }
    // The pages composed are `preparedCenter - 1 .. preparedCenter + 1`. `preparedCenter` trails
    // `anchorPage` by one idle frame: composing and laying out a brand new week page is the most
    // expensive piece of a switch, so it runs only after the settled page has been drawn instead
    // of stretching the last frame of the slide.
    var preparedCenter by remember(state.termStart) { mutableIntStateOf(initialPage) }
    val displayedPage by remember(pagePosition) {
        derivedStateOf { pagePosition.value.roundToInt().coerceIn(0, MaxScheduleWeek - 1) }
    }
    var pagerWidthPx by remember { mutableIntStateOf(0) }
    // True for a whole touch drag including the settle animation that follows the finger lift.
    var dragging by remember { mutableStateOf(false) }
    var motionGeneration by remember { mutableIntStateOf(0) }
    var settleJob by remember { mutableStateOf<Job?>(null) }
    // The next-class banner always describes the current week, never the week being browsed, so
    // it stays put while the pages move and nothing here recomposes on a week change.
    val bannerSnapshot = remember(state.courses, state.termStart, todayIso, nowMinutes, currentMonday) {
        scheduleSnapshotOf(state.courses, state.termStart, todayIso, nowMinutes, currentMonday)
    }

    // One navigation job owns the pages: rapid arrow taps step from the pending target and
    // cancel the previous animation instead of launching competing animations.
    var requestedPage by remember { mutableStateOf<Int?>(null) }
    var animationJob by remember { mutableStateOf<Job?>(null) }

    DisposableEffect(pagePosition) {
        onDispose {
            animationJob?.cancel()
            settleJob?.cancel()
            onScrollActiveChange(false)
        }
    }
    LaunchedEffect(pagePosition) {
        snapshotFlow { dragging || pagePosition.isRunning }
            .distinctUntilChanged()
            .collect { active -> onScrollActiveChange(active) }
    }
    LaunchedEffect(pagePosition) {
        var previousPage = pagePosition.value.roundToInt()
        snapshotFlow { pagePosition.value.roundToInt() }
            .distinctUntilChanged()
            .collect { page ->
                if (page != previousPage) {
                    previousPage = page
                    if (dragging && requestedPage == null) {
                        haptics.threshold()
                    }
                }
            }
    }

    LaunchedEffect(pagePosition) {
        snapshotFlow { !dragging && !pagePosition.isRunning && requestedPage == null }
            .distinctUntilChanged()
            .collect { idle ->
                if (idle && preparedCenter != anchorPage) {
                    // Let the settled frame draw first: the new page is built after it has been
                    // presented, while the timetable is standing still.
                    withFrameNanos { }
                    delay(32)
                    if (!dragging && !pagePosition.isRunning && requestedPage == null) {
                        preparedCenter = anchorPage
                    }
                }
            }
    }

    val navigateToPage: (Int) -> Unit = { rawTarget ->
        val target = rawTarget.coerceIn(0, MaxScheduleWeek - 1)
        val activeTarget = requestedPage
            ?: pagePosition.value.roundToInt().coerceIn(0, MaxScheduleWeek - 1)
        if (target != activeTarget) {
            haptics.tick()
            requestedPage = target
            animationJob?.cancel()
            animationJob = scope.launch {
                try {
                    val current = pagePosition.value
                    val from = floor(current).toInt().coerceIn(0, MaxScheduleWeek - 1)
                    val to = ceil(current).toInt().coerceIn(0, MaxScheduleWeek - 1)
                    val needLo = minOf(from, target)
                    val needHi = maxOf(to, target)
                    if (needHi - needLo > 2) {
                        // A far jump (回到本周 from another week) lands straight on the target.
                        preparedCenter = target
                        pagePosition.snapTo(target.toFloat())
                        anchorPage = target
                    } else {
                        // Keep the composed window over every page the slide will show. In the
                        // steady state the neighbour is already prepared; only a rapid second tap
                        // that outruns the idle preparation builds a page here, before moving.
                        if (needLo < preparedCenter - 1 || needHi > preparedCenter + 1) {
                            preparedCenter = (needLo + needHi) / 2
                            withFrameNanos { }
                            withFrameNanos { }
                        }
                        pagePosition.animateTo(
                            targetValue = target.toFloat(),
                            animationSpec = tween(WeekSlideMs, easing = AppMotion.EaseOut),
                        )
                        anchorPage = target
                    }
                } finally {
                    if (requestedPage == target) requestedPage = null
                }
            }
        }
    }

    val onCourseClick: (Course) -> Unit = remember(haptics) {
        { course ->
            haptics.tap()
            selectedCourse = course
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        val topInset = scaffoldPadding.calculateTopPadding()
        val bottomInset = scaffoldPadding.calculateBottomPadding()
        val outerTop = topInset + 4.dp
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
        // 1dp outer margin per side + 2dp inner text padding per side + 2dp safety margin.
        val courseTextWidth = (dayColumnWidth - 8.dp).coerceAtLeast(24.dp)
        val metrics = remember(cellHeight, courseTextWidth) { TimetableMetrics(cellHeight, courseTextWidth) }
        val timetableHeight = DayHeaderHeight + DayHeaderSpacing + CardInsideVertical * 2 + metrics.gridHeight
        val textMeasurer = rememberTextMeasurer()
        val density = LocalDensity.current
        val gapPx = with(density) { 1.dp.roundToPx() }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = ScreenHorizontalPadding,
                    end = ScreenHorizontalPadding,
                    top = outerTop,
                    bottom = outerBottom,
                ),
        ) {
            WeekHeaderStrip(
                displayedPage = displayedPage,
                termStart = state.termStart,
                courses = state.courses,
                todayIso = todayIso,
                nowMinutes = nowMinutes,
                canGoPrevious = displayedPage > 0,
                canGoNext = displayedPage < MaxScheduleWeek - 1,
                onPrevious = { navigateToPage((requestedPage ?: displayedPage) - 1) },
                onNext = { navigateToPage((requestedPage ?: displayedPage) + 1) },
                onBackToCurrent = {
                    val targetPage = weekPageForMonday(currentMonday, state.termStart)
                    if ((requestedPage ?: displayedPage) != targetPage) {
                        navigateToPage(targetPage)
                    }
                },
            )

            when {
                !bannerSnapshot.ok -> {
                    Spacer(modifier = Modifier.height(10.dp))
                    EmptyStateCard(
                        title = "课表暂时显示不出来",
                        body = bannerSnapshot.message.ifBlank { "本地计算模块返回了异常，请重试。" },
                        actionLabel = "重试",
                        onAction = {
                            navigateToPage(weekPageForMonday(currentMonday, state.termStart))
                        },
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
                        NextClassBanner(snapshot = bannerSnapshot, showDetails = state.showCourseDetails)
                    }
                    Spacer(modifier = Modifier.height(spacing))
                    val dragState = rememberDraggableState { delta ->
                        if (pagerWidthPx > 0) {
                            val minBound = (anchorPage - 1).coerceAtLeast(0).toFloat()
                            val maxBound = (anchorPage + 1).coerceAtMost(MaxScheduleWeek - 1).toFloat()
                            val next = (pagePosition.value - delta / pagerWidthPx).coerceIn(minBound, maxBound)
                            scope.launch { pagePosition.snapTo(next) }
                        }
                    }
                    val settleAfterDrag: suspend (Float) -> Unit = { velocity ->
                        val current = pagePosition.value
                        val pagesPerSecond = if (pagerWidthPx > 0) -velocity / pagerWidthPx else 0f
                        val minBound = (anchorPage - 1).coerceAtLeast(0)
                        val maxBound = (anchorPage + 1).coerceAtMost(MaxScheduleWeek - 1)
                        val target = when {
                            pagesPerSecond > FlingPagesPerSecond -> floor(current).toInt() + 1
                            pagesPerSecond < -FlingPagesPerSecond -> ceil(current).toInt() - 1
                            else -> current.roundToInt()
                        }.coerceIn(minBound, maxBound)
                        val distance = abs(target - current)
                        if (distance > 0.001f) {
                            val duration = (WeekSlideMs * distance).toInt().coerceIn(WeekSettleMinMs, WeekSlideMs)
                            pagePosition.animateTo(target.toFloat(), tween(duration, easing = AppMotion.EaseOut))
                        }
                        anchorPage = target
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(timetableHeight)
                            .clipToBounds()
                            .onSizeChanged { pagerWidthPx = it.width }
                            .draggable(
                                state = dragState,
                                orientation = Orientation.Horizontal,
                                onDragStarted = {
                                    motionGeneration += 1
                                    settleJob?.cancel()
                                    dragging = true
                                    // A drag can reveal either neighbour, so both must exist even
                                    // if the idle preparation for the last slide has not run yet.
                                    if (preparedCenter != anchorPage) preparedCenter = anchorPage
                                },
                                onDragStopped = { velocity ->
                                    val generation = motionGeneration
                                    settleJob?.cancel()
                                    settleJob = scope.launch {
                                        try {
                                            settleAfterDrag(velocity)
                                        } finally {
                                            if (motionGeneration == generation) dragging = false
                                        }
                                    }
                                },
                            ),
                    ) {
                        for (page in (preparedCenter - 1)..(preparedCenter + 1)) {
                            if (page !in 0 until MaxScheduleWeek) continue
                            key(page) {
                                WeekPage(
                                    page = page,
                                    pagePosition = pagePosition,
                                    courses = state.courses,
                                    termStart = state.termStart,
                                    todayIso = todayIso,
                                    nowMinutes = nowMinutes,
                                    exams = state.exams,
                                    showExamsInSchedule = state.showExamsInSchedule,
                                    showDetails = state.showCourseDetails,
                                    showCourseBar = state.showCourseBar,
                                    showCourseBorder = state.showCourseBorder,
                                    metrics = metrics,
                                    textMeasurer = textMeasurer,
                                    gapPx = gapPx,
                                    onCourseClick = onCourseClick,
                                )
                            }
                        }
                    }
                }
            }
        }
        val selectedExam = selectedCourse
            ?.takeIf { it.source == "exam" }
            ?.let { selected -> state.exams.firstOrNull { "exam:${it.id}" == selected.id } }
        CourseDetailSheet(
            course = selectedCourse,
            exam = selectedExam,
            onDismiss = {
                haptics.tap()
                selectedCourse = null
            },
        )
    }
}

/**
 * One week of the timetable. Kept as its own composable so that adding or dropping a neighbour
 * page only composes that one page: the pages that stay on screen have the same arguments and
 * are skipped, and their slide offset is read in the draw phase.
 */
@Composable
private fun WeekPage(
    page: Int,
    pagePosition: Animatable<Float, AnimationVector1D>,
    courses: List<Course>,
    termStart: String,
    todayIso: String,
    nowMinutes: Int,
    exams: List<Exam>,
    showExamsInSchedule: Boolean,
    showDetails: Boolean,
    showCourseBar: Boolean,
    showCourseBorder: Boolean,
    metrics: TimetableMetrics,
    textMeasurer: TextMeasurer,
    gapPx: Int,
    onCourseClick: (Course) -> Unit,
) {
    val pageBase = rememberWeekSnapshot(page, courses, termStart, todayIso, nowMinutes)
    val pageSnapshot = remember(pageBase, exams, showExamsInSchedule) {
        pageBase.withScheduledExams(exams, showExamsInSchedule)
    }
    val pageTodayIndex = pageSnapshot.weekDates.indexOf(todayIso)
    TimetableCard(
        snapshot = pageSnapshot,
        todayIndex = pageTodayIndex,
        nowMinutes = nowMinutes,
        metrics = metrics,
        showDetails = showDetails,
        showCourseBar = showCourseBar,
        showCourseBorder = showCourseBorder,
        textMeasurer = textMeasurer,
        gapPx = gapPx,
        onCourseClick = onCourseClick,
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                // Draw-phase read: the pages follow the finger and the animation frame by frame
                // without recomposing.
                translationX = (page - pagePosition.value) * size.width
            },
    )
}

@Composable
private fun rememberWeekSnapshot(
    page: Int,
    courses: List<Course>,
    termStart: String,
    todayIso: String,
    nowMinutes: Int,
): ScheduleSnapshot {
    val monday = mondayForWeekPage(page, termStart)
    return remember(courses, termStart, todayIso, nowMinutes, monday) {
        scheduleSnapshotOf(courses, termStart, todayIso, nowMinutes, monday)
    }
}

/**
 * Week title block above the timetable. It stays put while the timetable slides underneath:
 * the title, date range and "回到本周" chip swap in place (a short cross-fade) at the moment
 * the majority of the viewport turns to another week, so the header neither drifts with the
 * grid nor lags behind it on a slow device. Only the chevrons stay fixed as well.
 */
@Composable
private fun WeekHeaderStrip(
    displayedPage: Int,
    termStart: String,
    courses: List<Course>,
    todayIso: String,
    nowMinutes: Int,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onBackToCurrent: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 6.dp)
            .height(50.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Crossfade(
            targetState = displayedPage,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            animationSpec = tween(170),
            label = "weekHeader",
        ) { page ->
            val pageSnapshot = rememberWeekSnapshot(page, courses, termStart, todayIso, nowMinutes)
            WeekHeaderPage(
                snapshot = pageSnapshot,
                termStart = termStart,
                emptyWeek = pageSnapshot.ok && courses.isNotEmpty() && pageSnapshot.occurrences.isEmpty(),
                onBackToCurrent = onBackToCurrent,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Row(
            // Nudge the chevrons toward the screen edge so their optical right margin
            // matches the title's left inset instead of looking lopsided.
            modifier = Modifier
                .padding(start = 8.dp)
                .offset(x = 7.dp),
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
private fun WeekHeaderPage(
    snapshot: ScheduleSnapshot,
    termStart: String,
    emptyWeek: Boolean,
    onBackToCurrent: () -> Unit,
    modifier: Modifier = Modifier,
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
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = weekTitle,
            color = colors.ink,
            fontSize = 22.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
        WeekSubtitleRow(
            subtitle = subtitle,
            showBackToCurrent = !snapshot.isCurrentWeek,
            onBackToCurrent = onBackToCurrent,
        )
    }
}

/**
 * Subtitle line plus the "回到本周" chip. The chip is always measured so the row keeps the
 * chip's height even on the current week, where it is hidden: the title above is centered
 * together with this row, and without the reserved height it dropped by a couple of pixels
 * whenever the current week was on screen.
 */
@Composable
private fun WeekSubtitleRow(
    subtitle: String,
    showBackToCurrent: Boolean,
    onBackToCurrent: () -> Unit,
) {
    val colors = AppTheme.colors
    val gapPx = with(LocalDensity.current) { 6.dp.roundToPx() }
    Layout(
        modifier = Modifier.fillMaxWidth(),
        content = {
            Text(
                text = subtitle,
                color = colors.inkMuted,
                fontSize = 10.5.sp,
                lineHeight = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "回到本周",
                modifier = if (showBackToCurrent) {
                    Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(colors.accentSoft)
                        .clickable(onClick = onBackToCurrent)
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                } else {
                    Modifier
                        .alpha(0f)
                        .clearAndSetSemantics {}
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                },
                color = colors.accent,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
            )
        },
    ) { measurables, constraints ->
        val chip = measurables[1].measure(Constraints(maxWidth = constraints.maxWidth))
        val chipSpace = if (showBackToCurrent) chip.width + gapPx else 0
        val text = measurables[0].measure(
            Constraints(maxWidth = (constraints.maxWidth - chipSpace).coerceAtLeast(0)),
        )
        val height = maxOf(text.height, chip.height).coerceIn(constraints.minHeight, constraints.maxHeight)
        val width = constraints.maxWidth
        layout(width, height) {
            text.placeRelative(0, (height - text.height) / 2)
            if (showBackToCurrent) {
                chip.placeRelative(text.width + gapPx, (height - chip.height) / 2)
            }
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
    showCourseBar: Boolean,
    showCourseBorder: Boolean,
    textMeasurer: TextMeasurer,
    gapPx: Int,
    onCourseClick: (Course) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors.schedule
    Card(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        insideMargin = PaddingValues(horizontal = CardInsideHorizontal, vertical = CardInsideVertical),
        colors = CardDefaults.defaultColors(color = colors.surface, contentColor = colors.text),
    ) {
        // Day header: quiet weekday/date labels; today gets a short accent rule above its column.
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
                        .background(if (isToday) colors.today else Color.Transparent),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    if (isToday) {
                        Box(
                            modifier = Modifier
                                .padding(bottom = 1.5.dp)
                                .width(16.dp)
                                .height(2.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(colors.accent),
                        )
                    }
                    Text(
                        text = weekdayShortNames[day - 1],
                        color = if (isToday) colors.text else colors.textMuted,
                        fontSize = 10.sp,
                        lineHeight = 11.sp,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                    )
                    Text(
                        text = date?.dayOfMonth?.toString().orEmpty(),
                        color = if (isToday) colors.text else colors.textMuted,
                        fontSize = 14.sp,
                        lineHeight = 16.sp,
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
                val hairline = colors.line
                for (p in 1..12) {
                    val y = metrics.periodTop(p).toPx()
                    drawLine(
                        color = hairline.copy(alpha = 0.9f),
                        start = Offset(left + 1.dp.toPx(), y),
                        end = Offset(size.width - 1.dp.toPx(), y),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
                for (i in 1..6) {
                    val x = left + colW * i
                    drawLine(
                        color = hairline.copy(alpha = 0.55f),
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
                    color = colors.textMuted,
                    fontSize = 8.sp,
                    lineHeight = 10.sp,
                    textAlign = TextAlign.Center,
                )
                SectionLabel("下午", metrics.periodTop(TimetableSections.AfternoonStartPeriod) - SectionGap + 1.dp)
                SectionLabel("晚间", metrics.periodTop(TimetableSections.EveningStartPeriod) - SectionGap + 1.dp)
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
                            color = colors.textSecondary,
                            fontSize = if (compactRail) 7.2.sp else 8.sp,
                            lineHeight = if (compactRail) 8.2.sp else 9.4.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                        )
                        Text(
                            text = TimeSlots.endTime(period),
                            color = colors.textMuted,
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
                                    .background(colors.today),
                            )
                        }
                        dayCourses.forEach { course ->
                            CourseBlock(
                                course = course,
                                metrics = metrics,
                                showDetails = showDetails,
                                showCourseBar = showCourseBar,
                                showCourseBorder = showCourseBorder,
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
                            color = colors.accent,
                            start = Offset(dotX, y),
                            end = Offset(x1, y),
                            strokeWidth = 1.5.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        drawCircle(
                            color = colors.accent,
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
    showCourseBar: Boolean,
    showCourseBorder: Boolean,
    textMeasurer: TextMeasurer,
    gapPx: Int,
    onClick: () -> Unit,
) {
    val colors = AppTheme.colors
    val schedule = colors.schedule
    val isExam = course.source == "exam"
    val palette = if (isExam) {
        CourseColor(background = schedule.accentSoft, ink = schedule.accentText, bar = schedule.accent)
    } else {
        schedule.courseColors[Math.floorMod(course.colorIndex, 7)]
    }
    val blockBackground = palette.background
    val borderColor = if (isExam) {
        schedule.accent.copy(alpha = 0.55f)
    } else {
        palette.ink.copy(alpha = if (colors.isDark) 0.28f else 0.18f)
    }
    val duration = (course.endPeriod - course.startPeriod + 1).coerceAtLeast(1)
    val blockHeight = metrics.blockHeight(course.startPeriod, course.endPeriod)
    val compactCells = metrics.cellHeight < 30.dp

    val details = remember(course.teacher, course.room, course.note, showDetails, duration, isExam) {
        when {
            isExam -> buildList {
                add(course.note.ifBlank { "考试" })
                if (showDetails && course.room.isNotBlank()) add(course.room)
            }
            !showDetails -> emptyList()
            duration <= 1 -> listOf(
                listOf(course.teacher, course.room)
                    .filter { it.isNotBlank() }
                    .joinToString(" "),
            ).filter { it.isNotBlank() }
            else -> listOfNotNull(
                course.teacher.takeIf { it.isNotBlank() },
                course.room.takeIf { it.isNotBlank() },
            )
        }
    }

    val density = LocalDensity.current
    val widthPx = with(density) { metrics.courseTextWidth.roundToPx().coerceAtLeast(1) }
    val heightPx = with(density) {
        (blockHeight - 5.dp).roundToPx().coerceAtLeast(1)
    }
    val fontScale = density.fontScale
    val fit = remember(course.name, details, widthPx, heightPx, compactCells, textMeasurer) {
        fitCourseText(
            measurer = textMeasurer,
            name = course.name,
            details = details,
            widthPx = widthPx,
            heightPx = heightPx,
            gapPx = gapPx,
            compact = compactCells,
            fontScale = fontScale,
        )
    }

    Row(
        modifier = Modifier
            .offset(y = metrics.periodTop(course.startPeriod))
            .padding(horizontal = 1.dp)
            .fillMaxWidth()
            .height(blockHeight)
            .clip(RoundedCornerShape(8.dp))
            .background(blockBackground)
            .then(
                if (showCourseBorder) {
                    Modifier.squircleBorder(
                        width = 1.dp,
                        color = borderColor,
                        cornerRadius = 8.dp,
                    )
                } else {
                    Modifier
                },
            )
            .clickable(onClick = onClick),
    ) {
        if (showCourseBar) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(palette.bar),
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 2.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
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
                    color = palette.ink.copy(alpha = 0.86f),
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
private data class CourseFitKey(
    val name: String,
    val details: List<String>,
    val widthPx: Int,
    val heightPx: Int,
    val gapPx: Int,
    val compact: Boolean,
    val fontScale: Float,
)

/**
 * The same courses repeat on every week page, so the fitted type scale is cached by text and
 * block size. Building a newly composed week page then skips the binary search over text layouts.
 */
private val courseFitCache = object : LinkedHashMap<CourseFitKey, BlockTextFit>(64, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<CourseFitKey, BlockTextFit>?): Boolean =
        size > 512
}

private fun fitCourseText(
    measurer: TextMeasurer,
    name: String,
    details: List<String>,
    widthPx: Int,
    heightPx: Int,
    gapPx: Int,
    compact: Boolean,
    fontScale: Float,
): BlockTextFit {
    val cacheKey = CourseFitKey(name, details, widthPx, heightPx, gapPx, compact, fontScale)
    synchronized(courseFitCache) { courseFitCache[cacheKey] }?.let { return it }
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
    val fit = BlockTextFit(
        nameSp = nameSp,
        detailSp = detailSp,
        nameLineSp = nameSp * 1.16f,
        detailLineSp = detailSp * 1.22f,
    )
    synchronized(courseFitCache) { courseFitCache[cacheKey] = fit }
    return fit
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
        color = AppTheme.colors.schedule.textMuted,
        fontSize = 8.sp,
        lineHeight = 9.5.sp,
        textAlign = TextAlign.Center,
    )
}

private fun Modifier.wrapTextCenter(): Modifier = this.then(
    Modifier.wrapContentHeight(Alignment.CenterVertically),
)