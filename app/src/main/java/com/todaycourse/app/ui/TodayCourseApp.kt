package com.todaycourse.app.ui

import android.app.Activity
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.todaycourse.app.data.AppController
import com.todaycourse.app.ui.theme.AppTheme
import com.todaycourse.app.ui.theme.TodayCourseTheme
import top.yukonga.miuix.kmp.basic.FloatingActionButton
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.BookCourseSchedule
import top.yukonga.miuix.kmp.icon.symbol.DigitalStatistics
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.icon.symbol.Tasks
import top.yukonga.miuix.kmp.symbol.toImageVector

data class EditorRequest(
    val courseId: String?,
    val prefillDay: Int? = null,
    val prefillPeriod: Int? = null,
)

private enum class MainTab(val label: String, val icon: ImageVector) {
    Schedule("课表", MiuixIcons.Symbol.BookCourseSchedule.toImageVector()),
    Exams("考试", MiuixIcons.Symbol.Tasks.toImageVector()),
    Grades("成绩", MiuixIcons.Symbol.DigitalStatistics.toImageVector()),
    Settings("设置", MiuixIcons.Symbol.Settings.toImageVector()),
}

@Composable
fun TodayCourseApp(controller: AppController) {
    TodayCourseTheme(themeMode = controller.state.themeMode) {
        val colors = AppTheme.colors
        val view = LocalView.current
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
        var editorRequest by remember { mutableStateOf<EditorRequest?>(null) }
        var showLogin by rememberSaveable { mutableStateOf(false) }
        var dialog by remember { mutableStateOf<DialogSpec?>(null) }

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

        val editor = editorRequest
        if (editor != null) {
            CourseEditorScreen(
                controller = controller,
                request = editor,
                onClose = { editorRequest = null },
            )
            return@TodayCourseTheme
        }
        if (showLogin) {
            LoginScreen(
                controller = controller,
                onClose = { showLogin = false },
            )
            return@TodayCourseTheme
        }

        val tab = MainTab.entries[tabIndex.coerceIn(0, MainTab.entries.lastIndex)]

        Scaffold(
            containerColor = colors.background,
            topBar = {
                SmallTopAppBar(
                    title = "TodayCourse",
                    color = colors.background,
                    titleColor = colors.ink,
                )
            },
            bottomBar = {
                NavigationBar(
                    color = colors.background,
                    showDivider = true,
                ) {
                    MainTab.entries.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = index == tabIndex,
                            onClick = { tabIndex = index },
                            icon = item.icon,
                            label = item.label,
                        )
                    }
                }
            },
            floatingActionButton = {
                if (tab == MainTab.Schedule) {
                    FloatingActionButton(
                        onClick = { editorRequest = EditorRequest(courseId = null) },
                        containerColor = colors.accent,
                    ) {
                        Icon(
                            imageVector = MiuixIcons.Symbol.Add.toImageVector(),
                            contentDescription = "添加课程",
                            tint = colors.onAccent,
                        )
                    }
                }
            },
        ) { padding ->
            when (tab) {
                MainTab.Schedule -> ScheduleScreen(
                    controller = controller,
                    scaffoldPadding = padding,
                    onAddCourse = { editorRequest = it },
                    onOpenLogin = { showLogin = true },
                )
                MainTab.Exams -> ExamsScreen(
                    controller = controller,
                    scaffoldPadding = padding,
                    onOpenLogin = { showLogin = true },
                )
                MainTab.Grades -> GradesScreen(
                    controller = controller,
                    scaffoldPadding = padding,
                    onOpenLogin = { showLogin = true },
                )
                MainTab.Settings -> SettingsScreen(
                    controller = controller,
                    scaffoldPadding = padding,
                    onOpenLogin = { showLogin = true },
                    showDialog = { dialog = it },
                )
            }

            AppDialogHost(
                dialog = dialog,
                clear = { dialog = null },
            )
        }
    }
}