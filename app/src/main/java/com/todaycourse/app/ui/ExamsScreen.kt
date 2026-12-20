package com.todaycourse.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.todaycourse.app.core.Exam
import com.todaycourse.app.data.AppController
import com.todaycourse.app.ui.theme.AppTheme
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.TabRowWithContour
import top.yukonga.miuix.kmp.basic.Text
import java.time.LocalDate

@Composable
fun ExamsScreen(
    controller: AppController,
    scaffoldPadding: PaddingValues,
    listState: LazyListState,
    onOpenLogin: () -> Unit,
) {
    val colors = AppTheme.colors
    val exams = controller.state.exams
    val now = java.time.LocalDateTime.now()
    val upcoming = remember(exams, now.toLocalDate(), now.hour) {
        exams.filter { isExamUpcoming(it, now) }.sortedWith(
            compareBy<Exam> { if (it.date.isBlank()) 1 else 0 }
                .thenBy { it.date }
                .thenBy { it.startTime }
                .thenBy { it.name },
        )
    }
    val past = remember(exams, now.toLocalDate(), now.hour) {
        exams.filterNot { isExamUpcoming(it, now) }.sortedWith(
            compareByDescending<Exam> { it.date }
                .thenByDescending { it.startTime }
                .thenBy { it.name },
        )
    }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val haptics = LocalAppHaptics.current
    val reveal = remember(selectedTab) { Animatable(0f) }
    LaunchedEffect(selectedTab) {
        reveal.animateTo(1f, tween(240, easing = AppMotion.EaseOut))
    }
    val revealValue: () -> Float = { reveal.value }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = scaffoldPadding.calculateTopPadding() + 4.dp,
            bottom = scaffoldPadding.calculateBottomPadding() + 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "exams-header") {
            val subtitle = if (exams.isEmpty()) {
                "从教务同步后，考试安排会出现在这里。"
            } else {
                "共 ${exams.size} 场 · 未考 ${upcoming.size} 场 · 已考 ${past.size} 场"
            }
            Column(modifier = Modifier.fillMaxWidth()) {
                PageTitle(title = "考试", subtitle = subtitle)
                if (exams.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        TabRowWithContour(
                            tabs = listOf("未考", "已考"),
                            selectedTabIndex = selectedTab,
                            onTabSelected = { index ->
                                if (index != selectedTab) {
                                    haptics.tick()
                                    selectedTab = index
                                }
                            },
                        )
                    }
                }
            }
        }

        if (exams.isEmpty()) {
            item(key = "exams-empty") {
                EmptyStateCard(
                    title = "还没有考试安排",
                    body = "从教务同步本学期的考试安排。考试信息只保存在这台设备上，可以随时在设置里删除。",
                    actionLabel = "从教务同步",
                    onAction = onOpenLogin,
                )
            }
            return@LazyColumn
        }

        if (selectedTab == 0) {
            if (upcoming.isEmpty()) {
                item(key = "upcoming-empty") {
                    TabReveal(revealValue) {
                        EmptyStateCard(
                            title = "没有待考的考试",
                            body = "本学期的考试都已结束，已考的 ${past.size} 场记录在“已考”里。",
                        )
                    }
                }
            } else {
                item(key = "exam-hero") {
                    TabReveal(revealValue) {
                        ExamHeroCard(upcoming.first())
                    }
                }
                val rest = upcoming.drop(1)
                if (rest.isNotEmpty()) {
                    item(key = "upcoming-label") {
                        TabReveal(revealValue) {
                            SectionLabel("接下来的考试", modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                    itemsIndexed(rest, key = { index, exam -> "up-${exam.id}-$index" }) { _, exam ->
                        TabReveal(revealValue) {
                            ExamRowCard(exam)
                        }
                    }
                }
            }
        } else {
            if (past.isEmpty()) {
                item(key = "past-empty") {
                    TabReveal(revealValue) {
                        EmptyStateCard(
                            title = "还没有已考记录",
                            body = "考试结束后，记录会自动从“未考”移到“已考”。",
                        )
                    }
                }
            } else {
                itemsIndexed(past, key = { index, exam -> "past-${exam.id}-$index" }) { _, exam ->
                    TabReveal(revealValue) {
                        ExamRowCard(exam)
                    }
                }
            }
        }
    }
}

@Composable
private fun TabReveal(progress: () -> Float, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                val value = progress()
                alpha = value
                translationY = (1f - value) * 14.dp.toPx()
            },
    ) {
        content()
    }
}

private fun examTimeRange(exam: Exam): String {
    return when {
        exam.startTime.isNotBlank() && exam.endTime.isNotBlank() -> "${exam.startTime}–${exam.endTime}"
        exam.startTime.isNotBlank() -> exam.startTime
        exam.rawTime.isNotBlank() -> exam.rawTime
        else -> "时间待定"
    }
}

private fun examMetaLine(exam: Exam): String {
    val parts = ArrayList<String>()
    val range = examTimeRange(exam)
    parts.add(range)
    if (exam.room.isNotBlank()) parts.add("地点 ${exam.room}")
    if (exam.seat.isNotBlank()) parts.add("座位 ${exam.seat}")
    return parts.joinToString(" · ")
}

@Composable
private fun ExamHeroCard(exam: Exam) {
    val colors = AppTheme.colors
    val date = runCatching { LocalDate.parse(exam.date) }.getOrNull()
    val countdown = examCountdownLabel(exam.date, exam.startTime)
    Card(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        insideMargin = PaddingValues(0.dp),
        colors = CardDefaults.defaultColors(color = colors.accentSoft, contentColor = colors.ink),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.width(82.dp),
                horizontalAlignment = Alignment.Start,
            ) {
                if (date != null) {
                    Text(
                        text = date.dayOfMonth.toString(),
                        color = colors.accent,
                        fontSize = 42.sp,
                        lineHeight = 44.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${date.monthValue}月 · ${weekdayNames[date.dayOfWeek.value - 1]}",
                        modifier = Modifier.padding(top = 2.dp),
                        color = colors.inkSoft,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                    )
                } else {
                    Text(
                        text = "待定",
                        color = colors.accent,
                        fontSize = 26.sp,
                        lineHeight = 34.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "考试时间",
                        modifier = Modifier.padding(top = 2.dp),
                        color = colors.inkSoft,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .padding(horizontal = 14.dp)
                    .width(1.dp)
                    .height(76.dp)
                    .background(colors.accentLine, RoundedCornerShape(1.dp)),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = countdown,
                    color = colors.accent,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = exam.name.ifBlank { "未命名考试" },
                    modifier = Modifier.padding(top = 4.dp),
                    color = colors.ink,
                    fontSize = 18.sp,
                    lineHeight = 25.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = examMetaLine(exam),
                    modifier = Modifier.padding(top = 6.dp),
                    color = colors.inkSoft,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                )
                if (exam.kind.isNotBlank()) {
                    Text(
                        text = "考核方式 · ${exam.kind}",
                        modifier = Modifier.padding(top = 2.dp),
                        color = colors.inkSoft,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun ExamRowCard(exam: Exam) {
    val colors = AppTheme.colors
    val date = runCatching { LocalDate.parse(exam.date) }.getOrNull()
    SoftCard(modifier = Modifier.fillMaxWidth(), insidePadding = 14) {
        Row(verticalAlignment = Alignment.Top) {
            Column(
                modifier = Modifier.width(54.dp),
                horizontalAlignment = Alignment.Start,
            ) {
                if (date != null) {
                    Text(
                        text = "${date.monthValue}/${date.dayOfMonth}",
                        color = colors.ink,
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = weekdayNames[date.dayOfWeek.value - 1],
                        modifier = Modifier.padding(top = 2.dp),
                        color = colors.inkMuted,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                    )
                } else {
                    Text(
                        text = "待定",
                        color = colors.inkSoft,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "时间",
                        modifier = Modifier.padding(top = 2.dp),
                        color = colors.inkMuted,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = exam.name.ifBlank { "未命名考试" },
                        modifier = Modifier.weight(1f),
                        color = colors.ink,
                        fontSize = 16.sp,
                        lineHeight = 23.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val countdown = examCountdownLabel(exam.date, exam.startTime)
                    if (countdown != "已结束" && date != null) {
                        Text(
                            text = countdown,
                            modifier = Modifier.padding(start = 10.dp, top = 2.dp),
                            color = colors.accent,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                }
                Text(
                    text = examMetaLine(exam),
                    modifier = Modifier.padding(top = 4.dp),
                    color = colors.inkSoft,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                )
                val extra = ArrayList<String>()
                if (exam.kind.isNotBlank()) extra.add("考核方式 ${exam.kind}")
                if (date == null && exam.rawTime.isNotBlank()) extra.add("原始时间 ${exam.rawTime}")
                if (extra.isNotEmpty()) {
                    Text(
                        text = extra.joinToString(" · "),
                        modifier = Modifier.padding(top = 2.dp),
                        color = colors.inkMuted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )
                }
            }
        }
    }
}