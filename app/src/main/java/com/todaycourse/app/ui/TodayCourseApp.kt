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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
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

private sealed interface RootOverlay {
    data object Login : RootOverlay
}

@Composable
fun TodayCourseApp(controller: AppController) {
    TodayCourseTheme(themeMode = controller.state.themeMode) {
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
    var dialog by remember { mutableStateOf<DialogSpec?>(null) }
    var settingsDetailOpen by remember { mutableStateOf(false) }

    val activeOverlay: RootOverlay? = if (showLogin) RootOverlay.Login else null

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
    val navItems = remember {
        MainTab.entries.map { GlassNavigationItem(icon = it.icon, label = it.label) }
    }

    LaunchedEffect(Unit) {
        controller.maybeAutoSync()
        controller.maybeAutoCheckUpdate()
        if (!controller.state.courseDetailPromptSeen && dialog == null) {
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
                    // Keep the root bar laid out while a settings detail page covers it so the
                    // Scaffold's top inset stays constant; removing it shifts the settings list
                    // and makes the page jump when a detail page closes.
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = if (tab == MainTab.Settings && settingsDetailOpen) 0f else 1f
                            },
                    ) {
                        GlassTopAppBar(
                            title = "TodayCourse",
                            isContentScrolled = isScrolled,
                            backdrop = backdrop,
                            expandable = false,
                            progressiveBlur = true,
                            bandOverhang = 28.dp,
                        )
                    }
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
                        tabStateHolder.SaveableStateProvider(targetTab.name) {
                            when (targetTab) {
                                MainTab.Schedule -> ScheduleScreen(
                                    controller = controller,
                                    scaffoldPadding = padding,
                                    onOpenLogin = { showLogin = true },
                                )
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
                                )
                                MainTab.Settings -> SettingsScreen(
                                    controller = controller,
                                    scaffoldPadding = padding,
                                    listState = settingsListState,
                                    onOpenLogin = { showLogin = true },
                                    showDialog = { dialog = it },
                                    backGesturesEnabled = renderedOverlay == null,
                                    onDetailOpenChange = { settingsDetailOpen = it },
                                )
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
                        controller = controller,
                        onClose = requestCloseOverlay,
                    )
                }
            }
        }
    }
}