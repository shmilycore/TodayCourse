package com.todaycourse.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import com.todaycourse.app.core.Course
import com.todaycourse.app.core.Exam
import com.todaycourse.app.ui.theme.AppTheme
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet

/**
 * Read-only, half-height course detail sheet. Every field is a single line so the sheet stays
 * compact and never turns into an edit form.
 */
@Composable
fun CourseDetailSheet(
    course: Course?,
    onDismiss: () -> Unit,
    exam: Exam? = null,
) {
    val colors = AppTheme.colors
    var lastCourse by remember { mutableStateOf(course) }
    var lastExam by remember { mutableStateOf(exam) }
    LaunchedEffect(course, exam) {
        if (course != null || exam != null) {
            lastCourse = course
            lastExam = exam
        }
    }
    val shownCourse = course ?: lastCourse
    val shownExam = exam ?: lastExam
    if (shownCourse == null && shownExam == null) return
    val screenHeight = with(LocalDensity.current) {
        LocalWindowInfo.current.containerSize.height.toDp()
    }
    val rows = if (shownExam != null) buildList {
        val date = runCatching { LocalDate.parse(shownExam.date) }.getOrNull()
        add(
            "日期" to if (date != null) {
                "${formatMonthDay(shownExam.date)} ${weekdayNames[date.dayOfWeek.value - 1]}"
            } else {
                shownExam.date
            },
        )
        add("时间" to examTimeRange(shownExam))
        add("地点" to shownExam.room.ifBlank { "未填写" })
        if (shownExam.seat.isNotBlank()) add("座位" to shownExam.seat)
        add("考核方式" to shownExam.kind.ifBlank { "未填写" })
        if (shownExam.rawTime.isNotBlank() && shownExam.rawTime != examTimeRange(shownExam)) {
            add("原始时间" to shownExam.rawTime)
        }
    } else if (shownCourse != null) {
        buildList {
            add("教师" to shownCourse.teacher.ifBlank { "未填写" })
            add("教室" to shownCourse.room.ifBlank { "未填写" })
            add("星期" to weekdayNames[shownCourse.day.coerceIn(1, 7) - 1])
            add("节次" to TimeSlots.periodLabel(shownCourse.startPeriod, shownCourse.endPeriod))
            add(
                "时间" to "${TimeSlots.startTime(shownCourse.startPeriod)}–${TimeSlots.endTime(shownCourse.endPeriod)}",
            )
            add("周次" to shownCourse.weeks.ifBlank { "每周" })
            if (shownCourse.note.isNotBlank()) add("备注" to shownCourse.note)
        }
    } else {
        emptyList()
    }

    OverlayBottomSheet(
        show = course != null || exam != null,
        title = shownExam?.name?.ifBlank { "考试详情" } ?: shownCourse?.name?.ifBlank { "课程详情" } ?: "详情",
        backgroundColor = colors.card,
        enableWindowDim = true,
        cornerRadius = 22.dp,
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = screenHeight * 0.40f)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 2.dp, bottom = 20.dp),
        ) {
            rows.forEachIndexed { index, (label, value) ->
                if (index > 0) {
                    HorizontalDivider(thickness = 1.dp, color = colors.hairline)
                }
                CourseDetailRow(label = label, value = value)
            }
        }
    }
}

@Composable
private fun CourseDetailRow(label: String, value: String) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            modifier = Modifier.width(48.dp),
            color = colors.inkMuted,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            maxLines = 1,
        )
        Text(
            text = value,
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
            color = colors.ink,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}