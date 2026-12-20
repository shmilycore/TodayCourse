package com.todaycourse.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.todaycourse.app.data.AppController
import com.todaycourse.app.ui.theme.AppTheme
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Hide
import top.yukonga.miuix.kmp.icon.symbol.Lock
import top.yukonga.miuix.kmp.icon.symbol.Show
import top.yukonga.miuix.kmp.symbol.toImageVector

@Composable
fun LoginScreen(
    controller: AppController,
    onClose: () -> Unit,
) {
    val colors = AppTheme.colors
    val haptics = LocalAppHaptics.current
    val scope = rememberCoroutineScope()
    val syncing = controller.syncing
    val state = controller.state
    val savedStudentId = controller.savedStudentId

    var studentId by remember { mutableStateOf(savedStudentId) }
    var password by remember { mutableStateOf(TextFieldValue("")) }
    var showPassword by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var dialog by remember { mutableStateOf<DialogSpec?>(null) }

    val submit: () -> Unit = {
        if (controller.syncing) {
            // Already syncing; ignore repeated taps.
        } else {
            val sid = studentId.trim()
            val pwd = password.text
            when {
                sid.isEmpty() -> {
                    haptics.reject()
                    errorMessage = "请输入学号。"
                }
                pwd.isEmpty() && !(controller.hasSavedCredentials && controller.savedStudentId == sid) -> {
                    haptics.reject()
                    errorMessage = if (controller.hasSavedCredentials) {
                        "更换学号后需要重新输入密码。"
                    } else {
                        "请输入密码。"
                    }
                }
                else -> {
                    errorMessage = null
                    haptics.confirm()
                    scope.launch {
                        val notice = controller.sync(sid, pwd, controller.state.rememberCredentials)
                        if (notice.title.startsWith("请填写")) {
                            haptics.reject()
                            errorMessage = notice.detail
                        } else {
                            val closeOnConfirm: (() -> Unit)? = if (notice.ok) onClose else null
                            dialog = DialogSpec(
                                title = notice.title,
                                summary = notice.detail,
                                confirmLabel = if (notice.ok) "完成" else "知道了",
                                onConfirm = closeOnConfirm,
                            )
                        }
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = "教务登录",
                color = colors.background,
                titleColor = colors.ink,
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (!syncing) {
                                haptics.tap()
                                onClose()
                            }
                        },
                        enabled = !syncing,
                    ) {
                        Icon(
                            imageVector = MiuixIcons.Symbol.Back.toImageVector(),
                            contentDescription = "返回",
                            tint = if (syncing) colors.inkMuted.copy(alpha = 0.4f) else colors.inkSoft,
                        )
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
                text = "用学号和密码登录学校统一身份认证，同步本学期的课表、考试和成绩。",
                modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                color = colors.inkSoft,
                fontSize = 15.sp,
                lineHeight = 23.sp,
            )

            Spacer(modifier = Modifier.height(16.dp))
            SoftCard(modifier = Modifier.fillMaxWidth(), insidePadding = 16) {
                Text(
                    text = "同步范围",
                    color = colors.inkMuted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = termDisplayName(state.termYear, state.termAutumn),
                    modifier = Modifier.padding(top = 4.dp),
                    color = colors.ink,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = "第 1 周周一 ${formatDateWithWeekday(state.termStart)}。学期或周次不对，请返回设置里调整后再同步。",
                    modifier = Modifier.padding(top = 2.dp),
                    color = colors.inkSoft,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            TextField(
                value = studentId,
                onValueChange = {
                    studentId = it.take(32).filterNot { ch -> ch == '\n' || ch == '\r' }
                    errorMessage = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = "学号",
                singleLine = true,
                enabled = !syncing,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next,
                ),
            )
            Spacer(modifier = Modifier.height(10.dp))
            TextField(
                value = password,
                onValueChange = {
                    password = it
                    errorMessage = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = "密码",
                singleLine = true,
                enabled = !syncing,
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                trailingIcon = {
                    IconButton(
                        onClick = {
                            haptics.tap()
                            showPassword = !showPassword
                        },
                        enabled = !syncing,
                    ) {
                        Icon(
                            imageVector = if (showPassword) {
                                MiuixIcons.Symbol.Hide.toImageVector()
                            } else {
                                MiuixIcons.Symbol.Show.toImageVector()
                            },
                            contentDescription = if (showPassword) "隐藏密码" else "显示密码",
                            tint = colors.inkMuted,
                        )
                    }
                },
            )
            Text(
                text = when {
                    controller.hasSavedCredentials && password.text.isEmpty() ->
                        "已保存学号和密码，密码留空即可沿用。"
                    controller.hasSavedCredentials ->
                        "留空密码会沿用已保存的密码。"
                    else ->
                        "密码只用于这次登录；只有开启下方开关才会保存在本机。"
                },
                modifier = Modifier.padding(start = 4.dp, top = 6.dp),
                color = colors.inkMuted,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )

            Spacer(modifier = Modifier.height(16.dp))
            SoftCard(modifier = Modifier.fillMaxWidth(), insidePadding = 16) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "记住学号和密码",
                            color = colors.ink,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = "使用系统密钥库加密保存在本机；关闭后会删除已保存的登录信息。",
                            modifier = Modifier.padding(top = 2.dp),
                            color = colors.inkMuted,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = state.rememberCredentials,
                        onCheckedChange = { checked ->
                            if (!syncing) {
                                haptics.tick()
                                controller.setRememberCredentials(checked)
                            }
                        },
                        enabled = !syncing,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = MiuixIcons.Symbol.Lock.toImageVector(),
                    contentDescription = null,
                    tint = colors.inkMuted,
                )
                Text(
                    text = "登录只连接 authserver.lzzy.net 与 zfjw.lzzy.net，不经过第三方服务器。读取到的课表、考试和成绩只保存在本机。",
                    modifier = Modifier.padding(start = 10.dp),
                    color = colors.inkMuted,
                    fontSize = 12.sp,
                    lineHeight = 19.sp,
                )
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage.orEmpty(),
                    modifier = Modifier.padding(start = 4.dp, top = 16.dp),
                    color = colors.danger,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                )
            }

            PrimaryActionButton(
                text = if (syncing) "正在登录并同步…" else "登录并同步",
                onClick = submit,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                enabled = !syncing,
            )
            if (syncing) {
                Text(
                    text = "正在读取课表、考试和成绩，可能需要十几秒。",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    color = colors.inkMuted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }

        AppDialogHost(
            dialog = dialog,
            clear = { dialog = null },
        )
    }
}