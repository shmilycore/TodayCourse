# 构建与验证记录

## 当前发布验证（1.0.4.0：液态玻璃底栏 + 新岁红主题正式版，已发布）

> 正式版本，已于 2026-12-31 发布到 GitHub 与 Gitee；汇总 `1.0.3.9.Beta-DPP-LiquidGlass` 至 `1.0.3.17.Beta` 的全部改动，并补入可选应用图标「新岁」。

- 验证日期：2026-12-28（打包与走查）；发布日期：2026-12-31
- 版本：TodayCourse `1.0.4.0`（版本代码 `10400`）
- 本地副本：`dist/TodayCourse-1.0.4.0.apk`（31,291,100 字节，SHA-256 `6fe221952c484b8648f16fb720cf7c6105c8d8db6020c00e3c234b0d1a1e3991`；与 `app-release.apk` 哈希一致）
- 签名：`apksigner verify` V2 通过，证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`（与 1.0.3.8 正式版一致，可覆盖安装）
- 自动化：`:app:testDebugUnitTest` 48 条全通过（含 10 套主题色板与对比度校验、应用图标默认值与别名状态校验）、`:app:lintDebug` 0 error、`:app:assembleRelease` 成功。
- 内容范围：见 `CHANGELOG.md` 的 `1.0.4.0` 小节，主要是液态玻璃悬浮底栏并入正式版、第 10 套主题「新岁红」与顶栏红羊小签 / 底栏方扣装饰、外观页可选应用图标「默认 / 新岁」、时间线“下午”位置、外观页分节标题对齐、成绩页文案、关于页去掉版本计数。
- 模拟器走查（Android 13，API 33，1080×2400，density 420）：默认 / Liquid Glass 两种底栏切换即时生效；玻璃底栏尺寸与默认底栏一致、选中胶囊离左右边缘各 8dp 且对称；十套主题切换、新岁红小签与底栏装饰正常，无上缘细线、返回无半截帧；外观页“悬浮底栏效果”“主题配色”左边缘与正文一致；关于页不再显示版本计数；成绩页教务说明为新文案。
- 应用图标走查（同一模拟器，覆盖安装后）：升级后启动器入口为 `MainActivityDefault`、应用抽屉显示原蓝色课表图标；外观页“应用图标”两张预览卡（默认 / 新岁）正常，点“新岁”后启动器入口变为 `MainActivityNewYear`、应用抽屉图标变为朱砂红底羊角章；从该图标冷启动成功（`topResumedActivity=.MainActivityNewYear`），强停重启后外观页仍选中“新岁”；切回“默认”后入口恢复 `MainActivityDefault`、图标恢复蓝色。
- 更新清单：`update.json` 已改为 `versionCode 10400` / `1.0.4.0`，`sha256`（`6fe22195…1e3991`）与 `size`（`31291100`）与本包一致，`publishedAt` 为 `2026-12-31`。
- 发布（2026-12-31 00:05 完成）：提交 `98eb6b5` 并打 `v1.0.4.0` 标签 → Gitee / GitHub 两条历史分别推送 → 双平台创建 Release 并上传 `dist/TodayCourse-1.0.4.0.apk`（GitHub `https://github.com/shmilycore/TodayCourse/releases/tag/v1.0.4.0`、Gitee `https://gitee.com/starrycore/today-course/releases/tag/v1.0.4.0`）；其后 `d91f9ba` 补 README 封面图（Gitee 对应 `b911ae3`）。`update.json` 的 `versionCode`、`sha256`、`size` 与本包一致，Gitee Raw 可读，两个 APK 地址对应 Release 附件。

## 历史构建验证（1.0.3.17.Beta：文案与排版小修）

> 本地开发版本，不推送、不发版。三处小修：成绩页教务文案改成“在上方同步学习通”、外观页“界面效果”改名为“悬浮底栏效果”并与卡片内其它标题左对齐、关于页删除“已更新 N 个版本”计数。

- 验证日期：2026-12-28
- 版本：TodayCourse `1.0.3.17.Beta`（版本代码 `10317`）
- 本地副本：`dist/TodayCourse-1.0.3.17.Beta.apk`（31,271,800 字节，SHA-256 `db5835e9d38178213535e73da2521b18d293db05abe0f82149718f9f4d60623a`；与 `app-release.apk` 哈希一致）
- 签名：`apksigner verify` V2 通过，证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`（与正式版一致，可覆盖安装）
- 自动化：`:app:testDebugUnitTest` 47 条全通过、`:app:lintDebug` 0 error、`:app:assembleRelease` 成功。
- 改动范围：
  - `ui/GradesScreen.kt`：教务成绩空状态说明改为“从教务同步本学期的成绩，也可以在上方同步学习通的线上课程成绩。所有成绩与统计都在本机计算，不会上传到任何服务器。”
  - `ui/SettingsScreen.kt`（外观页）：分节标题“界面效果”改为“悬浮底栏效果”，并补 `padding(start = 4.dp)`；“主题配色”同步补同样的起始内边距，两个标题与开关标题、说明文字左边缘一致。
  - `ui/SettingsScreen.kt`（关于页）与 `ui/ReleaseInfo.kt`：删除“该软件目前已更新 N 个版本（含 Beta 未推送）”整行及 `ReleasedVersionCount` 常量（文件一并删除，已无引用）。
  - 文档：`CHANGELOG.md`、`README.md`、本文件中的版本计数表述全部删除。
- 模拟器走查（Android 13 模拟器，API 33，1080×2400，density 420）：
  - 成绩页空状态说明显示新文案，学习通卡片位于其上方。
  - 外观页“悬浮底栏效果”“主题配色”与说明文字、开关标题左边缘对齐（旧版标题比正文左 4dp）。
  - 关于页只剩应用名、“版本 1.0.3.17.Beta · 支持 Android 11 至最新版本”、简介与作者信息，版本计数整行消失。
  - release 包安装后关于页显示“当前版本 1.0.3.17.Beta”。

## 历史构建验证（1.0.3.16.Beta：新岁红底栏打磨）

> 本地开发版本，不推送、不发版。在 1.0.3.15 的新岁红底栏基础上按反馈打磨三处：去掉上缘两段暖金细线、修掉方扣“半截”出现、把玻璃滑块离边的留白加大并保持左右对称；色板与七色课程块不变。

- 验证日期：2026-12-28
- 版本：TodayCourse `1.0.3.16.Beta`（版本代码 `10316`）
- 本地副本：`dist/TodayCourse-1.0.3.16.Beta.apk`（31,271,800 字节，SHA-256 `386f7407bc44715b601fe4c5d2f5e236c2218d28caad57fadf28df5d05c2b2d8`；与 `app-release.apk` 哈希一致）
- 说明：`1.0.3.15.Beta` 的安装包当时被同名覆盖，`dist` 里的 1.0.3.15 包已删除；功能差异见 CHANGELOG 的 1.0.3.15 / 1.0.3.16 小节。
- 签名：`apksigner verify` V2 通过，证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`（与正式版一致，可覆盖安装）
- 自动化：`:app:testDebugUnitTest` 47 条全通过、`:app:lintDebug` 0 error、`:app:assembleRelease` 成功。
- 改动范围：
  - `ui/theme/NewYearOrnaments.kt`（新文件，替代原 `NewYearBadge.kt`）：羊的几何数据取自方案甲素材 `logo-yang-vector.svg`（7 段线段、viewBox 144.38×179.18、描边 13.32、round cap），`drawYangGlyph` 等比居中绘制；`NewYearBadge` 用它替换灯笼，图标框 18×22dp、与 2027 间距 6dp；`rememberNewYearBarArt` 提供底栏装饰（15dp 红方扣圆角 3dp、中心距顶 2.5dp；11.2dp 金色羊；两侧 8×10dp 卷角 + 两道暖金节纹；上缘金线已删除），按可见性 160ms 淡入淡出。
  - `TodayCourseApp.kt`：`bottomBar` 计算 `newYearArt = scheduleTheme == new_year_2027 && !settingsDetailOpen`；默认 Miuix 底栏用 `Modifier.padding(horizontal = 20.dp).then(rememberNewYearBarArt(newYearArt))`（坐标正好是胶囊自身），玻璃底栏传 `decorateNewYear`。
  - `ui/glass/GlassChrome.kt`：`GlassBottomBar` 新增 `decorateNewYear` 参数；另起 `ornamentAlpha`，用 `revealed = reveal > 0.995` 做门控，`LaunchedEffect` 里 140ms 淡入 / 80ms 淡出——装饰不再跟着底栏升起动画一起露头。
  - `ui/glass/LiquidBottomTabs.kt`：玻璃面恢复铺满底栏全宽（与默认底栏等宽），图标行内部再让 4dp 内边距；静止滑块左右各内缩 4dp（离边缘合计 8dp、左右对称）；装饰支持 `ornamentAlpha` / `topOffset`，可见层与采样层各画一份。采样层里主题色 tint 必须挂在 `drawBackdrop` 同一节点上（`.drawBackdrop().graphicsLayer(tint)`），把玻璃面套进 tint 层会让 `tabsBackdrop` 录进整块实心主题色，滑块透镜随之糊成色块、盖住图标。
  - 主题描述文案改为“顶栏红羊小签与底栏中央红方扣”，外观页卡片预览同步显示红羊小签。
- 验证环境（Android 13 模拟器 `emulator-5554`，API 33，1080×2400，density 420）：
  - 浅色：小签「羊 2027 | 新岁」与设计稿小签特写一致；底栏只剩中央红方扣（骑在边框上）、金羊与两侧卷角，上缘已无细线；选中胶囊在左时不被遮挡。
  - 深色：小签切到 `#382022` 底 / `#FF8A80` 羊与年份 / `#F0C987` 新岁；方扣 `#C83232`，金羊仍为 `#F6DAA4`。
  - Liquid Glass 底栏：同一份装饰位置与默认底栏一致（深色玻璃底栏实测）。
  - release 包：设置页显示“版本 1.0.3.16.Beta”，外观页选中新岁红后卡片预览出现红羊小签、底栏装饰正常。
- 玻璃底栏融合：装饰画在玻璃外框层内部（压在玻璃表面之上、滑块之下），选中胶囊压住方扣两翼而不再盖在装饰之上；点击「成绩」抽帧可见大水滴跨过中央方扣时，方扣与卷角在镜片内被折射、带轻微色散，滑过即恢复；深色玻璃底栏同样成立。
- 滑块留白：胶囊左缘距底栏左缘 8dp、末槽胶囊右缘距底栏右缘 8dp（像素实测左右一致），胶囊宽 82.9dp，图标与文字位置未变；玻璃面宽度与默认底栏一致（973px vs 975px，差值在抗锯齿范围内）。
- 返回动画：`screenrecord` 抽帧（20fps）核对设置二级页 → 一级页，底栏先升起、方扣随后整体淡入，没有任何“只露上沿半截”的中间帧；冷启动同理。
- 未覆盖：真机未安装本轮包；卷角为 8×10dp 的微缩矢量，实际观感与屏幕像素密度相关，建议真机确认。
## 历史构建验证（1.0.3.14.Beta：新增第 10 套主题「新岁红」+ 顶栏「2027 新岁」小签）

> 本地开发版本，不推送、不发版。按《2027 新年主题设计方案》落地新岁红主题的浅/深色板、七色课程块与顶栏小签；默认主题仍是钴蓝。

- 验证日期：2026-12-27
- 版本：TodayCourse `1.0.3.14.Beta`（版本代码 `10314`）
- 本地副本：`dist/TodayCourse-1.0.3.14.Beta.apk`（31,271,800 字节，SHA-256 `959478fd7da6e30f26bebe3c7e6c0cab57a025f2674f4c8fedb5629fbbc672d7`；与 `app-release.apk` 哈希一致）
- 签名：`apksigner verify` V2 通过，证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`（与正式版一致，可覆盖安装）
- 自动化：`:app:testDebugUnitTest` 47 条全通过（新增 `ThemePaletteTest` 4 条）、`:app:lintDebug` 0 error（19 条既有 warning）、`:app:assembleRelease` 成功。
- 改动范围：
  - `ui/theme/Theme.kt`：`ScheduleThemes` 新增第 10 套 `new_year_2027`（浅/深 `SchedulePalette` + 7 组 `CourseColor`，色条独立取值用新的 `tripletPalette`）；新增 `LocalScheduleThemeId`，在 `TodayCourseTheme` 里随当前主题注入，供小签判断显隐。
  - `ui/theme/NewYearBadge.kt`：新增 `NewYearBadge`（Canvas 画 16×22dp 小灯笼 + 「2027」衬线粗体 + 竖线 + 「新岁」；高 32dp、圆角 10dp、左右内边距 8dp、1dp 描边；浅/深两套小签配色），`forceVisible` + `compact` 供外观页选项卡预览。
  - `data/AppStateStore.kt`：`ScheduleThemeCatalog.Ids` 加入 `new_year_2027`（白名单），`DefaultId` 仍为 `cobalt`。
  - 挂载点：`TodayCourseApp` 的 `GlassTopAppBar` actions（主四页与设置二级页共用）、`LoginScreen` 的 `SmallTopAppBar` actions、`ChaoxingLoginScreen` 标题行下方居中。
  - `SettingsScreen`：主题卡片对新岁红附小签预览；说明文案改为“十套自然配色（含新年主题「新岁红」）”。
  - 修复：`lightAppColors` 改为 `by lazy`，消除主题目录与顶层色板的循环初始化（原先单元测试第一次访问 `ScheduleThemes` 会抛 `ExceptionInInitializerError`）。
- 验证环境（Android 13 模拟器 `emulator-5554`，API 33，1080×2400，density 420）：
  - **浅色课表**（debug 包注入 8 门测试课、`scheduleTheme = new_year_2027`）：暖米纸底 + 纯白卡片，顶栏右侧「2027 新岁」小签与居中标题同排不挤；七色课程块（朱砂 / 桂金 / 松绿 / 黛蓝 / 紫棠 / 绛粉 / 青瓷青）互不混淆，课程文字清晰；今日列与底栏选中胶囊为柔红。
  - **深色课表**：暖墨底 `#171212`、卡片 `#211A1A`，课程块转为深底浅字，小签自动切到深色版（`#382022` 底、`#FF8A80` 年份、`#F0C987` 新岁）。
  - **外观页**：新岁红卡片排第一、朱砂描边 + 「当前」，7 色条下方带小签预览；切到钴蓝后底栏与卡片全部回到蓝色系。
  - **小签显隐**：切回钴蓝（release 包实测）顶栏只剩标题，无小签残影、无空白占位。
  - **登录页挂载**：教务登录页顶栏右侧显示小签；学习通登录页标题行下方居中显示小签，未挤压“取消 / 完成”。
  - 关于页实测“版本 1.0.3.14.Beta”。
- 未覆盖：真机未安装本轮包；系统大字体下小签内文字会随字体缩放，需真机确认观感（小签高度固定 32dp，超大字体时可能偏满）。
## 历史构建验证（1.0.3.13.Beta：玻璃底栏并入 Beta 线 + 课表“下午”分隔行下移）

> 本地开发版本，不推送、不发版。`1.0.3.10` 至 `1.0.3.12.Beta-DPP-LiquidGlass` 的液态玻璃底栏实验线并入常规 Beta 线，版本名不再带 `-DPP-LiquidGlass` 后缀；同时修正课表时间线“下午”分隔行的位置。

- 验证日期：2026-12-27
- 版本：TodayCourse `1.0.3.13.Beta`（版本代码 `10313`）
- 本地副本：`dist/TodayCourse-1.0.3.13.Beta.apk`（31,255,412 字节，SHA-256 `5c7908f8358e18b53fab0f9f2c50b24ea6e052b3bfe051b6004f52e2f7f744a5`；与 `app-release.apk` 哈希一致）
- 签名：`apksigner verify` V2 通过，证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`（与正式版一致，可覆盖安装）
- 自动化：`:app:testDebugUnitTest` 通过（新增 `afternoonSectionStartsAfter1215` 断言第 5 节 12:15 结束、第 6 节晚于 12:15 开始）、`:app:lintDebug` 0 错误、`:app:assembleRelease` 成功。
- 改动范围：
  - 版本口径：`versionName = 1.0.3.13.Beta`、`versionCode = 10313`。
  - 课表时间线：`TimetableSections.AfternoonStartPeriod` 由 `5` 改为 `6`（第 6 节 14:30 起算下午）。`periodTop()` 为每个分段额外加一份 `SectionGap` (10dp)，分段起点一变，10dp 分隔空隙也从“11:30 与 11:35 之间”移到“12:15 与 14:30 之间”；`SectionLabel("下午", …)` 定位在 `periodTop(6) - SectionGap`，因此“下午”正好贴在 12:15 行下方。`上午` 覆盖第 1–5 节，`晚间` 仍以第 10 节（19:30）起算、落在 17:40 之后；`gridHeight` 依旧按两处 `SectionGap` 计算，12 节仍一屏显示。
  - 玻璃底栏相关代码与 `1.0.3.12.Beta-DPP-LiquidGlass` 完全一致（外框尺寸、图标文字对齐、液滴动效、主题换色、Android 11 回退、Android 12 提示均未改），本轮只改版本号与时间线。
- 验证环境（Android 13 模拟器 `emulator-5554`，API 33，1080×2400，density 420）：
  - **时间线**：用 debug 包向 `files/todaycourse-state.json` 注入 3 门测试课（第 5 节、第 6–7 节、第 10–11 节）后截图，左栏自上而下为 `上午 → 08:20…11:35/12:15 → 下午 → 14:30/15:10…17:00/17:40 → 晚间 → 19:30…21:40`，“下午”紧贴 12:15 行下方（改前它出现在 11:35 上方），课程块与行线对位正常。
  - **版本**：release 包实装，设置页底部显示“TodayCourse 1.0.3.13.Beta · 所有数据只保存在这台设备上”，“关于”页显示“当前版本 1.0.3.13.Beta”。
  - **玻璃底栏**：注入课表后，Liquid Glass + 钴蓝 + 浅色下底栏正常显示，选中胶囊与图标文字跟随主题色；Android 11 回退与 Android 12 提示沿用 `1.0.3.12` 的实测结论。
- 未覆盖：本轮未在真机安装，时间线在系统大字体与窄屏下的观感需真机确认。
## 历史构建验证（1.0.3.12.Beta-DPP-LiquidGlass：图标文字对齐默认底栏 + 收回提速 + 跟随主题换色）

> 本地开发版本，不推送、不发版。同日按用户要求不改版本号、直接覆盖 `dist/TodayCourse-1.0.3.12.Beta-DPP-LiquidGlass.apk`（下方为最终覆盖版的实测记录）。

- 验证日期：2026-12-27
- 版本：TodayCourse `1.0.3.12.Beta-DPP-LiquidGlass`（版本代码 `10312`）
- 本地副本：`dist/TodayCourse-1.0.3.12.Beta-DPP-LiquidGlass.apk`（31,255,432 字节，SHA-256 `f0057c75004472f52b49d7ba86c0e785b4b26123643e47218f9aed58b653a270`；与 `app-release.apk` 哈希完全一致）
- 签名：`apksigner verify` v2 通过，证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`（与正式版一致，可覆盖安装）
- 自动化：`:app:testDebugUnitTest` 通过、`:app:lintDebug` 0 错误、`:app:assembleRelease` 成功（最终 dist 包即经 R8 混淆后的 release 包）。
- 改动范围（相对 `1.0.3.12` 初始版）：
  - 只动 `ui/glass/` 下玻璃底栏相关文件（`LiquidBottomTabs.kt`、`GlassChrome.kt`、`DampedDragAnimation.kt`、`InteractiveHighlight.kt`）；`effectMode` 持久化与外观页“默认 / Liquid Glass”开关保持原样，其他界面仍全部走 Miuix。
  - 底栏外框与默认 `GlassNavigationBar` 一致：左右各 `20dp`、高 `54dp`、50% 圆角、底部留白 `max(24dp, bottomInsets)`。
  - **图标与文字尺寸对齐默认底栏**：图标改用 Miuix `Icon(painter, …)`（内部 `Modifier.size(25.dp)` + `ContentScale.Fit`），修掉原先 `Modifier.paint()` 默认 `ContentScale.Inside` 不放大 24dp 矢量导致的约 4% 偏小；文字改用 Miuix `Text` + `MiuixTheme.textStyles.footnote2`，字号按 Miuix 规则 `11.dp.toSp()`（系统字体放大 ≥1.6 时切 `16.dp`）；`LiquidBottomTab` 的图标文字间距由 `2dp` 改为 `0dp`（对齐 `GlassNavigationBarDefaults.LabelSpacing`）。
  - 静止滑块：高 `46dp`（上下各约 `4dp` 留白）、宽为一个槽位；铺 `11%` 主题强调色底，隐藏采样层图标用 `colors.accent` tint。
  - 按住水滴缩小：按住目标改为 `70.dp` 高（`holdScaleY = 70.dp / indicatorHeight`）、`holdScaleX = 1.12`、`holdIconScale = 1.0`，松手才吸附切页并收回。
  - 点击大水滴：`animateBigDropletTo(value)` 照官方 `animateToValue` 流程——先 `press()` 把 `scaleX` 打到 `78/56`、`scaleY` 打到 `76.dp / indicatorHeight`、`iconScale` 打到 `1.12`，同时把位置用 `spring(1f, 1000f)` 送向目标；随后 `scheduleRelease(target)` 等到位置进 `2.5%` 阈值就收回（无额外停留）。三条曲线分别用官方 `spring(0.6f, 250f)` / `spring(0.7f, 250f)` / 同款 `250` 弹簧。
  - 无重影处理：图标缩放与滑块高度同弹簧驱动（图标不抢跑），纵向速度压缩限幅收窄到 `-5% ~ +6%` 且乘 `0.08`（实际最大约 `0.6%`），滑块透镜改为 `lens(10dp*p, 12dp*p, chromaticAberration = true)`，隐藏采样层移除 `InteractiveHighlight`。
- **动效 1:1 对齐官方示例 `DampedDragAnimation`**：按压进度 `pressProgressAnimationSpec = spring(1f, 1000f)`、横向缩放 `scaleXAnimationSpec = spring(0.6f, 250f)`、纵向缩放 `scaleYAnimationSpec = spring(0.7f, 250f)`、位置 `valueAnimationSpec = spring(1f, 1000f)`；`iconScaleAnimationSpec` 复用 `scaleYAnimationSpec`（官方跟按压进度 1000，改成同一条仅为保证 `iconScale-1` 与 `scaleY-1` 等比、防文字重影）。`release` 去掉自加的 `holdPeakMs` 停留，只等位置落进 `2.5%` 阈值就用同一组弹簧收回，与官方一致。
  - 主题换色：`GlassChrome.kt` 未选中色改 `colors.inkSoft`；`LiquidBottomTabs.kt` 的 `accentColor = colors.accent`、`containerColor = colors.card.copy(alpha = 0.4f)`，滑块 `onDrawSurface` 画 `accentColor`（`alpha = 0.11*(1-p)`）按压渐隐。
- 验证环境与结果（最终 dist release 包，Android 13 模拟器 `emulator-5554` / API 33，1080×2400，density 420；安装后等 dexopt 预热完成再测）：
  - **图标/文字尺寸逐像素对齐**：同一屏同机对照默认底栏与玻璃底栏的底栏裁片（`1080×262`，y 起点 `2090`），按墨迹（亮度 <150）取每列簇的上下边界——“考试”“成绩”图标均为 `y133-178`、高 `46px`，“考试”文字 `y197-222`、高 `26px`，“设置”图标 `y131-180`、高 `50px`；与默认底栏对应项完全相同（改前玻璃图标只有 `43-45px`，文字低 `3px`）。
  - 按住水滴缩小（钴蓝）：按住“成绩”“课表”均呈约 `70dp` 高水滴，仅略探出外框上下边缘、不越出左边界，图标和文字锐利无重影、无杂点。
  - 点击大水滴（钴蓝）：录屏全量导出帧验证“课表→设置”“设置→考试”“考试→课表”三次切换均出现 `76dp` 高大水滴（探出外框），抽取的全部大水滴帧图标文字清晰、0 重影，随后收回 `46dp` 静止胶囊。模拟器自身 GL 翻译层渲染慢（单帧 RenderThread 约 150–700ms），低帧率下中间飞行位置落帧稀疏，已确认非代码瞬移。
  - 主题换色：切到“樱粉雾”后，静止胶囊变浅粉铺底、`设置` 图标与文字变为玫粉；按住“成绩”的水滴内图标文字同样为玫粉色且无重影；切到深色模式后底栏外框变深色半透明玻璃、高光为浅边、选中项保持樱粉主题色、未选中项为浅灰。测试完毕已恢复“浅色 + 钴蓝 + Liquid Glass”，四个课表显示开关均保持默认关闭。
  - `默认 / Liquid Glass` 开关往返：切到 `默认` 显示原 Miuix 底栏，切回 `Liquid Glass` 恢复玻璃底栏（与默认底栏像素差 > 0），重启保持逻辑未改。
- 动效节奏（半分辨率录屏 + `setpts=N/TB` 全量导出帧 + `ffprobe` 时间戳）：抽帧序列为“胶囊 → 迅速鼓成水滴（1~2 帧内明显变大）→ 边鼓边飞 → 落位时仍是大水滴 → 约 3~4 帧缩回 46dp 静止胶囊”，随后帧间差异降到 0；与用户提供的官方示例录屏逐阶段对照（起跳 / 飞行 / 落位 / 回收 / 静止）形态一致，抽帧逐张核对图标文字只有一份、无重影。
- **Android 11（API 30）回归验证**：新增 `liquidSupported = liquid && isRenderEffectSupported()`（库自带能力判断，`Build.VERSION.SDK_INT >= 31`），不支持的机型上直接走 Miuix `GlassNavigationBar` 分支、并且 `LocalPageBackdrop` 不再提供采样层。在 `A11Medium_Phone`（API 30、1080×2400、density 420）实装验证：外观页切到 `Liquid Glass` 后底栏为正常的默认悬浮底栏（白色胶囊 + 蓝色选中胶囊），不再出现“外框缺失、图标文字压在设置卡片上”的现象；外观页说明额外显示“当前系统（Android 11 / 12）不支持实时模糊，玻璃底栏会自动改用默认底栏”。Android 13（API 33）复测玻璃底栏显示不受影响。
- **Android 12（API 31）回归验证**：在 `A12Medium_Phone`（API 31、1080×2400）实装：外观页切到 `Liquid Glass` 后底栏仍是玻璃材质（模糊正常、抽帧可见液滴鼓起/飞行/落位动效），库内 `lens()` 在 `!isRuntimeShaderSupported()`（API < 33）时直接 return，因此没有折射与色散、也不会报错；外观页说明显示“当前系统（Android 12）只有模糊、没有实时折射，玻璃底栏会缺少折射与色散，完整效果需要 Android 13 及以上”。
- 未覆盖：本轮真机未通过 adb 连接，收回手感与 70dp/76dp 尺寸差异需用户在真机上安装确认。

## 历史构建验证（1.0.3.11.Beta-DPP-LiquidGlass：底栏 1:1 复刻官方 LiquidBottomTabs）

> 本地开发版本，不推送、不发版。只重做悬浮底栏，其余界面与 `1.0.3.10` 完全一致。

- 验证日期：2026-12-27
- 版本：TodayCourse `1.0.3.11.Beta-DPP-LiquidGlass`（版本代码 `10311`）
- 本地副本：`dist/TodayCourse-1.0.3.11.Beta-DPP-LiquidGlass.apk`（31,239,044 字节，SHA-256 `b640d45f8eabbd57ed36aa4f58a0ef396ac599d4638ec73d9cc23534ee3d7e32`）
- 签名：`apksigner verify` v2 通过，证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`
- 自动化：`:app:testDebugUnitTest` 41 项 0 失败，`:app:lintDebug` 0 错误，`:app:assembleRelease` 成功（R8 混淆后的 release 包已实测折射与拖拽切页）。
- 改动范围：
  - `ui/glass/` 删除旧的自绘配方与按压类（`GlassTheme.kt`、`GlassModifier.kt`、`GlassPress.kt`），改为官方 `LiquidBottomTabs` 1:1 移植：
    - `LiquidBottomTabs.kt`：`LiquidBottomTabs` + `LiquidBottomTab`（三层结构、颜色、尺寸、配方、弹簧参数全部照官方；圆角用等价的 `RoundedCornerShape(percent = 50)`，避免额外引入未在编译类路径上的 `shapes` 依赖）。
    - `DampedDragAnimation.kt`、`InteractiveHighlight.kt`、`DragGestureInspector.kt`：官方工具类原样移植（`Clock.System` 时间戳等价换为 `System.currentTimeMillis()`，`awaitFrame()` 显式调用 `kotlinx.coroutines.android.awaitFrame()`）。
    - `GlassBackdrops.kt`：只保留 `LocalPageBackdrop`。
    - `GlassChrome.kt`：保留原有 `GlassTabItem` / `GlassBottomBar` 签名作为薄封装，因此 `TodayCourseApp.kt` 与其他业务/界面文件本版零改动；`data/` 层也未改动。
- 验证环境与结果：
  - **Android 13 模拟器 `A13Medium_Phone`（API 33，1080×2400，density 420）**：
    - 与官方演示 APK（`com.kyant.backdrop.catalog` 的 Bottom tabs 页）装在同一台模拟器上同机对比：底栏宽度（左右各 36dp）、高度（64dp）、选中胶囊（56dp、四周内边距 4dp）、静止 10% 灰底 + 蓝色图标文字、`#FAFAFA` 40% 玻璃表面与默认高光边均一致；拖拽中帧的凸透镜折射、色散边缘、放大蓝图标、外框轻微放大与弹性偏移表现一致。
    - 点击“考试”切页正常，250ms 抓帧可见胶囊弹簧鼓起与位移；按住“考试”胶囊拖到“成绩”，中途胶囊鼓起并折射，松手后吸附到“成绩”并切换页面，无重复震动回调导致的异常。
    - 应用内手动切到深色：底栏变 `#121212` 40% 深玻璃、选中块 10% 白，文字图标白色、选中蓝 `#0091FF`；进设置“外观”二级页底栏缩小淡出隐藏，返回后恢复，页面内容区无跳动。
    - release 包（R8 混淆）重复点按与拖拽切页均正常，logcat 无 `FATAL EXCEPTION` / `StackOverflow` / `UnsupportedOperationException`。
  - **Android 11 模拟器 `A11Medium_Phone`（API 30）**：用正式签名 release 包安装，半透明表面 + 亮边降级正常（无 RenderEffect 不崩）；点击切到考试、按住胶囊拖到成绩松手切页均正常，按压放大与弹簧回弹仍在。
  - **Android 12 模拟器 `A12Medium_Phone`（API 31）**：blur 生效、lens 自动跳过（符合库内 API 33 门控），点击与拖拽切页正常，无崩溃。
- 未覆盖：真机 Redmi `2510DRK44C` 未连接，未做真机触感与掉帧测量；模拟器没有教务会话，底栏压在真实课表课程块上的折射只验证了空课表与卡片页（采样的是同一整页内容层，链路与页面类型无关）。

## 历史构建验证（1.0.3.10.Beta-DPP-LiquidGlass：只保留悬浮底栏玻璃）

> 本地开发版本，不推送、不发版。把 `1.0.3.9` 的整套玻璃材质收回，只留悬浮底栏。

- 验证日期：2026-12-27
- 版本：TodayCourse `1.0.3.10.Beta-DPP-LiquidGlass`（版本代码 `10310`）
- 本地副本：`dist/TodayCourse-1.0.3.10.Beta-DPP-LiquidGlass.apk`（31,189,892 字节，SHA-256 `14c59f2c3d7093b17c93578177bb783e55d6fcffc3081b02c9eff5c79cbaf6ad`）
- 签名：`apksigner verify` v2 通过，证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`
- 自动化：`:app:testDebugUnitTest` 41 项 0 失败，`:app:lintDebug` 0 错误，`:app:assembleRelease` 成功。
- 改动：
  - `Components.kt`、`SettingsScreen.kt`、`ExamsScreen.kt`、`CourseDetailSheet.kt`、`AppStateStore.kt`、`AppController.kt` 全部回退到 `1.0.3.8` 基线，卡片、按钮、开关、芯片、分段器、半屏弹层、确认弹窗都回到 Miuix 实现；外观页不再有“界面效果”一栏，`effectMode` 字段一并撤销。
  - `ui/glass/` 只留底栏需要的四件：`GlassTheme.kt`（能力分档、表面色/高光/阴影）、`GlassModifier.kt`（效果链）、`GlassPress.kt`（按压缩放）、`GlassChrome.kt`（`GlassTabItem` + `GlassBottomBar`）。`GlassComponents.kt`、`AuroraBackdrop.kt` 删除，页面背景不再铺极光。
  - `TodayCourseApp.kt` 只改两处：根部提供 `LocalPageBackdrop` 并给内容层挂 `layerBackdrop`（供底栏采样），底栏从 Miuix `GlassNavigationBar` 换成 `GlassBottomBar`；顶栏仍是共用的 Miuix `GlassTopAppBar`。
- 验证环境：模拟器 `A13Medium_Phone`（1080×2400，Android 13 / API 33），可走完整 blur + lens 路径。
- 验证结果：
  - 全新安装：课表页、设置主页与各二级页的卡片、开关、芯片、按钮与 `1.0.3.8` 一致；唯一差异是底部悬浮底栏为 62dp 玻璃胶囊。
  - 切到深色：底栏玻璃变暗、无白描边，选中块为浅色玻璃；页面其余部分与基线深色一致。
  - 进设置二级页：底栏按弹簧动画缩小淡出并隐藏，返回后恢复，内容区没有被挤压或错位。
  - 切换四个 tab、反复进出二级页，logcat 无 `Fatal` / `UnsupportedOperationException` / `StackOverflow`。
- 未覆盖：真机 Redmi `2510DRK44C` 未连接，观感与手势只在模拟器上走查；API 30 / 31 的降级路径只做了编译与分支验证；模拟器没有教务会话，因此“底栏压在真实课表上”的折射效果只在空课表页确认了材质本身。

## 历史构建验证（1.0.3.9.Beta-DPP-LiquidGlass：整套液态玻璃，已被 1.0.3.10 收回）

> 本地开发版本，不推送、不发版。上一版 1.0.3.9 的玻璃实现被整体废弃，本次清空 `ui/glass/` 后按 `Kyant0/AndroidLiquidGlass`（`io.github.kyant0:backdrop:2.0.2`）重新设计与编码。

- 验证日期：2026-12-27
- 版本：TodayCourse `1.0.3.9.Beta-DPP-LiquidGlass`（版本代码 `10309`）
- 本地副本：`dist/TodayCourse-1.0.3.9.Beta-DPP-LiquidGlass.apk`（31,255,424 字节，SHA-256 `9fd7a88452e30a996618c2dba7019e6b5fd3adb34093fe671246d02edacd7a9b`）
- 签名：`apksigner verify` v2 通过，证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`
- 自动化：`:app:testDebugUnitTest` 41 项 0 失败，`:app:lintDebug` 0 错误，`:app:assembleRelease` 成功。
- 实现要点：
  - `ui/glass/GlassTheme.kt` 定义 `EffectMode`（`default` / `liquid`）、两轨采样的 `LocalPageBackdrop` / `LocalSurfaceBackdrop`、能力分档 `GlassQuality`（API 33+ Full / 32-31 Blur / ≤30 Surface）与按深浅色派生的 `GlassPalette`（浅色白 52%、深色黑 46%，深色亮边压到 0.10）。
  - `AuroraBackdrop.kt` 画主题底色 + 三团极光色；页面内控件采这份静态层，不采真实内容，避免 hwui 递归。
  - `GlassModifier.kt` 统一效果链 `vibrancy → colorControls → blur(8dp) → lens(24dp, 24dp)`，`shape` 非 `CornerBasedShape` 时跳过 `lens`；API < 31 退回半透明表面 + 0.8dp 亮边。
  - `GlassPress.kt` / `GlassComponents.kt` / `GlassChrome.kt` 提供按压态、按钮、芯片、分段器、开关、顶栏、悬浮底栏、对话框与半屏弹层。
  - `data/AppStateStore.kt` 新增 `effectMode` 字段与 `EffectModeKeys` 归一化，`AppController.setEffectMode()` 持久化；外观页新增“界面效果”一栏。
- 验证环境：模拟器 `A13Medium_Phone`（1080×2400，Android 13 / API 33），可走完整 blur + lens 路径。
- 验证结果：
  - 全新安装启动正常，默认效果与 `1.0.3.8` 一致：顶栏为 Miuix 顶栏（居中标题、无胶囊），卡片、开关、芯片、底栏均为原样式。
  - 切到 Liquid Glass 立刻生效：顶栏变 52dp 玻璃胶囊、底栏变 62dp 胶囊且选中块跟手滑动、设置页卡片与开关变玻璃、外观页芯片变玻璃；深色模式下没有白描边，选中芯片为浅色玻璃。
  - 关闭应用重进，`effectMode` 保持为 `liquid`；再切回“默认”立即恢复原样式，无残留玻璃。
  - 考试页、成绩页、设置各二级页切换与返回均无崩溃，logcat 无 `UnsupportedOperationException` / `StackOverflow`。
- 未覆盖 / 已知差异：
  - 更新弹窗仍是原来的 Miuix 弹窗，本轮没有玻璃化（多阶段状态机改动风险高，留到下一轮）。
  - 真机 Redmi `2510DRK44C` 本轮未连接，观感与手势只在模拟器上走查。
  - API 30 / 31 的降级路径只做了代码分支与编译验证，没有在对应模拟器上逐屏走查。
  - 模拟器上没有教务会话，登录后的课表、考试、成绩内容未在本版重新构造（同步链路与 `1.0.3.8` 完全相同）。

## 本地开发验证（1.0.3.7.Beta-DPP-LiquidGlass：玻璃材质迁到 1.0.3.6 之上）

> 本地开发版本，不推送、不发版；由 `1.0.3.5.Beta-DPP-LiquidGlass` 顺延版本号而来，代码基线从 `1.0.3.4` 提到 `1.0.3.6` 正式版。

- 验证日期：2026-12-26
- 版本：TodayCourse `1.0.3.7.Beta-DPP-LiquidGlass`（版本代码 `10307`）
- 本地副本：`dist/TodayCourse-1.0.3.7.Beta-DPP-LiquidGlass.apk`（31,189,888 字节，SHA-256 `dba3a95afd829f1b9b551e61ba46f2fc1fc83f66b968dd942d739ae102f7524b`）
- 签名：`apksigner verify` v2 通过，证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`
- 自动化：单测 41 项 0 失败，Lint 0 错误 18 警告（与基线一致）。
- 真机验证（Redmi `2510DRK44C`，Android 17 / API 37）：默认效果下启动正常；外观页“界面效果”切换即时生效，切到 Liquid Glass 后顶栏、卡片、选项卡、开关与主按钮均为玻璃态，深色下无白描边；关于页显示 `1.0.3.7.Beta-DPP-LiquidGlass`；教务账户页显示“已登录 · 教务账户”，点“登录并同步”能完成同步（课表 54 门、考试 3 场；成绩未发布）。
- 已由 `1.0.3.9.Beta-DPP-LiquidGlass` 接替，此处保留供追溯。

## 当前发布验证（1.0.3.8：正式版，修好教务登录页白屏）

> 正式版本，版本名 `1.0.3.8`、版本代码 `10308`；上一正式版本为 `1.0.3.6`，汇总 `1.0.3.8.Beta` 的全部改动，不含液态玻璃（`1.0.3.5` / `1.0.3.7.Beta-DPP-LiquidGlass`）的改动。

- 验证日期：2026-12-26
- 版本：TodayCourse `1.0.3.8`（版本代码 `10308`，与本版 Beta 合并计一次）
- 本地副本：`dist/TodayCourse-1.0.3.8.apk`（30,976,876 字节，SHA-256 `84b2700ed49e7a9b55173de01230d606fc775d893983f5df50461727bad6b6bd`）
- 签名：`apksigner verify` v2 通过，证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`
- 自动化：单测 41 项 0 失败，Lint 0 错误 18 警告（与基线一致；新增的 `WebViewClientOnReceivedSslError` 提示按有意放行加 `@SuppressLint` 并写明原因）。
- 改动：
  - `JwcClient.webLoginCandidates()` 不再做 TCP 端口探活，改为按解析到的地址选（校内 HTTP、校外 HTTPS），另一个作为备用；删掉 `pickWebLoginUrl()` / `isPortOpen()` / `PORT_PROBE_TIMEOUT_MS` 及其导入。原因：端口能连上不等于页面能打开，WAF 会收下连接再把请求吊死，探活反而会选出一个“能连不能看”的入口。
  - `LoginScreen` 新增 10 秒白屏看门狗（只在主文档一直没开始渲染时触发）、`onPageFinished` 后的真实 DOM 检查（`DETECT_LOGIN_FORM_JS`，找不到表单且正文过短即判定白屏）、出错时的“重试”按钮，以及 `onReceivedSslError` 对 `authserver.lzzy.net` / `zfjw.lzzy.net` 放行。
  - 首次使用（本机没有保存过会话）命中 `/iam/forbidden` 时不再弹“学校已停用上一次的登录状态”，直接回到干净表单；`重试` 只在表单没渲染出来时显示；“已经登录成功但页面停在这里”提示改为仅在真的检测到会话时出现。
- 验证环境：真机（Redmi `2510DRK44C`）本轮未连接，改用模拟器 `A17Medium_Phone_API_37.0`（1080×2400）验证；正式版仅改版本名，代码与 Beta 相同，未重复跑装机流程。
- 验证结果：
  - 全新安装后从“从教务同步”进入登录页，学校统一身份认证表单正常渲染（用户名、密码、“7 天内免登录”已勾选），状态栏提示为正常的“请在页面中登录…”，没有误报错误、没有多余的重试按钮，停留 15 秒也不再出现“已经登录成功”的误导提示。
  - 用全局代理指向死端口模拟断网后重进登录页：10 秒看门狗换入口仍失败，界面给出“登录页没有显示出来，可能是学校入口临时不可用，点下面的“重试”再试一次。”并显示“重试”；清掉代理后点“重试”，表单立刻正常加载、错误提示与重试按钮同时消失。
  - 关于页显示 `1.0.3.8.Beta`，点“检查”返回“已是最新版本”。
- 未覆盖：没有在反馈者那台设备上复现原始白屏（无法拿到对方机型与网络），因此“白屏”的具体成因是按最可能的几类（入口选错 / 请求吊死 / 证书链不一致 / 页面空白）分别兜底，而不是逐一确认；真机（Redmi）未参与本轮验证，等设备接上后建议再补一次。

## 发布验证（1.0.3.6：正式版，修好教务登录入口选错导致的超时）

- 验证日期：2026-12-26
- 版本：TodayCourse `1.0.3.6`（版本代码 `10306`；上一正式版本为 `1.0.3.4`，汇总 `1.0.3.6.Beta` 的全部改动）
- 本地副本：`dist/TodayCourse-1.0.3.6.apk`（30,976,876 字节，SHA-256 `3fe6255ce52723180712ea0bd477790b93c26f79cc611a78f97b705cea25d54d`）
- 签名：`apksigner verify` v2 通过，证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`
- 自动化：单测 41 项 0 失败，Lint 0 错误 18 警告。
- 真机验证（Redmi `2510DRK44C`，Android 17 / API 37）：安装后课表正常显示，设置页与关于页显示 `1.0.3.6`；从“设置 → 教务账户 → 登录并同步”进入登录页，学校统一身份认证页面正常加载（当前网段解析到校内地址、80 端口可连，探活选中 HTTP 入口）。界面与 `1.0.3.4` 正式版一致，没有玻璃材质改动。
- 未覆盖：本版没有改动登录提交、会话保持与同步逻辑；自动换线只在代码层面保证“换一次即止”，未在真机上构造出第一个入口超时的场景复现。
## 本地开发验证（1.0.3.6.Beta：教务登录入口探活与自动换线）

> 该 Beta 未推送、未发版；基于 `1.0.3.4` 正式版单独改教务登录，不含 `1.0.3.5.Beta-DPP-LiquidGlass` 的玻璃材质改动。

- 验证日期：2026-12-26
- 版本：TodayCourse `1.0.3.6.Beta`（版本代码 `10306`）
- 本地副本：`dist/TodayCourse-1.0.3.6.Beta.apk`（30,976,884 字节，SHA-256 `fe214e7e678898fb1ee66f9782e58330e27d44c36a2da0c4e2bf7a5c79646317`，`apksigner verify` v2 通过）
- 改动：`JwcClient` 新增 `webLoginCandidates()` / `pickWebLoginUrl()` / `isPortOpen()`，按 443、80 的 TCP 探活结果决定先用 HTTPS 公网入口还是 HTTP 校内入口，另一个作为备用；`LoginScreen` 在主文档 `onReceivedError` 时自动换备用入口重试一次（只换一次，两个都不通才显示原来的错误提示）。
- 真机验证（Redmi `2510DRK44C`，Android 17 / API 37）：安装后课表恢复显示，设置页显示版本 `1.0.3.6.Beta`；进入“设置 → 教务账户 → 登录并同步”，登录页正常加载出学校统一身份认证页面（本网段解析到校内地址、80 端口可连，探活选中 HTTP 入口）。界面与 `1.0.3.4` 正式版一致，没有玻璃材质改动。
## 当前发布验证（1.0.3.4：正式版，修好“访问受限”死页）

- 验证日期：2026-12-26
- 版本：TodayCourse `1.0.3.4`（版本代码 `10304`；上一正式版本为 `1.0.3.3`，汇总 `1.0.3.4.Beta` 的全部改动）
- 本地副本：`dist/TodayCourse-1.0.3.4.apk`（30,976,876 字节，SHA-256 `e77c73bf5cc4cf7cf84ad50baec4a7288d7458863cf51ece6aec87f13ba5210c`）
- 签名：`apksigner verify` v2 通过，证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`
- 本轮内容：修好学校统一身份认证停用登录后卡在 `/iam/forbidden?reason=SessionInactivated` 的问题。详见下方 `1.0.3.4.Beta` 一节。
- 自动化：单测 41 项 0 失败，Lint 0 错误 18 警告。
- 模拟器：Android 17 上安装正式包，确认关于页显示 `1.0.3.4`。

## 本地开发验证（1.0.3.4.Beta：学校停用登录后卡在“访问受限”）

> 该 Beta 未推送、未发版。

- 验证日期：2026-12-26
- 版本：TodayCourse `1.0.3.4.Beta`（版本代码 `10304`）
- 本地副本：`dist/TodayCourse-1.0.3.4.Beta.apk`（30,976,884 字节，SHA-256 `717f7af61303ab5c25bb3ef6dfeac9e886f82334d23a9f3812b968e1f6f1cbae`）
- 现场现象（真机 Redmi 2510DRK44C，5G）：自动登录浮层显示“已检测到教务登录状态，正在保存会话并同步…”，WebView 里却是学校的“访问受限 / 未授权的访问 / 登录已超时”，一直停在那儿，也没有重新登录的入口。
- 定位过程：在 `onPageFinished` 打印实际 URL，得到 `http://authserver.lzzy.net/iam/forbidden?reason=SessionInactivated`——学校统一身份认证把这次会话停用了（同一账号在别处登录会被踢下线），而应用把这个页面当普通网页、又拿 Cookie 名称判断“已登录”，于是死循环。
- 改动：`JwcClient` 新增 `looksLoginExpired()`（识别 访问受限 / 未授权的访问 / 登录已超时 / 请重新登录 与 CAS 域跳转），`checkSession()` 与 `renewSession()` 都据此判定；`renewSession()` 只带统一身份认证票据、不再带作废的教务会话；`LoginScreen` 识别 `/iam/forbidden` 后清掉两侧 Cookie 回到账号密码表单并提示“学校已停用上一次的登录状态”，打开登录页时也只回填统一身份认证票据并清掉残留的教务会话。
- 真机验证：手动“登录并同步”→ 弹出账号密码表单（“7 天内免登录”自动勾上）→ 输入真实学号密码 → 同步 54 门课、3 场考试（成绩未发布）；随后冷启动直接进课表，设置页显示“已登录 · 教务账户 · 上次同步 12月26日 12:48”。
- 自动化：单测 41 项 0 失败，Lint 0 错误 18 警告。

## 当前发布验证（1.0.3.3：正式版，一次登录长期免密）

- 验证日期：2026-12-25
- 版本：TodayCourse `1.0.3.3`（版本代码 `10303`；上一正式版本为 `1.0.3.2`，汇总 `1.0.3.3.Beta` 的全部改动）
- 本地副本：`dist/TodayCourse-1.0.3.3.apk`（30,960,492 字节，SHA-256 `fe7c4b287342d5d9fca2ef92744cd52c6d2d802894ec5e2a5e77f10fcccd38d8`）
- 签名：`apksigner verify` v2 通过，证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`
- 本轮内容：修好“登录几小时就掉线、每次都要重新输密码”。详见下方 `1.0.3.3.Beta` 一节的根因与改法。
- 自动化：单测 41 项 0 失败，Lint 0 错误 18 警告。
- 模拟器：Android 17 上以 release 包覆盖安装，确认关于页显示 `1.0.3.3`；正式包不会注册调试广播。

## 本地开发验证（1.0.3.3.Beta：登录几小时就失效 → 一次登录长期免密）

> 该 Beta 未推送、未发版。

- 验证日期：2026-12-25
- 版本：TodayCourse `1.0.3.3.Beta`（版本代码 `10303`）
- 本地副本：`dist/TodayCourse-1.0.3.3.Beta.apk`（30,960,496 字节，SHA-256 `f1175a904b5742501b77b87dd03b7d0bca090f0289e585116d09595fc8cacc71`）
- 签名：`apksigner verify` v2 通过，证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`（与 1.0.3.2 同一把）
- 根因：①统一身份认证页的“7 天内免登录”从未被真正勾上——旧脚本只改 `checked` 属性，学校页面是自绘勾选框，框架不认这次修改，提交时没有 `rememberMe`，学校只发一张几小时就作废的临时票据；②教务会话过期时 `secureStore.clearJwcSession()` 把统一身份认证票据一起清空，免密凭据随之丢失；③登录页打开前没有把保存的 Cookie 写回 WebView，应用进程被回收后 WebView 的会话 Cookie 就没了。
- 改动：`LoginScreen` 注入脚本改为真实点击（按 name/id 匹配，找不到就取页面上唯一的勾选框，并挂 `MutationObserver` 等晚渲染）；`JwcSession` 新增 `hasAuthCookie()`、`withoutJwcSession()`，`decode()` 允许只含认证票据的会话；`SecureStore.saveJwcSession()` 支持只保存认证票据；`JwcClient.renewSession()` 用认证票据访问教务 SSO 入口静默换新会话（`execute()` 新增 `allowAuthRedirect`）；`AppController.ensureLaunchSession()` 与 `syncWithSession()` 过期时先续期、失败才保留票据并弹登录页；登录页打开前 `restoreSessionCookies()` 把票据写回 WebView。
- 模拟器实测（Android 17，真实学号 `20266030210`）：
  - 登录页打开后“7 天内免登录”自动变为已勾选；登录成功同步 54 门课、3 场考试（成绩未发布）。
  - 保存的 Cookie 名称：认证侧 `_upstream_id`、`_shmat`、`_vesi`、`_shmas`、`_vac_session`、`_remember_me`、`CASTGC`、`_cas_upstream`；教务侧 `route`、`JSESSIONID`、`_path`（`HttpOnly` 的 `CASTGC` 也能被读到，说明免密续期有票可用）。
  - 到期演练：`force-stop` 后删除 `app_webview/Default/Cookies`（等价于进程被回收、WebView 会话 Cookie 全丢），再通过调试入口剥掉教务会话、只留认证票据；应用自行打开登录页并静默完成续期与同步，全程未输入密码，随后冷启动直接进课表。
- 自动化：单测 41 项 0 失败（新增“教务会话过期后只留认证票据仍可读回”用例），Lint 0 错误 18 警告。
- 说明：`debugExpireJwcSession()` / `debugCookieNames()` 与对应的广播接收器仅在 `BuildConfig.DEBUG` 下注册，正式包不生效。

## 本地开发验证（1.0.3.2.Beta：切换学期周次对齐 → 周次改读教务）

> 该 Beta 未推送、未发版，改动已全部并入 `1.0.3.2` 正式版，此处仅作追溯。

- 验证日期：2026-12-24 至 2026-12-25
- 版本：TodayCourse `1.0.3.2.Beta`（版本代码 `10302`）
- 本地副本：`dist/TodayCourse-1.0.3.2.Beta.apk`（切换学期周次对齐版，30,944,116 字节，SHA-256 `c43f78c56805d20a35b01c83e219a6aa60ebe603e44b8a32a2df098fa339675c`）；随后同版本号又构建过一份“周次改读教务”的包在同一台模拟器验证，最终以正式版 `1.0.3.2` 重新构建发布。
- 阶段一（切换学期周次对齐）：`setTerm()` 切换学期时同步重置第 1 周日期，`resetTermStart()` 按当前所选学期计算，设置页新增“今天是第 X 周”；Android 17 模拟器走查秋季 8月31日、春季 3月1日、切回秋季恢复。
- 阶段二（周次改读教务）：同步时解析教务“按周次课表”页的周次日期表，第 1 周起始日取教务值（2026 秋季 `2026-09-03` 至 `2026-09-06`）；真实学号 `20266030210` 同步 54 门课、3 场考试后，设置页显示“第 1 周起始 9月3日 周四 / 今天是第 17 周 / 教务课表：第 1 周 9月3日 – 9月6日 · 当前第 17 周”，切春季回落到本地推算的 3 月 1 日。
- 同期验证：`checkSession()` 改走 `/xtgl/index_initMenu.html?jsdm=xs` 后会话探测恢复正常；单测 36 项（阶段一）与 40 项（阶段二）均 0 失败，Lint 0 错误 18 警告。

## 当前发布验证（1.0.3.2：正式版，周次直接读教务周次表）

- 验证日期：2026-12-25
- 版本：TodayCourse `1.0.3.2`（版本代码 `10302`；上一正式版本为 `1.0.3.1`）
- 本地副本：`dist/TodayCourse-1.0.3.2.apk`
- 文件大小：30,960,492 字节
- SHA-256：`2ebb1bb32f086c7aa2f66ee8a28d697f762c77f6c1259ea1088ac0b16a78d34d`
- 本轮内容：①周次改为直接读教务——`JwcClient` 抓取“学生课表查询（按周次）”页时，除了原有的 `dqzc`/`xnm`/`xqm`，还解析周次下拉里的 `N(起至止)` 列表（`parseJwcWeekTable`），第 1 周的起始日即学期起点，不再用“今天 −（第 N 周 − 1）×7”反推，也不再回落到本地的 9 月 1 日 / 3 月 1 日推算；若表内“今天落在第几周”与页面 `dqzc` 不一致，则丢弃这次校准。②`JwcTermClock` 增加 `weeks` 与 `currentWeek`，`AppState` 新增 `jwcFirstWeekEnd`，`AppController.mergePayload` 写入教务给的第 1 周起始日与第 1 周结束日。③设置页“学期与周次”把“第 1 周周一”改为“第 1 周起始”，来源文案改为“教务课表：第 1 周 9月3日 – 9月6日 · 当前第 17 周”；`weekNumberFor` 在学期开始前返回 0（显示“今天在第 1 周之前”）。④修复 `JwcClient.checkSession()` 请求 `/jwglxt/xtgl/index_initMenu.html` 恒 404 的路径错误，改为 `/xtgl/index_initMenu.html?jsdm=xs`，启动自动登录判定恢复可用。⑤版本号提升为 `1.0.3.2` / `10302`。

验证结果：

| 检查 | 结果 |
| --- | --- |
| `:app:testDebugUnitTest` | 40 项通过，0 失败、0 错误（新增 `JwcWeekTableTest` 4 项：周次表解析、忽略学年选项与非法区间、空页面、`JwcTermClock` 首周起止；`UpdateLogicTest` 断言改为 `v1.0.3.2 → 10302`） |
| `:app:lintDebug` | 0 个错误、18 个警告（`UseKtx` 12、`ApplySharedPref` 4、`NewerVersionAvailable` 2），与 1.0.3.1 持平，未新增问题 |
| `:app:assembleRelease` | 成功；release APK 30,960,492 字节，SHA-256 `2ebb1bb32f086c7aa2f66ee8a28d697f762c77f6c1259ea1088ac0b16a78d34d`，`apksigner verify` 通过（v2），证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407` |
| 教务数据源核对 | 教务“按周次课表”页周次下拉确认为 `1(2026-09-03至2026-09-06)` … `17(2026-12-21至2026-12-27)` … `26(2027-02-22至2027-02-28)`，隐藏字段 `xnm=2026`、`xqm=3`、`dqzc=17`，即第 1 周从 9 月 3 日（周四）开始、开学周只有 4 天 |
| 同步与设置页走查（Android 17 模拟器，真实学号 `20266030210`） | 同步 54 门课、3 场考试后，设置页显示“第 1 周起始 9月3日 周四 / 今天是第 17 周 / 教务课表：第 1 周 9月3日 – 9月6日 · 当前第 17 周” |
| 学期切换走查 | 切“春季学期”显示“3月1日 周一 / 今天在第 1 周之前 / 第 1 周为本地推算…”（教务只提供当前学期周次表）；切回秋季恢复“9月3日 周四 / 第 17 周 / 教务课表…” |
| 课表网格不受影响 | 第 1 周起始为周四时，课表仍按周一网格对齐：第 17 周（12月21日–12月27日）显示周日 14:30 军事理论、周六 19:30 企业组网安全，以及 12/21、12/22、12/24 三场考试块 |
| 关于页走查 | 设置页与页脚显示 `1.0.3.2`，关于页显示 `1.0.3.2` |
| 发布状态 | 已推送 GitHub 与 Gitee 并创建 `v1.0.3.2` Release，`update.json` 更新为 `10302` / `1.0.3.2` |

## 历史发布验证（1.0.3.1：正式版，修复教务登录卡死与启动自动续登录）

- 验证日期：2026-12-24
- 版本：TodayCourse `1.0.3.1`（版本代码 `10301`；上一正式版本为 `1.0.3.0`）
- 本地副本：`dist/TodayCourse-1.0.3.1.apk`（发布前另有一份同代码的测试包 `dist/TodayCourse-1.0.3.1.Beta.apk`，30,944,116 字节，版本名 `1.0.3.1.Beta` / 版本代码 `10301`，未单独推送）
- 文件大小：30,944,108 字节
- SHA-256：`a7ed034d9a84869cbcbdf04db59ac12b99b988f8dac343603ea1129dbde5c031`
- 本轮内容：①修复教务登录成功后仍卡在登录页——正方教务的会话 Cookie 多挂在 `/jwglxt`、`/jsxsd` 等子路径，原先只读根路径导致会话读取不到、`hasJwcSession()` 恒为 false；现改为遍历认证与教务各分支路径（http/https 各问一遍再合并）采集 Cookie，并兼容 `jwSessionId`、`JWT`、`SESSION` 等非 `JSESSIONID` 命名，登录页新增 600 ms 会话轮询、`doUpdateVisitedHistory` 跳转监听与 12 秒后的“已经登录成功？点这里继续”兜底入口，登录时自动勾选统一身份认证的“记住我”。②新增启动自动续登录：`ensureLaunchSession()` 在冷启动时用已存会话请求 `index_initMenu`，会话有效则静默继续、失效则清会话并自动打开统一身份认证页；同步过程中发现会话过期同样自动进入重新登录；设置页“教务账户”新增“启动时自动登录”开关（默认开启，存于 `AppState.autoLoginEnabled`）。③版本号提升为 `1.0.3.1` / `10301`。

验证结果：

| 检查 | 结果 |
| --- | --- |
| `:app:testDebugUnitTest` | 36 项通过：`FormattingTest` 12、`AppStateLogicTest` 9、`UpdateLogicTest` 6、`JwcSessionTest` 4、`JwcLoginUrlTest` 3、`AutoSyncPolicyTest` 2；0 失败、0 错误（`JwcSessionTest` 新增 `acceptsAlternateJwcSessionCookieNames`，`UpdateLogicTest` 新增 `1.0.3.1 → 10301` 映射断言） |
| `:app:lintDebug` | 0 个错误、18 个警告（`UseKtx` 12、`ApplySharedPref` 4、`NewerVersionAvailable` 2）；较上一版多出的 1 条为 `LoginScreen` 中 `Uri.parse` 的 KTX 建议，属为容忍畸形 URL 而保留 `runCatching` 的既有写法 |
| `:app:assembleRelease` | 成功；release APK 30,944,108 字节，SHA-256 `a7ed034d9a84869cbcbdf04db59ac12b99b988f8dac343603ea1129dbde5c031` |
| APK 签名与版本 | `apksigner verify` 通过（APK Signature Scheme v2），证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`；`zipalign -c -v 4` 通过；`aapt2 dump badging` 确认 `versionCode=10301`、`versionName=1.0.3.1` |
| 真实学号登录验证（Android 17，1080×2400，Release 包） | 在应用内 WebView 输入真实学号与密码提交后，应用约 1 秒内自行识别到教务会话、关闭登录页并开始同步，未停在“正在打开学校统一身份认证…”的已登录页面；结果为课表 54 门、考试 3 场，登录状态显示“已登录 · 学号” |
| 启动自动登录验证 | 同步完成后 `am force-stop` 强杀再冷启动，应用保持“已登录”状态，没有弹出登录页、也不需要手动点“登录并同步”；`logcat` 无 `FATAL` |
| 版本与入口走查 | 安装 `dist/TodayCourse-1.0.3.1.apk` 后设置页“关于”项、页脚与关于页均显示 `1.0.3.1`；教务账户页“启动时自动登录”开关默认开启 |
| 关于页走查 | 描述下方显示关于页显示 `1.0.3.1` |
| 外观页回归 | 开关顺序仍为“在课表中显示教师和教室 → 在课表中显示考试 → 在课程块左侧显示色条 → 在课程块周围显示描边”，钴蓝为当前主题 |
| 双平台发布与在线清单 | Gitee Release `v1.0.3.1`（id `1508863`）与 GitHub Release `v1.0.3.1` 均已发布并上传 `TodayCourse-1.0.3.1.apk`（30,944,108 字节）；两侧 `main` 分支 `update.json` 均为 `versionCode=10301`、`versionName=1.0.3.1`、`size=30944108`、`sha256=a7ed034d9a84869cbcbdf04db59ac12b99b988f8dac343603ea1129dbde5c031`，Gitee Raw、GitHub Raw 与 jsDelivr 三处读取一致；两个下载链接均返回 200 且长度与本地包一致，GitHub Release 附件 digest 为 `sha256:a7ed034d9a84869cbcbdf04db59ac12b99b988f8dac343603ea1129dbde5c031` |

> 未验证项：会话真正过期后自动弹出统一身份认证页这条分支需要等学校侧会话超时才可复现，本轮只做了代码审查与单测覆盖（`checkSession == EXPIRED` → 清会话 → `autoLoginRequest`），未在真实超时场景观察；测试过程中另发现两处既有行为（学期第 1 周仍为默认日期、示例课程按手动课程保留），未纳入本版改动。本轮未改动 Rust 核心。

## 历史发布验证（1.0.3.0：正式版，九套全局主题与默认钴蓝主题）

- 验证日期：2026-12-23
- 版本：TodayCourse `1.0.3.0`（版本代码 `10300`；上一正式版本为 `1.0.2.4` / `10204`）
- 本地副本：`dist/TodayCourse-1.0.3.0.apk`
- 文件大小：30,927,724 字节
- SHA-256：`e4fd794b7c28a5eb207bf30a863daeb5d0020e746680e9c19fe425b47ae9639b`
- 本轮内容：汇总 `1.0.2.5.Beta` 至 `1.0.2.10.Beta` 的全部改动，包括九套全局主题、默认“钴蓝（Cobalt Blue）”与低饱和课程块配色、外观设置色条/描边/考试开关与顺序调整、更新弹窗动画与更新日志排版、退出学习通迁移、课表“晚间”分组与主题作用范围修复。版本号提升为 `1.0.3.0` / `10300`。

验证结果：

| 检查 | 结果 |
| --- | --- |
| `:app:testDebugUnitTest` | 35 项通过：`FormattingTest` 12、`AppStateLogicTest` 9、`UpdateLogicTest` 6、`JwcSessionTest` 3、`JwcLoginUrlTest` 3、`AutoSyncPolicyTest` 2；0 失败、0 错误（`UpdateLogicTest` 新增 `v1.0.3.0 → 10300` 映射断言） |
| `:app:lintDebug` | 0 个错误、17 个警告（沿用既有 `UseKtx` 11、`ApplySharedPref` 4、`NewerVersionAvailable` 2） |
| `:app:assembleRelease` | 成功；release APK 30,927,724 字节，SHA-256 `e4fd794b7c28a5eb207bf30a863daeb5d0020e746680e9c19fe425b47ae9639b` |
| APK 签名与版本 | `apksigner verify` 通过（APK Signature Scheme v2），证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`；`zipalign -c -P 16 -v 4` 通过；`aapt2 dump badging` 确认 `versionCode=10300`、`versionName=1.0.3.0` |
| 正式版启动走查（Android 17，1080×2400，Release 包） | 安装 `dist/TodayCourse-1.0.3.0.apk` 后保留钴蓝浅色状态；课表正常渲染钴蓝低饱和课程块，设置摘要显示“钴蓝主题 · 浅色 · 显示教师和教室”，设置页“关于”项与页脚显示 `1.0.3.0`；外观页开关顺序为“教师和教室 → 考试 → 色条 → 描边”，下方九套主题列表正常 |
| 主题与迁移复核（开发阶段 Release 包） | `1.0.2.8.Beta` 数据（默认晴空）升级至 `1.0.2.9.Beta` 后一次性迁移为钴蓝，手动选回晴空冷启动仍保持晴空；钴蓝浅/深色课程块与九套主题外观页已在该阶段逐页截图走查 |
| 双平台发布与在线清单 | Gitee Release `v1.0.3.0`（id `1500415`）与 GitHub Release `v1.0.3.0` 均已发布并上传 `TodayCourse-1.0.3.0.apk`；两侧 `main` 分支 `update.json` 均为 `versionCode=10300`、`versionName=1.0.3.0`、`size=30927724`、`sha256=e4fd794b7c28a5eb207bf30a863daeb5d0020e746680e9c19fe425b47ae9639b`；Gitee 下载 APK 实测 SHA-256 一致，GitHub Release 附件 digest 为 `sha256:e4fd794b7c28a5eb207bf30a863daeb5d0020e746680e9c19fe425b47ae9639b` |

> 未验证项：本轮发布未改动 Rust 核心与真实教务接口，未重新做真实学号登录、真机玻璃模糊与马达触感验证；更新弹窗与关于页在正式版中的在线升级流程尚未在真机做端到端验证。

## 当前开发验证（1.0.2.10.Beta：本地开发版，调整外观页开关顺序）

- 验证日期：2026-12-23
- 版本：TodayCourse `1.0.2.10.Beta`（版本代码 `10210`；未推送、未发布）
- 本地副本：`dist/TodayCourse-1.0.2.10.Beta.apk`
- 文件大小：30,927,732 字节
- SHA-256：`58818a42c5d68263de822baeaec9038f24c7bbe00a8252ed7ddd34bff7fff6e4`
- 本轮内容：外观页将“在课表中显示考试”移动到“在课表中显示教师和教室”下方，开关顺序调整为：在课表中显示教师和教室 → 在课表中显示考试 → 在课程块左侧显示色条 → 在课程块周围显示描边；各开关功能与默认关闭状态不变。版本号提升为 `1.0.2.10.Beta` / `10210`。

验证结果：

| 检查 | 结果 |
| --- | --- |
| `:app:testDebugUnitTest` | 35 项通过：`FormattingTest` 12、`AppStateLogicTest` 9、`UpdateLogicTest` 6、`JwcSessionTest` 3、`JwcLoginUrlTest` 3、`AutoSyncPolicyTest` 2；0 失败、0 错误（`UpdateLogicTest` 新增 `1.0.2.10.Beta → 10210` 映射断言） |
| `:app:lintDebug` | 0 个错误、17 个警告（沿用既有 `UseKtx` 11、`ApplySharedPref` 4、`NewerVersionAvailable` 2） |
| `:app:assembleRelease` | 成功；release APK 30,927,732 字节，SHA-256 `58818a42c5d68263de822baeaec9038f24c7bbe00a8252ed7ddd34bff7fff6e4` |
| APK 签名与版本 | `apksigner verify` 通过（APK Signature Scheme v2），证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`；`zipalign -c -P 16 -v 4` 通过；`aapt2 dump badging` 确认 `versionCode=10210`、`versionName=1.0.2.10.Beta` |
| 外观页走查（Android 17，1080×2400，Release 包） | 覆盖安装 `dist/TodayCourse-1.0.2.10.Beta.apk` 后保留钴蓝浅色、教师/教室开、其余三开关关；截图确认外观页开关从上到下为“在课表中显示教师和教室 → 在课表中显示考试 → 在课程块左侧显示色条 → 在课程块周围显示描边”，下方“主题配色”九套主题显示正常 |
| 设置页版本走查 | 设置摘要仍为“钴蓝主题 · 浅色 · 显示教师和教室”，设置页“关于”项与页脚显示 `1.0.2.10.Beta` |

> 未验证项：本轮仅调整外观页开关顺序与版本号，未重新逐页走查全部主题、课表、考试与成绩页；未在真机与真实教务数据上复测。

## 当前开发验证（1.0.2.9.Beta：本地开发版，新增默认钴蓝主题）

- 验证日期：2026-12-23
- 版本：TodayCourse `1.0.2.9.Beta`（版本代码 `10209`；未推送、未发布）
- 本地副本：`dist/TodayCourse-1.0.2.9.Beta.apk`
- 文件大小：30,927,732 字节
- SHA-256：`252fecfa37e0ca599240ed6b38a0f77346314d92f7742ef0358d606e320c7134`
- 本轮内容：新增并优化第九套全局主题“钴蓝（Cobalt Blue）”且设为默认。浅色页面背景 `#F3F7FF`、白色卡片、主强调 `#2563EB` / 全局强调文字 `#245FEA`、强调浅底 `#E4EEFF`；深色页面背景 `#0F1420`、卡片 `#171D2B`、强调 `#6B9BFF` / 强调文字 `#90B7FF`、强调浅底 `#1A2B48`。课程块采用冷调低饱和纸感 7 色：海蓝 `#DCEAFF`、湖水青 `#D6EEF2`、鼠尾草 `#DCEFE3`、靛蓝 `#E0E5FB`、雾紫 `#EBE3F8`、暖砂 `#F5EADB`、雾玫瑰 `#F7E3EA`，浅色统一深蓝课程文字 `#17325C`（对比度 10.18–10.73:1）；深色对应压暗底色 `#16263B` / `#142E34` / `#1A3027` / `#1F2440` / `#28233B` / `#30291F` / `#32222B`，统一浅蓝文字 `#EAF2FF`（12.46–13.56:1）。`barPalette` 改为共享 `courseInk` 并为每门课程单独配置中低饱和色条（浅色对底 3.15–3.55:1，深色对底 5.67–6.21:1）。`ScheduleThemes.default` 与 `ScheduleThemeCatalog.DefaultId` 为 `cobalt`，外观页九套主题中钴蓝排首位；`AppStateCodec` 新增 `themeCatalogVersion`，旧版本保存的默认 `sky` 在首次启动时一次性迁移为 `cobalt`，之后仍可手动选回晴空并持久化。启动窗口背景为 `#F3F7FF` / `#0F1420`；外观主题说明为“九套自然配色”；版本号为 `1.0.2.9.Beta` / `10209`。

验证结果：

| 检查 | 结果 |
| --- | --- |
| `:app:testDebugUnitTest` | 35 项通过：`FormattingTest` 12、`AppStateLogicTest` 9、`UpdateLogicTest` 6、`JwcSessionTest` 3、`JwcLoginUrlTest` 3、`AutoSyncPolicyTest` 2；0 失败、0 错误（`AppStateLogicTest` 更新九套主题目录、默认 `cobalt`、旧默认 `sky` 一次性迁移与版本 1 保持 `sky` 断言；`UpdateLogicTest` 新增 `1.0.2.9.Beta → 10209` 映射） |
| `:app:lintDebug` | 0 个错误、17 个警告（沿用既有 `UseKtx` 11、`ApplySharedPref` 4、`NewerVersionAvailable` 2） |
| `:app:assembleRelease` | 成功；release APK 30,927,732 字节，SHA-256 `252fecfa37e0ca599240ed6b38a0f77346314d92f7742ef0358d606e320c7134` |
| APK 签名与版本 | `apksigner verify` 通过（APK Signature Scheme v2），证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`；`zipalign -c -P 16 -v 4` 通过；`aapt2 dump badging` 确认 `versionCode=10209`、`versionName=1.0.2.9.Beta` |
| 默认迁移与持久化（Android 17，1080×2400，Release 包） | 在保留 `1.0.2.8.Beta` 数据（已保存默认晴空）的模拟器上覆盖安装 `dist/TodayCourse-1.0.2.9.Beta.apk`，冷启动后自动切到钴蓝；设置摘要显示“钴蓝主题 · 浅色 · 显示教师和教室”，关于与页脚显示 `1.0.2.9.Beta`。随后手动选择“晴空”并冷启动，仍保持晴空深色，确认一次性迁移不会覆盖用户后续选择；最后恢复“钴蓝主题 · 浅色 · 显示教师和教室” |
| 钴蓝浅色走查 | 全局页面底为淡冰蓝 `#F3F7FF`、卡片白、顶栏与悬浮底栏呈蓝色玻璃着色；选中底栏、当前深色/浅色分段、主按钮、开启开关为钴蓝；课表课程块呈现海蓝、湖水青、鼠尾草、靛蓝、雾紫、暖砂与雾玫瑰的低饱和纸感组合，统一深蓝文字清晰克制，色块之间柔和可辨；现在线为钴蓝 |
| 钴蓝深色走查 | 全局深海军蓝背景 `#0F1420`、卡片 `#171D2B`、顶栏与悬浮底栏深蓝玻璃；强调文字呈浅蓝 `#90B7FF`，选中底栏与开关滑块为浅蓝；课程块以压暗的蓝青绿紫砂玫瑰色区分，统一浅蓝文字，7 色可辨且不刺眼 |
| 外观页走查 | 主题分组说明显示“九套自然配色”，列表首位为“钴蓝 Cobalt Blue”并标注“当前”，描述“清亮钴蓝主色，蓝白界面干净直接；课程块以海蓝、湖水青、鼠尾草、靛蓝、雾紫、暖砂与雾玫瑰低饱和搭配，统一深蓝文字。”与 7 色位色条正常显示；其后仍为晨雾青、海盐蓝、竹影、燕麦米、樱粉雾、薄荷风、晴空、森呼吸 |

> 未验证项：未逐套截图全部 9 套主题 × 浅/深共 18 种组合；其余八套主题沿用 1.0.2.8 的调色板与渲染路径，本轮仅做代码走查；开启“在课程块左侧显示色条”后的钴蓝专属色条仅在外观页预览色条与代码路径验证，未单独截图课表色条开启态；考试页、成绩页、登录页与弹窗沿用同一全局配色 token，未逐页截图；未在真机与真实教务数据上复测。

## 当前开发验证（1.0.2.8.Beta：本地开发版，全局主题与“晚间”分组调整）

- 验证日期：2026-12-23
- 版本：TodayCourse `1.0.2.8.Beta`（版本代码 `10208`；未推送、未发布）
- 本地副本：`dist/TodayCourse-1.0.2.8.Beta.apk`
- 文件大小：30,927,732 字节
- SHA-256：`1f4f850819848a6adf9625594600c8099dc15aa8e36b5056cbdf1bdcee5774c2`
- 本轮内容：八套主题由“课表配色”升级为全局主题。`appColorsFrom(palette, dark)` 从当前 `SchedulePalette` 派生页面背景、卡片、浮起面、按压面、正文/次级/弱文字、分隔线、全局强调色、强调浅底、强调描边、今日列与现在线，驱动 `MiuixTheme` scheme 及全部页面背景、卡片、顶栏、悬浮底栏、功能开关按键与按压反馈；外观设置开关显式使用主题色轨道/滑块，主题选项增加主题化按压底色，模块卡片与开关行沿用同一按压色；默认启动窗口背景改为晴空浅色 `#F4F6FC` 与深色 `#121419`。课表页“晚间”分组移动到 17:40 之后：第 9 节（17:00–17:40）归入下午，第 10 节（19:30）起为晚间，分组留白与标签位置同步调整。版本号提升为 `1.0.2.8.Beta` / `10208`。

验证结果：

| 检查 | 结果 |
| --- | --- |
| `:app:testDebugUnitTest` | 35 项通过：`FormattingTest` 12、`AppStateLogicTest` 9、`UpdateLogicTest` 6、`JwcSessionTest` 3、`JwcLoginUrlTest` 3、`AutoSyncPolicyTest` 2；0 失败、0 错误（`FormattingTest` 新增 `eveningSectionStartsAfter1740` 断言第 5/10 节分组边界、第 9 节结束于 17:40 且第 10 节开始晚于 17:40；`UpdateLogicTest` 新增 `1.0.2.8.Beta → 10208` 映射；`colorIndexIsStableAndBounded` 范围改为 0..6） |
| `:app:lintDebug` | 0 个错误、17 个警告（沿用既有 `UseKtx` 11、`ApplySharedPref` 4、`NewerVersionAvailable` 2） |
| `:app:assembleRelease` | 成功；release APK 30,927,732 字节，SHA-256 `1f4f850819848a6adf9625594600c8099dc15aa8e36b5056cbdf1bdcee5774c2` |
| APK 签名与版本 | `apksigner verify` 通过（APK Signature Scheme v2），证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`；`zipalign -c -P 16 -v 4` 通过；`aapt2 dump badging` 确认 `versionCode=10208`、`versionName=1.0.2.8.Beta` |
| 版本确认（Android 17，1080×2400，最终 Release 包） | 覆盖安装 `dist/TodayCourse-1.0.2.8.Beta.apk`（保留 1.0.2.7 数据），设置页“关于”与页脚均显示“1.0.2.8.Beta”；设置页摘要显示“晴空主题 · 浅色 · 显示教师和教室” |
| 全局主题走查（1）晴空浅色 | 页面底为淡紫蓝 `#F4F6FC`、卡片白色；顶栏与悬浮底栏玻璃呈淡紫蓝着色；选中底栏项、主按钮、开关与主题行选中态使用晴空强调色；设置、外观、课表三页统一，无固定蓝白残留 |
| 全局主题走查（2）樱粉雾浅色 / 深色 | 浅色：全局粉色底、白卡片、玫瑰强调色、主按钮玫瑰底白字、选中项浅玫瑰底；按住设置模块卡片出现玫瑰色按压高亮。深色：深酒红背景与卡片、浅粉强调色、选中 chip 浅粉底深字、ON 开关浅粉轨道深色滑块、OFF 开关深酒红轨道浅色滑块、悬浮底栏深色玻璃 |
| 全局主题走查（3）燕麦米浅色、森呼吸深色 | 燕麦米浅色：暖米色全局底与顶/底栏、棕金强调色、白卡片、开关与底栏一致主题化；森呼吸深色：墨绿背景与卡片、薄荷绿强调色、顶栏与悬浮底栏呈深绿玻璃、时间轴与现在线同步为薄荷绿；浅色弱文字在米色/白色表面均清晰可读 |
| “晚间”分组走查 | UI 层级坐标确认：下午标签 y≈1186，第 9 节“17:00–17:40”时间行 y≈1709–1756，“晚间”标签 y≈1798–1824，第 10 节“19:30–20:10”时间行 y≈1852 起；“晚间”已位于 17:40 之后、19:30 之前；各主题下分组位置一致，12 节仍一屏显示 |

> 未验证项：未逐套截图全部 8 套主题 × 浅/深共 16 种组合的每个页面，其余主题（晨雾青、海盐蓝、竹影、薄荷风及其深色，以及燕麦米深色、森呼吸浅色等）均走同一 `appColorsFrom` 派生路径，仅做代码走查；考试页、成绩页、登录页、弹窗与底部半屏沿用同一 `MiuixTheme` 配色 token，未逐页截图；未在真机与真实教务数据上复测。

## 当前开发验证（1.0.2.7.Beta：本地开发版，去除课表主题背板、描边与文字内边距修复）

- 验证日期：2026-12-23
- 版本：TodayCourse `1.0.2.7.Beta`（版本代码 `10207`；未推送、未发布）
- 本地副本：`dist/TodayCourse-1.0.2.7.Beta.apk`
- 文件大小：30,911,348 字节
- SHA-256：`b9879986ed4c38d025019242ef4dcaa2b239e19fc86321bea1edd9909ae1c2a8`
- 本轮内容：移除课表背后的大块主题底色，周次标题与下一节卡片恢复全局中性样式，主题色仅保留在课表卡片、日期表头、今日列、网格线、时间轴、课程块与现在线；课程描边开关统一控制包括考试块在内的全部课程块，关闭时不再绘制任何课程块描边；关闭左侧色条时课程文字左右内边距统一为 2dp；版本号提升为 `1.0.2.7.Beta` / `10207`。

验证结果：

| 检查 | 结果 |
| --- | --- |
| `:app:testDebugUnitTest` | 34 项通过：`AppStateLogicTest` 9、`FormattingTest` 11、`AutoSyncPolicyTest` 2、`JwcSessionTest` 3、`JwcLoginUrlTest` 3、`UpdateLogicTest` 6；0 失败、0 错误（`UpdateLogicTest` 已补充 `1.0.2.7.Beta → 10207` 映射断言） |
| `:app:lintDebug` | 0 个错误、17 个警告（沿用既有 `UseKtx` 11、`ApplySharedPref` 4、`NewerVersionAvailable` 2） |
| `:app:assembleRelease` | 成功；release APK 30,911,348 字节，SHA-256 `b9879986ed4c38d025019242ef4dcaa2b239e19fc86321bea1edd9909ae1c2a8` |
| APK 签名与版本 | `apksigner verify` 通过（APK Signature Scheme v2），证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`；`zipalign -c -P 16 -v 4` 通过；`aapt2 dump badging` 确认 `versionCode=10207`、`versionName=1.0.2.7.Beta` |
| 版本确认（Android 17，1080×2400，最终 Release 包） | 安装 `dist/TodayCourse-1.0.2.7.Beta.apk`，关于页显示“版本 1.0.2.7.Beta”；恢复默认状态后设置摘要显示“晴空主题 · 浅色 · 显示教师和教室” |
| 主题作用范围走查 | 晴空浅色与深色截图确认：课表背后不再有主题背板；周次标题、下一节卡片、顶栏与底部导航使用全局中性色；课表卡片、日期表头、今日列、网格线、时间轴、课程块与现在线保留主题色；深色模式下卡片与全局背景层次正常 |
| 描边与对称走查 | 外观页切换“在课程块周围显示描边”后摘要出现/移除“课程描边”，开启时课程块显示细描边、关闭时无描边；关闭左侧色条时课程文字左右内边距均为 2dp，左右视觉对称；由于 `isExam` 已从描边条件移除，考试块同样只在开启描边时绘制描边（代码走查） |

> 未验证项：模拟器示例课表不含考试数据，考试块关闭描边后的实际渲染未单独截图，本轮通过条件分支代码走查确认；未在真机与真实教务数据上复测全部八套主题组合。

## 当前开发验证（1.0.2.6.Beta：本地开发版，八套课表主题重做与可选课程描边）

- 验证日期：2026-12-22
- 版本：TodayCourse `1.0.2.6.Beta`（版本代码 `10206`；未推送、未发布）
- 本地副本：`dist/TodayCourse-1.0.2.6.Beta.apk`
- 文件大小：30,927,732 字节
- SHA-256：`de9df2aeb0d44dc2faf15c9d551a81b16eacd4b42b5506f93184e2f1405257ae`
- 本轮内容：按设计稿重做八套课表主题（晨雾青 Mist Sage、海盐蓝 Sea Salt、竹影 Bamboo、燕麦米 Oat Cream、樱粉雾 Sakura Mist、薄荷风 Mint Breeze、晴空 Clear Sky、森呼吸 Forest Breath），每套包含完整浅色与深色调色板（课表底、卡片表面、正文/次级/弱文字、网格线、强调色、强调浅底、强调文字、今日列与 7 个课程色位）；主题色只作用于课表主体，顶栏、底栏与其他页面保持原蓝白界面；课程色位由 6 位扩展到 7 位；外观设置新增“在课程块周围显示描边”开关，默认关闭，开启后普通课程块显示与文字同色的细描边，考试块保留原有强调描边；版本号提升为 `1.0.2.6.Beta` / `10206`。

验证结果：

| 检查 | 结果 |
| --- | --- |
| `:app:testDebugUnitTest` | 34 项通过：`AppStateLogicTest` 9、`FormattingTest` 11、`AutoSyncPolicyTest` 2、`JwcSessionTest` 3、`JwcLoginUrlTest` 3、`UpdateLogicTest` 6；0 失败、0 错误。新增 `showCourseBorder` 默认 `false`、八套主题目录与 `1.0.2.6.Beta → 10206` 断言 |
| `:app:lintDebug` | 0 个错误、17 个警告（沿用既有 `UseKtx` 11、`ApplySharedPref` 4、`NewerVersionAvailable` 2） |
| `:app:assembleRelease` | 成功；release APK 30,927,732 字节，SHA-256 `de9df2aeb0d44dc2faf15c9d551a81b16eacd4b42b5506f93184e2f1405257ae` |
| APK 签名与版本 | `apksigner verify` 通过（APK Signature Scheme v2），证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`；`zipalign -c -P 16 -v 4` 通过；`aapt2 dump badging` 确认 `versionCode=10206`、`versionName=1.0.2.6.Beta` |
| 版本与设置走查（Android 17，1080×2400，最终 Release 包） | 安装 `dist/TodayCourse-1.0.2.6.Beta.apk`，关于页显示“版本 1.0.2.6.Beta”；“设置 → 外观”显示八套主题（含英文名与 7 色位色条），当前主题预览为 7 色色条；恢复默认状态后摘要显示“晴空主题 · 浅色 · 显示教师和教室”（色条、描边、考试入课表均关闭） |
| 八套主题浅色/深色走查 | 在模拟器逐套选择并确认摘要后截图：晨雾青、海盐蓝、竹影、燕麦米、樱粉雾、薄荷风、晴空、森呼吸的浅色与深色均正常渲染；浅色为“主题底 → 白色卡片 → 粉彩课程块”，深色为主题色压暗底与提亮课程文字；顶栏与底部导航在全部主题下保持原界面；今日表头小横线、今日列底色、网格线、下一节卡片与时间轴均随主题变化 |
| 描边开关走查 | 关闭色条时普通课程块默认无描边；在“设置 → 外观”开启“在课程块周围显示描边”后课程块出现细描边，关闭后恢复无描边；开关状态写入本地状态并在重启后保留；考试块保留强调描边 |
| 兼容与回退 | 旧状态缺少 `showCourseBorder` 字段时按默认 `false` 读取；旧主题 id 非法时回退“晴空”，旧 `forest` 进入新“森呼吸”；手动课程配色哈希改为 7 色位 |

> 未验证项：本轮未在真机与真实多点触控设备上走查全部主题；考试块在开启“在课表中显示考试”并存在考试数据时的主题配色沿用原有强调色逻辑，本轮仅做代码走查与默认关闭状态验证。

## 当前开发验证（1.0.2.5.Beta：本地开发版，更新弹窗动画、课程色条开关、退出学习通迁移与更新日志排版）

- 验证日期：2026-12-22
- 版本：TodayCourse `1.0.2.5.Beta`（版本代码 `10205`；未推送、未发布）
- 本地副本：`dist/TodayCourse-1.0.2.5.Beta.apk`
- 文件大小：30,911,348 字节
- SHA-256：`a4afd6fa47dbe24715b1e2243c10fe80a915a8b656f4fac28977a823ccfea82f`
- 本轮内容：更新弹窗使用 Miuix `OverlayDialog` + 阶段淡入滑动切换，下载进度条与百分比用弹簧/补间动画平滑显示；课程块左侧色条改为可选开关，默认关闭；关闭色条时课程块使用更明显的主题色底色，切换课表主题后配色变化清晰可见；成绩页“退出学习通”入口迁移至“设置 → 数据与隐私”并增加退出确认；更新弹窗与关于页更新日志改为统一圆点条目、固定行高和独立内容面板。课表主题改动已按用户要求退回，保持原有六套主题。

验证结果：

| 检查 | 结果 |
| --- | --- |
| `:app:testDebugUnitTest` | 34 项通过：`AppStateLogicTest` 9、`FormattingTest` 11、`AutoSyncPolicyTest` 2、`JwcSessionTest` 3、`JwcLoginUrlTest` 3、`UpdateLogicTest` 6；0 失败、0 错误 |
| `:app:lintDebug` | 0 个错误、17 个警告 |
| `:app:assembleRelease` | 成功；release APK 30,911,348 字节，SHA-256 `a4afd6fa47dbe24715b1e2243c10fe80a915a8b656f4fac28977a823ccfea82f`，v2 签名与 `zipalign -c -P 16 4` 均通过 |
| 版本确认（Android 17 模拟器） | 安装 `dist/TodayCourse-1.0.2.5.Beta.apk`，关于页显示“当前版本 1.0.2.5.Beta / 已是最新版本” |
| 课程色条与主题走查（Android 17，Release 包写入示例课表） | 默认 `showCourseBar=false` 时课程块无左侧竖条且底色主题更明显：晴空浅色为蓝/橙/紫/粉，切到森屿后变为绿/青/橄榄/木色且即时生效；深色模式下底色可读；在“设置 → 外观”开启色条后竖条恢复显示并回到原浅色底色；外观页保持原有六套主题 |
| 数据与隐私入口走查 | “设置 → 数据与隐私”登录信息区显示“学习通 / 尚未登录学习通 / 退出”，未登录时退出按钮禁用；成绩页已移除“退出学习通”按钮（已登录态未实测） |

> 未验证项：本轮未在真实“有新版本”清单下实际打开更新弹窗，阶段切换和进度条动画仅经过编译与代码走查（线上 `update.json` 为 `1.0.2.4`，低于本 Beta 版本）；学习通真实登录后的成绩页与退出确认流程仍需真机确认。

## 当前发布验证（1.0.2.4：正式版，修复校园网下教务登录页无法打开，已发布）

- 验证日期：2026-12-22
- 版本：TodayCourse `1.0.2.4`（版本代码 `10204`；上一正式版本为 `1.0.2.3` / `10203`）
- 状态：已推送并同步发布到 GitHub（`shmilycore/TodayCourse`）与 Gitee（`starrycore/today-course`）
- 当前工作区 release APK：`app/build/outputs/apk/release/app-release.apk`（本地副本 `dist/TodayCourse-1.0.2.4.apk`；附件已上传到两侧 Release）
- 文件大小：30,894,956 字节
- SHA-256：`b08bd811a08541242e3fe95c9305904ab030ab6f66fdec5342b5a827a55e0353`
- 版本配置：`app/build.gradle.kts` 的 `versionCode = 10204`、`versionName = "1.0.2.4"`。
- 本轮内容：修复校园网下教务登录页无法打开（`ERR_CONNECTION_REFUSED`）：登录前解析 `authserver.lzzy.net`，校园网返回校内私有地址（`10.88.83.60`，443 拒绝连接、80 返回真实登录表单）时自动使用学校 HTTP 登录入口；校外公网地址（`222.217.36.102`）继续使用 HTTPS 并通过 `~mantis/shmat.js` 页面校验。新增 `JwcLoginUrlTest` 覆盖私网、公网与空地址列表三种协议选择。

验证结果：

| 检查 | 结果 |
| --- | --- |
| `:app:testDebugUnitTest` | 34 项通过：`AppStateLogicTest` 9、`FormattingTest` 11、`AutoSyncPolicyTest` 2、`JwcSessionTest` 3、`JwcLoginUrlTest` 3、`UpdateLogicTest` 6；0 失败、0 错误 |
| `:app:lintDebug` | 0 个错误、17 个警告 |
| `:app:assembleRelease` | 成功；release APK 30,894,956 字节，SHA-256 `b08bd811a08541242e3fe95c9305904ab030ab6f66fdec5342b5a827a55e0353` |
| APK 签名与版本 | `apksigner verify` 通过（v2 方案），证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`；`aapt2 dump badging` 确认 `versionCode=10204`、`versionName=1.0.2.4` |
| 正式版启动走查（Android 17，1080×2400） | 安装 `dist/TodayCourse-1.0.2.4.apk` 成功；启动后正常进入课表页，进入“设置 → 关于”确认显示“当前版本 1.0.2.4”与“版本 1.0.2.4 · 支持 Android 11 至最新版本” |
| 公网 DNS 登录页复测（Android 17，正式版 APK） | 模拟器以 `223.5.5.5,119.29.29.29` 解析 DNS，点击“从教务同步”后 WebView 通过 HTTPS 页面校验并显示学校统一身份认证“短信登录”表单 |
| 校园 DNS 登录页复测（Android 17，正式版 APK） | 模拟器以 `10.88.87.88,10.88.87.89` 解析 DNS，应用自动选中学校 HTTP 登录入口，点击“从教务同步”后 WebView 正常显示校内“柳州职业技术学院 / 欢迎登录”表单，不再出现 `ERR_CONNECTION_REFUSED` |

> 未验证项：本轮未使用真实学号提交登录表单，登录成功后的 Cookie 会话确认、课表/考试/成绩同步仍需在真机与校园网环境确认；应用内更新完整下载与安装流程也仍以代码审查与真机确认补足。

## 当前发布验证（1.0.2.3：正式版，更新弹窗新增 Miuix 后台下载，已发布）

- 验证日期：2026-12-22
- 版本：TodayCourse `1.0.2.3`（版本代码 `10203`；上一正式版本为 `1.0.2.2` / `10202`；`1.0.2.3.Beta` 为未发布的本地开发版本）
- 状态：已推送并同步发布到 GitHub（`shmilycore/TodayCourse`）与 Gitee（`starrycore/today-course`）
- 当前工作区 release APK：`app/build/outputs/apk/release/app-release.apk`（本地副本 `dist/TodayCourse-1.0.2.3.apk`；附件已上传到两侧 Release）
- 文件大小：30,894,956 字节
- SHA-256：`abc666756b183d465fe6d5a007411f8e186da5070dde628d7c64615e734c4160`
- 版本配置：`app/build.gradle.kts` 的 `versionCode = 10203`、`versionName = "1.0.2.3"`。
- 本轮内容：更新弹窗的发现新版本页和下载中页新增 Miuix“后台下载”入口；下载由系统 `DownloadManager` 在后台继续，弹窗可关闭，关于页显示“正在后台下载”进度并可点击“查看”回到进度弹窗；下载任务、来源与后台标记写入本地记录，应用进程被回收后重新打开可恢复任务并继续校验；后台下载完成并通过校验后提示“准备安装更新”。

验证结果：

| 检查 | 结果 |
| --- | --- |
| `:app:testDebugUnitTest` | 31 项通过：`AppStateLogicTest` 9、`FormattingTest` 11、`AutoSyncPolicyTest` 2、`JwcSessionTest` 3、`UpdateLogicTest` 6；0 失败、0 错误 |
| `:app:lintDebug` | 0 个错误、17 个警告 |
| `:app:assembleRelease` | 成功；release APK 30,894,956 字节，SHA-256 `abc666756b183d465fe6d5a007411f8e186da5070dde628d7c64615e734c4160` |
| APK 签名与版本 | `apksigner verify` 通过（v2 方案），证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`；`aapt2 dump badging` 确认 `versionCode=10203`、`versionName=1.0.2.3` |
| 正式版启动走查（Android 17，1080×2400） | 安装 `dist/TodayCourse-1.0.2.3.apk` 成功；启动后正常进入课表页，进入“设置 → 关于”确认显示“当前版本 1.0.2.3”与“版本 1.0.2.3 · 支持 Android 11 至最新版本” |
| 模拟器走查（Android 17，1080×2400） | 使用同代码临时构建的 10201 release 测试包触发线上 `1.0.2.2` 更新弹窗：确认发现新版本页显示 Miuix“后台下载”按钮与说明；点击后弹窗关闭，关于页显示“正在后台下载 0%”与“查看”；点击“查看”显示“正在后台下载”进度弹窗及“取消下载 / 收起”按钮；点击“下载并安装”后下载中弹窗显示“取消下载 / 后台下载”，点击“后台下载”后弹窗关闭并回到后台状态；执行 `am force-stop` 后重新打开应用，关于页恢复显示“正在后台下载 6%”，随后进度继续增长到 16% |

> 未验证项：模拟器 `DownloadManager` 调度与远端 30 MB 更新包下载较慢，本轮未等到完整下载完成后的“准备安装更新”提示与系统安装器分支；该分支由代码审查覆盖，需在真机或实际网络环境确认。

## 当前发布验证（1.0.2.2：正式版，教务登录改为 WebView，修复校外网络无法登录，已发布）

- 验证日期：2026-12-22
- 版本：TodayCourse `1.0.2.2`（版本代码 `10202`；上一正式版本为 `1.0.2.1` / `10201`）
- 状态：已推送并同步发布到 GitHub（`shmilycore/TodayCourse`）与 Gitee（`starrycore/today-course`）
- 当前工作区 release APK：`app/build/outputs/apk/release/app-release.apk`（本地副本 `dist/TodayCourse-1.0.2.2.apk`；附件已上传到两侧 Release）
- 文件大小：30,878,568 字节
- SHA-256：`b3dceda7637e05f12ac3780b61476bc0267877efdc3c35774dd8a69f5931f514`
- 版本配置：`app/build.gradle.kts` 的 `versionCode = 10202`、`versionName = "1.0.2.2"`。
- 本轮内容：校外网络下学校统一身份认证入口返回 412 并加载 `~mantis/shmat.js` 页面校验脚本，原 OkHttp 登录无法执行脚本；登录页改为应用内 WebView 自动完成校验并收集 Cookie，会话加密保存在本机，课表/考试/成绩继续由 OkHttp 使用该会话读取。

验证结果：

| 检查 | 结果 |
| --- | --- |
| `:app:testDebugUnitTest` | 30 项通过：`AppStateLogicTest` 9、`FormattingTest` 11、`AutoSyncPolicyTest` 2、`JwcSessionTest` 3、`UpdateLogicTest` 5；0 失败、0 错误 |
| `:app:lintDebug` | 0 个错误、17 个警告 |
| `:app:assembleRelease` | 成功；release APK 30,878,568 字节，SHA-256 `b3dceda7637e05f12ac3780b61476bc0267877efdc3c35774dd8a69f5931f514` |
| APK 签名与版本 | `apksigner verify` 通过（v2 方案），证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`；`aapt2 dump badging` 确认 `versionCode=10202`、`versionName=1.0.2.2` |
| 模拟器走查（Android 11 / Android 17，1080×2400） | 两台模拟器均通过校外网络打开教务 WebView，自动通过 412 页面校验并正常显示“柳州职业技术大学”统一身份认证登录表单；Android 17 使用 release APK 复测通过，设置页账户状态文案正常 |

> 未验证项：没有有效学号，未在模拟器上完成真实登录提交与课表/考试/成绩数据同步；登录成功后的 Cookie 收集与同步逻辑已通过单元测试与代码审查，需要真机确认。

## 当前发布验证（1.0.2.1：正式版，修复学习通登录页在 Android 11–16 的显示异常，已发布）

- 验证日期：2026-12-22
- 版本：TodayCourse `1.0.2.1`（版本代码 `10201`；上一正式发布为 `1.0.2.0` / `10200`；`1.0.2.1.Beta` 为未发布的本地开发版本）
- 状态：已提交、推送并同步发布到 GitHub（`shmilycore/TodayCourse`）与 Gitee（`starrycore/today-course`）
- 当前工作区 release APK：`app/build/outputs/apk/release/app-release.apk`（本地副本 `dist/TodayCourse-1.0.2.1.apk`；`dist/` 被 Git 忽略，附件已上传到两侧 Release）
- 文件大小：30,862,188 字节
- SHA-256：`c2b1686f3672643d9109d5816331540866b8fd138fd350cfcdee4ad6fd5862c6`
- 版本配置：`app/build.gradle.kts` 的 `versionCode = 10201`、`versionName = "1.0.2.1"`。
- 本轮内容：修复学习通登录页在 Android 11–16 上因旧版 WebView 在 viewport meta 生效前执行 rem 计算脚本、按 980px 回退宽度写入过大根字号而导致的整页异常放大；现在会在页面可见、加载完成及尺寸变化时按实际布局宽度重新计算根字号并保持同步。

验证结果：

| 检查 | 结果 |
| --- | --- |
| `:app:testDebugUnitTest` | 27 项通过：`AppStateLogicTest` 9、`FormattingTest` 11、`AutoSyncPolicyTest` 2、`UpdateLogicTest` 5；0 失败、0 错误 |
| `:app:lintDebug` | 0 个错误、11 个警告 |
| `:app:assembleRelease` | 成功；release APK 30,862,188 字节，SHA-256 `c2b1686f3672643d9109d5816331540866b8fd138fd350cfcdee4ad6fd5862c6` |
| APK 签名与版本 | `apksigner verify` 通过（v2 方案），证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`；`aapt2 dump badging` 确认 `versionCode=10201`、`versionName=1.0.2.1` |
| 模拟器走查（Android 11–17，1080×2400） | Android 11（WebView 83）、12（WebView 91）、13（WebView 109）、14（WebView 113）、15（WebView 124）、16（WebView 133）、17（WebView 145）学习通登录页均正常显示；Android 11 另验证“验证码登录”子页，release 包在 Android 11 复测通过 |

## 当前发布验证（1.0.2.0：正式版，汇总 v1.0.1.0 之后全部改动，已发布）

- 验证日期：2026-12-22
- 版本：TodayCourse `1.0.2.0`（版本代码 `10200`；上一正式发布为 `v1.0.1.0` / `10100`；`1.0.1.4.Beta` 至 `1.0.1.14.Beta` 为未发布的本地开发版本）
- 状态：已提交、推送并同步发布到 GitHub（`shmilycore/TodayCourse`）与 Gitee（`starrycore/today-course`）
- 当前工作区 release APK：`app/build/outputs/apk/release/app-release.apk`（本地副本 `dist/TodayCourse-1.0.2.0.apk`；`dist/` 被 Git 忽略，附件已上传到两侧 Release）
- 文件大小：30,862,188 字节
- SHA-256：`56e23b6852d2a880e6b62c68ebbb0897f7b7e3a5df0a9e857372186179307af7`
- 版本配置：`app/build.gradle.kts` 的 `versionCode = 10200`、`versionName = "1.0.2.0"`。
- 本轮内容：汇总 `v1.0.1.0` 之后的全部改动，包括学习通成绩、六套课表主题、考试加入课表、课表切周与周标题重做、考试页左右滑动切换、设置页常驻顶栏与二级页底栏隐藏动效、关于页文案更新，以及课表切周乱跳 / 卡顿 / 底栏变暗、设置返回按钮失效与位置偏移等修复。

验证结果：

| 检查 | 结果 |
| --- | --- |
| `:app:testDebugUnitTest` | 27 项通过：`AppStateLogicTest` 9、`FormattingTest` 11、`AutoSyncPolicyTest` 2、`UpdateLogicTest` 5；0 失败、0 错误 |
| `:app:lintDebug` | 0 个错误、11 个警告 |
| `:app:assembleRelease` | 成功；release APK 30,862,188 字节，SHA-256 `56e23b6852d2a880e6b62c68ebbb0897f7b7e3a5df0a9e857372186179307af7` |
| APK 签名与版本 | `apksigner verify` 通过（v2 方案），证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`；`aapt2 dump badging` 确认 `versionCode=10200`、`versionName=1.0.2.0` |
| 模拟器走查（Android 17 / API 37，1080×2400） | 课表切周手势与箭头、周标题三态位置测量一致、考试页点击与左右滑动切换、设置二级页进出与返回按钮、悬浮底栏隐藏动画、关于页文案与版本号均正常；未出现崩溃 |

## 当前发布验证（1.0.1.0：正式版，汇总 v1.0.0.0 之后全部改动，已发布）

- 验证日期：2026-12-20
- 版本：TodayCourse `1.0.1.0`（版本代码 `10100`；上一正式发布为 `v1.0.0.0` / `10000`；`1.0.0.2.Beta` 至 `1.0.0.7.Beta` 为未发布的本地开发版本）
- 状态：已提交、推送并同步发布到 GitHub（`shmilycore/TodayCourse`）与 Gitee（`starrycore/today-course`），Gitee 同时补发 `v1.0.0.0`
- 当前工作区 release APK：`app/build/outputs/apk/release/app-release.apk`（本地副本 `dist/TodayCourse-1.0.1.0.apk`；`dist/` 被 Git 忽略，附件已上传到两侧 Release）
- 文件大小：30,714,792 字节（约 29.29 MiB）
- SHA-256：`006bf8d1ce63c74f27ad6c40f000e0cc268025b936c2efe8ebe61041192597ae`
- 当前工作区 debug APK：`app/build/outputs/apk/debug/app-debug.apk`（本地副本 `dist/TodayCourse-1.0.1.0-debug.apk`），38,624,700 字节，SHA-256 `71a64fc7723195d91e638faecf73ce131fb32fd3a6a012d2387a2e46e81c2f95`
- 本轮内容：汇总 `v1.0.0.0` 之后的全部改动，包括课表只读与半屏课程详情、右上角周次切换、考试切换动效与触感、设置按压态、设置二级页独立顶栏与渐进模糊、设置二级页返回一级设置页乱跳修复、无服务器应用内更新（Gitee 主源）、全局触感反馈、蓝白 Miuix Glass 界面与预测性返回动效。
- 版本配置：`app/build.gradle.kts` 的 `versionCode = 10100`、`versionName = "1.0.1.0"`。

验证结果：

| 检查 | 结果 |
| --- | --- |
| `:app:testDebugUnitTest` | 22 项通过：`AppStateLogicTest` 6、`FormattingTest` 9、`AutoSyncPolicyTest` 2、`UpdateLogicTest` 5；0 失败、0 错误 |
| `:app:lintDebug` | 0 个错误、7 个警告，与基线一致（`ApplySharedPref` 2、`UseKtx` 3、`NewerVersionAvailable` 2） |
| `:app:compileDebugKotlin` / `:app:compileReleaseKotlin` | 通过 |
| `:app:assembleDebug` | 成功，`app-debug.apk` 为 38,624,700 字节，SHA-256 `71a64fc7723195d91e638faecf73ce131fb32fd3a6a012d2387a2e46e81c2f95` |
| `:app:assembleRelease` | 成功（受限内存环境降低 JVM 堆并以 `-x lintVitalAnalyzeRelease -x lintVitalReportRelease` 跳过重复 lintVital 任务） |
| APK 清单（`aapt2 dump badging`） | 包名 `com.todaycourse.app`，versionCode `10100`，versionName `1.0.1.0`，minSdk 30，targetSdk 37 |
| 签名校验（`apksigner verify`） | 通过 v2 签名方案，证书 SHA-256 为 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407` |
| `zipalign -c -P 16 4` | `Verification successful` |
| `update.json` | 按新 release APK 生成：`versionCode` 10100、`versionName` `1.0.1.0`、`size` 30714792、`sha256` 与 APK 一致；`apkUrls[0]` 为 `https://gitee.com/starrycore/today-course/releases/download/v1.0.1.0/TodayCourse-1.0.1.0.apk`，`apkUrls[1]` 为 `https://github.com/shmilycore/TodayCourse/releases/download/v1.0.1.0/TodayCourse-1.0.1.0.apk` |

> 未验证项：当前构建环境没有可用的 Android 设备或模拟器，本轮未做真机安装与走查；下载更新、系统安装器、设置二级页返回稳定性、半屏课程详情、触感与玻璃模糊观感仍需在真机确认。

---

以下为上一轮本地开发版本 `1.0.0.7.Beta`（未发布）的验证记录，保留供对照：

## 上一轮本地开发验证（1.0.0.7.Beta：修复设置二级页返回一级设置页乱跳，未发布）

- 验证日期：2026-12-20
- 版本：TodayCourse `1.0.0.7.Beta`（版本代码 `10007`；上一本地 Beta 为 `1.0.0.6.Beta` / `10006`，最近正式发布仍为 `v1.0.0.0`）
- 状态：改动保留在本地工作区，未提交、未推送、未发布新 Release
- 当前工作区 release APK：`app/build/outputs/apk/release/app-release.apk`（本地副本 `dist/TodayCourse-1.0.0.7.Beta.apk`；`dist/` 被 Git 忽略）
- 文件大小：30,714,800 字节（约 29.29 MiB）
- SHA-256：`97c1e7019b29fd60760b9f8ce0c3504c9088b8cd5e0377ef993273d61459e47f`
- 当前工作区 debug APK：`app/build/outputs/apk/debug/app-debug.apk`（本地副本 `dist/TodayCourse-1.0.0.7.Beta-debug.apk`），38,624,704 字节，SHA-256 `6198f83aa52a72b6f87f8c991f2e8decf4bbb0688bba855075e3b5c946a9f543`
- 本轮修复：
  1. 根因：`1.0.0.6.Beta` 在设置二级页打开时直接把根级 `GlassTopAppBar` 从 `Scaffold.topBar` 中移除，导致 `scaffoldPadding` 的顶部高度在“含顶栏”和“仅状态栏”之间切换；二级页返回时一级设置列表因此上下跳动，并出现标题重叠/闪烁。
  2. `TodayCourseApp.kt` 的根顶栏改为始终保留在 `Scaffold.topBar` 中，二级页打开时仅通过 `graphicsLayer { alpha = 0f }` 设为不可见，布局高度与 `scaffoldPadding` 始终保持不变；返回时根顶栏与一级列表在同一帧恢复。
  3. `SettingsScreen.kt` 移除 `LaunchedEffect(detailOpen)` 的一帧延迟，打开与关闭时同步调用 `onDetailOpenChange`，根顶栏显隐与二级页状态保持一致。
  4. 进入动画 `detailEnter` 从 `0f` 开始，避免首次渲染先以完成态闪现；关闭时取消尚未完成的进入动画任务并重置动画值，避免残留状态影响下一次打开。
- 版本配置：`app/build.gradle.kts` 的 `versionCode = 10007`、`versionName = "1.0.0.7.Beta"`。

验证结果：

| 检查 | 结果 |
| --- | --- |
| `:app:testDebugUnitTest` | 22 项通过：`AppStateLogicTest` 6、`FormattingTest` 9、`AutoSyncPolicyTest` 2、`UpdateLogicTest` 5；0 失败、0 错误 |
| `:app:lintDebug` | 0 个错误、7 个警告，与基线一致（`ApplySharedPref` 2、`UseKtx` 3、`NewerVersionAvailable` 2） |
| `:app:compileDebugKotlin` / `:app:compileReleaseKotlin` | 通过 |
| `:app:assembleDebug` | 成功，`app-debug.apk` 为 38,624,704 字节，SHA-256 `6198f83aa52a72b6f87f8c991f2e8decf4bbb0688bba855075e3b5c946a9f543` |
| `:app:assembleRelease` | 成功（受限内存环境降低 JVM 堆并以 `-x lintVitalAnalyzeRelease -x lintVitalReportRelease` 跳过重复 lintVital 任务） |
| APK 清单（`aapt2 dump badging`） | 包名 `com.todaycourse.app`，versionCode `10007`，versionName `1.0.0.7.Beta`，minSdk 30，targetSdk 37 |
| 签名校验（`apksigner verify`） | 通过 v2 签名方案，证书 SHA-256 仍为 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407` |
| `zipalign -c -P 16 4` | `Verification successful` |
| `update.json` | 已按新 release APK 重新生成：`versionCode` 10007、`versionName` `1.0.0.7.Beta`、`size` 30714800、`sha256` 与 APK 一致；`apkUrls[0]` 为 `https://gitee.com/starrycore/today-course/releases/download/v1.0.0.7.Beta/TodayCourse-1.0.0.7.Beta.apk`，`apkUrls[1]` 为 GitHub 同名 Release 地址 |

> 未验证项：当前构建环境仍没有可用的 Android 设备或模拟器，本轮设置二级页返回一级列表的稳定性只经过代码路径分析、编译与静态检查，需安装 `TodayCourse-1.0.0.7.Beta.apk` 到真机确认；可反复进入/返回各二级页，并在一级设置列表滚动后再次验证。更新流程与 `1.0.0.6.Beta` 的其余交互仍需真机确认。

---

以下为上一轮本地 Beta `1.0.0.6.Beta` 的验证记录，保留供对照：

## 上一轮工作区更新验证（1.0.0.6.Beta：课表只读半屏详情、周次按钮、考试动效、设置按压态与二级页顶栏修复，未发布）

- 验证日期：2026-12-20
- 版本：TodayCourse `1.0.0.6.Beta`（版本代码 `10006`；上一本地 Beta 为 `1.0.0.4.Beta` / `10004`，最近正式发布仍为 `v1.0.0.0`；本轮版本名由用户指定）
- 状态：改动保留在本地工作区，未提交、未推送、未发布新 Release
- 当前工作区 release APK：`app/build/outputs/apk/release/app-release.apk`（本地副本 `dist/TodayCourse-1.0.0.6.Beta.apk`；`dist/` 被 Git 忽略）
- 文件大小：30,714,800 字节（约 29.29 MiB）
- SHA-256：`6785f6bc3cb55e1e5acd069be7b8a6e8445b79252a7551e49d533abfc95af220`
- 当前工作区 debug APK：`app/build/outputs/apk/debug/app-debug.apk`（本地副本 `dist/TodayCourse-1.0.0.6.Beta-debug.apk`），39,324,292 字节，SHA-256 `eac7b5b68c122be6548fa58d53e2b311f56318f81fa7d829b936ad24fc51d0fa`
- 本轮六项内容：
  1. 课表空白格不可点击；移除右上角添加按钮、空课表“手动添加课程”入口、全屏课程编辑页与单门课程删除功能；删除 `CourseEditorScreen.kt` 与 `AppController.saveCourse/deleteCourse`，课程信息只读。
  2. 点击课程改为 Miuix `OverlayBottomSheet` 半屏只读详情，展示课程名、教师、教室、星期、节次、时间、周次与备注，逐项单行显示并带省略号兜底。
  3. 周次切换按钮（上一周 / 下一周）移回课表右上角，左侧保留周标题、学期日期范围与“回到本周”。
  4. 考试页“未考 / 已考”顶部切换改用 Miuix `TabRowWithContour`，补上指示器滑动动画、切换触感反馈与列表淡入上移动画。
  5. 设置页模块卡片与 `SettingSwitchRow` 增加主题 `pressed` 色按压高亮；开关行整行可点击切换，并保留 Miuix `Switch` 自带按压反馈。
  6. 设置二级页改为独立 Miuix `Scaffold` + `GlassTopAppBar`（返回按钮、独立 `LazyColumn` 滚动状态与 `layerBackdrop` 渐进模糊）；打开二级页时由 `SettingsScreen` 回调隐藏根级 `TodayCourse` 顶栏，修复二级页顶栏随一级设置页滚动状态变化、标题重叠与未滚动时直接透明的问题；“关于”页隐私说明同步改为 Gitee 或 GitHub。
- 保留的 1.0.0.4.Beta 内容：Gitee 主源无服务器更新检查、`update.json`、下载与签名/哈希校验、全局触感反馈、设置六模块、预测性返回与蓝白玻璃主题。
- 版本配置：`app/build.gradle.kts` 的 `versionCode = 10006`、`versionName = "1.0.0.6.Beta"`。

验证结果：

| 检查 | 结果 |
| --- | --- |
| `cargo fmt --all -- --check` | 通过 |
| `cargo clippy --all-targets --offline -- -D warnings` | 通过，无警告 |
| `cargo test --offline` | 17 项通过，0 项失败（本轮未改 Rust 核心） |
| `:app:testDebugUnitTest` | 22 项通过：`AppStateLogicTest` 6、`FormattingTest` 9、`AutoSyncPolicyTest` 2、`UpdateLogicTest` 5；0 失败、0 错误 |
| `:app:lintDebug` | 0 个错误、7 个警告，与基线一致（`SecureStore.kt` 的 `ApplySharedPref` 2 条与 `UseKtx` 3 条为刻意保留；另 2 条为 `kotlinx-coroutines-android` 与 OkHttp 的依赖更新提示）；本轮新增的 `Configuration.screenHeightDp` 警告已改用 `LocalWindowInfo.current.containerSize` 消除 |
| `:app:compileDebugKotlin` / `:app:compileReleaseKotlin` | 通过（仅既有 `runCatching` 返回值与 `TextField`/`VisualTransformation` 弃用警告） |
| `:app:assembleDebug` | 成功，`app-debug.apk` 为 39,324,292 字节，SHA-256 `eac7b5b68c122be6548fa58d53e2b311f56318f81fa7d829b936ad24fc51d0fa` |
| `:app:assembleRelease` | 成功（受限内存环境降低 JVM 堆并以 `-x lintVitalAnalyzeRelease -x lintVitalReportRelease` 跳过重复 lintVital 任务） |
| APK 清单（`aapt2 dump badging` / `dump permissions`） | 包名 `com.todaycourse.app`，versionCode `10006`，versionName `1.0.0.6.Beta`，minSdk 30，targetSdk 37；权限为 `INTERNET`、`REQUEST_INSTALL_PACKAGES` 与 AndroidX 内部权限 |
| 签名校验（`apksigner verify`） | 通过 v2 签名方案，证书 SHA-256 仍为 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407` |
| `zipalign -c -P 16 4` | `Verification successful` |
| `update.json` | 已按新 release APK 重新生成：`versionCode` 10006、`versionName` `1.0.0.6.Beta`、`size` 30714800、`sha256` 与 APK 一致；`apkUrls[0]` 为 `https://gitee.com/starrycore/today-course/releases/download/v1.0.0.6.Beta/TodayCourse-1.0.0.6.Beta.apk`，`apkUrls[1]` 为 GitHub 同名 Release 地址（两侧 Release 尚未创建，发布前这两个地址不可下载） |

> 未验证项：当前构建环境仍没有可用的 Android 设备或模拟器，本轮六项界面交互（半屏课程详情高度与单行显示、课表空白格不可点击、周次按钮右上角布局、考试切换动画与触感、设置按压高亮、设置二级页独立顶栏与模糊）均只经过编译、静态检查与代码审查，需安装 `TodayCourse-1.0.0.6.Beta.apk` 到真机确认。更新流程中的真实网络检查、Gitee / GitHub 下载回退、下载进度、未知来源授权页往返、FileProvider 调起系统安装器、签名/哈希不匹配拦截与安装成功后重启，同样需真机确认。Gitee 仓库 `https://gitee.com/starrycore/today-course` 已创建但目前为空，需在首次发布时推送 `update.json` 与该版本 APK 的 Release；真实的“发现新版本并升级”还需要未来发布高于 `10006` 的版本并同步更新两侧 `update.json`。

---

以下为上一轮本地 Beta `1.0.0.4.Beta` 的验证记录，保留供对照：

## 上一轮工作区更新验证（1.0.0.4.Beta：课表重排、触感、动效与无服务器自动更新，未发布）

- 验证日期：2026-12-20
- 版本：TodayCourse `1.0.0.4.Beta`（版本代码 `10004`；上一本地 Beta 为 `1.0.0.2.Beta` / `10002`，最近正式发布仍为 `v1.0.0.0`；本轮按约定未擅自修改版本号）
- 状态：改动保留在本地工作区，未提交、未推送、未发布新 Release
- 当前工作区 release APK：`app/build/outputs/apk/release/app-release.apk`（本地副本 `dist/TodayCourse-1.0.0.4.Beta.apk`；`dist/` 被 Git 忽略）
- 文件大小：30,731,188 字节（约 29.31 MiB）
- SHA-256：`4ffb69583cd00f0b06086227e01ad8d2c55c57a2f0c50a919f736d7e16bdaa13`
- 本轮内容：左侧节次栏改为起止时间；周切换与当前周合并到左上角、添加按钮移到右上角并移除悬浮 FAB；课程块按块高与宽度自动缩放字号以完整显示全部文字；六组课程色整体翻新；左右切周整页滑动 + 淡入淡出动画；全局触感反馈（`Haptics.kt`，默认关闭，可在“设置 → 交互与触感”开启）；设置页改为六个模块 + 二级页；栏目滑动过渡与登录/编辑/设置二级页层叠一镜到底转场、Android 预测性返回跟手动画（`PredictiveBackHandler` + `enableOnBackInvokedCallback`）。
- 本轮新增的更新能力：`data/Update.kt`（`UpdateConfig` / `UpdateInfo` / `UpdateUiState` / `UpdatePolicy` / `UpdateManifestParser` / `UpdateClient` / `UpdateDownloader` / `UpdateInstaller`）、`ui/UpdateDialog.kt`（Miuix `OverlayDialog` + `TextButton` + `LinearProgressIndicator`）、`UpdateCard`（关于页自动检查开关与状态）、`AppState` 新增 `autoUpdateCheckEnabled`（默认 `true`）与 `lastUpdateCheckAt`、`AppController` 新增检查/弹窗/下载/取消/授权/安装/前台恢复安装等流程、`AppDialogHost` 后挂载受抑制的 `UpdateDialogHost`；仓库根新增 `update.json`，新增 `scripts/generate-update-manifest.sh` 与 `UpdateLogicTest`（5 项）。
- 更新源配置：Gitee `starrycore/today-course` 为主源（`raw/main/update.json`，并兼容 `raw/master/update.json`）→ GitHub Raw → jsDelivr → GitHub Releases API；`update.json` 的 `apkUrls` 同时包含 Gitee Release 与 GitHub Release 下载地址（Gitee 在前），下载时逐个回退。
- 构建配置变化：`AndroidManifest.xml` 增加 `REQUEST_INSTALL_PACKAGES` 权限与 `androidx.core.content.FileProvider`（`exported=false`、`grantUriPermissions=true`、authority `${applicationId}.fileprovider`），新增 `res/xml/file_paths.xml`（外部 `Download/` 与内部 `updates/`）；其余版本配置与上一轮一致。

验证结果：

| 检查 | 结果 |
| --- | --- |
| `cargo test --offline` | 沿用本轮改动前的结果：17 项通过，0 项失败（本轮未改 Rust 核心） |
| `:app:testDebugUnitTest` | 22 项通过：`AppStateLogicTest` 6、`FormattingTest` 9、`AutoSyncPolicyTest` 2、`UpdateLogicTest` 5（自动更新默认开启、24 小时节流、发布标签到 versionCode 的换算与非法标签拒绝、版本新旧比较、清单源 Gitee 优先顺序）；0 失败、0 错误 |
| `:app:lintDebug` | 0 个错误、7 个警告（`SecureStore.kt` 的 `ApplySharedPref` 2 条与 `UseKtx` 3 条为刻意保留；另 2 条为 `kotlinx-coroutines-android` 与 OkHttp 的依赖更新提示）；新增更新代码无 lint 警告，已将 `Uri.parse` 改为 KTX `toUri()` |
| `:app:compileDebugKotlin` / `:app:compileReleaseKotlin` | 通过（仅既有 `runCatching` 返回值与 `TextField`/`VisualTransformation` 弃用警告） |
| `:app:assembleDebug` | 成功，`app-debug.apk` 为 39,291,232 字节，SHA-256 `231cef2ef73f3955b73a91522647ec1a7c962893fe47575f3dd7e721fa767853` |
| `:app:assembleRelease` | 成功（受限内存环境降低 JVM 堆并以 `-x lintVitalAnalyzeRelease -x lintVitalReportRelease` 跳过重复 lintVital 任务） |
| APK 清单（`aapt2 dump permissions` / `dump xmltree`） | 包名 `com.todaycourse.app`，versionCode `10004`，versionName `1.0.0.4.Beta`，minSdk 30，targetSdk 37；权限为 `INTERNET`、`REQUEST_INSTALL_PACKAGES` 与 AndroidX 内部权限；`FileProvider` `com.todaycourse.app.fileprovider` 为 `exported=false`、`grantUriPermissions=true`，仅 `MainActivity` 导出 |
| 签名校验（`apksigner verify`） | 通过 v2 签名方案，证书 SHA-256 仍为 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407` |
| `zipalign -c -P 16 4` | `Verification successful` |
| `update.json` | 已按新 release APK 生成：`versionCode` 10004、`versionName` `1.0.0.4.Beta`、`size` 30731188、`sha256` 与 APK 一致；`apkUrls[0]` 为 `https://gitee.com/starrycore/today-course/releases/download/v1.0.0.4.Beta/TodayCourse-1.0.0.4.Beta.apk`，`apkUrls[1]` 为 GitHub 同名 Release 地址（两侧 Release 尚未创建，发布前这两个地址不可下载） |

> 未验证项：当前构建环境仍没有可用的 Android 设备或模拟器，本轮未做真机安装与走查。更新流程中的真实网络检查、Gitee / GitHub 下载回退、下载进度、未知来源授权页往返、FileProvider 调起系统安装器、签名/哈希不匹配拦截与安装成功后重启，均只经过编译、JVM 逻辑测试与代码审查，需安装到真机后确认。Gitee 仓库 `https://gitee.com/starrycore/today-course` 已创建但目前为空，需在首次发布时推送 `update.json` 与该版本 APK 的 Release；真实的“发现新版本并升级”还需要未来发布高于 `10004` 的版本并同步更新两侧 `update.json`。触感马达的实际震感与系统触感设置影响、预测性返回手势跟手与取消回弹、登录/编辑/设置二级页的一镜到底转场、课表文字自适应在不同屏幕宽度与系统字体缩放下的观感、切周拖动时的流畅度，以及课程新配色在真实屏幕与深色模式下的对比度，同样需安装到真机后确认。

---

以下为上一轮本地 Beta `1.0.0.2.Beta` 的验证记录，保留供对照：

## 上一轮工作区更新验证（蓝白主题与 Miuix Glass，未发布）

- 验证日期：2026-12-20
- 版本：TodayCourse `1.0.0.2.Beta`（版本代码 `10002`；上一发布版本为 `1.0.0.0` / `10000`）
- 状态：改动保留在本地工作区，未提交、未推送、未发布新 Release
- 当前工作区 release APK：`app/build/outputs/apk/release/app-release.apk`（本地副本 `dist/TodayCourse-1.0.0.2.Beta.apk`；`dist/` 被 Git 忽略）
- 文件大小：30,566,712 字节（约 29.15 MiB）
- SHA-256：`03f1fa6c825836f910145701d5ea84faa22e0f78e236c62b0e34e6c4acd8d263`
- 本轮内容：蓝白主题与 `#FAFAFA` 浅色背景、蓝白启动图标、Miuix `GlassNavigationBar` 悬浮玻璃底栏、Miuix `GlassTopAppBar` 顶部渐进模糊、一页显示全部课表、左右滑动切周、教师/教室首次提示与设置开关、30 分钟节流自动同步、关于页作者 starry / 圆形头像 / 反馈 QQ `2983685817` 与 Rust/Kotlin 职责说明。
- 依赖变化：新增 `top.yukonga.miuix.kmp:miuix-glass-android:0.9.5-rc06` 与 `miuix-blur-android:0.9.5-rc06`；清单增加 `<uses-sdk tools:overrideLibrary="top.yukonga.miuix.kmp.blur" />` 以支持 Android 11–12 回退。
- 作者头像：源文件缩为 256×256 JPEG，放在 `app/src/main/res/drawable-nodpi/author_avatar.jpg`（`drawable-nodpi` 避免无密度目录的 `IconLocation` 警告与系统缩放）。

验证结果：

| 检查 | 结果 |
| --- | --- |
| `cargo fmt --all -- --check` | 通过 |
| `cargo clippy --all-targets --locked -- -D warnings` | 无警告 |
| `cargo test --locked` | 17 项通过，0 项失败 |
| `:app:testDebugUnitTest` | 16 项通过：`AppStateLogicTest` 5、`FormattingTest` 9、`AutoSyncPolicyTest` 2；0 失败、0 错误 |
| `:app:lintDebug` / `:app:lintRelease` | 均为 0 个错误、7 个警告（`SecureStore.kt` 的 `ApplySharedPref` 2 条与 `UseKtx` 3 条为刻意保留；另 2 条为 `kotlinx-coroutines-android` 1.11.0 与 OkHttp 5.5.1 的依赖更新提示）；新增的 `author_avatar.jpg` 无 `IconLocation` 警告 |
| `:app:compileDebugKotlin` | 通过（仅原有 `runCatching` 返回值与 `TextField`/`VisualTransformation` 弃用警告） |
| `:app:assembleDebug` | 成功，`app-debug.apk` 为 38,394,672 字节 |
| `:app:assembleRelease` | 成功，生成已签名 `app-release.apk`（受限内存环境以降低 JVM 堆并关闭独立 Kotlin 编译器守护进程构建，`lintVitalRelease` 通过） |
| APK 清单（`aapt2 dump badging`） | 包名 `com.todaycourse.app`，versionCode `10002`，versionName `1.0.0.2.Beta`，minSdk 30，targetSdk 37，仅 `INTERNET` 与 AndroidX 内部权限，原生架构 `arm64-v8a`、`armeabi-v7a`、`x86_64` |
| 签名校验（`apksigner verify`） | 通过 v2 签名方案，证书 SHA-256 仍为 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407` |
| `zipalign -c -P 16 4` | `Verification successful` |
| 原生库对齐 | 三个 ABI 的 `libtodaycourse_core.so` LOAD 段对齐均为 `0x4000` |
| 产物内容 | APK 的 DEX 中包含 `GlassNavigationBar`、`GlassTopAppBar`、`rememberLayerBackdrop` 引用；`resources.arsc` 包含 `drawable/author_avatar` 与更新后的 `drawable/ic_launcher_foreground` |

> 未验证项：当前构建环境没有可用的 Android 设备或模拟器，本轮未做真机安装与像素走查；Android 13 以上的真实背景模糊、Android 11–12 的降级外观、动态节距在不同屏幕与字体缩放下的观感，以及真机自动同步触发与教务实际响应，均需安装后确认。

---

以下为已发布版本 `v1.0.0.0`（提交 `91da069`）的原始验证记录，保留供对照：

## 已发布版本

- 验证日期：2026-12-20
- 版本：TodayCourse `1.0.0.0`（版本代码 `10000`）
- 包名：`com.todaycourse.app`
- 最终发布 APK：`dist/TodayCourse-1.0.0.0.apk`（由 `app/build/outputs/apk/release/app-release.apk` 复制；`dist/` 被 Git 忽略，GitHub 发布附件另行上传）
- 文件大小：29,320,900 字节（约 28 MB）
- SHA-256：`8ea1d4dc4ce55dd7038310ed6168b7338b835fc89e73491b86047d6218bbd116`

## 工具链

| 组件 | 版本 |
| --- | --- |
| JDK | 21 |
| Gradle | 9.9.4 |
| Android Gradle 插件 | 9.5.3 |
| Kotlin 与 Compose 插件 | 2.5.0 |
| Compose Multiplatform | 1.13.0 |
| Miuix 界面与图标 | 0.9.5-rc06 |
| 编译 SDK | 37（次要接口级别 2） |
| 目标与最低 SDK | 37 / 30 |
| 构建工具 | 37.0.0 |
| Android NDK | 29.0.14206865 |
| Rust | 1.100.1 |

## 自动化测试

### Rust 核心

命令：

```bash
cd rust-core
cargo fmt --all -- --check
cargo clippy --all-targets --locked -- -D warnings
cargo test --locked
```

结果：格式检查通过，Clippy 无警告，单元测试 **17 项通过，0 项失败，0 项忽略，0 项过滤**。

覆盖：日期与学期规则、周次字符串解析（单双周、多段周次、全角标点归一）、课表快照与下一节课、统一认证表单解析与登录结果归类、正方课表/考试/成绩数据解析、成绩加权平均与分布统计等。

### Kotlin JVM 单元测试

命令：

```bash
./gradlew :app:testDebugUnitTest --offline
```

结果：

| 测试类 | 数量 | 失败 | 错误 |
| --- | --- | --- | --- |
| `com.todaycourse.app.data.AppStateLogicTest` | 5 | 0 | 0 |
| `com.todaycourse.app.ui.FormattingTest` | 9 | 0 | 0 |

覆盖：学期默认值、教务 `xnm/xqm` 换算、第 1 周周一回退规则、周次字符串校验、课程颜色稳定哈希、时间/日期/倒计时/同步时间格式化等。

> 说明：JVM 单测中的 `org.json` 是 Android 的桩实现，因此测试集中在纯 Kotlin 逻辑；数据编解码由 Rust 单测与编译期类型检查覆盖，未做设备端插桩测试。

## 静态检查

命令：

```bash
./gradlew :app:lintRelease --offline
./gradlew :app:lintDebug --offline
```

结果：

- `lintRelease`：**0 个错误、5 个警告**，全部位于 `SecureStore.kt`（`ApplySharedPref` 2 条、`UseKtx` 3 条）。
- `lintDebug`：**0 个错误、7 个警告**，除上述 5 条外，另含 2 条依赖新版本提示（`kotlinx-coroutines-android` 1.11.0、OkHttp 5.5.1 可用）。

保留 5 条 `SecureStore.kt` 警告是刻意的：凭据的保存、删除与清空需要同步 `commit()`，确保在关闭开关或确认删除后，返回前数据已从磁盘移除，而不是异步排队。其余静态检查项（含 Compose 命名、图标自适应与单色层）已清理。

## 本地持续集成镜像

命令（已清除代理环境变量并指向 JDK 21、Android SDK）：

```bash
scripts/ci.sh
```

结果：全部持续集成检查通过，依次通过 `cargo fmt --check`、`cargo clippy --all-targets --locked -- -D warnings`、`cargo test --locked`（17 项通过）、`scripts/build-rust.sh`（三个 ABI）、`:app:testDebugUnitTest`（14 项通过）、`:app:lintDebug`、`:app:assembleDebug`。

GitHub Actions 工作流 `.github/workflows/ci.yml` 执行同一组 Rust 与 Android 检查，并上传保留 7 天的调试版 APK 构建产物。

## 构建与产物检查

### Gradle 构建

```bash
./gradlew :app:assembleRelease --offline
```

结果：构建成功，生成已签名发布版 APK。

### APK 清单（`aapt2 dump badging`）

- 包名：`com.todaycourse.app`
- 版本代码：`10000`
- 版本名：`1.0.0.0`
- 最低 SDK：`30`
- 目标 SDK：`37`
- 应用名称：`TodayCourse`
- 声明权限：`android.permission.INTERNET`、`com.todaycourse.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`
- 原生架构：`arm64-v8a`、`armeabi-v7a`、`x86_64`

合并清单确认：`allowBackup=false`、`fullBackupContent=false`、`usesCleartextTraffic=false`、`networkSecurityConfig=@xml/network_security_config`、`dataExtractionRules=@xml/data_extraction_rules`；仅 `MainActivity` 导出为启动入口。

### 签名校验（`apksigner verify --verbose --print-certs`）

- 验证通过，采用 v2 签名方案（APK Signature Scheme v2）。
- 签名证书 SHA-256：`7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`
- 签名别名 `todaycourse`，RSA 4096，自签开发证书（`CN=TodayCourse, OU=Personal, O=TodayCourse, L=Liuzhou, ST=Guangxi, C=CN`）。

### 原生库与 16 KB 对齐

APK 内仅包含三个 ABI，且每个 ABI 均含对应 Rust 核心：

```text
lib/arm64-v8a/libtodaycourse_core.so     1,579,584 字节
lib/armeabi-v7a/libtodaycourse_core.so   1,104,608 字节
lib/x86_64/libtodaycourse_core.so        1,756,368 字节
（另有 AndroidX 自带的 libandroidx.graphics.path.so）
```

- 使用 `readelf -lW` 检查：三个 ABI 的 `libtodaycourse_core.so` 所有加载段对齐均为 `0x4000`（16 KB）。
- `zipalign -c -P 16 4 dist/TodayCourse-1.0.0.0.apk`：校验成功。
- 使用 `nm -D` 核对 8 个 JNI 导出符号 `Java_com_todaycourse_app_core_NativeCore_*` 与 Kotlin `external` 方法一一对应。
- `build.gradle.kts` 设置 `abiFilters = arm64-v8a, armeabi-v7a, x86_64`，`useLegacyPackaging = false`；已确认 APK 不含无对应核心的 `x86` 库。

### 来源检查

在 `app/src` 与 `rust-core/src` 中检索 `com.kebiao` / `kebiao`，无匹配；应用内没有参考 APK 的代码、图片或字符串资源，仅依据报告与参考应用确认了教务入口、学校作息和接口路径。

### Git 仓库规范检查

- 仓库根为 `D:\GitHub\TodayCourse`，默认分支 `main`，首次导入提交包含 73 个受控文件；发布版本 `1.0.0.0` 对应提交与标签 `v1.0.0.0`。
- `keystore.properties`、`release/todaycourse-release.jks`、`local.properties`、`dist/TodayCourse-1.0.0.0.apk`、`app/src/main/jniLibs/*/*.so` 与 `rust-core/target/` 均由 `.gitignore` 忽略，`git ls-files` 中不含私钥、密钥库、APK 或构建产物。
- `git config core.hooksPath .githooks` 已启用；`gradlew`、`scripts/build-rust.sh`、`scripts/ci.sh`、`.githooks/pre-commit` 在索引中保持 `100755` 可执行位，`gradlew.bat` 与其他文本按 `.gitattributes` 规范换行。
- 在 Windows 本机复跑 Rust 检查同样通过：`cargo fmt --check`、`cargo clippy --all-targets --locked -- -D warnings`、`cargo test --locked`（17 项通过）。
- 本机 Android SDK 当前只有 `android-37.0`、构建工具 `36.0.0`、NDK `28.2.13676358`，与项目要求的 `android-37.2`、`37.0.0`、NDK `29.0.14206865` 不一致，因此 Android Gradle 构建验证仍在 Linux 完整工具链上完成。

## 未验证项

构建环境无硬件虚拟化支持、未连接 Android 设备，因此：

- 未在真机或模拟器安装运行 APK；
- 未执行真实学号登录与教务接口端到端同步（需校园网、有效账号，且教务可能触发验证码）；
- 未进行像素级截图走查、无障碍扫描或性能测试。

以上限制不影响编译、单测、静态检查、签名、清单、16 KB 对齐与来源检查的结论，但真机首次运行仍可能需要针对设备字体缩放、输入法遮挡或教务实际返回结构做小幅修正。
