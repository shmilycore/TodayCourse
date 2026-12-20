package com.todaycourse.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.todaycourse.app.data.AppController
import com.todaycourse.app.ui.theme.AppTheme
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import top.yukonga.miuix.kmp.icon.symbol.Privacy
import top.yukonga.miuix.kmp.symbol.toImageVector

@Composable
fun SettingsScreen(
    controller: AppController,
    scaffoldPadding: PaddingValues,
    onOpenLogin: () -> Unit,
    showDialog: (DialogSpec) -> Unit,
) {
    val colors = AppTheme.colors
    val state = controller.state
    val syncing = controller.syncing

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(scaffoldPadding),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        item(key = "settings-header") {
            PageTitle(title = "设置", subtitle = "教务账户、学期周次、外观与本地数据")
        }

        item(key = "account-label") { SectionLabel("教务账户") }
        item(key = "account-card") {
            SoftCard(modifier = Modifier.fillMaxWidth(), insidePadding = 16) {
                InfoRow(
                    title = "登录状态",
                    value = if (controller.hasSavedCredentials) {
                        "已保存 · ${controller.savedStudentId}"
                    } else {
                        "未保存登录信息"
                    },
                    valueColor = if (controller.hasSavedCredentials) colors.accent else colors.inkSoft,
                )
                InfoRow(
                    title = "当前学期",
                    value = termDisplayName(state.termYear, state.termAutumn),
                )

                if (state.lastSyncAt.isNotBlank()) {
                    CardDivider()
                    val statusLabel = when (state.lastSyncStatus) {
                        "success" -> "同步完成"
                        "partial" -> "部分完成"
                        "failed" -> "同步失败"
                        else -> "上次同步"
                    }
                    Text(
                        text = "上次同步 · ${formatSyncTimestamp(state.lastSyncAt)} · $statusLabel",
                        color = colors.inkMuted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )
                    Text(
                        text = state.lastSyncMessage,
                        modifier = Modifier.padding(top = 4.dp),
                        color = colors.inkSoft,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                    )
                }

                CardDivider()
                PrimaryActionButton(
                    text = if (syncing) "正在同步…" else "登录并同步",
                    onClick = onOpenLogin,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !syncing,
                )
                if (controller.hasSavedCredentials) {
                    Spacer(modifier = Modifier.height(8.dp))
                    SecondaryActionButton(
                        text = if (syncing) "正在同步…" else "用已保存的账号立即同步",
                        onClick = {
                            controller.startSavedSync()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !syncing,
                    )
                }
                if (syncing) {
                    Text(
                        text = "正在连接学校教务系统并读取本学期数据，请稍候。",
                        modifier = Modifier.padding(start = 4.dp, top = 10.dp),
                        color = colors.accent,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )
                }
                Text(
                    text = "同步只会把数据写进本机；不经过第三方服务器，也不会上传到云端。",
                    modifier = Modifier.padding(start = 4.dp, top = 10.dp),
                    color = colors.inkMuted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
            }
        }

        item(key = "term-label") { SectionLabel("学期与周次") }
        item(key = "term-card") {
            SoftCard(modifier = Modifier.fillMaxWidth(), insidePadding = 16) {
                Text(
                    text = "教务学期",
                    color = colors.ink,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = termDisplayName(state.termYear, state.termAutumn),
                    modifier = Modifier.padding(top = 2.dp),
                    color = colors.inkMuted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = { controller.setTerm(state.termYear - 1, state.termAutumn) },
                        enabled = state.termYear > 2000,
                    ) {
                        Icon(
                            imageVector = MiuixIcons.Symbol.ChevronBackward.toImageVector(),
                            contentDescription = "上一学年",
                            tint = if (state.termYear > 2000) colors.inkSoft else colors.inkMuted.copy(alpha = 0.4f),
                        )
                    }
                    Text(
                        text = "${state.termYear}–${state.termYear + 1} 学年",
                        modifier = Modifier.weight(1f),
                        color = colors.ink,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                    )
                    IconButton(
                        onClick = { controller.setTerm(state.termYear + 1, state.termAutumn) },
                        enabled = state.termYear < 2100,
                    ) {
                        Icon(
                            imageVector = MiuixIcons.Symbol.ChevronForward.toImageVector(),
                            contentDescription = "下一学年",
                            tint = if (state.termYear < 2100) colors.inkSoft else colors.inkMuted.copy(alpha = 0.4f),
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ChoiceChip(
                        text = "秋季学期",
                        selected = state.termAutumn,
                        onClick = { controller.setTerm(state.termYear, true) },
                        modifier = Modifier.weight(1f),
                    )
                    ChoiceChip(
                        text = "春季学期",
                        selected = !state.termAutumn,
                        onClick = { controller.setTerm(state.termYear, false) },
                        modifier = Modifier.weight(1f),
                    )
                }

                CardDivider()
                Text(
                    text = "第 1 周周一",
                    color = colors.inkMuted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
                Text(
                    text = formatDateWithWeekday(state.termStart),
                    modifier = Modifier.padding(top = 2.dp),
                    color = colors.ink,
                    fontSize = 17.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Medium,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ChoiceChip(
                        text = "前移一周",
                        selected = false,
                        onClick = { controller.shiftTermStart(-1) },
                        modifier = Modifier.weight(1f),
                    )
                    ChoiceChip(
                        text = "后移一周",
                        selected = false,
                        onClick = { controller.shiftTermStart(1) },
                        modifier = Modifier.weight(1f),
                    )
                }
                TextButton(
                    text = "恢复默认第 1 周",
                    onClick = { controller.resetTermStart() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    colors = ButtonDefaults.textButtonColors(),
                )
                Text(
                    text = "课表周次和“现在”位置都按这个日期推算，只在本机使用。",
                    modifier = Modifier.padding(start = 4.dp, top = 2.dp),
                    color = colors.inkMuted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
            }
        }

        item(key = "appearance-label") { SectionLabel("外观") }
        item(key = "appearance-card") {
            SoftCard(modifier = Modifier.fillMaxWidth(), insidePadding = 16) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ThemeMode.entries.forEach { mode ->
                        ChoiceChip(
                            text = mode.label,
                            selected = state.themeMode == mode.key,
                            onClick = { controller.setThemeMode(mode.key) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Text(
                    text = "默认跟随系统的浅色或深色模式。",
                    modifier = Modifier.padding(start = 4.dp, top = 10.dp),
                    color = colors.inkMuted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
            }
        }

        item(key = "privacy-label") { SectionLabel("数据与隐私") }
        item(key = "privacy-note") {
            SoftCard(modifier = Modifier.fillMaxWidth(), insidePadding = 16) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = MiuixIcons.Symbol.Privacy.toImageVector(),
                        contentDescription = null,
                        tint = colors.accent,
                    )
                    Column(modifier = Modifier.padding(start = 12.dp)) {
                        Text(
                            text = "数据只留在本机",
                            color = colors.ink,
                            fontSize = 15.sp,
                            lineHeight = 21.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "课表、考试、成绩、学期和外观设置都保存在应用私有目录。没有云同步，不接入统计、广告或更新服务。只有你选择记住登录信息时，学号和密码才会用系统密钥库加密保存。",
                            modifier = Modifier.padding(top = 4.dp),
                            color = colors.inkSoft,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                        )
                    }
                }
            }
        }
        item(key = "data-card") {
            Spacer(modifier = Modifier.height(12.dp))
            SoftCard(modifier = Modifier.fillMaxWidth(), insidePadding = 16) {
                DataRow(
                    title = "课表",
                    detail = "${state.courses.size} 门课程（含手动添加）",
                    deleteEnabled = state.courses.isNotEmpty(),
                    onDelete = {
                        showDialog(
                            DialogSpec(
                                title = "删除本地课表？",
                                summary = "将删除本机保存的 ${state.courses.size} 门课程，无法恢复。之后可以从教务重新同步。",
                                confirmLabel = "删除",
                                dismissLabel = "取消",
                                destructive = true,
                                onConfirm = { controller.deleteAllCourses() },
                            ),
                        )
                    },
                )
                CardDivider()
                DataRow(
                    title = "考试安排",
                    detail = "${state.exams.size} 场考试",
                    deleteEnabled = state.exams.isNotEmpty(),
                    onDelete = {
                        showDialog(
                            DialogSpec(
                                title = "删除本地考试安排？",
                                summary = "将删除本机保存的 ${state.exams.size} 场考试安排，无法恢复。之后可以从教务重新同步。",
                                confirmLabel = "删除",
                                dismissLabel = "取消",
                                destructive = true,
                                onConfirm = { controller.deleteAllExams() },
                            ),
                        )
                    },
                )
                CardDivider()
                DataRow(
                    title = "成绩",
                    detail = "${state.grades.size} 条记录与统计结果",
                    deleteEnabled = state.grades.isNotEmpty(),
                    onDelete = {
                        showDialog(
                            DialogSpec(
                                title = "删除本地成绩？",
                                summary = "将删除本机保存的 ${state.grades.size} 条成绩记录和统计结果，无法恢复。之后可以从教务重新同步。",
                                confirmLabel = "删除",
                                dismissLabel = "取消",
                                destructive = true,
                                onConfirm = { controller.deleteAllGrades() },
                            ),
                        )
                    },
                )
                CardDivider()
                DataRow(
                    title = "登录信息",
                    detail = if (controller.hasSavedCredentials) {
                        "已保存学号 ${controller.savedStudentId} 与加密密码"
                    } else {
                        "没有保存登录信息"
                    },
                    deleteEnabled = controller.hasSavedCredentials,
                    onDelete = {
                        showDialog(
                            DialogSpec(
                                title = "删除登录信息？",
                                summary = "将删除保存在本机的学号和密码。课表、考试和成绩不受影响。",
                                confirmLabel = "删除",
                                dismissLabel = "取消",
                                destructive = true,
                                onConfirm = { controller.clearLoginInfo() },
                            ),
                        )
                    },
                )
                CardDivider()
                SecondaryActionButton(
                    text = "删除全部本地数据",
                    onClick = {
                        showDialog(
                            DialogSpec(
                                title = "删除全部本地数据？",
                                summary = "课表、考试安排、成绩、登录信息、学期周次与外观偏好都会从这台设备上删除，无法恢复。",
                                confirmLabel = "全部删除",
                                dismissLabel = "取消",
                                destructive = true,
                                onConfirm = {
                                    controller.clearAllData()
                                    showDialog(
                                        DialogSpec(
                                            title = "本地数据已清空",
                                            summary = "TodayCourse 在本机保存的全部数据都已删除。",
                                            confirmLabel = "好",
                                        ),
                                    )
                                },
                            ),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    destructive = true,
                )
            }
        }

        item(key = "about-label") { SectionLabel("关于") }
        item(key = "about-card") {
            SoftCard(modifier = Modifier.fillMaxWidth(), insidePadding = 16) {
                Text(
                    text = "TodayCourse",
                    color = colors.ink,
                    fontSize = 18.sp,
                    lineHeight = 25.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "版本 1.0.0.0 · 支持 Android 11 至最新版本",
                    modifier = Modifier.padding(top = 2.dp),
                    color = colors.inkMuted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
                Text(
                    text = "只做课表、考试和成绩的本地工具。Rust 负责周次、节次与统计计算，Kotlin 负责界面和本地数据。",
                    modifier = Modifier.padding(top = 10.dp),
                    color = colors.inkSoft,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                )
                CardDivider()
                Text(
                    text = "界面组件：Miuix（compose-miuix-ui/miuix，Apache-2.0）\n" +
                        "设计方法：unslop by @heydamir（CC BY 4.0）\n" +
                        "教务入口：柳州职业技术大学正方教务系统，仅在你主动点击同步时访问。",
                    color = colors.inkMuted,
                    fontSize = 12.sp,
                    lineHeight = 19.sp,
                )
            }
        }
    }
}

private enum class ThemeMode(val key: String, val label: String) {
    System("system", "跟随系统"),
    Light("light", "浅色"),
    Dark("dark", "深色"),
}

@Composable
private fun CardDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 12.dp),
        thickness = 1.dp,
        color = AppTheme.colors.hairline,
    )
}

@Composable
private fun InfoRow(title: String, value: String, valueColor: androidx.compose.ui.graphics.Color = AppTheme.colors.inkSoft) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            color = AppTheme.colors.ink,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Normal,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            color = valueColor,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun DataRow(
    title: String,
    detail: String,
    deleteEnabled: Boolean,
    onDelete: () -> Unit,
) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = colors.ink,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = detail,
                modifier = Modifier.padding(top = 2.dp),
                color = colors.inkMuted,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        TextButton(
            text = "删除",
            onClick = onDelete,
            enabled = deleteEnabled,
            minWidth = 60.dp,
            minHeight = 36.dp,
            cornerRadius = 10.dp,
            insideMargin = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            colors = ButtonDefaults.textButtonColors(
                color = colors.dangerSoft,
                disabledColor = colors.raised,
                textColor = colors.danger,
                disabledTextColor = colors.inkMuted,
            ),
            textStyle = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium),
        )
    }
}

@Composable
private fun ChoiceChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val colorsForChip = if (selected) {
        ButtonDefaults.textButtonColorsPrimary()
    } else {
        ButtonDefaults.textButtonColors(
            color = colors.raised,
            disabledColor = colors.raised,
            textColor = colors.ink,
            disabledTextColor = colors.inkMuted,
        )
    }
    TextButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        minWidth = 0.dp,
        minHeight = 38.dp,
        cornerRadius = 10.dp,
        insideMargin = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
        colors = colorsForChip,
        textStyle = TextStyle(
            fontSize = 13.sp,
            lineHeight = 18.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        ),
    )
}