package com.todaycourse.app.data

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

/**
 * 桌面应用图标切换。
 *
 * Android 不允许在运行时直接改应用图标，只能靠 AndroidManifest 里的 activity-alias：
 * 两个别名指向同一个 MainActivity，各自带一套图标，桌面上永远只启用其中一个。
 * - `.MainActivityDefault`：原来那枚蓝底白纸课表图标，清单里默认启用；
 * - `.MainActivityNewYear`：可选的「新岁」朱砂红底羊角章图标，清单里默认禁用。
 *
 * 别名按当前包名拼出来（`${context.packageName}.MainActivityDefault`），共存版换了包名也能用。
 */
object AppIconSwitcher {
    const val DefaultAlias = "MainActivityDefault"
    const val NewYearAlias = "MainActivityNewYear"

    /** 清单里的默认启用状态：默认图标别名启用、新岁别名禁用。 */
    private const val DefaultAliasManifestEnabled = true
    private const val NewYearAliasManifestEnabled = false

    /** 给定图标选项后，两个别名应处的状态：Pair(默认别名是否启用, 新岁别名是否启用)。 */
    fun targetStates(iconKey: String): Pair<Boolean, Boolean> =
        if (AppIconKeys.normalize(iconKey) == AppIconKeys.NewYear) {
            false to true
        } else {
            true to false
        }

    /**
     * 让桌面图标与 [iconKey] 保持一致。只在状态确实不同时才调用系统接口，
     * 避免每次启动都触发桌面刷新。先关掉旧别名、再打开新别名，桌面上不会短暂出现两个图标。
     */
    fun apply(context: Context, iconKey: String) {
        val pm = context.packageManager
        val (defaultEnabled, newYearEnabled) = targetStates(iconKey)
        if (AppIconKeys.normalize(iconKey) == AppIconKeys.NewYear) {
            setAliasEnabled(pm, context, DefaultAlias, defaultEnabled, DefaultAliasManifestEnabled)
            setAliasEnabled(pm, context, NewYearAlias, newYearEnabled, NewYearAliasManifestEnabled)
        } else {
            setAliasEnabled(pm, context, NewYearAlias, newYearEnabled, NewYearAliasManifestEnabled)
            setAliasEnabled(pm, context, DefaultAlias, defaultEnabled, DefaultAliasManifestEnabled)
        }
    }

    private fun setAliasEnabled(
        pm: PackageManager,
        context: Context,
        alias: String,
        enabled: Boolean,
        manifestEnabled: Boolean,
    ) {
        val component = ComponentName(context.packageName, "${context.packageName}.$alias")
        val current = runCatching { pm.getComponentEnabledSetting(component) }
            .getOrDefault(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
        val currentlyEnabled = when (current) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED -> false
            else -> manifestEnabled
        }
        if (currentlyEnabled == enabled) return
        val newState = if (enabled) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }
        runCatching { pm.setComponentEnabledSetting(component, newState, PackageManager.DONT_KILL_APP) }
    }
}