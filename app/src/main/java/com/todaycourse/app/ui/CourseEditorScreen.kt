package com.todaycourse.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.todaycourse.app.core.Course
import com.todaycourse.app.data.AppController
import com.todaycourse.app.ui.theme.AppTheme
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.symbol.toImageVector
import java.time.LocalDate
import java.util.UUID

@Composable
fun CourseEditorScreen(
    controller: AppController,
    request: EditorRequest,
    onClose: () -> Unit,
) {
    val colors = AppTheme.colors
    val existing = request.courseId?.let { id -> controller.state.courses.firstOrNull { it.id == id } }
    val isEditing = existing != null

    BackHandler(onBack = onClose)

    var name by remember(request.courseId, request.prefillDay, request.prefillPeriod) {
        mutableStateOf(existing?.name.orEmpty())
    }
    var room by remember(request.courseId, request.prefillDay, request.prefillPeriod) {
        mutableStateOf(existing?.room.orEmpty())
    }
    var teacher by remember(request.courseId, request.prefillDay, request.prefillPeriod) {
        mutableStateOf(existing?.teacher.orEmpty())
    }
    var weeks by remember(request.courseId, request.prefillDay, request.prefillPeriod) {
        mutableStateOf(existing?.weeks.orEmpty())
    }
    var note by remember(request.courseId, request.prefillDay, request.prefillPeriod) {
        mutableStateOf(existing?.note.orEmpty())
    }
    val initialDay = existing?.day ?: request.prefillDay ?: LocalDate.now().dayOfWeek.value
    val initialStart = existing?.startPeriod ?: request.prefillPeriod ?: 1
    val initialEnd = existing?.endPeriod ?: initialStart
    var day by remember(request.courseId, request.prefillDay, request.prefillPeriod) {
        mutableIntStateOf(initialDay.coerceIn(1, 7))
    }
    var startPeriod by remember(request.courseId, request.prefillDay, request.prefillPeriod) {
        mutableIntStateOf(initialStart.coerceIn(1, 12))
    }
    var endPeriod by remember(request.courseId, request.prefillDay, request.prefillPeriod) {
        mutableIntStateOf(initialEnd.coerceIn(1, 12).coerceAtLeast(initialStart.coerceIn(1, 12)))
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val previewColor = colors.courseColors[
        existing?.colorIndex?.let { Math.floorMod(it, 6) }
            ?: courseColorIndex(name.trim(), teacher.trim(), day, startPeriod)
    ]

    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = if (isEditing) "编辑课程" else "添加课程",
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = MiuixIcons.Symbol.Back.toImageVector(),
                            contentDescription = "返回",
                            tint = colors.inkSoft,
                        )
                    }
                },
                actions = {
                    if (existing != null) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = MiuixIcons.Symbol.Delete.toImageVector(),
                                contentDescription = "删除课程",
                                tint = colors.inkSoft,
                            )
                        }
                    }
                },
            )
        },
        containerColor = colors.background,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 32.dp),
        ) {
            Text(
                text = if (isEditing) "修改会保存在这台设备上；再次从教务同步时，同步课程会以教务为准。" else "手动添加的课程只保存在这台设备上，教务同步不会覆盖它们。",
                modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 16.dp),
                color = colors.inkMuted,
                fontSize = 13.sp,
                lineHeight = 20.sp,
            )

            TextField(
                value = name,
                onValueChange = {
                    name = it.take(48)
                    errorMessage = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = "课程名称",
                singleLine = true,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TextField(
                    value = room,
                    onValueChange = { room = it.take(32) },
                    modifier = Modifier.weight(1f),
                    label = "教室",
                    singleLine = true,
                )
                TextField(
                    value = teacher,
                    onValueChange = { teacher = it.take(24) },
                    modifier = Modifier.weight(1f),
                    label = "教师",
                    singleLine = true,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            TextField(
                value = weeks,
                onValueChange = {
                    weeks = it.take(48)
                    errorMessage = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = "周次",
                singleLine = true,
            )
            Text(
                text = "留空表示每周。支持 1-16周、1-16周(单)、1-8,10-16周 这类写法。",
                modifier = Modifier.padding(start = 4.dp, top = 6.dp),
                color = colors.inkMuted,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
            Spacer(modifier = Modifier.height(10.dp))
            TextField(
                value = note,
                onValueChange = { note = it.take(160) },
                modifier = Modifier.fillMaxWidth(),
                label = "备注",
                singleLine = false,
                minLines = 2,
                maxLines = 4,
            )

            SectionLabel("上课时间")

            Text(
                text = "星期",
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
                color = colors.inkSoft,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Medium,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                for (d in 1..7) {
                    val selected = day == d
                    TextButton(
                        text = weekdayShortNames[d - 1],
                        onClick = { day = d; errorMessage = null },
                        modifier = Modifier.weight(1f),
                        minWidth = 0.dp,
                        minHeight = 38.dp,
                        cornerRadius = 10.dp,
                        insideMargin = PaddingValues(horizontal = 0.dp, vertical = 8.dp),
                        colors = chipColors(selected),
                        textStyle = TextStyle(
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "开始节次",
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
                color = colors.inkSoft,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Medium,
            )
            PeriodChipGrid(
                selected = startPeriod,
                onSelect = { picked ->
                    startPeriod = picked
                    if (endPeriod < picked) endPeriod = picked
                    errorMessage = null
                },
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "结束节次",
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
                color = colors.inkSoft,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Medium,
            )
            PeriodChipGrid(
                selected = endPeriod,
                onSelect = { picked ->
                    endPeriod = if (picked < startPeriod) startPeriod else picked
                    errorMessage = null
                },
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, top = 14.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(previewColor.bar, CircleShape),
                )
                Text(
                    text = listOf(
                        weekdayNames[day - 1],
                        TimeSlots.periodLabel(startPeriod, endPeriod),
                        "${TimeSlots.startTime(startPeriod)}–${TimeSlots.endTime(endPeriod)}",
                    ).joinToString(" · "),
                    modifier = Modifier.padding(start = 8.dp),
                    color = colors.inkSoft,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                )
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage.orEmpty(),
                    modifier = Modifier.padding(start = 4.dp, top = 12.dp),
                    color = colors.danger,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                )
            }

            PrimaryActionButton(
                text = if (isEditing) "保存修改" else "保存课程",
                onClick = {
                    val trimmedName = name.trim()
                    when {
                        trimmedName.isEmpty() -> errorMessage = "请填写课程名称。"
                        trimmedName.length > 40 -> errorMessage = "课程名称请控制在 40 个字以内。"
                        !isValidWeeksInput(weeks) -> errorMessage =
                            "周次格式不对，例如 1-16周、1-16周(单) 或 1-8,10-16周。"
                        else -> {
                            val course = Course(
                                id = existing?.id ?: UUID.randomUUID().toString(),
                                name = trimmedName,
                                teacher = teacher.trim(),
                                room = room.trim(),
                                day = day,
                                startPeriod = startPeriod,
                                endPeriod = endPeriod.coerceAtLeast(startPeriod),
                                weeks = weeks.trim(),
                                colorIndex = existing?.colorIndex
                                    ?: courseColorIndex(trimmedName, teacher.trim(), day, startPeriod),
                                note = note.trim(),
                                source = existing?.source ?: "manual",
                            )
                            controller.saveCourse(course)
                            onClose()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
            )
        }

        if (showDeleteDialog && existing != null) {
            AppDialogHost(
                dialog = DialogSpec(
                    title = "删除这门课程？",
                    summary = "“${existing.name}”将从本机课表中移除，不会影响教务系统。",
                    confirmLabel = "删除",
                    dismissLabel = "取消",
                    destructive = true,
                    onConfirm = {
                        controller.deleteCourse(existing.id)
                        onClose()
                    },
                ),
                clear = { showDeleteDialog = false },
            )
        } else {
            AppDialogHost(dialog = null, clear = { showDeleteDialog = false })
        }
    }
}

@Composable
private fun chipColors(selected: Boolean) = if (selected) {
    ButtonDefaults.textButtonColorsPrimary()
} else {
    val colors = AppTheme.colors
    ButtonDefaults.textButtonColors(
        color = colors.raised,
        textColor = colors.ink,
        disabledColor = colors.raised,
        disabledTextColor = colors.inkMuted,
    )
}

@Composable
private fun PeriodChipGrid(selected: Int, onSelect: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (rowStart in listOf(1, 7)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                for (p in rowStart until rowStart + 6) {
                    val isSelected = selected == p
                    TextButton(
                        text = p.toString(),
                        onClick = { onSelect(p) },
                        modifier = Modifier.weight(1f),
                        minWidth = 0.dp,
                        minHeight = 38.dp,
                        cornerRadius = 10.dp,
                        insideMargin = PaddingValues(horizontal = 0.dp, vertical = 8.dp),
                        colors = chipColors(isSelected),
                        textStyle = TextStyle(
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        ),
                    )
                }
            }
        }
    }
}