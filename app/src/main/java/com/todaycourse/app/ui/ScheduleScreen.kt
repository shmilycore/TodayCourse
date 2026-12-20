package com.todaycourse.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.todaycourse.app.core.ScheduleEvent
import com.todaycourse.app.core.ScheduleSnapshot
import com.todaycourse.app.core.scheduleSnapshotOf
import com.todaycourse.app.data.AppController
import com.todaycourse.app.ui.theme.AppTheme
import kotlinx.coroutines.delay
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import top.yukonga.miuix.kmp.symbol.toImageVector
import java.time.LocalDate
import java.time.LocalDateTime

private val CellHeight = 50.dp
private val CellGap = 4.dp
private val SectionGap = 20.dp
private val LabelTop = 20.dp
private val PeriodColumnWidth = 30.dp
private const val MaxViewedWeek = 60

private fun mondayOf(date: LocalDate): String =
    date.minusDays((date.dayOfWeek.value - 1).toLong()).toString()

private fun periodTop(period: Int): Dp {
    val p = period.coerceIn(1, 12)
    val extra = (if (p > 4) 1 else 0) + (if (p > 8) 1 else 0)
    return LabelTop + (CellHeight + CellGap) * (p - 1).toFloat() + SectionGap * extra.toFloat()
}

private fun blockHeight(startPeriod: Int, endPeriod: Int): Dp {
    val count = (endPeriod - startPeriod + 1).coerceAtLeast(1)
    return CellHeight * count.toFloat() + CellGap * (count - 1).toFloat()
}

private val GridHeight: Dp = LabelTop + CellHeight * 12f + CellGap * 11f + SectionGap * 2f

/** Maps the wall-clock minute onto the timetable's vertical axis (null outside 08:20–21:40). */
private fun nowLineOffset(nowMinutes: Int): Dp? {
    val pStart = 1
    val pEnd = 12
    if (nowMinutes < TimeSlots.startMinutes(pStart) || nowMinutes > TimeSlots.endMinutes(pEnd)) return null
    for (p in pStart..pEnd) {
        val s = TimeSlots.startMinutes(p)
        val e = TimeSlots.endMinutes(p)
        if (nowMinutes in s..e) {
            val fraction = (nowMinutes - s).toFloat() / (e - s).coerceAtLeast(1).toFloat()
            return periodTop(p) + CellHeight * fraction
        }
    }
    // In a break or lunch/dinner gap: sit at the bottom of the preceding period.
    var last: Int? = null
    for (p in pStart..pEnd) {
        if (TimeSlots.endMinutes(p) <= nowMinutes) last = p
    }
    return last?.let { periodTop(it) + CellHeight }
}

@Composable
fun ScheduleScreen(
    controller: AppController,
    scaffoldPadding: PaddingValues,
    onAddCourse: (EditorRequest) -> Unit,
    onOpenLogin: () -> Unit,
) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            now = LocalDateTime.now()
        }
    }
    val todayIso = now.toLocalDate().toString()
    val nowMinutes = now.hour * 60 + now.minute
    var viewedMonday by rememberSaveable { mutableStateOf(mondayOf(LocalDate.now())) }

    val state = controller.state
    val snapshot = remember(state.courses, state.termStart, todayIso, nowMinutes, viewedMonday) {
        scheduleSnapshotOf(state.courses, state.termStart, todayIso, nowMinutes, viewedMonday)
    }
    val currentMonday = mondayOf(now.toLocalDate())
    val todayIndex = snapshot.weekDates.indexOf(todayIso)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(scaffoldPadding),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "week-header") {
            WeekHeader(
                snapshot = snapshot,
                termStart = state.termStart,
                canGoPrevious = snapshot.viewedWeek > 1,
                canGoNext = snapshot.viewedWeek < MaxViewedWeek,
                onPrevious = {
                    viewedMonday = runCatching { LocalDate.parse(snapshot.viewedMonday).minusWeeks(1).toString() }
                        .getOrElse { viewedMonday }
                },
                onNext = {
                    viewedMonday = runCatching { LocalDate.parse(snapshot.viewedMonday).plusWeeks(1).toString() }
                        .getOrElse { viewedMonday }
                },
                onBackToCurrent = { viewedMonday = currentMonday },
            )
        }

        if (!snapshot.ok) {
            item(key = "snapshot-error") {
                EmptyStateCard(
                    title = "课表暂时显示不出来",
                    body = snapshot.message.ifBlank { "本地计算模块返回了异常，请重试。" },
                    actionLabel = "重试",
                    onAction = { viewedMonday = currentMonday },
                )
            }
            return@LazyColumn
        }

        if (state.courses.isEmpty()) {
            item(key = "empty-schedule") {
                EmptyStateCard(
                    title = "还没有课表",
                    body = "从教务同步本学期的课程，或先手动添加一门。课表只保存在这台设备上，随时可以删除。",
                    actionLabel = "从教务同步",
                    onAction = onOpenLogin,
                )
            }
            item(key = "empty-manual") {
                TextButton(
                    text = "手动添加课程",
                    onClick = { onAddCourse(EditorRequest(courseId = null)) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.textButtonColors(),
                )
            }
            return@LazyColumn
        }

        item(key = "next-class") {
            NextClassBanner(snapshot = snapshot)
        }

        if (snapshot.occurrences.isEmpty()) {
            item(key = "empty-week-note") {
                Text(
                    text = "这一周没有排课。",
                    modifier = Modifier.padding(start = 4.dp),
                    color = AppTheme.colors.inkMuted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                )
            }
        }

        item(key = "timetable") {
            TimetableCard(
                snapshot = snapshot,
                todayIso = todayIso,
                todayIndex = todayIndex,
                nowMinutes = nowMinutes,
                onCourseClick = { course ->
                    onAddCourse(EditorRequest(courseId = course.id))
                },
                onEmptyCellClick = { day, period ->
                    onAddCourse(EditorRequest(courseId = null, prefillDay = day, prefillPeriod = period))
                },
            )
        }

        item(key = "grid-hint") {
            Text(
                text = "点按课程可编辑，点按空格添加。",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 12.dp),
                color = AppTheme.colors.inkMuted,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun WeekHeader(
    snapshot: ScheduleSnapshot,
    termStart: String,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onBackToCurrent: () -> Unit,
) {
    val colors = AppTheme.colors
    val range = formatWeekRange(snapshot.viewedMonday, snapshot.weekDates.lastOrNull() ?: snapshot.viewedMonday)
    val weekTitle = if (snapshot.viewedWeek < 1) "学期前" else "第 ${snapshot.viewedWeek} 周"
    val subtitle = if (range.isBlank()) termShortFromStart(termStart) else "${termShortFromStart(termStart)} · $range"
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = weekTitle,
                    color = colors.ink,
                    fontSize = 30.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = subtitle,
                    modifier = Modifier.padding(top = 2.dp),
                    color = colors.inkMuted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    maxLines = 2,
                )
            }
            if (!snapshot.isCurrentWeek) {
                TextButton(
                    text = "回到本周",
                    onClick = onBackToCurrent,
                    minWidth = 64.dp,
                    minHeight = 36.dp,
                    insideMargin = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    colors = ButtonDefaults.textButtonColors(
                        color = colors.accentSoft,
                        textColor = colors.accent,
                    ),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                )
            }
            IconButton(onClick = onPrevious, enabled = canGoPrevious) {
                Icon(
                    imageVector = top.yukonga.miuix.kmp.icon.MiuixIcons.Symbol.ChevronBackward.toImageVector(),
                    contentDescription = "上一周",
                    tint = if (canGoPrevious) colors.inkSoft else colors.inkMuted.copy(alpha = 0.4f),
                )
            }
            IconButton(onClick = onNext, enabled = canGoNext) {
                Icon(
                    imageVector = top.yukonga.miuix.kmp.icon.MiuixIcons.Symbol.ChevronForward.toImageVector(),
                    contentDescription = "下一周",
                    tint = if (canGoNext) colors.inkSoft else colors.inkMuted.copy(alpha = 0.4f),
                )
            }
        }
        if (snapshot.viewedWeek < 1) {
            Text(
                text = "当前周次还没有开始，学期第一周从 ${formatDateWithWeekday(snapshot.thisMonday)} 起算。",
                modifier = Modifier.padding(top = 4.dp, start = 4.dp),
                color = colors.inkMuted,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
        }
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

@Composable
private fun NextClassBanner(snapshot: ScheduleSnapshot) {
    val colors = AppTheme.colors
    val live = snapshot.live
    val next = snapshot.next
    val caption: String
    val title: String
    val meta: String
    if (live != null) {
        caption = when {
            live.progress > 0f && live.minutesLeft != null -> "正在上 · 还剩 ${live.minutesLeft} 分钟"
            live.minutesLeft != null -> "正在上 · 还剩 ${live.minutesLeft} 分钟"
            else -> "正在上"
        }
        title = live.course.name
        meta = listOf(
            live.course.room.ifBlank { "教室待定" },
            "${live.startTime}–${live.endTime}",
        ).joinToString(" · ")
    } else if (next != null) {
        caption = nextCaption(next)
        title = next.course.name
        meta = listOf(
            next.course.room.ifBlank { "教室待定" },
            "${next.startTime}–${next.endTime}",
        ).joinToString(" · ")
    } else {
        caption = "课表"
        title = "近两周没有课程"
        meta = "学期开始后，下一节课会显示在这里。"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        insideMargin = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        colors = CardDefaults.defaultColors(color = colors.card, contentColor = colors.ink),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(40.dp)
                    .background(colors.accent, RoundedCornerShape(2.dp)),
            )
            Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                Text(
                    text = caption,
                    color = colors.accent,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = title,
                    modifier = Modifier.padding(top = 2.dp),
                    color = colors.ink,
                    fontSize = 17.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = meta,
                    modifier = Modifier.padding(top = 2.dp),
                    color = colors.inkSoft,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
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
    todayIso: String,
    todayIndex: Int,
    nowMinutes: Int,
    onCourseClick: (com.todaycourse.app.core.Course) -> Unit,
    onEmptyCellClick: (day: Int, period: Int) -> Unit,
) {
    val colors = AppTheme.colors
    Card(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        insideMargin = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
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
                        .padding(horizontal = 2.dp)
                        .height(46.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isToday) colors.accentSoft else androidx.compose.ui.graphics.Color.Transparent),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = weekdayShortNames[day - 1],
                        color = if (isToday) colors.accent else colors.inkMuted,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                    )
                    Text(
                        text = date?.dayOfMonth?.toString().orEmpty(),
                        color = if (isToday) colors.accent else colors.ink,
                        fontSize = 16.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(GridHeight),
        ) {
            // Paper rules: horizontal period guides + faint day separators.
            Canvas(modifier = Modifier.fillMaxSize()) {
                val left = PeriodColumnWidth.toPx()
                val colW = (size.width - left) / 7f
                val hairline = colors.hairline
                for (p in 1..12) {
                    val y = periodTop(p).toPx()
                    drawLine(
                        color = hairline.copy(alpha = 0.8f),
                        start = Offset(left + 2.dp.toPx(), y),
                        end = Offset(size.width - 2.dp.toPx(), y),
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

            // Left period rail
            Box(modifier = Modifier.width(PeriodColumnWidth).fillMaxHeight()) {
                Text(
                    text = "上午",
                    modifier = Modifier
                        .width(PeriodColumnWidth)
                        .height(LabelTop)
                        .wrapTextCenter(),
                    color = colors.inkMuted,
                    fontSize = 9.sp,
                    lineHeight = 12.sp,
                    textAlign = TextAlign.Center,
                )
                SectionLabel("下午", periodTop(5) - SectionGap + 2.dp)
                SectionLabel("晚间", periodTop(9) - SectionGap + 2.dp)
                for (period in 1..12) {
                    Column(
                        modifier = Modifier
                            .offset(y = periodTop(period))
                            .width(PeriodColumnWidth)
                            .height(CellHeight),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = period.toString(),
                            color = colors.inkSoft,
                            fontSize = 12.sp,
                            lineHeight = 14.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = TimeSlots.startTime(period),
                            color = colors.inkMuted,
                            fontSize = 8.sp,
                            lineHeight = 10.sp,
                            maxLines = 1,
                        )
                    }
                }
            }

            // Seven day columns with highlight, empty-cell add targets and course blocks.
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
                                    .padding(horizontal = 2.dp)
                                    .fillMaxWidth()
                                    .height(GridHeight - LabelTop)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(colors.todayTint),
                            )
                        }
                        for (period in 1..12) {
                            if (period !in covered) {
                                Box(
                                    modifier = Modifier
                                        .offset(y = periodTop(period))
                                        .padding(horizontal = 2.dp)
                                        .fillMaxWidth()
                                        .height(CellHeight)
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { onEmptyCellClick(day, period) },
                                )
                            }
                        }
                        dayCourses.forEach { course ->
                            val palette = colors.courseColors[Math.floorMod(course.colorIndex, 6)]
                            val duration = course.endPeriod - course.startPeriod + 1
                            Row(
                                modifier = Modifier
                                    .offset(y = periodTop(course.startPeriod))
                                    .padding(horizontal = 2.dp)
                                    .fillMaxWidth()
                                    .height(blockHeight(course.startPeriod, course.endPeriod))
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(palette.background)
                                    .clickable { onCourseClick(course) },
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
                                        .padding(start = 4.dp, end = 3.dp, top = 4.dp, bottom = 2.dp),
                                ) {
                                    Text(
                                        text = course.name,
                                        color = palette.ink,
                                        fontSize = 10.sp,
                                        lineHeight = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = if (duration <= 1) 3 else 4,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (duration >= 2 && course.room.isNotBlank()) {
                                        Text(
                                            text = course.room,
                                            modifier = Modifier.padding(top = 2.dp),
                                            color = palette.ink.copy(alpha = 0.82f),
                                            fontSize = 8.5.sp,
                                            lineHeight = 10.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Signature: the "now" line and dot in today's column.
            if (todayIndex in 0..6) {
                val lineOffset = nowLineOffset(nowMinutes)
                if (lineOffset != null) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val left = PeriodColumnWidth.toPx()
                        val colW = (size.width - left) / 7f
                        val x0 = left + colW * todayIndex + 5.dp.toPx()
                        val x1 = left + colW * (todayIndex + 1) - 5.dp.toPx()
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
private fun androidx.compose.foundation.layout.BoxScope.SectionLabel(text: String, top: Dp) {
    Text(
        text = text,
        modifier = Modifier
            .offset(y = top)
            .width(PeriodColumnWidth)
            .height(16.dp)
            .wrapTextCenter(),
        color = AppTheme.colors.inkMuted,
        fontSize = 9.sp,
        lineHeight = 12.sp,
        textAlign = TextAlign.Center,
    )
}

private fun Modifier.wrapTextCenter(): Modifier = this.then(
    Modifier.wrapContentHeight(Alignment.CenterVertically),
)