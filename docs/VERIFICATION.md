# 构建与验证记录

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