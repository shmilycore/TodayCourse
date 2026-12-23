package com.todaycourse.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
 * install confirmation all live in one OverlayDialog with Miuix controls. Phase changes fade and
 * slide inside the dialog, and download progress is interpolated instead of jumping per poll.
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
        UpdatePhase.Downloading -> if (state.background) "正在后台下载" else "正在下载更新"
        UpdatePhase.Verifying -> if (state.background) "正在后台校验" else "正在校验更新"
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
            when {
                state.phase == UpdatePhase.Downloading || state.phase == UpdatePhase.Verifying -> {
                    haptics.tap()
                    controller.moveUpdateDownloadToBackground()
                }
                !busy -> {
                    haptics.tap()
                    controller.dismissUpdatePrompt()
                }
            }
        },
    ) {
        AnimatedContent(
            targetState = state.phase,
            transitionSpec = {
                val forward = targetState.ordinal >= initialState.ordinal
                val enter = fadeIn(animationSpec = tween(220)) +
                    slideInVertically(animationSpec = tween(260)) { height ->
                        if (forward) height / 10 else -height / 10
                    }
                val exit = fadeOut(animationSpec = tween(150)) +
                    slideOutVertically(animationSpec = tween(190)) { height ->
                        if (forward) -height / 12 else height / 12
                    }
                (enter togetherWith exit).using(SizeTransform(clip = false))
            },
            label = "updateDialogPhase",
        ) { phase ->
            Column(modifier = Modifier.fillMaxWidth()) {
                when (phase) {
                    UpdatePhase.Downloading -> {
                        val progress = state.progress
                        val target = progress?.coerceIn(0f, 1f) ?: 0f
                        val animatedProgress by animateFloatAsState(
                            targetValue = target,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessLow,
                                visibilityThreshold = 0.001f,
                            ),
                            label = "updateProgress",
                        )
                        val percent = progress?.let { (it * 100f).toInt().coerceIn(0, 100) }
                        val animatedPercent by animateIntAsState(
                            targetValue = percent ?: 0,
                            animationSpec = tween(260),
                            label = "updatePercent",
                        )
                        Text(
                            text = when {
                                state.background && percent != null -> "正在后台下载 $animatedPercent%"
                                state.background -> "正在后台下载…"
                                percent != null -> "正在下载 $animatedPercent%"
                                else -> "正在下载…"
                            },
                            color = colors.inkSoft,
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                        )
                        Text(
                            text = if (state.background) {
                                "下载在后台进行中，完成后会提示安装。"
                            } else {
                                "可转到后台继续下载，完成后会提示安装。"
                            },
                            modifier = Modifier.padding(top = 4.dp),
                            color = colors.inkMuted,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                        )
                        LinearProgressIndicator(
                            progress = if (progress != null) animatedProgress else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            DialogActionButton(
                                text = "取消下载",
                                primary = false,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    haptics.tap()
                                    controller.cancelUpdateDownload()
                                },
                            )
                            DialogActionButton(
                                text = if (state.background) "收起" else "后台下载",
                                primary = true,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    haptics.tap()
                                    controller.moveUpdateDownloadToBackground()
                                },
                            )
                        }
                    }

                    UpdatePhase.Verifying -> {
                        Text(
                            text = if (state.background) "正在后台校验安装包…" else "正在校验安装包…",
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
                            text = if (state.background) {
                                "更新包已在后台下载并通过校验，可以继续安装。"
                            } else {
                                "更新包已下载并通过校验，可以继续安装。"
                            },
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
                        DialogActionButton(
                            text = "后台下载",
                            primary = false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            onClick = {
                                haptics.tap()
                                controller.startUpdateDownloadInBackground()
                            },
                        )
                        Text(
                            text = "后台下载会关闭弹窗，完成后提示安装。",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp),
                            color = colors.inkMuted,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            textAlign = TextAlign.Center,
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
        UpdateChangelogList(
            changelog = info.changelog,
            maxItems = 12,
            scrollable = true,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 220.dp),
        )
    }
}

/**
 * Shared changelog presentation for the update dialog and the About update card: dot markers,
 * fixed line height and generous item spacing keep multi-line Chinese release notes readable.
 */
@Composable
internal fun UpdateChangelogList(
    changelog: List<String>,
    modifier: Modifier = Modifier,
    maxItems: Int = 12,
    compact: Boolean = false,
    scrollable: Boolean = false,
) {
    val colors = AppTheme.colors
    val lines = remember(changelog, maxItems) {
        changelog.take(maxItems)
            .map { it.trim().trimStart('·', '-', '•', ' ') }
            .filter { it.isNotBlank() }
    }
    if (lines.isEmpty()) return

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 10.dp else 12.dp))
            .background(colors.raised.copy(alpha = if (colors.isDark) 0.58f else 0.68f))
            .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
            .padding(
                horizontal = if (compact) 10.dp else 12.dp,
                vertical = if (compact) 8.dp else 10.dp,
            ),
    ) {
        if (!compact) {
            Text(
                text = "更新内容",
                modifier = Modifier.padding(bottom = 8.dp),
                color = colors.inkMuted,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 7.dp)) {
            lines.forEach { line ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = if (compact) 6.5.dp else 7.5.dp)
                            .size(if (compact) 4.dp else 5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(colors.accent.copy(alpha = 0.78f)),
                    )
                    Spacer(modifier = Modifier.width(if (compact) 7.dp else 9.dp))
                    Text(
                        text = line,
                        modifier = Modifier.weight(1f),
                        color = colors.inkSoft,
                        fontSize = if (compact) 12.sp else 13.5.sp,
                        lineHeight = if (compact) 18.sp else 20.sp,
                        fontWeight = FontWeight.Normal,
                    )
                }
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