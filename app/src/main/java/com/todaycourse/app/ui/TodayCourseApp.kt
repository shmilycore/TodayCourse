package com.todaycourse.app.ui

import android.app.Activity
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.todaycourse.app.data.AppController
import com.todaycourse.app.ui.theme.AppTheme
import com.todaycourse.app.ui.theme.TodayCourseTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.BookCourseSchedule
import top.yukonga.miuix.kmp.icon.symbol.DigitalStatistics
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.icon.symbol.Tasks
import top.yukonga.miuix.kmp.symbol.toImageVector

private enum class MainTab(val label: String, val icon: ImageVector) {
    Schedule("课表", MiuixIcons.Symbol.BookCourseSchedule.toImageVector()),
    Exams("考试", MiuixIcons.Symbol.Tasks.toImageVector()),
    Grades("成绩", MiuixIcons.Symbol.DigitalStatistics.toImageVector()),
    Settings("设置", MiuixIcons.Symbol.Settings.toImageVector()),
}

// Offsets of the always-composed schedule slot, as fractions of the page width. They mirror
// the AnimatedContent transition of the other pages: the schedule enters from the left and
// leaves towards the left.
private const val ScheduleEnterShift = -1f / 6f
private const val ScheduleExitShift = -1f / 9f

private sealed interface RootOverlay {
    data object Login : RootOverlay
    data object ChaoxingLogin : RootOverlay
}

@Composable
fun TodayCourseApp(controller: AppController) {
    TodayCourseTheme(
        themeMode = controller.state.themeMode,
        scheduleTheme = controller.state.scheduleTheme,
    ) {
        val view = LocalView.current
        val haptics = remember(view, controller.state.hapticFeedbackEnabled) {
            AppHaptics(view, controller.state.hapticFeedbackEnabled)
        }
        CompositionLocalProvider(LocalAppHaptics provides haptics) {
            TodayCourseRoot(controller = controller)
        }
    }
}

@Composable
private fun TodayCourseRoot(controller: AppController) {
    val colors = AppTheme.colors
    val view = LocalView.current
    val haptics = LocalAppHaptics.current
    val scope = rememberCoroutineScope()

    SideEffect {
        val window = (view.context as? Activity)?.window
        if (window != null) {
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !colors.isDark
                isAppearanceLightNavigationBars = !colors.isDark
            }
        }
    }

    var tabIndex by rememberSaveable { mutableIntStateOf(0) }
    var showLogin by rememberSaveable { mutableStateOf(false) }
    var loginAuto by remember { mutableStateOf(false) }
    var showChaoxingLogin by rememberSaveable { mutableStateOf(false) }
    var dialog by remember { mutableStateOf<DialogSpec?>(null) }

    val activeOverlay: RootOverlay? = when {
        showChaoxingLogin -> RootOverlay.ChaoxingLogin
        showLogin -> RootOverlay.Login
        else -> null
    }

    // One-take stacked navigation: the overlay enters above a gently receding main layer and
    // predictive back drags the same layer down to reveal the page underneath.
    var renderedOverlay by remember { mutableStateOf<RootOverlay?>(null) }
    val overlayEnter = remember { Animatable(1f) }
    val overlayExit = remember { Animatable(0f) }
    val backGesture = remember { Animatable(0f) }
    var closingOverlay by remember { mutableStateOf(false) }

    LaunchedEffect(activeOverlay) {
        val next = activeOverlay
        if (next != null) {
            if (renderedOverlay == null) {
                renderedOverlay = next
                closingOverlay = false
                backGesture.snapTo(0f)
                overlayExit.snapTo(0f)
                overlayEnter.snapTo(0f)
                overlayEnter.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(AppMotion.OverlayEnterMs, easing = AppMotion.EaseOut),
                )
            } else if (renderedOverlay != next) {
                renderedOverlay = next
            }
        }
    }

    val requestCloseOverlay: () -> Unit = {
        val shown = renderedOverlay
        if (shown != null && !closingOverlay) {
            closingOverlay = true
            val start = maxOf(
                1f - overlayEnter.value,
                backGesture.value,
                overlayExit.value,
            ).coerceIn(0f, 1f)
            showLogin = false
            showChaoxingLogin = false
            loginAuto = false
            scope.launch {
                overlayEnter.snapTo(1f)
                backGesture.snapTo(0f)
                overlayExit.snapTo(start)
                val duration = ((1f - start) * AppMotion.OverlayExitMs)
                    .toInt()
                    .coerceAtLeast(80)
                overlayExit.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(duration, easing = AppMotion.EaseIn),
                )
                renderedOverlay = null
                overlayExit.snapTo(0f)
                closingOverlay = false
            }
        }
    }

    val canPredictiveBack = renderedOverlay != null && !closingOverlay

    PredictiveBackHandler(enabled = canPredictiveBack) { progressFlow ->
        try {
            progressFlow.collect { event ->
                val locked = renderedOverlay == RootOverlay.Login && controller.syncing
                if (!locked) {
                    backGesture.snapTo(event.progress.coerceIn(0f, 1f))
                }
            }
            val locked = renderedOverlay == RootOverlay.Login && controller.syncing
            if (locked) {
                scope.launch {
                    backGesture.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(180, easing = AppMotion.EaseOut),
                    )
                    haptics.reject()
                }
            } else {
                val start = maxOf(
                    1f - overlayEnter.value,
                    backGesture.value,
                    overlayExit.value,
                ).coerceIn(0f, 1f)
                // Gesture committed: continue the last few percent of the same motion seamlessly.
                scope.launch {
                    closingOverlay = true
                    showLogin = false
                    showChaoxingLogin = false
                    overlayEnter.snapTo(1f)
                    backGesture.snapTo(0f)
                    overlayExit.snapTo(start)
                    val duration = ((1f - start) * 160f).toInt().coerceAtLeast(60)
                    overlayExit.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(duration, easing = AppMotion.EaseIn),
                    )
                    renderedOverlay = null
                    overlayExit.snapTo(0f)
                    closingOverlay = false
                    haptics.gestureEnd()
                }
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

    val savedNotice = controller.savedSyncNotice
    LaunchedEffect(savedNotice) {
        if (savedNotice != null) {
            dialog = DialogSpec(
                title = savedNotice.title,
                summary = savedNotice.detail,
                confirmLabel = "知道了",
            )
            controller.consumeSavedSyncNotice()
        }
    }

    val manualUpdateNotice = controller.manualUpdateNotice
    LaunchedEffect(manualUpdateNotice) {
        if (manualUpdateNotice != null) {
            dialog = DialogSpec(
                title = manualUpdateNotice.title,
                summary = manualUpdateNotice.detail,
                confirmLabel = "知道了",
            )
            controller.consumeManualUpdateNotice()
        }
    }

    val safeTabIndex = tabIndex.coerceIn(0, MainTab.entries.lastIndex)
    val tab = MainTab.entries[safeTabIndex]
    val backdrop = rememberLayerBackdrop()
    val examsListState = rememberLazyListState()
    val gradesListState = rememberLazyListState()
    val settingsListState = rememberLazyListState()
    val settingsChrome = remember { SettingsChrome() }
    val tabStateHolder = rememberSaveableStateHolder()
    val isScrolled by remember(tab) {
        derivedStateOf {
            when (tab) {
                MainTab.Schedule -> false
                MainTab.Exams -> examsListState.canScrollBackward
                MainTab.Grades -> gradesListState.canScrollBackward
                MainTab.Settings -> settingsListState.canScrollBackward
            }
        }
    }
    // The settings top bar follows the page opened inside the settings tab: while a detail page
    // is showing, the shared bar takes that page's title, back arrow and scroll state, and the
    // floating navigation bar steps aside until the list is back.
    val settingsDetailTitle = if (tab == MainTab.Settings) settingsChrome.detailTitle else null
    val settingsDetailOpen = settingsDetailTitle != null
    val navItems = remember {
        MainTab.entries.map { GlassNavigationItem(icon = it.icon, label = it.label) }
    }

    LaunchedEffect(Unit) {
        controller.ensureLaunchSession()
        controller.maybeAutoSync()
        controller.maybeAutoCheckUpdate()
    }

    // The controller raises this when the saved JWC session died; open the login overlay without
    // waiting for a tap, so every launch re-authenticates by itself.
    val autoLoginRequest = controller.autoLoginRequest
    LaunchedEffect(autoLoginRequest) {
        if (autoLoginRequest) {
            loginAuto = true
            showLogin = true
            controller.consumeAutoLoginRequest()
        }
    }

    // Ask about teacher/classroom details only after a timetable sync actually succeeds.
    // The login overlay has its own completion dialog, so wait until that overlay is gone.
    val coursePromptPending = controller.courseDetailPromptRequest
    val coursePromptSeen = controller.state.courseDetailPromptSeen
    LaunchedEffect(coursePromptPending, renderedOverlay, dialog, coursePromptSeen) {
        if (!coursePromptPending) return@LaunchedEffect
        if (coursePromptSeen) {
            controller.consumeCourseDetailPromptRequest()
            return@LaunchedEffect
        }
        if (renderedOverlay == null && dialog == null) {
            controller.consumeCourseDetailPromptRequest()
            dialog = DialogSpec(
                title = "显示教师和教室？",
                summary = "在课表的课程块里显示任课教师和上课教室。默认关闭，之后可以随时在设置里开启或关闭。",
                confirmLabel = "开启",
                dismissLabel = "暂不",
                onConfirm = { controller.setShowCourseDetails(true) },
                onDismiss = { controller.dismissCourseDetailPrompt() },
            )
        }
    }

    // First visit to the exam page offers to place exams on the timetable.
    val examCount = controller.state.exams.size
    val examPromptSeen = controller.state.examSchedulePromptSeen
    LaunchedEffect(tab, examCount, examPromptSeen, dialog) {
        if (tab == MainTab.Exams && examCount > 0 && !examPromptSeen && dialog == null) {
            dialog = DialogSpec(
                title = "把考试加入课表？",
                summary = "开启后，考试会按日期和时间显示在课表的对应时段，方便和课程一起查看。默认关闭，之后可以在设置中随时修改。",
                confirmLabel = "加入课表",
                dismissLabel = "暂不",
                onConfirm = { controller.setShowExamsInSchedule(true) },
                onDismiss = { controller.dismissExamSchedulePrompt() },
            )
        }
    }

    val lifecycleOwner = LocalContext.current as? LifecycleOwner
    DisposableEffect(lifecycleOwner) {
        if (lifecycleOwner == null) {
            onDispose { }
        } else {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    controller.maybeAutoSync()
                    controller.maybeAutoCheckUpdate()
                    controller.resumePendingInstall()
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val covered = if (renderedOverlay != null) {
                        (1f - maxOf(1f - overlayEnter.value, backGesture.value, overlayExit.value))
                            .coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    val scale = 1f - 0.04f * covered
                    scaleX = scale
                    scaleY = scale
                    alpha = 1f - 0.10f * covered
                },
        ) {
            Scaffold(
                containerColor = colors.background,
                topBar = {
                    // One bar instance serves every tab, including the settings detail pages, so
                    // its content never reloads when another page slides in underneath it.
                    GlassTopAppBar(
                        title = settingsDetailTitle ?: "TodayCourse",
                        isContentScrolled = if (settingsDetailOpen) {
                            settingsChrome.detailScrolled
                        } else {
                            isScrolled
                        },
                        backdrop = backdrop,
                        expandable = false,
                        progressiveBlur = true,
                        bandOverhang = 28.dp,
                        navigationIcon = {
                            if (settingsDetailOpen) {
                                GlassIconButton(onClick = { settingsChrome.requestCloseDetail() }) {
                                    Icon(
                                        imageVector = MiuixIcons.Symbol.Back.toImageVector(),
                                        contentDescription = "返回设置",
                                        modifier = Modifier.size(22.dp),
                                        tint = colors.inkSoft,
                                    )
                                }
                            }
                        },
                    )
                },
                bottomBar = {
                    GlassNavigationBar(
                        items = navItems,
                        selectedIndex = safeTabIndex,
                        onSelect = { selected ->
                            if (selected != safeTabIndex) {
                                haptics.tick()
                                tabIndex = selected
                            }
                        },
                        backdrop = backdrop,
                        modifier = Modifier.padding(horizontal = 20.dp),
                        // Miuix hides the bar by shrinking, fading and blurring it in place and
                        // brings it back after a short delay, so the reserved height never
                        // changes and the timetable under it is not re-measured.
                        visible = !settingsDetailOpen,
                        selectedColor = colors.accent,
                        unselectedColor = colors.inkSoft,
                        indicatorColor = colors.accent.copy(alpha = 0.12f),
                        indicatorPressedColor = colors.accent.copy(alpha = 0.2f),
                    )
                },
            ) { padding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .layerBackdrop(backdrop)
                        .background(colors.background),
                ) {
                    // The timetable is the one page that is expensive to build: three weeks of
                    // grid, text measurement and native snapshots. It therefore stays composed
                    // for the whole session and is parked outside the visible area while another
                    // tab is showing, so coming back to it never has to rebuild it and the bar's
                    // transition is not held up by a long first frame. Schedule is the first
                    // tab, so it always enters from the left and leaves towards the left.
                    val scheduleShift = remember {
                        Animatable(if (tab == MainTab.Schedule) 0f else ScheduleExitShift)
                    }
                    val scheduleAlpha = remember {
                        Animatable(if (tab == MainTab.Schedule) 1f else 0f)
                    }
                    LaunchedEffect(tab) {
                        if (tab == MainTab.Schedule) {
                            if (scheduleShift.value != 0f) {
                                if (scheduleAlpha.value <= 0f) scheduleShift.snapTo(ScheduleEnterShift)
                                coroutineScope {
                                    launch { scheduleAlpha.animateTo(1f, tween(200, delayMillis = 30)) }
                                    scheduleShift.animateTo(
                                        targetValue = 0f,
                                        animationSpec = tween(AppMotion.TabEnterMs, easing = AppMotion.EaseOut),
                                    )
                                }
                            }
                        } else if (scheduleAlpha.value > 0f) {
                            coroutineScope {
                                launch { scheduleAlpha.animateTo(0f, tween(140)) }
                                scheduleShift.animateTo(
                                    targetValue = ScheduleExitShift,
                                    animationSpec = tween(AppMotion.TabExitMs, easing = AppMotion.EaseIn),
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val hidden = scheduleAlpha.value <= 0f
                                alpha = scheduleAlpha.value
                                // A hidden page is moved a full width past the window: alpha 0
                                // alone stops drawing but would still take touches that land on
                                // its bounds.
                                translationX = if (hidden) size.width * 2f else size.width * scheduleShift.value
                            },
                    ) {
                        tabStateHolder.SaveableStateProvider(MainTab.Schedule.name) {
                            ScheduleScreen(
                                controller = controller,
                                scaffoldPadding = padding,
                                onOpenLogin = { showLogin = true },
                            )
                        }
                    }
                    AnimatedContent(
                        targetState = tab,
                        transitionSpec = {
                            val forward = targetState.ordinal > initialState.ordinal
                            val enter = slideInHorizontally(
                                animationSpec = tween(AppMotion.TabEnterMs, easing = AppMotion.EaseOut),
                                initialOffsetX = { fullWidth -> if (forward) fullWidth / 6 else -fullWidth / 6 },
                            ) + fadeIn(animationSpec = tween(200, delayMillis = 30))
                            val exit = slideOutHorizontally(
                                animationSpec = tween(AppMotion.TabExitMs, easing = AppMotion.EaseIn),
                                targetOffsetX = { fullWidth -> if (forward) -fullWidth / 9 else fullWidth / 9 },
                            ) + fadeOut(animationSpec = tween(140))
                            enter togetherWith exit
                        },
                        modifier = Modifier.fillMaxSize(),
                        label = "tabContent",
                    ) { targetTab ->
                        // The schedule is rendered by the slot above; it only needs a
                        // placeholder here so the other pages keep their transition.
                        if (targetTab == MainTab.Schedule) {
                            Spacer(modifier = Modifier.fillMaxSize())
                        } else {
                            tabStateHolder.SaveableStateProvider(targetTab.name) {
                                when (targetTab) {
                                    // Rendered by the slot above.
                                    MainTab.Schedule -> Unit
                                    MainTab.Exams -> ExamsScreen(
                                        controller = controller,
                                        scaffoldPadding = padding,
                                        listState = examsListState,
                                        onOpenLogin = { showLogin = true },
                                    )
                                    MainTab.Grades -> GradesScreen(
                                        controller = controller,
                                        scaffoldPadding = padding,
                                        listState = gradesListState,
                                        onOpenLogin = { showLogin = true },
                                        onOpenChaoxingLogin = { showChaoxingLogin = true },
                                    )
                                    MainTab.Settings -> SettingsScreen(
                                        controller = controller,
                                        scaffoldPadding = padding,
                                        listState = settingsListState,
                                        onOpenLogin = { showLogin = true },
                                        showDialog = { dialog = it },
                                        chrome = settingsChrome,
                                        backGesturesEnabled = renderedOverlay == null,
                                    )
                                }
                            }
                        }
                    }
                }

                AppDialogHost(
                    dialog = dialog,
                    clear = { dialog = null },
                )
                UpdateDialogHost(
                    controller = controller,
                    suppressed = dialog != null,
                )
            }
        }

        val shownOverlay = renderedOverlay
        if (shownOverlay != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val progress = maxOf(
                            1f - overlayEnter.value,
                            backGesture.value,
                            overlayExit.value,
                        ).coerceIn(0f, 1f)
                        translationX = size.width * 0.30f * progress
                        val scale = 1f - 0.06f * progress
                        scaleX = scale
                        scaleY = scale
                        alpha = 1f - 0.28f * progress
                    }
                    .background(colors.background),
            ) {
                when (shownOverlay) {
                    RootOverlay.Login -> LoginScreen(
                        autoLogin = loginAuto,
                        savedSession = controller.savedJwcSession(),
                        onSessionRejected = { controller.forgetJwcSession() },
                        onClose = requestCloseOverlay,
                        onLoggedIn = { session ->
                            val saved = controller.saveJwcSession(session)
                            if (saved) {
                                loginAuto = false
                                requestCloseOverlay()
                                controller.startSavedSync()
                            }
                            saved
                        },
                    )
                    RootOverlay.ChaoxingLogin -> ChaoxingLoginScreen(
                        onClose = requestCloseOverlay,
                        onLoggedIn = { cookie ->
                            val saved = controller.saveChaoxingCookie(cookie)
                            if (saved) {
                                requestCloseOverlay()
                                controller.refreshChaoxingGrades()
                            }
                            saved
                        },
                    )
                }
            }
        }
    }
}
