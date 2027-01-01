![TodayCourse 封面](docs/cover.png)

# TodayCourse

[![许可证：MIT](https://img.shields.io/badge/%E8%AE%B8%E5%8F%AF%E8%AF%81-MIT-yellow.svg)](LICENSE)
[![Android 11 至 17](https://img.shields.io/badge/Android-11%E8%87%B317-3DDC84?logo=android&logoColor=white)](docs/VERIFICATION.md)
[![Rust 与 Kotlin](https://img.shields.io/badge/Rust%20%2B%20Kotlin-JNI-orange)](#技术架构)

面向柳州职业技术大学学生的本地优先课表、考试与成绩应用。用 Rust 承担领域逻辑与教务数据解析，用 Kotlin 与 Jetpack Compose 构建界面，界面与大部分控件来自 [Miuix](https://github.com/compose-miuix-ui/miuix)，液态玻璃悬浮底栏基于 [Backdrop](https://github.com/Kyant0/AndroidLiquidGlass) 实现，设计方法遵循 [unslop](https://heydamir.design/unslop)。

应用只实现三件事：**课表、考试、成绩**，外加登录、设置与本地数据管理。没有云端账号、统计埋点或用户数据上传；唯一的非教务网络访问是读取公开的版本清单与更新安装包。

- 包名：`com.todaycourse.app`
- 版本：`1.0.4.0`（版本代码 `10400`；当前正式版，2026-12-31 发布）
- 支持系统：Android 11（API 30）至 Android 17（API 37）
- 原生架构：`arm64-v8a`、`armeabi-v7a`、`x86_64`
- 代码仓库：GitHub `shmilycore/TodayCourse`；Gitee 镜像 `starrycore/today-course`（应用更新优先从 Gitee 读取）
- 已发布标签：`v1.0.0.0`、`v1.0.1.0`、`v1.0.2.0`、`v1.0.2.1`、`v1.0.2.2`、`v1.0.2.3`、`v1.0.2.4`、`v1.0.3.0`、`v1.0.3.1`、`v1.0.3.2`、`v1.0.3.3`、`v1.0.3.4`、`v1.0.3.6`、`v1.0.3.8`、`v1.0.4.0`（`1.0.0.2.Beta` 至 `1.0.0.7.Beta`、`1.0.1.4.Beta` 至 `1.0.1.14.Beta` 以及 `1.0.2.1.Beta`、`1.0.2.3.Beta`、`1.0.2.5.Beta`、`1.0.2.6.Beta`、`1.0.2.7.Beta`、`1.0.2.8.Beta`、`1.0.2.9.Beta`、`1.0.2.10.Beta`、`1.0.3.1.Beta`、`1.0.3.2.Beta`、`1.0.3.3.Beta`、`1.0.3.4.Beta`、`1.0.3.5.Beta-DPP-LiquidGlass`、`1.0.3.6.Beta`、`1.0.3.7.Beta-DPP-LiquidGlass`、`1.0.3.8.Beta`、`1.0.3.9.Beta-DPP-LiquidGlass`、`1.0.3.10.Beta-DPP-LiquidGlass`、`1.0.3.11.Beta-DPP-LiquidGlass`、`1.0.3.12.Beta-DPP-LiquidGlass`、`1.0.3.13.Beta`、`1.0.3.14.Beta`、`1.0.3.15.Beta`、`1.0.3.16.Beta`、`1.0.3.17.Beta` 为未发布的本地开发版本）

## 功能

### 课表

- 7 天 × 12 节周课表显示在一页内：移除右下角悬浮添加按钮后，把底部空间还给网格，节距随屏幕可用高度自适应；所有节次仍可一屏看完。上午为第 1–5 节（`08:20–12:15`），下午为第 6–9 节（`14:30–17:40`），晚间为第 10–12 节（`19:30` 起）；左侧时间栏的分段标记与之一致，“下午”分隔显示在 `12:15` 之后、“晚间”分隔显示在 `17:40` 之后。
- 左侧节次栏不再显示节号，改为每节课的开始时间与结束时间（上午、下午、晚间仍保留分段标记）；表头标出日期与星期，今日列有浅色底。
- 周次切换按钮位于右上角：左上角为周标题、学期与日期范围（非本周时出现“回到本周”），右上角为上一周 / 下一周箭头；课程添加按钮已移除。
- 课程块文字完整显示：课程名、教师与教室不再用省略号截断，按块高和可用宽度自动选择能容纳全部文字的字号并完整换行。
- 课程配色扩展为 7 个色位：浅色主题使用粉彩底与深色文字，深色主题压暗底色并提亮课程文字，课程文字与色块对比度均高于 4.5:1；课程块左侧 3dp 色条默认隐藏，可在“设置 → 外观”开关。
- 课程块细描边：外观设置提供“在课程块周围显示描边”开关，默认关闭；开启后课程块显示一圈与课程文字同色的细描边（考试块为强调色描边），关闭后所有课程块均无描边。
- 左右切换周数：拖动与左右箭头切周都由页位置动画驱动，越过阈值给出触感提示后整页横向滑入滑出；周标题、日期副标题与“回到本周”固定在课表上方，不随课表滑动，切换周时在原位短暂淡入淡出，当前周与其它周的标题位置保持一致。
- 全局主题：共十套自然配色，排第一的是新年主题“新岁红（New Year 2027）”（暖米纸底 `#FDF8F5` + 纯白卡片、朱砂主色 `#C62828`、强调文字 `#B4232A`、七色课程块按纸面/文字/色条三层配置，顶栏多一枚带红羊几何 Logo 的「2027 新岁」小签、底栏中央多一枚红方扣金羊与两侧卷角，深色为暖墨底 `#171212`；只在选中这套主题时出现，切回其他主题立即隐藏）；默认主题为“钴蓝（Cobalt Blue）”，以清亮钴蓝为主色（浅色背景 `#F3F7FF`、强调色 `#2563EB`；深色背景 `#0F1420`、强调文字 `#90B7FF`），课程块独立搭配海蓝、湖水青、鼠尾草、靛蓝、雾紫、暖砂与雾玫瑰 7 个低饱和色位，浅色统一深蓝课程文字、深色统一浅蓝课程文字，并配各自协调的中低饱和色条；其余为晨雾青（Mist Sage）、海盐蓝（Sea Salt）、竹影（Bamboo）、燕麦米（Oat Cream）、樱粉雾（Sakura Mist）、薄荷风（Mint Breeze）、晴空（Clear Sky）、森呼吸（Forest Breath）。每套包含完整浅色与深色调色板（页面底色、卡片表面、正文与次级文字、网格线、强调色、强调浅底、强调文字、今日列及 7 个课程色位），同步应用到所有页面背景、卡片、顶栏、悬浮底栏、功能开关按键与按压反馈，并为每个主题派生可读的强调色、按压色与开关轨道色。从旧版本升级且仍使用默认“晴空”的本地状态会在首次启动时迁移到“钴蓝”，之后可随时手动切回晴空。
- 考试加入课表（可选）：在“设置 → 外观 → 在课表中显示考试”开启后，考试按日期与起止时间映射到课表节次，以强调色底色区分并显示考试时间与地点；开启课程描边时显示强调色描边。
- 教师与教室默认关闭：成功同步课表后会弹出提示询问是否开启，之后可在“设置 → 外观”里随时调整；开启后课程块与“下一节 / 正在上”提示会显示任课教师和上课教室。
- 顶部“下一节 / 正在上”提示条；课表内有一条贯穿今日列的“现在线”与圆点（08:20–21:40 之间显示），这是整个产品的标志性细节。
- 课程只读：点击课程块弹出 Miuix 半屏详情（`OverlayBottomSheet`），课程名、教师、教室、星期、节次、时间、周次与备注逐项单行显示；课表空白格不可点击，已移除添加、编辑与单门删除课程功能，课表数据来自教务同步。
- 节次时间采用学校作息：`08:20–09:00 / 09:05–09:45 / 10:05–10:45 / 10:50–11:30 / 11:35–12:15 / 14:30–15:10 / 15:15–15:55 / 16:15–16:55 / 17:00–17:40 / 19:30–20:10 / 20:15–20:55 / 21:00–21:40`。

### 考试

- 分为“未考 / 已考”两页：顶部为 Miuix 分段 Tab（选中项白底深色粗体，分栏锁定横向拖动，只有内部选中方块随点击移动），带触感反馈与列表淡入上移动画；在内容区左右滑动也可以切换两页，顶部标题与分栏保持固定，仅下方内容跟手位移并淡入淡出，竖向滚动不受影响。
- 未考按日期升序，首场考试用大日期与倒计时卡片呈现；已考按日期倒序。
- 显示考试名称、时间、地点、座位、考核方式；未提供日期或时间的条目会安静地排在后面。

### 成绩

- 加权平均分（有数字成绩的课程按学分加权）、平均绩点（按学分加权，缺少学分时退化为简单平均）、已通过学分与总学分。
- 已通过、未通过与百分制课程数量；五档分布条（90 分以上、80–89 分、70–79 分、60–69 分、60 分以下）。
- 成绩列表显示分数、学分、绩点、考核方式与学期；百分制低于 60 分的分数使用语义红色。
- 超星学习通成绩：可在成绩页通过应用内 WebView 登录学习通，仅在本机加密保存会话 Cookie 并读取当前课程成绩；可在“设置 → 数据与隐私”的登录信息区退出学习通并清除本地会话与对应成绩。

### 同步、学期与设置

- 教务登录：使用应用内 WebView 打开学校统一身份认证页面，校外网络使用 HTTPS 并通过页面校验，校园网内网地址仅提供 HTTP 时自动改用校内登录页；登录成功后只在本机加密保存会话，不保存学号密码。
- 免密自动登录：登录页会自动勾上“7 天内免登录”，让学校发一张长期票据；教务侧会话（几小时就过期）作废时只丢它、保留这张票据，打开应用先用票据静默换新会话，换不到才把上次的 Cookie 写回 WebView 再走一遍统一身份认证页面，学校仍认这张票时页面自己跳过去，不用重新输密码。
- 一次同步拉取当前学期的课表、考试与成绩；三部分互不阻塞，部分失败会保留旧数据并说明哪一项失败。
- 自动同步课表：默认开启；保存学号与密码后，在打开应用或回到前台且距上次同步超过 30 分钟时静默更新课表、考试与成绩（最多每 30 分钟一次），可在“设置 → 教务账户”关闭。
- 学期与周次：自动按日期推荐学年与学期，可手动切换秋季或春季、年份，设置第 1 周周一，前后移动一周或恢复默认。
- 外观：默认采用“钴蓝”主题（浅色页面背景 `#F3F7FF`、全局强调色 `#245FEA`；深色页面背景 `#0F1420`、强调色 `#90B7FF`）与蓝色启动图标；支持跟随系统、浅色、深色；外观二级页提供十套全局主题预览（含英文名与 7 色位色条，新岁红排在首位；默认主题为钴蓝）、“在课程块左侧显示色条”“在课程块周围显示描边”与“在课表中显示考试”开关（均默认关闭）；另提供“应用图标”二选一：`默认` 为原来的蓝底白纸课表图标（默认值），`新岁` 为朱砂红底 `#B4232A`、白纸课表加右上角羊角圆章（设计稿 C4 定稿，带 Android 13 主题图标单色蒙版）。图标由指向同一 `MainActivity` 的两个 `activity-alias` 切换（`.MainActivityDefault` / `.MainActivityNewYear`），桌面始终只有一个图标，选完立即生效、重启保持，清除本地数据恢复默认，桌面图标通常几秒内刷新。
- 设置页翻新：主页面改为“教务账户、学期与周次、外观、交互与触感、数据与隐私、关于”六个模块卡片，模块卡片与开关行带按压高亮与按压反馈；每个模块进入独立二级页，全应用共用同一个常驻 Miuix 顶栏实例，进入二级页时显示返回按钮，返回一级菜单时设置页保持原位不乱跳；进入二级页时悬浮底栏按 Miuix 玻璃动效隐藏，返回一级菜单时再带动画重新显示。
- 交互与触感：全局马达震动默认关闭，可在“设置 → 交互与触感”开启；开启后栏目切换、周次箭头与滑动阈值、打开课程详情、考试栏目切换、开关与选项、确认和删除弹窗、预测性返回结束等操作提供轻微触感，并提供“试一下触感”按钮。
- 动效：底部四个栏目切换使用横向滑动 + 淡入淡出；登录页与设置二级页采用同一套层叠一镜到底转场（底层轻微缩小、上层缩放滑入）；课程详情使用 Miuix 底部半屏弹层；Android 13 及以上支持预测性返回手势，拖动时页面跟手缩小右移，取消则回弹，松手继续完成关闭动画。
- 悬浮底栏效果：在外观页“悬浮底栏效果”里可选 `默认`（默认，与 `1.0.3.8` 完全相同的 Miuix `GlassNavigationBar` 悬浮底栏）或 `Liquid Glass`（玻璃悬浮底栏），选择保存在本地状态文件中、重启保持；无论选哪项，顶栏、页面卡片、按钮、开关、芯片、分段器、半屏弹层与弹窗都保持原 Miuix 实现。玻璃底栏依赖 `RenderEffect`（API 31 / Android 12 起才有真实模糊与折射），在 Android 11（API 30）这类不支持的机型上会自动回退成与 `默认` 完全一致的 Miuix 悬浮底栏，不会再出现“外框没画出来、图标文字浮在内容上”的情况；Android 12（API 31/32）有模糊但缺少 AGSL 实时折射，玻璃底栏仍可用、只是没有折射与色散。外观页“悬浮底栏效果”说明会按系统分支提示：Android 11 提示已自动改用默认底栏，Android 12 提示效果不完整、完整效果需要 Android 13 及以上。`Liquid Glass` 选项使用 `io.github.kyant0:backdrop:2.0.2`：底栏**外框**尺寸与默认底栏一致——左右外边距 `20dp`、栏高 `54dp`、50% 圆角胶囊、底部留白 `max(24dp, 底部导航栏/挖孔 Insets)`，外框配方为 `vibrancy` → `blur(8dp)` → `lens(24dp, 24dp)`、表面色 `themeColors.card.copy(alpha = 0.4f)`。**图标与文字直接沿用默认底栏的规格**：图标 `25dp`（走 Miuix `Icon` 的 `ContentScale.Fit`，矢量按框缩放到 25dp）、文字取 `MiuixTheme.textStyles.footnote2` 并把字号按 Miuix 规则从 `11dp` 换算成 sp（系统字体放大 ≥1.6 时切 `16dp`）、图标与文字间距 `0dp`（`LabelSpacing`），因此字形像素尺寸与位置和默认底栏逐点一致。底栏配色跟随主题：选中图标与胶囊铺底用 `colors.accent`、外框底色用 `colors.card`、未选中图标文字用 `colors.inkSoft`（与默认 Miuix 底栏同色源），切换主题或深浅色立即变色。底栏里面的**滑块**静止高 `46dp`（在 `54dp` 外框内上下各留约 `4dp` 空隙）、宽为一个槽位（栏宽减左右各 `4dp` 内边距后均分）；**按住**时鼓成 `70dp` 高、`holdScaleX = 1.12` 的稍小玻璃水滴（`holdIconScale = 1.0` 图标不额外放大、文字保持清晰不碰折射边，按住期间不提前跳页，松手吸附切页再收回）；**点击切换**时走 `animateBigDropletTo` 先同步鼓成 `76dp` 高、`iconScalePressed = 1.12` 的大水滴，弹簧取值与官方示例 `DampedDragAnimation` **逐项一致**：按压进度 `spring(1f, 1000f)`、横向缩放 `spring(0.6f, 250f)`、纵向缩放 `spring(0.7f, 250f)`、位置 `spring(1f, 1000f)`（跨 3 格约 `130ms`）；`release` 也照官方做法——不等额外停留，只等位置落进 `2.5%` 阈值就用同一组弹簧收回，所以是“按下立刻鼓成水滴 → 边鼓边飞 → 落位马上缩回胶囊”，没有悬停。唯一与官方的偏差是图标缩放复用了纵向缩放那条 250 弹簧（官方跟按压进度 1000），目的是让 `iconScale-1` 与 `scaleY-1` 严格等比、文字不会抢先进折射带（消除重影），观感一致；滑块透镜参数为 `lens(10dp*p, 12dp*p, chromaticAberration = true)`，配 `Highlight.Default`、`Shadow`、`InnerShadow` 与 `accent` 11% 铺底渐隐。`LiquidBottomTabs` 三层结构、`DampedDragAnimation`、`InteractiveHighlight`、`inspectDragGestures` 弹簧手势体系来自官方库示例（Apache-2.0）并按上述手感调校。
- 界面：悬浮玻璃质感底栏（Miuix `GlassNavigationBar`，无分割线，选中项为蓝色胶囊）；各主页面与设置页共用常驻的 Miuix `GlassTopAppBar`，随所在列表滚动出现渐变模糊与淡出层。Android 13 及以上使用真实背景模糊，Android 11–12 自动降级为渐变遮罩与半透明表面。
- 本地数据管理：可分别删除课表、考试、成绩、登录信息，或一次清空全部本地数据。
- 关于页展示作者 starry 与圆形头像、反馈 QQ `2983685817`，并列明 Rust 与 Kotlin 的职责，以及 Miuix、unslop 署名与教务入口说明；版本号从构建配置读取。
- 应用内更新检查：不使用自建服务器，版本清单位于仓库根目录 `update.json`，优先从 Gitee Raw（`gitee.com/starrycore/today-course/raw/main/update.json`，兼容 `master` 分支）读取，再回退 GitHub Raw、jsDelivr 镜像与 GitHub Releases API；APK 下载地址按 `update.json` 中 `apkUrls` 顺序尝试（Gitee Release 在前、GitHub Release 在后）。打开应用或回到前台时最多每 24 小时静默检查一次，也可在“设置 → 关于”手动检查；有新版本时弹出 Miuix 更新弹窗展示版本号、大小与更新日志，下载后校验 SHA-256、大小、包名、版本代码与签名证书，再通过 FileProvider 调起系统安装器。自动检查默认开启，可在“关于”关闭；安装未知应用的授权由系统页面处理。

## 隐私与安全

- **仅本地存储**：课表、考试、成绩、学期设置写在应用私有目录 `files/todaycourse-state.json`（原子写入，损坏时保留备份并回退）。学号与密码仅在用户主动开启“记住”时保存，使用 Android Keystore 中的 AES-256-GCM 密钥加密，密文在私有偏好设置文件中。关闭“记住”或删除登录信息会立即删除密文与 Keystore 密钥。
- **不上传云端**：没有自建服务器、统计 SDK、崩溃上报或广告 SDK。应用内网络请求只用于登录学校教务系统并读取课表、考试与成绩（触发时机仅限主动登录同步、手动同步，或开启自动同步且已保存凭据时打开应用 / 回到前台且距上次同步超过 30 分钟），以及读取公开的版本清单和更新 APK；更新检查只发送普通 GET 请求，不包含学号、设备标识或其他用户数据。
- **域名白名单**：教务 OkHttp 客户端只允许访问 `authserver.lzzy.net` 与 `zfjw.lzzy.net`，系统级关闭明文流量，只对这两个学校域名放行 HTTP（学校现有入口为 HTTP）；重定向逐跳校验主机，最多 8 跳。更新客户端只访问代码中固定的 HTTPS 版本清单地址（`gitee.com`、`raw.githubusercontent.com`、`cdn.jsdelivr.net`、`api.github.com`），并只接受清单中 `https://` 的 APK 地址（Gitee / GitHub Release 下载域名）。
- **系统备份关闭**：`allowBackup=false`、`fullBackupContent=false`、`dataExtractionRules` 将云备份与设备迁移全部排除，避免本地数据被系统上传到云端备份。
- **最小权限**：声明 `INTERNET` 与 `REQUEST_INSTALL_PACKAGES`（仅用于在用户确认后调起系统安装器安装下载的更新包，应用不会静默安装）；FileProvider 为 `exported=false`、仅授予临时读取权限。合并清单中的 `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` 是 AndroidX 自动生成的签名级内部权限，不向用户申请。
- **用户可删**：设置页提供逐项删除和“删除全部本地数据”，后者会清空状态文件、临时文件、损坏备份、凭据偏好文件、Keystore 密钥与已下载的更新包。

详见 [docs/SECURITY.md](docs/SECURITY.md)；如何私下报告漏洞见 [SECURITY.md](SECURITY.md)。

## 技术架构

```text
┌──────────────────────────────────────────────┐
│ Kotlin · Jetpack Compose · Miuix             │
│ 课表 / 考试 / 成绩 / 设置 / 登录              │
└───────────────┬──────────────────────────────┘
                │ AppController（单例状态与操作）
    ┌───────────┼───────────────────┬───────────────────┐
    ▼           ▼                   ▼                   ▼
AppStateStore  SecureStore       JwcClient          NativeCore（JNI）
明文 JSON 状态  Keystore 密文      OkHttp + 统一认证/正方 │
    │                               │                 ▼
    │                               │        ┌──────────────────────┐
    │                               └───────▶│ Rust todaycourse_core│
    │                                        │ 周次 · 课表快照       │
    │                                        │ 统一认证 · 正方解析 · 统计 │
    │                                        │ JNI 边界              │
    └────────────────────────────────────────┴───────────────────────┘
```

- **Rust（`rust-core`）**：`weeks` 解析周次字符串、计算当前周与课程活跃；`schedule` 生成指定周的课程快照、下一节课与考试列表；`cas` 解析统一身份认证表单并归类登录结果；`jwc` 解析正方课表、考试、成绩数据并生成成绩统计；`jni_bridge` 暴露 8 个 JNI 入口。纯逻辑部分有 17 个单元测试。
- **Kotlin（`app`）**：
  - `core/`：JNI 声明、带错误兜底的 `CoreJson`、数据模型。
  - `data/`：状态编解码与持久化、凭据加密、教务 HTTP 客户端、更新检查/下载/校验安装（`Update.kt`）、应用控制器。
  - `ui/`：Miuix 组件、主题、课表自绘画布、课程半屏详情、考试、成绩、设置、登录、更新弹窗（`UpdateDialog.kt`）与根导航。
- **JNI 失败不崩溃**：Kotlin 侧所有 JNI 调用经 `SafeNative` 包裹，动态库缺失或解析异常时返回中文错误对象而不是让进程退出。
- **构建**：Gradle 9.9.4、Android Gradle 插件 9.5.3、Kotlin 2.5.0，Miuix `0.9.5-rc06`（含 `miuix-glass-android` 与 `miuix-blur-android`），Compose Multiplatform 1.13.0，JDK 21（字节码目标 Java 17）。

更多设计见 [docs/DESIGN.md](docs/DESIGN.md)，教务接口与同步规则见 [docs/SYNC.md](docs/SYNC.md)。

## 安装

从 GitHub 发布页（或本地 `dist/` 目录）取得 `TodayCourse-1.0.4.0.apk`，传到 Android 手机后安装，或使用 adb：

```bash
adb install -r dist/TodayCourse-1.0.4.0.apk
```

首次打开进入课表。到“设置 → 教务账户”或空态页的“从教务同步”，在应用内的学校统一身份认证页面登录，即可拉取当前学期数据；应用不提供手动添加或编辑课程。

> 仓库不包含签名密钥：`keystore.properties`、`*.jks`、`local.properties`、APK、构建目录和生成的 `.so` 都已写入 `.gitignore`。公开的二进制包应通过 GitHub 发布页发布，并在发布说明中附上 SHA-256。

## 从源码构建

### 环境

- JDK 21
- Android SDK：平台 `android-37.2`、构建工具 `37.0.0`、平台工具
- Android NDK `29.0.14206865`
- Rust 工具链与目标：`rustup target add aarch64-linux-android armv7-linux-androideabi x86_64-linux-android`

在项目根创建 `local.properties`（已被 Git 忽略）指向本机 SDK，或设置 `ANDROID_HOME`；`JAVA_HOME` 指向 JDK 21。Windows 上可直接运行 `gradlew.bat`，脚本可通过 Git Bash 或适用于 Linux 的 Windows 子系统执行。

```properties
# local.properties
sdk.dir=/absolute/path/to/android-sdk
```

### 1. 构建 Rust 核心

```bash
ANDROID_HOME=/path/to/android-sdk scripts/build-rust.sh
```

脚本使用 NDK API 30 交叉编译三个目标，并以 `-Wl,-z,max-page-size=16384` 链接，使所有加载段按 16 KB 对齐（适配 Android 15 及以上的 16 KB 页设备）；产物复制到 `app/src/main/jniLibs/<abi>/libtodaycourse_core.so`。

```bash
cd rust-core
cargo fmt --all -- --check
cargo clippy --all-targets --locked -- -D warnings
cargo test --locked                 # 17 项通过
```

### 2. 构建 Android 应用

```bash
# 先清除可能干扰 Gradle 或 OkHttp 的代理环境变量
export JAVA_HOME=/path/to/jdk21
export ANDROID_HOME=/path/to/android-sdk

./gradlew :app:testDebugUnitTest :app:assembleDebug
./gradlew :app:assembleRelease
```

- 调试版 APK：`app/build/outputs/apk/debug/app-debug.apk`（未签名或使用调试签名，仅用于开发）。
- 发布版 APK：`app/build/outputs/apk/release/app-release.apk`。签名配置来自环境变量 `TODAYCOURSE_KEYSTORE_FILE`、`TODAYCOURSE_KEYSTORE_PASSWORD`、`TODAYCOURSE_KEY_ALIAS`、`TODAYCOURSE_KEY_PASSWORD`，或复制 `keystore.properties.example` 为 `keystore.properties` 后填写；两者都没有时产出未签名包。
- 单元测试：`app/src/test` 共 48 个 JVM 测试（状态逻辑 11 个、格式与校验 13 个、自动同步策略 2 个、教务会话编码与 Cookie 合并 5 个、教务登录地址协议选择 3 个、教务周次表解析 4 个、更新版本比较/24 小时节流/清单源顺序与下载进度计算 6 个、主题色板与对比度/应用图标默认值与别名状态 4 个）。
- 静态检查：`lintDebug` 为 0 个错误、24 个警告（`UseKtx` 12、`NewerVersionAvailable` 6、`ApplySharedPref` 4、`ModifierFactoryExtensionFunction` 1、`ModifierParameter` 1；其中 `ApplySharedPref` 来自 `SecureStore` 刻意使用同步 `commit()` 的提示；警告基线随之记录）。
- 一键本地持续集成：`scripts/ci.sh`（与 GitHub Actions 相同的检查顺序；只跑 Rust 可加 `--rust-only`）。
- 发布新版本时：构建并签名 release APK，分别上传到 Gitee Releases（`starrycore/today-course`）与 GitHub Releases（`shmilycore/TodayCourse`，附件名与 `dist/` 一致），然后运行 `scripts/generate-update-manifest.sh dist/TodayCourse-<versionName>.apk <versionCode> <versionName>` 生成 `update.json`（默认把 Gitee 下载地址放在 `apkUrls` 第一位；设 `GITEE_REPO=none` 可只发布 GitHub 地址），再把 `update.json` 与代码同步推送到 Gitee 的 `main`（或 `master`）分支和 GitHub `main`；应用更新检查会优先读取 Gitee。

### 3. 生成签名密钥（可选，自行发布时）

```bash
mkdir -p release
keytool -genkeypair -v -keystore release/todaycourse-release.jks \
  -alias todaycourse -keyalg RSA -keysize 4096 -validity 10000 \
  -dname "CN=TodayCourse, OU=Personal, O=TodayCourse, L=Liuzhou, ST=Guangxi, C=CN"
```

把输出路径、别名与密码写入 `keystore.properties`（可从 `keystore.properties.example` 复制），或在本地与持续集成环境中设置上面四个 `TODAYCOURSE_*` 环境变量。`keystore.properties` 与 `*.jks` 已被 `.gitignore` 和 `.githooks/pre-commit` 拦截，**永远不要提交**；本地用于 Beta 构建的开发密钥也不会随仓库发布。

## 验证情况

| 项目 | 结果 |
| --- | --- |
| Rust 单元测试 | 17 项通过 |
| Kotlin JVM 单元测试 | 48 项通过（11 + 2 + 3 + 5 + 4 + 6 + 13 + 4） |
| `cargo fmt --check` 与 `cargo clippy -D warnings` | 通过 |
| `lintDebug` | 0 个错误、24 个警告 |
| `assembleDebug` / `assembleRelease` | 均成功；正式版 `1.0.4.0` release APK 为 31,291,100 字节，SHA-256 `6fe221952c484b8648f16fb720cf7c6105c8d8db6020c00e3c234b0d1a1e3991` |
| APK 签名校验 | `apksigner verify` 通过（v2 方案），证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407` |
| 原生库对齐 | 三个 ABI 的 `libtodaycourse_core.so` 加载段对齐均为 `0x4000`，APK `zipalign -c -P 16 4` 通过 |
| 清单与权限 | 包名 `com.todaycourse.app`，版本 `1.0.4.0`（版本代码 `10400`），minSdk 30，targetSdk 37，`INTERNET` + `REQUEST_INSTALL_PACKAGES`（及 AndroidX 内部权限），`FileProvider` `exported=false`、authority `com.todaycourse.app.fileprovider`，已声明 `enableOnBackInvokedCallback="true"` |
| 代码来源 | `app/src` 与 `rust-core/src` 中无参考应用包名或代码引用；未复用参考 APK 的代码与资源 |

> 上表记录 `1.0.4.0` 正式版的构建结果；该版本新增液态玻璃悬浮底栏（外观页“悬浮底栏效果”可选 `默认` / `Liquid Glass`）、第 10 套主题“新岁红”与顶栏红羊小签 / 底栏方扣装饰、外观页可选应用图标“默认 / 新岁”，并把课表时间线“下午”分隔移到 `12:15` 之后、外观页“界面效果”改名“悬浮底栏效果”、成绩页教务成绩说明改为“也可以在上方同步学习通的线上课程成绩”、关于页去掉“已更新 N 个版本”计数。Android 13 模拟器已安装正式版 release APK，走查两种底栏切换与尺寸、十套主题与新岁红装饰、外观页标题对齐、关于页与成绩页文案，以及覆盖安装后应用图标“默认 / 新岁”的切换与重启保持。完整验证记录见 [docs/VERIFICATION.md](docs/VERIFICATION.md)。

### 已知限制与未验证项

- **验证范围**：`1.0.2.0` 在 Android 17（API 37）模拟器上完成课表、考试、成绩、设置与关于页的主流程走查（含切周手势与箭头、考试页点击与左右滑动切换、设置二级页进出、周标题位置像素测量等）；`1.0.2.1` 在 Android 11–17 模拟器上验证了学习通登录页与“验证码登录”子页显示正常（Android 11 另以 release 包复测）；`1.0.2.2` 在 Android 11 与 Android 17 模拟器上验证了教务 WebView 能通过校外网络页面校验并显示统一身份认证表单（Android 17 以 release 包复测）；`1.0.2.3` 在 Android 17 模拟器上安装启动正式版 APK 并确认关于页显示 `1.0.2.3`，后台下载入口、后台下载中弹窗、关于页状态与强杀重启任务恢复由同代码的 `1.0.2.3.Beta` / 临时测试包验证；`1.0.2.4` 在 Android 17 模拟器上以正式版 APK 分别配置公网 DNS（`223.5.5.5,119.29.29.29`）与校园内部 DNS（`10.88.87.88,10.88.87.89`）验证教务登录页：前者加载 HTTPS 统一身份认证页，后者自动切换 HTTP 并加载校内“柳州职业技术学院”登录页，同时确认关于页显示 `1.0.2.4`；`1.0.3.0` 汇总 `1.0.2.5.Beta` 至 `1.0.2.10.Beta` 的改动，开发阶段已在 Android 17 模拟器走查九套全局主题浅/深色、钴蓝课程配色、旧默认晴空迁移为钴蓝、外观页开关顺序与考试页/成绩页改动，发布前又以正式版 APK 确认钴蓝浅色课表、外观页开关顺序、设置页与页脚显示 `1.0.3.0` 正常；`1.0.3.1` 在 Android 17 模拟器上以正式版 APK 用真实学号走通统一身份认证登录（登录页自动识别会话并收尾，不再停在已登录页面），同步 54 门课与 3 场考试，强杀重启后仍保持登录、无需手动点“登录并同步”，设置页与关于页显示 `1.0.3.1`；`1.0.3.2` 在 Android 17 模拟器上以正式版 APK 用真实学号同步 54 门课与 3 场考试，确认设置页“第 1 周起始 9月3日 周四 / 今天是第 17 周 / 教务课表：第 1 周 9月3日 – 9月6日 · 当前第 17 周”、课表仍落在第 17 周（12 月 21 日 – 12 月 27 日）并显示三场考试，切春季显示本地推算的 3 月 1 日、切回秋季恢复教务日期；`1.0.4.0` 在 Android 13（API 33）模拟器上以正式版 release APK 走查两种底栏切换与尺寸对称、十套主题与新岁红装饰（无上缘细线、返回无半截帧）、外观页“悬浮底栏效果”“主题配色”左对齐、关于页去掉版本计数、成绩页文案，以及覆盖安装后应用图标“默认 / 新岁”切换与重启保持，并实装确认关于页显示 `1.0.4.0`。真实学号登录学习通、真机上的玻璃模糊与马达触感仍需安装后确认。
- **验证码**：教务统一身份认证页面出现验证码时可直接在应用内网页中填写；学习通登录验证码由其自身网页处理。
- **单一教务入口**：仅适配报告中的柳州职业技术大学统一认证与正方教务接口（`authserver.lzzy.net`、`zfjw.lzzy.net`）；学校升级系统或更换域名时需要更新。
- **明文 HTTP**：统一身份认证登录页在公网通过 HTTPS 加载，但校园网 DNS 返回的校内私有认证入口（如 `10.88.83.60`）仅提供 HTTP，应用会自动切换校内 HTTP 登录页；正方教务数据接口同样仍为 HTTP。应用将明文放行限制在这两个学校域名，在不可信网络上使用仍存在链路被窃听的风险。
- **玻璃与模糊的版本差异**：`Liquid Glass` 依赖 `RenderEffect`（API 31 / Android 12 起），因此在 Android 11 上选择 `Liquid Glass` 会自动改用与 `默认` 相同的 Miuix 悬浮底栏（外观页会写明原因），不会出现无外框的半透明底栏；Android 12 有模糊但没有 AGSL 实时折射，底栏仍显示玻璃材质、只是缺折射与色散，观感比 Android 13+ 略平，外观页会写一行提示说明效果不完整。
- **Liquid Glass（`1.0.3.13.Beta`）**：默认底栏保留为默认选项，外观页“悬浮底栏效果”可在 `默认` 与 `Liquid Glass` 间来回切换并重启保持（已在 Android 13 模拟器往返实测默认 Miuix 底栏与玻璃底栏均正常显示，最终停留在浅色 + 钴蓝 + Liquid Glass）。玻璃底栏外框尺寸、高度与默认底栏一致（左右 `20dp`、栏高 `54dp`），**图标与文字大小也完全一致**（`25dp` 图标 + `footnote2` 文字、间距 `0dp`；实测“考试/成绩”图标墨迹高 `46px`、文字墨迹高 `26px`，与默认底栏完全相同）；内部滑块静止高 `46dp`（上下各留约 `4dp` 空隙）；按住水滴缩小到 `70dp` 高（`scaleX=1.12`、图标 `1.0` 倍不放大），图标文字清晰无重影；点击切换鼓成 `76dp` 高（`iconScale=1.12`）大水滴，动作节奏与官方示例录屏 1:1：按压进度 `spring(1f, 1000f)`、横向缩放 `spring(0.6f, 250f)`、纵向缩放 `spring(0.7f, 250f)`、位置 `spring(1f, 1000f)`（约 `130ms` 跨 3 格），落位进 `2.5%` 阈值即用同一组弹簧收回，不额外停留；图标缩放复用纵向缩放那条弹簧以保证等比、无重影；底栏配色已改为跟随主题 `colors.accent` / `colors.card` / `colors.inkSoft`，实测钴蓝、樱粉雾浅色与深色模式下选中图标、胶囊底色与底栏深浅均随主题变化。单测、Lint 0 错误、R8 release 构建通过。真机帧率与手感仍需真机安装后实际体验确认（模拟器 OpenGL 翻译层对多层离屏 RenderEffect 合成较慢，录屏抽帧不等于真机帧率）。
- **触感与动效需真机确认**：马达震动的具体强弱取决于手机马达与系统触感设置；预测性返回跟手动画仅在支持手势导航的 Android 13+ / 15+ 设备上完整呈现，Android 11–12 为普通返回；本轮未做真机手势与性能走查。
- **课表文字自适应**：课程块会在固定块高内自动缩小字号以完整显示全部文字，极端密集的 1 节课程（长课名 + 教师 + 教室）字号会接近下限；建议安装后在 360dp 窄屏与系统大字体下确认观感。
- **应用内更新安装流程未在真机验证**：下载进度、未知来源授权页跳转、FileProvider 调起系统安装器与签名校验失败提示只经过编译、单元测试与代码审查。`v1.0.0.0`、`v1.0.1.0`、`v1.0.2.0`～`v1.0.2.4`、`v1.0.3.0`、`v1.0.3.1`、`v1.0.3.2`、`v1.0.3.3`、`v1.0.3.4`、`v1.0.3.6`、`v1.0.3.8` 与 `v1.0.4.0` 已同步发布到 Gitee 与 GitHub，`update.json` 已随 `v1.0.4.0` 更新；应用更新检查会依次尝试 Gitee Raw（`main` / `master`）、GitHub Raw、jsDelivr 与 GitHub Releases API，若所有源均不可达自动检查会静默失败并保留手动重试。
- **功能范围**：按需求只含课表、考试、成绩与应用内更新；没有提醒通知、桌面小组件、导入导出或跨设备同步。

## 目录结构

```text
TodayCourse/
├── .github/
│   ├── workflows/ci.yml         GitHub Actions：Rust 与 Android 测试、静态检查、调试版构建
│   ├── ISSUE_TEMPLATE/          Issue 表单
│   ├── pull_request_template.md 合并请求模板
│   └── dependabot.yml           依赖更新配置
├── .githooks/pre-commit         阻止密钥、APK、生成库被提交
├── .editorconfig / .gitattributes / .gitignore
├── app/                         Android 应用模块
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/todaycourse/app/
│       │   │   ├── MainActivity.kt / TodayCourseApplication.kt
│       │   │   ├── core/        NativeCore · CoreJson · Models
│       │   │   ├── data/        AppStateStore · SecureStore · JwcClient · Update · AppController
│       │   │   └── ui/          TodayCourseApp · Schedule/Exams/Grades/Settings/Login/UpdateDialog/...
│       │   ├── jniLibs/         本地构建生成的 .so（Git 忽略）
│       │   └── res/             主题、图标、网络安全、备份规则与 FileProvider 路径
│       └── test/                48 个 JVM 单测
├── rust-core/                   Rust 领域核心与 JNI（含 Cargo.lock 与单测）
├── scripts/
│   ├── build-rust.sh            NDK 交叉编译脚本（API 30，16 KB 对齐）
│   ├── ci.sh                    本地持续集成镜像脚本
│   └── generate-update-manifest.sh  根据 APK 与 CHANGELOG 生成仓库根 update.json
├── docs/                        设计 · 安全 · 同步 · 验证文档
├── update.json                  应用更新版本清单（GitHub Raw / jsDelivr 读取）
├── keystore.properties.example  签名配置示例（真实配置被 Git 忽略）
├── CHANGELOG.md                 更新记录
├── CONTRIBUTING.md / CODE_OF_CONDUCT.md / SECURITY.md
├── THIRD_PARTY_NOTICES.md       第三方组件与署名
├── LICENSE                      MIT 许可证
└── README.md
```

## 参与贡献与安全

- 贡献流程、分支与提交规范、本地检查命令见 [CONTRIBUTING.md](CONTRIBUTING.md)。
- 漏洞报告请按 [SECURITY.md](SECURITY.md) 私下提交，不要在公开 Issue 中粘贴真实凭据或漏洞细节。
- 变更记录见 [CHANGELOG.md](CHANGELOG.md)。
- 仓库采用 MIT 许可证；第三方组件与署名见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。

## 设计与署名

- 界面组件：[Miuix](https://github.com/compose-miuix-ui/miuix) `0.9.5-rc06`，Apache 2.0 许可证。
- 液态玻璃悬浮底栏：[Backdrop](https://github.com/Kyant0/AndroidLiquidGlass)（`io.github.kyant0:backdrop` `2.0.2`），Apache 2.0 许可证。
- 设计方法：**unslop by @heydamir**（[Damir Sokolovsky](https://x.com/heydamir)，[heydamir.design/unslop](https://heydamir.design/unslop)），CC BY 4.0。
- 产品范围参考市面上多数课表产品。
- 教务协议参考柳州职业技术大学的教务系统。
- TodayCourse 的代码、界面、图标和文案均为原创编写，未复制参考应用的代码或资源。
