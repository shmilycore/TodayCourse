package com.todaycourse.app.ui

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.todaycourse.app.BuildConfig
import com.todaycourse.app.R
import com.todaycourse.app.data.AppController
import com.todaycourse.app.data.AppIconKeys
import com.todaycourse.app.data.AppState
import com.todaycourse.app.data.EffectModeKeys
import com.todaycourse.app.data.UpdatePhase
import com.todaycourse.app.data.formatUpdateSize
import com.todaycourse.app.ui.theme.AppTheme
import com.todaycourse.app.ui.theme.NewYearBadge
import com.todaycourse.app.ui.theme.ScheduleTheme
import com.todaycourse.app.ui.theme.ScheduleThemes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Switch
import top.yukonga.miuix.kmp.basic.SwitchDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import top.yukonga.miuix.kmp.icon.symbol.Privacy
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.squircle.squircleBorder
import top.yukonga.miuix.kmp.utils.SinkFeedback
import top.yukonga.miuix.kmp.utils.pressable

private enum class SettingsModule(val title: String, val caption: String) {
    Account("教务账户", "登录状态、自动同步与立即同步"),
    Term("学期与周次", "教务学年、学期与第 1 周日期"),
    Appearance("外观", "深浅模式与全局主题"),
    Interaction("交互与触感", "马达震动与操作反馈"),
    Data("数据与隐私", "本地数据与删除管理"),
    About("关于", "版本、作者与开源说明"),
}

/**
 * Lets the shared bars in `TodayCourseRoot` follow the settings page without owning its
 * navigation: the top bar reads the open detail's title and scroll state, its back button
 * raises [closeRequests], and the bottom bar hides while a detail page is showing.
 */
@Stable
class SettingsChrome {
    /** Title of the open detail page, or null while the settings list is showing. */
    var detailTitle: String? by mutableStateOf(null)
        internal set
    /** Whether the open detail page is scrolled far enough for its title to float. */
    var detailScrolled: Boolean by mutableStateOf(false)
        internal set
    /** Raised by the shared top bar's back button and consumed here. */
    internal var closeRequests by mutableIntStateOf(0)

    fun requestCloseDetail() {
        closeRequests++
    }

    internal fun reset() {
        detailTitle = null
        detailScrolled = false
        closeRequests = 0
    }
}

@Composable
fun SettingsScreen(
    controller: AppController,
    scaffoldPadding: PaddingValues,
    listState: LazyListState,
    onOpenLogin: () -> Unit,
    showDialog: (DialogSpec) -> Unit,
    chrome: SettingsChrome,
    backGesturesEnabled: Boolean = true,
) {
    val colors = AppTheme.colors
    val haptics = LocalAppHaptics.current
    val scope = rememberCoroutineScope()

    var displayedModule by remember { mutableStateOf<SettingsModule?>(null) }
    val detailEnter = remember { Animatable(0f) }
    val detailExit = remember { Animatable(0f) }
    val backGesture = remember { Animatable(0f) }
    var closingDetail by remember { mutableStateOf(false) }
    var detailEnterJob by remember { mutableStateOf<Job?>(null) }

    DisposableEffect(chrome) {
        onDispose { chrome.reset() }
    }

    val openModule: (SettingsModule) -> Unit = { module ->
        if (displayedModule == null && !closingDetail) {
            haptics.tap()
            closingDetail = false
            displayedModule = module
            chrome.detailTitle = module.title
            chrome.detailScrolled = false
            detailEnterJob?.cancel()
            detailEnterJob = scope.launch {
                backGesture.snapTo(0f)
                detailExit.snapTo(0f)
                detailEnter.snapTo(0f)
                detailEnter.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(AppMotion.DetailEnterMs, easing = AppMotion.EaseOut),
                )
            }
        }
    }

    val requestCloseDetail: () -> Unit = {
        if (displayedModule != null && !closingDetail) {
            closingDetail = true
            detailEnterJob?.cancel()
            detailEnterJob = null
            val start = maxOf(
                1f - detailEnter.value,
                backGesture.value,
                detailExit.value,
            ).coerceIn(0f, 1f)
            scope.launch {
                detailEnter.snapTo(1f)
                backGesture.snapTo(0f)
                detailExit.snapTo(start)
                val duration = ((1f - start) * AppMotion.DetailExitMs).toInt().coerceAtLeast(70)
                detailExit.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(duration, easing = AppMotion.EaseIn),
                )
                displayedModule = null
                chrome.detailTitle = null
                chrome.detailScrolled = false
                detailEnter.snapTo(0f)
                detailExit.snapTo(0f)
                closingDetail = false
            }
        }
    }

    // The back arrow now lives in the shared top bar; it asks for a close through the chrome.
    LaunchedEffect(chrome, chrome.closeRequests) {
        if (chrome.closeRequests > 0) {
            haptics.tap()
            requestCloseDetail()
        }
    }

    val canPredictiveClose = backGesturesEnabled && displayedModule != null && !closingDetail
    PredictiveBackHandler(enabled = canPredictiveClose) { progressFlow ->
        try {
            progressFlow.collect { event ->
                backGesture.snapTo(event.progress.coerceIn(0f, 1f))
            }
            val start = maxOf(
                1f - detailEnter.value,
                backGesture.value,
                detailExit.value,
            ).coerceIn(0f, 1f)
            scope.launch {
                closingDetail = true
                detailEnterJob?.cancel()
                detailEnterJob = null
                detailEnter.snapTo(1f)
                backGesture.snapTo(0f)
                detailExit.snapTo(start)
                val duration = ((1f - start) * 160f).toInt().coerceAtLeast(60)
                detailExit.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(duration, easing = AppMotion.EaseIn),
                )
                displayedModule = null
                chrome.detailTitle = null
                chrome.detailScrolled = false
                detailEnter.snapTo(0f)
                detailExit.snapTo(0f)
                closingDetail = false
                haptics.gestureEnd()
            }
        } catch (e: CancellationException) {
            scope.launch {
                backGesture.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(180, easing = AppMotion.EaseOut),
                )
                haptics.gestureEnd()
            }
            throw e
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        // The top bar and the gesture bar belong to the root Scaffold, so this page only owns
        // its lists: opening a detail page slides the list aside and slides the detail in.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    // 1 means "detail closed": the main page sits at its resting position with no
                    // horizontal offset. Keeping this at 0 when no detail is shown shifted the
                    // entire settings page 10% to the left and clipped its left edge.
                    val progress = if (displayedModule != null) {
                        maxOf(
                            1f - detailEnter.value,
                            backGesture.value,
                            detailExit.value,
                        ).coerceIn(0f, 1f)
                    } else {
                        1f
                    }
                    translationX = -size.width * 0.10f * (1f - progress)
                },
        ) {
            SettingsMainList(
                controller = controller,
                scaffoldPadding = scaffoldPadding,
                listState = listState,
                onOpenModule = openModule,
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.background),
            )
        }

        val shown = displayedModule
        if (shown != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val progress = maxOf(
                            1f - detailEnter.value,
                            backGesture.value,
                            detailExit.value,
                        ).coerceIn(0f, 1f)
                        translationX = size.width * progress
                    }
                    .background(colors.background),
            ) {
                SettingsDetailPage(
                    module = shown,
                    controller = controller,
                    scaffoldPadding = scaffoldPadding,
                    onScrolledChange = { chrome.detailScrolled = it },
                    onOpenLogin = onOpenLogin,
                    showDialog = showDialog,
                )
            }
        }
    }
}

@Composable
private fun SettingsMainList(
    controller: AppController,
    scaffoldPadding: PaddingValues,
    listState: LazyListState,
    onOpenModule: (SettingsModule) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val state = controller.state
    val versionName = BuildConfig.VERSION_NAME
    val themeLabel = ThemeMode.entries.firstOrNull { it.key == state.themeMode }?.label ?: "跟随系统"

    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = scaffoldPadding.calculateTopPadding() + 4.dp,
            bottom = scaffoldPadding.calculateBottomPadding() + 16.dp,
        ),
    ) {
        item(key = "settings-header") {
            PageTitle(title = "设置", subtitle = "账户、学期、外观、触感与本地数据")
            Spacer(modifier = Modifier.height(10.dp))
        }

        SettingsModule.entries.forEach { module ->
            item(key = "module-${module.name}") {
                ModuleCard(
                    module = module,
                    summary = moduleSummary(module, controller, state, themeLabel),
                    onClick = { onOpenModule(module) },
                )
            }
        }

        item(key = "settings-footer") {
            Text(
                text = "TodayCourse $versionName · 所有数据只保存在这台设备上",
                modifier = Modifier.padding(start = 4.dp, top = 10.dp, bottom = 8.dp),
                color = colors.inkMuted,
                fontSize = 11.5.sp,
                lineHeight = 17.sp,
            )
        }
    }
}

private fun moduleSummary(
    module: SettingsModule,
    controller: AppController,
    state: AppState,
    themeLabel: String,
): String = when (module) {
    SettingsModule.Account -> {
        val account = if (controller.hasJwcAccount) {
            "已登录 · ${controller.savedStudentId.ifBlank { "教务账户" }}"
        } else {
            "未登录教务账户"
        }
        val sync = when {
            !state.autoSyncEnabled -> "自动同步关"
            !controller.hasJwcAccount -> "登录教务后自动同步"
            state.lastSyncAt.isNotBlank() -> "上次同步 ${formatSyncTimestamp(state.lastSyncAt)}"
            else -> "自动同步开"
        }
        "$account · $sync"
    }
    SettingsModule.Term ->
        "${termDisplayName(state.termYear, state.termAutumn)} · 第 1 周 ${formatDateWithWeekday(state.termStart)}"
    SettingsModule.Appearance -> buildString {
        append("${ScheduleThemes.byId(state.scheduleTheme).name}主题 · $themeLabel · ")
        append(if (state.showCourseDetails) "显示教师和教室" else "仅显示课程名")
        if (state.showCourseBorder) append(" · 课程描边")
        if (state.showExamsInSchedule) append(" · 考试入课表")
    }
    SettingsModule.Interaction ->
        if (state.hapticFeedbackEnabled) "触感反馈已开启" else "触感反馈已关闭（默认）"
    SettingsModule.Data ->
        "${state.courses.size} 门课程 · ${state.exams.size} 场考试 · ${state.grades.size} 条成绩"
    SettingsModule.About ->
        "版本 ${BuildConfig.VERSION_NAME}"
}

@Composable
private fun ModuleCard(
    module: SettingsModule,
    summary: String,
    onClick: () -> Unit,
) {
    val colors = AppTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val cardColor by animateColorAsState(
        targetValue = if (pressed) colors.pressed else colors.card,
        animationSpec = tween(90, easing = AppMotion.EaseOut),
        label = "moduleCardPressed",
    )
    val pressFeedback = remember { SinkFeedback() }
    SoftCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .pressable(
                interactionSource = interaction,
                indication = pressFeedback,
                delay = null,
            )
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
        insidePadding = 15,
        color = cardColor,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = module.title,
                    color = colors.ink,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = module.caption,
                    modifier = Modifier.padding(top = 2.dp),
                    color = colors.inkMuted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
                Text(
                    text = summary,
                    modifier = Modifier.padding(top = 5.dp),
                    color = colors.inkSoft,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Icon(
                imageVector = MiuixIcons.Symbol.ChevronForward.toImageVector(),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = colors.inkMuted,
            )
        }
    }
}

@Composable
private fun SettingsDetailPage(
    module: SettingsModule,
    controller: AppController,
    scaffoldPadding: PaddingValues,
    onScrolledChange: (Boolean) -> Unit,
    onOpenLogin: () -> Unit,
    showDialog: (DialogSpec) -> Unit,
) {
    val colors = AppTheme.colors
    val detailListState = rememberLazyListState()
    val currentOnScrolledChange by rememberUpdatedState(onScrolledChange)
    LaunchedEffect(detailListState) {
        snapshotFlow { detailListState.canScrollBackward }
            .distinctUntilChanged()
            .collect { scrolled -> currentOnScrolledChange(scrolled) }
    }

    // The shared glass top bar in the root Scaffold shows this page's title and back arrow, so
    // the list only needs to keep clear of it.
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        state = detailListState,
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = scaffoldPadding.calculateTopPadding() + 4.dp,
            bottom = scaffoldPadding.calculateBottomPadding() + 16.dp,
        ),
    ) {
            item(key = "detail-caption-${module.name}") {
                Text(
                    text = module.caption,
                    modifier = Modifier.padding(start = 4.dp, top = 2.dp, bottom = 14.dp),
                    color = colors.inkMuted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                )
            }

            item(key = "detail-body-${module.name}") {
                when (module) {
                    SettingsModule.Account -> AccountDetail(
                        controller = controller,
                        onOpenLogin = onOpenLogin,
                    )
                    SettingsModule.Term -> TermDetail(controller = controller)
                    SettingsModule.Appearance -> AppearanceDetail(controller = controller)
                    SettingsModule.Interaction -> InteractionDetail(controller = controller)
                    SettingsModule.Data -> DataDetail(
                        controller = controller,
                        showDialog = showDialog,
                    )
                    SettingsModule.About -> AboutDetail(controller = controller)
                }
            }
    }
}

@Composable
private fun AccountDetail(
    controller: AppController,
    onOpenLogin: () -> Unit,
) {
    val colors = AppTheme.colors
    val state = controller.state
    val syncing = controller.syncing

    Column {
        SoftCard(modifier = Modifier.fillMaxWidth(), insidePadding = 16) {
            InfoRow(
                title = "登录状态",
                value = if (controller.hasJwcAccount) {
                    "已登录 · ${controller.savedStudentId.ifBlank { "教务账户" }}"
                } else {
                    "未登录教务账户"
                },
                valueColor = if (controller.hasJwcAccount) colors.accent else colors.inkSoft,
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
        }

        Spacer(modifier = Modifier.height(12.dp))

        SoftCard(modifier = Modifier.fillMaxWidth(), insidePadding = 16) {
            SettingSwitchRow(
                title = "自动同步课表",
                detail = if (controller.hasJwcAccount) {
                    "打开应用或回到前台时自动检查更新，最多每 30 分钟一次；考试和成绩也会一起更新。"
                } else {
                    "登录教务后，打开应用或回到前台时会自动更新，最多每 30 分钟一次。"
                },
                checked = state.autoSyncEnabled,
                onCheckedChange = { controller.setAutoSync(it) },
                enabled = !syncing,
            )
            CardDivider()
            SettingSwitchRow(
                title = "启动时自动登录",
                detail = if (controller.hasJwcAccount) {
                    "每次打开应用都检查一次教务登录状态；会话失效时自动打开统一身份认证页，学校仍保留登录状态就会静默完成。"
                } else {
                    "登录教务后生效：每次打开应用都会自动检查并续上教务登录状态。"
                },
                checked = state.autoLoginEnabled,
                onCheckedChange = { controller.setAutoLogin(it) },
                enabled = !syncing,
            )
            CardDivider()
            PrimaryActionButton(
                text = if (syncing) "正在同步…" else "登录并同步",
                onClick = onOpenLogin,
                modifier = Modifier.fillMaxWidth(),
                enabled = !syncing,
            )
            if (controller.hasJwcAccount) {
                Spacer(modifier = Modifier.height(8.dp))
                SecondaryActionButton(
                    text = if (syncing) "正在同步…" else "用已保存的登录会话同步",
                    onClick = { controller.startSavedSync() },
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
                text = "同步只会把数据写进本机，不经过第三方服务器，也不会上传到云端。开启自动同步后，会在打开应用或回到前台且距上次同步超过 30 分钟时访问教务系统；开启启动时自动登录后，打开应用会先检查教务登录状态，失效时自动进入统一身份认证页续登录。",
                modifier = Modifier.padding(start = 4.dp, top = 10.dp),
                color = colors.inkMuted,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
        }
    }
}

@Composable
private fun TermDetail(controller: AppController) {
    val colors = AppTheme.colors
    val state = controller.state
    val haptics = LocalAppHaptics.current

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
                onClick = {
                    haptics.tick()
                    controller.setTerm(state.termYear - 1, state.termAutumn)
                },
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
                onClick = {
                    haptics.tick()
                    controller.setTerm(state.termYear + 1, state.termAutumn)
                },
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
            text = "第 1 周起始",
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
        val todayWeek = weekNumberFor(java.time.LocalDate.now().toString(), state.termStart)
        Text(
            text = if (todayWeek >= 1) "今天是第 $todayWeek 周" else "今天在第 1 周之前",
            modifier = Modifier.padding(top = 2.dp),
            color = colors.inkMuted,
            fontSize = 12.sp,
            lineHeight = 18.sp,
        )
        Text(
            text = if (state.termStartSource == "jwc") {
                val range = if (state.jwcFirstWeekEnd.isNotBlank()) {
                    " ${formatWeekRange(state.termStart, state.jwcFirstWeekEnd)}"
                } else {
                    ""
                }
                "教务课表：第 1 周$range · 当前第 ${state.jwcClockWeek} 周"
            } else {
                "第 1 周为本地推算，登录并同步教务后会按教务课表自动校准"
            },
            modifier = Modifier.padding(top = 2.dp),
            color = colors.inkMuted,
            fontSize = 12.sp,
            lineHeight = 18.sp,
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
            onClick = {
                haptics.tick()
                controller.resetTermStart()
            },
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

@Composable
private fun AppearanceDetail(controller: AppController) {
    val colors = AppTheme.colors
    val state = controller.state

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
        CardDivider()
        Text(
            text = "悬浮底栏效果",
            // 与卡片内其它标题、说明同一左边缘（卡片内边距 + 4dp），避免分节标题比正文偏左。
            modifier = Modifier.padding(start = 4.dp),
            color = colors.ink,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = when {
                android.os.Build.VERSION.SDK_INT >= 33 ->
                    "只改变底部悬浮栏的样式，顶栏、卡片、开关和弹窗等其他界面保持原样。"
                android.os.Build.VERSION.SDK_INT >= 31 ->
                    "只改变底部悬浮栏的样式，顶栏、卡片、开关和弹窗等其他界面保持原样。\n" +
                        "当前系统（Android 12）只有模糊、没有实时折射，玻璃底栏会缺少折射与色散，" +
                        "完整效果需要 Android 13 及以上。"
                else ->
                    "只改变底部悬浮栏的样式，顶栏、卡片、开关和弹窗等其他界面保持原样。\n" +
                        "当前系统（Android 11）不支持实时模糊，玻璃底栏会自动改用默认底栏。"
            },
            modifier = Modifier.padding(start = 4.dp, top = 4.dp),
            color = colors.inkMuted,
            fontSize = 12.sp,
            lineHeight = 18.sp,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ChoiceChip(
                text = "默认",
                selected = state.effectMode == EffectModeKeys.Default,
                onClick = { controller.setEffectMode(EffectModeKeys.Default) },
                modifier = Modifier.weight(1f),
            )
            ChoiceChip(
                text = "Liquid Glass",
                selected = state.effectMode == EffectModeKeys.Liquid,
                onClick = { controller.setEffectMode(EffectModeKeys.Liquid) },
                modifier = Modifier.weight(1f),
            )
        }
        CardDivider()
        SettingSwitchRow(
            title = "在课表中显示教师和教室",
            detail = "课程块会完整显示任课教师和上课教室，默认关闭。",
            checked = state.showCourseDetails,
            onCheckedChange = { controller.setShowCourseDetails(it) },
        )
        CardDivider()
        SettingSwitchRow(
            title = "在课表中显示考试",
            detail = "把有具体日期的考试按开始时间放进课表对应时段，默认关闭；之后可随时在这里修改。",
            checked = state.showExamsInSchedule,
            onCheckedChange = { controller.setShowExamsInSchedule(it) },
        )
        CardDivider()
        SettingSwitchRow(
            title = "在课程块左侧显示色条",
            detail = "为每门课程显示一条主题色竖条，默认关闭；关闭后课程块更简洁。",
            checked = state.showCourseBar,
            onCheckedChange = { controller.setShowCourseBar(it) },
        )
        CardDivider()
        SettingSwitchRow(
            title = "在课程块周围显示描边",
            detail = "为课程块加一圈与文字同色的细描边，默认关闭；关闭后课程块更轻。",
            checked = state.showCourseBorder,
            onCheckedChange = { controller.setShowCourseBorder(it) },
        )
        CardDivider()
        Text(
            text = "主题配色",
            modifier = Modifier.padding(start = 4.dp),
            color = colors.ink,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = "十套自然配色（含新年主题「新岁红」）会同步应用到所有页面背景、顶栏、悬浮底栏、开关与按压反馈，并适配浅色与深色模式。",
            modifier = Modifier.padding(start = 4.dp, top = 4.dp),
            color = colors.inkMuted,
            fontSize = 12.sp,
            lineHeight = 18.sp,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ScheduleThemes.all.forEach { theme ->
                ScheduleThemeOption(
                    theme = theme,
                    selected = state.scheduleTheme == theme.id,
                    onClick = { controller.setScheduleTheme(theme.id) },
                )
            }
        }
        CardDivider()
        val currentTheme = ScheduleThemes.byId(state.scheduleTheme)
        Text(
            text = "当前主题 · ${currentTheme.name}",
            color = colors.ink,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            colors.schedule.courseColors.forEach { courseColor ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(courseColor.bar),
                )
            }
        }
        Text(
            text = currentTheme.description,
            modifier = Modifier.padding(start = 4.dp, top = 8.dp),
            color = colors.inkMuted,
            fontSize = 12.sp,
            lineHeight = 18.sp,
        )
        CardDivider()
        Text(
            text = "应用图标",
            modifier = Modifier.padding(start = 4.dp),
            color = colors.ink,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = "选择桌面上的应用图标。“默认”是原来的蓝色课表图标，“新岁”是朱砂红底加羊角章的节日图标；切换后桌面会在几秒内刷新，没变的话稍等片刻或回到桌面查看。",
            modifier = Modifier.padding(start = 4.dp, top = 4.dp),
            color = colors.inkMuted,
            fontSize = 12.sp,
            lineHeight = 18.sp,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppIconOption(
                label = "默认",
                selected = state.appIcon == AppIconKeys.Default,
                foregroundRes = R.drawable.ic_launcher_foreground,
                background = colorResource(R.color.ic_launcher_background),
                onClick = { controller.setAppIcon(AppIconKeys.Default) },
                modifier = Modifier.weight(1f),
            )
            AppIconOption(
                label = "新岁",
                selected = state.appIcon == AppIconKeys.NewYear,
                foregroundRes = R.drawable.ic_launcher_newyear_foreground,
                background = colorResource(R.color.ic_launcher_newyear_background),
                onClick = { controller.setAppIcon(AppIconKeys.NewYear) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun AppIconOption(
    label: String,
    selected: Boolean,
    foregroundRes: Int,
    background: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val haptics = LocalAppHaptics.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val boxColor by animateColorAsState(
        targetValue = when {
            pressed -> colors.pressed
            selected -> colors.accentSoft
            else -> colors.background
        },
        animationSpec = tween(90, easing = AppMotion.EaseOut),
        label = "appIconOptionPressed",
    )
    val pressFeedback = remember { SinkFeedback(sinkAmount = 0.97f) }
    Column(
        modifier = modifier
            .pressable(
                interactionSource = interaction,
                indication = pressFeedback,
                delay = null,
            )
            .clip(RoundedCornerShape(12.dp))
            .background(boxColor)
            .squircleBorder(
                width = 1.dp,
                color = if (selected) colors.accent else colors.hairline,
                cornerRadius = 12.dp,
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = {
                    haptics.tick()
                    onClick()
                },
            )
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // 自适应图标的前景是 108dp 画布，真正露在桌面上的只有中央 72dp，预览时放大 1.5 倍裁切。
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(background),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(foregroundRes),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.5f
                        scaleY = 1.5f
                    },
            )
        }
        Text(
            text = label,
            modifier = Modifier.padding(top = 8.dp),
            color = if (selected) colors.accent else colors.ink,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        )
    }
}

@Composable
private fun ScheduleThemeOption(
    theme: ScheduleTheme,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = AppTheme.colors
    val haptics = LocalAppHaptics.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val rowColor by animateColorAsState(
        targetValue = when {
            pressed -> colors.pressed
            selected -> colors.accentSoft
            else -> colors.background
        },
        animationSpec = tween(90, easing = AppMotion.EaseOut),
        label = "scheduleThemeOptionPressed",
    )
    val pressFeedback = remember { SinkFeedback(sinkAmount = 0.97f) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressable(
                interactionSource = interaction,
                indication = pressFeedback,
                delay = null,
            )
            .clip(RoundedCornerShape(12.dp))
            .background(rowColor)
            .squircleBorder(
                width = 1.dp,
                color = if (selected) colors.accent else colors.hairline,
                cornerRadius = 12.dp,
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = {
                    haptics.tick()
                    onClick()
                },
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = theme.name,
                    color = if (selected) colors.accent else colors.ink,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = theme.englishName,
                    modifier = Modifier.padding(bottom = 2.dp),
                    color = colors.inkMuted,
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
            Text(
                text = theme.description,
                modifier = Modifier.padding(top = 2.dp),
                color = colors.inkMuted,
                fontSize = 11.5.sp,
                lineHeight = 17.sp,
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.End) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                theme.colors(colors.isDark).forEach { courseColor ->
                    Box(
                        modifier = Modifier
                            .width(11.dp)
                            .height(16.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(courseColor.bar),
                    )
                }
            }
            if (theme.id == ScheduleThemes.NewYearId) {
                // 新岁红卡片：色条下方附一枚小签预览，方便春节前后一眼认出这套主题。
                NewYearBadge(
                    modifier = Modifier.padding(top = 6.dp),
                    forceVisible = true,
                    compact = true,
                )
            }
            if (selected) {
                Text(
                    text = "当前",
                    modifier = Modifier.padding(top = 4.dp),
                    color = colors.accent,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun InteractionDetail(controller: AppController) {
    val colors = AppTheme.colors
    val haptics = LocalAppHaptics.current
    val state = controller.state

    SoftCard(modifier = Modifier.fillMaxWidth(), insidePadding = 16) {
        SettingSwitchRow(
            title = "触感反馈（马达震动）",
            detail = "点击、切换周次、开关和确认操作时提供轻微震动。默认关闭，实际震感取决于手机马达与系统触感设置。",
            checked = state.hapticFeedbackEnabled,
            onCheckedChange = { controller.setHapticFeedbackEnabled(it) },
        )
        CardDivider()
        Text(
            text = "触感出现的位置",
            color = colors.ink,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "底部栏目切换、周次箭头与滑到阈值、打开课程详情、考试栏目切换、开关与选项、确认和删除弹窗，以及预测性返回手势结束。",
            modifier = Modifier.padding(top = 4.dp),
            color = colors.inkSoft,
            fontSize = 13.sp,
            lineHeight = 20.sp,
        )
        Spacer(modifier = Modifier.height(12.dp))
        SecondaryActionButton(
            text = "试一下触感",
            onClick = { haptics.confirm() },
            modifier = Modifier.fillMaxWidth(),
            enabled = state.hapticFeedbackEnabled,
        )
        if (!state.hapticFeedbackEnabled) {
            Text(
                text = "先打开上方开关，再点按钮感受一下。",
                modifier = Modifier.padding(start = 4.dp, top = 8.dp),
                color = colors.inkMuted,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
        }
    }
}

@Composable
private fun DataDetail(
    controller: AppController,
    showDialog: (DialogSpec) -> Unit,
) {
    val colors = AppTheme.colors
    val state = controller.state

    Column {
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
                        text = "课表、考试、成绩、学期和设置偏好都保存在应用私有目录。没有云同步，不接入统计、广告或更新服务。教务统一身份认证在应用内网页完成，登录会话 Cookie 使用系统密钥库加密保存在本机；自动同步只使用已保存的教务会话，可在设置中关闭。学习通成绩由本机直接读取，会话 Cookie 同样只加密保存在本机，不上传云端。",
                        modifier = Modifier.padding(top = 4.dp),
                        color = colors.inkSoft,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        SoftCard(modifier = Modifier.fillMaxWidth(), insidePadding = 16) {
            DataRow(
                title = "课表",
                detail = "${state.courses.size} 门课程",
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
                detail = when {
                    controller.hasJwcSession -> "已加密保存教务登录会话" +
                        controller.savedStudentId.takeIf { it.isNotBlank() }?.let { "（学号 $it）" }.orEmpty()
                    controller.hasSavedCredentials -> "已保存学号 ${controller.savedStudentId} 与旧版加密登录信息"
                    else -> "没有保存登录信息"
                },
                deleteEnabled = controller.hasJwcAccount,
                onDelete = {
                    showDialog(
                        DialogSpec(
                            title = "删除登录信息？",
                            summary = "将删除保存在本机的教务登录会话与登录信息。课表、考试和成绩不受影响。",
                            confirmLabel = "删除",
                            dismissLabel = "取消",
                            destructive = true,
                            onConfirm = { controller.clearLoginInfo() },
                        ),
                    )
                },
            )
            CardDivider()
            DataActionRow(
                title = "学习通",
                detail = if (controller.hasChaoxingSession) {
                    "已登录，成绩会话已加密保存在本机"
                } else {
                    "尚未登录学习通"
                },
                actionLabel = "退出",
                actionEnabled = controller.hasChaoxingSession,
                onAction = {
                    showDialog(
                        DialogSpec(
                            title = "退出学习通？",
                            summary = "将清除本机保存的学习通登录会话和已同步的学习通成绩，教务课表与成绩不受影响。",
                            confirmLabel = "退出",
                            dismissLabel = "取消",
                            destructive = true,
                            onConfirm = { controller.clearChaoxingSession() },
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
                            summary = "课表、考试安排、成绩、登录信息、学期周次与全部设置偏好都会从这台设备上删除，无法恢复。",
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
}

@Composable
private fun AboutDetail(controller: AppController) {
    val colors = AppTheme.colors
    val versionName = BuildConfig.VERSION_NAME

    Column {
        UpdateCard(controller = controller)
        Spacer(modifier = Modifier.height(10.dp))
        SoftCard(modifier = Modifier.fillMaxWidth(), insidePadding = 16) {
        Text(
            text = "TodayCourse",
            color = colors.ink,
            fontSize = 18.sp,
            lineHeight = 25.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "版本 $versionName · 支持 Android 11 至最新版本",
            modifier = Modifier.padding(top = 2.dp),
            color = colors.inkMuted,
            fontSize = 12.sp,
            lineHeight = 18.sp,
        )
        Text(
            text = "面向柳州职业技术大学学生的本地优先课表、考试与成绩应用。",
            modifier = Modifier.padding(top = 10.dp),
            color = colors.inkSoft,
            fontSize = 13.sp,
            lineHeight = 20.sp,
        )

        CardDivider()
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.author_avatar),
                contentDescription = "作者 starry 的头像",
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop,
            )
            Column(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .weight(1f),
            ) {
                Text(
                    text = "作者",
                    color = colors.inkMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                )
                Text(
                    text = "starry",
                    color = colors.ink,
                    fontSize = 15.sp,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "反馈 QQ",
                    color = colors.inkMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                )
                Text(
                    text = "2983685817",
                    color = colors.ink,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }

        CardDivider()
        Text(
            text = "使用的编程语言",
            color = colors.ink,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Bold,
        )
        LanguageRow(
            name = "Rust",
            role = "负责周次、节次、课表快照、教务数据解析与成绩统计，通过 JNI 提供给 Android 调用。",
        )
        LanguageRow(
            name = "Kotlin",
            role = "负责界面、状态管理、本地存储、教务同步与系统密钥库。",
        )

        CardDivider()
        Text(
            text = "界面组件：Miuix（compose-miuix-ui/miuix，Apache-2.0）\n" +
                "设计方法：unslop by @heydamir（CC BY 4.0）\n" +
                "教务入口：柳州职业技术大学正方教务系统，仅在登录同步、手动同步或开启自动同步时访问。\n" +
                "更新检查：仅访问 Gitee 或 GitHub 上的版本清单与安装包，不上传设备信息。",
            color = colors.inkMuted,
            fontSize = 12.sp,
            lineHeight = 19.sp,
        )
        }
    }
}

@Composable
private fun UpdateCard(controller: AppController) {
    val colors = AppTheme.colors
    val haptics = LocalAppHaptics.current
    val state = controller.updateState
    val appState = controller.state
    val info = state.info
    val checking = state.phase == UpdatePhase.Checking

    SoftCard(modifier = Modifier.fillMaxWidth(), insidePadding = 16) {
        SettingSwitchRow(
            title = "自动检查更新",
            detail = "打开应用时最多每 24 小时检查一次，只请求版本清单，不上传设备信息。",
            checked = appState.autoUpdateCheckEnabled,
            onCheckedChange = { controller.setAutoUpdateCheckEnabled(it) },
        )
        CardDivider()
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "当前版本 ${BuildConfig.VERSION_NAME}",
                    color = colors.ink,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = updateStatusText(controller),
                    modifier = Modifier.padding(top = 2.dp),
                    color = if (state.phase == UpdatePhase.Failed) colors.danger else colors.inkMuted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            val actionLabel = when (state.phase) {
                UpdatePhase.Checking -> "检查中"
                UpdatePhase.Downloading, UpdatePhase.Verifying -> "查看"
                UpdatePhase.Available -> "查看"
                UpdatePhase.ReadyToInstall -> "安装"
                UpdatePhase.NeedsPermission -> "去授权"
                UpdatePhase.Failed -> "重试"
                else -> "检查"
            }
            TextButton(
                text = actionLabel,
                onClick = {
                    haptics.tap()
                    when (state.phase) {
                        UpdatePhase.Downloading, UpdatePhase.Verifying -> controller.showUpdatePrompt()
                        UpdatePhase.Available -> controller.showUpdatePrompt()
                        UpdatePhase.ReadyToInstall -> controller.installDownloadedUpdate()
                        UpdatePhase.NeedsPermission -> controller.openInstallPermission()
                        UpdatePhase.Failed -> if (info != null) {
                            controller.startUpdateDownload()
                        } else {
                            controller.checkForUpdate(manual = true)
                        }
                        else -> controller.checkForUpdate(manual = true)
                    }
                },
                enabled = !checking,
                minWidth = 64.dp,
                minHeight = 36.dp,
                cornerRadius = 10.dp,
                insideMargin = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                colors = ButtonDefaults.textButtonColorsPrimary(),
                textStyle = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium),
            )
        }
        if (state.phase == UpdatePhase.Available && info != null) {
            CardDivider()
            val size = formatUpdateSize(info.size)
            Text(
                text = "发现新版本 ${info.versionName}" + (size?.let { " · $it" } ?: ""),
                color = colors.ink,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
            )
            if (info.changelog.isNotEmpty()) {
                UpdateChangelogList(
                    changelog = info.changelog,
                    maxItems = 3,
                    compact = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                )
            }
            SecondaryActionButton(
                text = "查看更新并安装",
                onClick = { controller.showUpdatePrompt() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
            )
        }
    }
}

private fun updateStatusText(controller: AppController): String {
    val update = controller.updateState
    val lastCheck = controller.state.lastUpdateCheckAt
    return when (update.phase) {
        UpdatePhase.Checking -> "正在检查更新…"
        UpdatePhase.UpToDate -> "已是最新版本"
        UpdatePhase.Available -> update.info?.let { "发现新版本 ${it.versionName}" } ?: "发现新版本"
        UpdatePhase.Downloading -> {
            val progress = update.progress
            val prefix = if (update.background) "正在后台下载" else "正在下载"
            if (progress != null) {
                "$prefix ${(progress * 100f).toInt().coerceIn(0, 100)}%"
            } else {
                "$prefix…"
            }
        }
        UpdatePhase.Verifying -> if (update.background) "正在后台校验安装包…" else "正在校验安装包…"
        UpdatePhase.NeedsPermission -> "需要允许安装未知来源应用"
        UpdatePhase.ReadyToInstall -> "更新包已下载，可继续安装"
        UpdatePhase.Failed -> update.message ?: "更新失败，请稍后重试。"
        UpdatePhase.Idle -> if (lastCheck.isNotBlank()) {
            "上次检查 ${formatSyncTimestamp(lastCheck)}"
        } else {
            "还没有检查过"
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
private fun DataActionRow(
    title: String,
    detail: String,
    actionLabel: String,
    actionEnabled: Boolean,
    onAction: () -> Unit,
) {
    val colors = AppTheme.colors
    val haptics = LocalAppHaptics.current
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
            text = actionLabel,
            onClick = {
                haptics.tap()
                onAction()
            },
            enabled = actionEnabled,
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
private fun DataRow(
    title: String,
    detail: String,
    deleteEnabled: Boolean,
    onDelete: () -> Unit,
) {
    val colors = AppTheme.colors
    val haptics = LocalAppHaptics.current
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
            onClick = {
                haptics.tap()
                onDelete()
            },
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
private fun SettingSwitchRow(
    title: String,
    detail: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) {
    val colors = AppTheme.colors
    val haptics = LocalAppHaptics.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val rowColor by animateColorAsState(
        targetValue = if (pressed && enabled) colors.pressed else Color.Transparent,
        animationSpec = tween(90, easing = AppMotion.EaseOut),
        label = "settingRowPressed",
    )
    val pressFeedback = remember { SinkFeedback() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressable(
                interactionSource = interaction,
                indication = pressFeedback,
                enabled = enabled,
                delay = null,
            )
            .clip(RoundedCornerShape(10.dp))
            .background(rowColor)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = {
                    haptics.tick()
                    onCheckedChange(!checked)
                },
            )
            .padding(horizontal = 4.dp, vertical = 6.dp),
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
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = { next ->
                haptics.tick()
                onCheckedChange(next)
            },
            colors = SwitchDefaults.switchColors(
                checkedThumbColor = colors.onAccent,
                uncheckedThumbColor = colors.ink,
                disabledCheckedThumbColor = colors.onAccent.copy(alpha = 0.65f),
                disabledUncheckedThumbColor = colors.inkMuted,
                checkedTrackColor = colors.accent,
                uncheckedTrackColor = colors.accentSoft,
                disabledCheckedTrackColor = colors.accent.copy(alpha = 0.32f),
                disabledUncheckedTrackColor = colors.raised.copy(alpha = 0.55f),
            ),
            enabled = enabled,
        )
    }
}

@Composable
private fun LanguageRow(name: String, role: String) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = name,
            modifier = Modifier.width(58.dp),
            color = colors.accent,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = role,
            modifier = Modifier.weight(1f),
            color = colors.inkSoft,
            fontSize = 12.sp,
            lineHeight = 19.sp,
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
    val haptics = LocalAppHaptics.current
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
        onClick = {
            haptics.tick()
            onClick()
        },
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
        indication = remember { SinkFeedback() },
    )
}