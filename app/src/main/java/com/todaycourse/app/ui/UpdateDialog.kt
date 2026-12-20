package com.todaycourse.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.todaycourse.app.BuildConfig
import com.todaycourse.app.data.AppController
import com.todaycourse.app.data.UpdateInfo
import com.todaycourse.app.data.UpdatePhase
import com.todaycourse.app.data.formatUpdateSize
import com.todaycourse.app.ui.theme.AppTheme
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.overlay.OverlayDialog

/**
 * Miuix update dialog: version notes, download progress, verification, permission prompt and
 * install confirmation all live in one OverlayDialog with Miuix controls.
 */
@Composable
fun UpdateDialogHost(
    controller: AppController,
    suppressed: Boolean = false,
) {
    val state = controller.updateState
    val info = state.info
    var lastInfo by remember { mutableStateOf<UpdateInfo?>(null) }
    LaunchedEffect(info) {
        if (info != null) lastInfo = info
    }
    val shownInfo = info ?: lastInfo
    val show = !suppressed && state.promptVisible && shownInfo != null
    if (shownInfo == null) return

    val colors = AppTheme.colors
    val haptics = LocalAppHaptics.current
    val busy = state.phase == UpdatePhase.Downloading || state.phase == UpdatePhase.Verifying

    val title = when (state.phase) {
        UpdatePhase.Downloading, UpdatePhase.Verifying -> "正在下载更新"
        UpdatePhase.NeedsPermission -> "需要安装权限"
        UpdatePhase.Failed -> "更新未完成"
        UpdatePhase.ReadyToInstall -> "准备安装更新"
        else -> "发现新版本 ${shownInfo.versionName}"
    }

    OverlayDialog(
        show = show,
        title = title,
        summary = null,
        onDismissRequest = {
            if (!busy) {
                haptics.tap()
                controller.dismissUpdatePrompt()
            }
        },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            when (state.phase) {
                UpdatePhase.Downloading -> {
                    val progress = state.progress
                    Text(
                        text = if (progress != null) {
                            "正在下载 ${(progress * 100f).toInt().coerceIn(0, 100)}%"
                        } else {
                            "正在下载…"
                        },
                        color = colors.inkSoft,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                    )
                    LinearProgressIndicator(
                        progress = progress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        DialogActionButton(
                            text = "取消下载",
                            primary = false,
                            onClick = {
                                haptics.tap()
                                controller.cancelUpdateDownload()
                            },
                        )
                    }
                }

                UpdatePhase.Verifying -> {
                    Text(
                        text = "正在校验安装包…",
                        color = colors.inkSoft,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                    )
                    LinearProgressIndicator(
                        progress = null as Float?,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp),
                    )
                }

                UpdatePhase.NeedsPermission -> {
                    Text(
                        text = state.message ?: "需要允许 TodayCourse 安装未知来源应用。",
                        color = colors.inkSoft,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                    )
                    Text(
                        text = "授权后返回应用会自动继续安装。",
                        modifier = Modifier.padding(top = 6.dp),
                        color = colors.inkMuted,
                        fontSize = 12.5.sp,
                        lineHeight = 19.sp,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DialogActionButton(
                            text = "稍后",
                            primary = false,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                haptics.tap()
                                controller.dismissUpdatePrompt()
                            },
                        )
                        DialogActionButton(
                            text = "去授权",
                            primary = true,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                haptics.tap()
                                controller.openInstallPermission()
                            },
                        )
                    }
                }

                UpdatePhase.ReadyToInstall -> {
                    Text(
                        text = "更新包已下载并通过校验，可以继续安装。",
                        color = colors.inkSoft,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DialogActionButton(
                            text = "稍后",
                            primary = false,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                haptics.tap()
                                controller.dismissUpdatePrompt()
                            },
                        )
                        DialogActionButton(
                            text = "安装更新",
                            primary = true,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                haptics.tap()
                                controller.installDownloadedUpdate()
                            },
                        )
                    }
                }

                UpdatePhase.Failed -> {
                    Text(
                        text = state.message ?: "更新未完成，请稍后重试。",
                        color = colors.danger,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DialogActionButton(
                            text = "稍后",
                            primary = false,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                haptics.tap()
                                controller.dismissUpdatePrompt()
                            },
                        )
                        DialogActionButton(
                            text = "重试下载",
                            primary = true,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                haptics.tap()
                                controller.startUpdateDownload()
                            },
                        )
                    }
                }

                else -> {
                    UpdateSummary(info = shownInfo, currentVersion = BuildConfig.VERSION_NAME)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DialogActionButton(
                            text = "稍后",
                            primary = false,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                haptics.tap()
                                controller.dismissUpdatePrompt()
                            },
                        )
                        DialogActionButton(
                            text = "下载并安装",
                            primary = true,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                haptics.tap()
                                controller.startUpdateDownload()
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdateSummary(info: UpdateInfo, currentVersion: String) {
    val colors = AppTheme.colors
    val size = formatUpdateSize(info.size)
    val meta = buildString {
        append("当前版本 $currentVersion")
        if (size != null) append(" · 安装包 $size")
    }
    Text(
        text = meta,
        color = colors.inkMuted,
        fontSize = 12.sp,
        lineHeight = 18.sp,
    )
    if (info.changelog.isNotEmpty()) {
        Spacer(modifier = Modifier.height(12.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 220.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            info.changelog.take(12).forEach { line ->
                Text(
                    text = "· $line",
                    modifier = Modifier.padding(bottom = 6.dp),
                    color = colors.inkSoft,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Normal,
                )
            }
        }
    }
}

@Composable
private fun DialogActionButton(
    text: String,
    primary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        colors = if (primary) {
            ButtonDefaults.textButtonColorsPrimary()
        } else {
            ButtonDefaults.textButtonColors()
        },
    )
}