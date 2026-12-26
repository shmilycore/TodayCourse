# TodayCourse

[![许可证：MIT](https://img.shields.io/badge/%E8%AE%B8%E5%8F%AF%E8%AF%81-MIT-yellow.svg)](LICENSE)
[![Android 11 至 17](https://img.shields.io/badge/Android-11%E8%87%B317-3DDC84?logo=android&logoColor=white)](docs/VERIFICATION.md)
[![Rust 与 Kotlin](https://img.shields.io/badge/Rust%20%2B%20Kotlin-JNI-orange)](#技术架构)

面向柳州职业技术大学学生的本地优先课表、考试与成绩应用。用 Rust 承担领域逻辑与教务数据解析，用 Kotlin 与 Jetpack Compose 构建界面，全部外观与控件来自 [Miuix](https://github.com/compose-miuix-ui/miuix)，设计方法遵循 [unslop](https://heydamir.design/unslop)。

应用只实现三件事：**课表、考试、成绩**，外加登录、设置与本地数据管理。没有云端账号、统计埋点或用户数据上传；唯一的非教务网络访问是读取公开的版本清单与更新安装包。

- 包名：`com.todaycourse.app`
- 版本：`1.0.3.8`（版本代码 `10308`；当前正式版）
- 支持系统：Android 11（API 30）至 Android 17（API 37）
- 原生架构：`arm64-v8a`、`armeabi-v7a`、`x86_64`
- 代码仓库：GitHub `shmilycore/TodayCourse`；Gitee 镜像 `starrycore/today-course`（应用更新优先从 Gitee 读取）
- 已发布标签：`v1.0.0.0`、`v1.0.1.0`、`v1.0.2.0`、`v1.0.2.1`、`v1.0.2.2`、`v1.0.2.3`、`v1.0.2.4`、`v1.0.3.0`、`v1.0.3.1`、`v1.0.3.2`、`v1.0.3.3`、`v1.0.3.4`、`v1.0.3.6`、`v1.0.3.8`（`1.0.0.2.Beta` 至 `1.0.0.7.Beta`、`1.0.1.4.Beta` 至 `1.0.1.14.Beta` 以及 `1.0.2.1.Beta`、`1.0.2.3.Beta`、`1.0.2.5.Beta`、`1.0.2.6.Beta`、`1.0.2.7.Beta`、`1.0.2.8.Beta`、`1.0.2.9.Beta`、`1.0.2.10.Beta`、`1.0.3.1.Beta`、`1.0.3.2.Beta`、`1.0.3.3.Beta`、`1.0.3.4.Beta`、`1.0.3.6.Beta`、`1.0.3.8.Beta` 为未发布的本地开发版本）

## 功能

### 课表

- 7 天 × 12 节周课表显示在一页内：移除右下角悬浮添加按钮后，把底部空间还给网格，节距随屏幕可用高度自适应；所有节次仍可一屏看完。上午为第 1–4 节，下午为第 5–9 节（含 17:00–17:40），晚间为第 10–12 节（19:30 起）。
- 左侧节次栏不再显示节号，改为每节课的开始时间与结束时间（上午、下午、晚间仍保留分段标记）；表头标出日期与星期，今日列有浅色底。
- 周次切换按钮位于右上角：左上角为周标题、学期与日期范围（非本周时出现“回到本周”），右上角为上一周 / 下一周箭头；课程添加按钮已移除。
- 课程块文字完整显示：课程名、教师与教室不再用省略号截断，按块高和可用宽度自动选择能容纳全部文字的字号并完整换行。
- 课程配色扩展为 7 个色位：浅色主题使用粉彩底与深色文字，深色主题压暗底色并提亮课程文字，课程文字与色块对比度均高于 4.5:1；课程块左侧 3dp 色条默认隐藏，可在“设置 → 外观”开关。
- 课程块细描边：外观设置提供“在课程块周围显示描边”开关，默认关闭；开启后课程块显示一圈与课程文字同色的细描边（考试块为强调色描边），关闭后所有课程块均无描边。
- 左右切换周数：拖动与左右箭头切周都由页位置动画驱动，越过阈值给出触感提示后整页横向滑入滑出；周标题、日期副标题与“回到本周”固定在课表上方，不随课表滑动，切换周时在原位短暂淡入淡出，当前周与其它周的标题位置保持一致。
- 全局主题：共九套自然配色，新增默认主题“钴蓝（Cobalt Blue）”，以清亮钴蓝为主色（浅色背景 `#F3F7FF`、强调色 `#2563EB`；深色背景 `#0F1420`、强调文字 `#90B7FF`），课程块独立搭配海蓝、湖水青、鼠尾草、靛蓝、雾紫、暖砂与雾玫瑰 7 个低饱和色位，浅色统一深蓝课程文字、深色统一浅蓝课程文字，并配各自协调的中低饱和色条；其余为晨雾青（Mist Sage）、海盐蓝（Sea Salt）、竹影（Bamboo）、燕麦米（Oat Cream）、樱粉雾（Sakura Mist）、薄荷风（Mint Breeze）、晴空（Clear Sky）、森呼吸（Forest Breath）。每套包含完整浅色与深色调色板（页面底色、卡片表面、正文与次级文字、网格线、强调色、强调浅底、强调文字、今日列及 7 个课程色位），同步应用到所有页面背景、卡片、顶栏、悬浮底栏、功能开关按键与按压反馈，并为每个主题派生可读的强调色、按压色与开关轨道色。从旧版本升级且仍使用默认“晴空”的本地状态会在首次启动时迁移到“钴蓝”，之后可随时手动切回晴空。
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
- 外观：默认采用“钴蓝”主题（浅色页面背景 `#F3F7FF`、全局强调色 `#245FEA`；深色页面背景 `#0F1420`、强调色 `#90B7FF`）与蓝色启动图标；支持跟随系统、浅色、深色；外观二级页提供九套全局主题预览（含英文名与 7 色位色条，钴蓝排在首位）、“在课程块左侧显示色条”“在课程块周围显示描边”与“在课表中显示考试”开关（均默认关闭）。
- 设置页翻新：主页面改为“教务账户、学期与周次、外观、交互与触感、数据与隐私、关于”六个模块卡片，模块卡片与开关行带按压高亮与按压反馈；每个模块进入独立二级页，全应用共用同一个常驻 Miuix 顶栏实例，进入二级页时显示返回按钮，返回一级菜单时设置页保持原位不乱跳；进入二级页时悬浮底栏按 Miuix 玻璃动效隐藏，返回一级菜单时再带动画重新显示。
- 交互与触感：全局马达震动默认关闭，可在“设置 → 交互与触感”开启；开启后栏目切换、周次箭头与滑动阈值、打开课程详情、考试栏目切换、开关与选项、确认和删除弹窗、预测性返回结束等操作提供轻微触感，并提供“试一下触感”按钮。
- 动效：底部四个栏目切换使用横向滑动 + 淡入淡出；登录页与设置二级页采用同一套层叠一镜到底转场（底层轻微缩小、上层缩放滑入）；课程详情使用 Miuix 底部半屏弹层；Android 13 及以上支持预测性返回手势，拖动时页面跟手缩小右移，取消则回弹，松手继续完成关闭动画。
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

从 GitHub 发布页（或本地 `dist/` 目录）取得 `TodayCourse-1.0.3.2.apk`，传到 Android 手机后安装，或使用 adb：

```bash
adb install -r dist/TodayCourse-1.0.3.2.apk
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
- 单元测试：`app/src/test` 共 41 个 JVM 测试（状态逻辑 9 个、格式与校验 12 个、自动同步策略 2 个、教务会话编码与 Cookie 合并 5 个、教务登录地址协议选择 3 个、教务周次表解析 4 个、更新版本比较、24 小时节流、清单源顺序与下载进度计算 6 个）。
- 静态检查：`lintDebug` 为 0 个错误、18 个警告（包含 `SecureStore` 刻意使用同步 `commit()` 的提示与依赖版本提示；警告基线随之记录）。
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
| Kotlin JVM 单元测试 | 40 项通过（9 + 2 + 4 + 3 + 4 + 6 + 12） |
| `cargo fmt --check` 与 `cargo clippy -D warnings` | 通过 |
| `lintDebug` | 0 个错误、18 个警告 |
| `assembleDebug` / `assembleRelease` | 均成功；正式版 `1.0.3.2` release APK 为 30,960,492 字节，SHA-256 `2ebb1bb32f086c7aa2f66ee8a28d697f762c77f6c1259ea1088ac0b16a78d34d` |
| APK 签名校验 | `apksigner verify` 通过（v2 方案），证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407` |
| 原生库对齐 | 三个 ABI 的 `libtodaycourse_core.so` 加载段对齐均为 `0x4000`，APK `zipalign -c -P 16 4` 通过 |
| 清单与权限 | 包名 `com.todaycourse.app`，版本 `1.0.3.2`（版本代码 `10302`），minSdk 30，targetSdk 37，`INTERNET` + `REQUEST_INSTALL_PACKAGES`（及 AndroidX 内部权限），`FileProvider` `exported=false`、authority `com.todaycourse.app.fileprovider`，已声明 `enableOnBackInvokedCallback="true"` |
| 代码来源 | `app/src` 与 `rust-core/src` 中无参考应用包名或代码引用；未复用参考 APK 的代码与资源 |

> 上表记录 `1.0.3.2` 正式版的构建结果；该版本把学期周次改为直接读教务“按周次课表”页给出的周次日期表（第 1 周以教务的起始日为准，例如 2026 秋季为 9 月 3 日），修好切换学期后周次错位与启动自动登录失效两个问题，设置页“学期与周次”新增“第 1 周起始”与教务来源说明。Android 17 模拟器已安装正式版 release APK，用真实学号同步 54 门课与 3 场考试后显示“第 1 周 9月3日 周四 / 今天是第 17 周 / 教务课表：第 1 周 9月3日 – 9月6日 · 当前第 17 周”，切春季回落到本地 3 月 1 日、切回秋季恢复教务日期。完整验证记录见 [docs/VERIFICATION.md](docs/VERIFICATION.md)。

### 已知限制与未验证项

- **验证范围**：`1.0.2.0` 在 Android 17（API 37）模拟器上完成课表、考试、成绩、设置与关于页的主流程走查（含切周手势与箭头、考试页点击与左右滑动切换、设置二级页进出、周标题位置像素测量等）；`1.0.2.1` 在 Android 11–17 模拟器上验证了学习通登录页与“验证码登录”子页显示正常（Android 11 另以 release 包复测）；`1.0.2.2` 在 Android 11 与 Android 17 模拟器上验证了教务 WebView 能通过校外网络页面校验并显示统一身份认证表单（Android 17 以 release 包复测）；`1.0.2.3` 在 Android 17 模拟器上安装启动正式版 APK 并确认关于页显示 `1.0.2.3`，后台下载入口、后台下载中弹窗、关于页状态与强杀重启任务恢复由同代码的 `1.0.2.3.Beta` / 临时测试包验证；`1.0.2.4` 在 Android 17 模拟器上以正式版 APK 分别配置公网 DNS（`223.5.5.5,119.29.29.29`）与校园内部 DNS（`10.88.87.88,10.88.87.89`）验证教务登录页：前者加载 HTTPS 统一身份认证页，后者自动切换 HTTP 并加载校内“柳州职业技术学院”登录页，同时确认关于页显示 `1.0.2.4`；`1.0.3.0` 汇总 `1.0.2.5.Beta` 至 `1.0.2.10.Beta` 的改动，开发阶段已在 Android 17 模拟器走查九套全局主题浅/深色、钴蓝课程配色、旧默认晴空迁移为钴蓝、外观页开关顺序与考试页/成绩页改动，发布前又以正式版 APK 确认钴蓝浅色课表、外观页开关顺序、设置页与页脚显示 `1.0.3.0` 正常；`1.0.3.1` 在 Android 17 模拟器上以正式版 APK 用真实学号走通统一身份认证登录（登录页自动识别会话并收尾，不再停在已登录页面），同步 54 门课与 3 场考试，强杀重启后仍保持登录、无需手动点“登录并同步”，设置页与关于页显示 `1.0.3.1`；`1.0.3.2` 在 Android 17 模拟器上以正式版 APK 用真实学号同步 54 门课与 3 场考试，确认设置页“第 1 周起始 9月3日 周四 / 今天是第 17 周 / 教务课表：第 1 周 9月3日 – 9月6日 · 当前第 17 周”、课表仍落在第 17 周（12 月 21 日 – 12 月 27 日）并显示三场考试，切春季显示本地推算的 3 月 1 日、切回秋季恢复教务日期。真实学号登录学习通、真机上的玻璃模糊与马达触感仍需安装后确认。
- **验证码**：教务统一身份认证页面出现验证码时可直接在应用内网页中填写；学习通登录验证码由其自身网页处理。
- **单一教务入口**：仅适配报告中的柳州职业技术大学统一认证与正方教务接口（`authserver.lzzy.net`、`zfjw.lzzy.net`）；学校升级系统或更换域名时需要更新。
- **明文 HTTP**：统一身份认证登录页在公网通过 HTTPS 加载，但校园网 DNS 返回的校内私有认证入口（如 `10.88.83.60`）仅提供 HTTP，应用会自动切换校内 HTTP 登录页；正方教务数据接口同样仍为 HTTP。应用将明文放行限制在这两个学校域名，在不可信网络上使用仍存在链路被窃听的风险。
- **玻璃与模糊的版本差异**：Android 13 及以上才启用真实背景模糊；Android 11–12 使用渐变遮罩与半透明表面回退。本轮未在真机验证玻璃层在低端机上的滚动性能与像素观感。
- **触感与动效需真机确认**：马达震动的具体强弱取决于手机马达与系统触感设置；预测性返回跟手动画仅在支持手势导航的 Android 13+ / 15+ 设备上完整呈现，Android 11–12 为普通返回；本轮未做真机手势与性能走查。
- **课表文字自适应**：课程块会在固定块高内自动缩小字号以完整显示全部文字，极端密集的 1 节课程（长课名 + 教师 + 教室）字号会接近下限；建议安装后在 360dp 窄屏与系统大字体下确认观感。
- **应用内更新安装流程未在真机验证**：下载进度、未知来源授权页跳转、FileProvider 调起系统安装器与签名校验失败提示只经过编译、单元测试与代码审查。`v1.0.0.0`、`v1.0.1.0`、`v1.0.2.0`、`v1.0.2.1`、`v1.0.2.2`、`v1.0.2.3`、`v1.0.2.4`、`v1.0.3.0`、`v1.0.3.1` 与 `v1.0.3.2` 已同步发布到 Gitee 与 GitHub，`update.json` 已随 `v1.0.3.2` 更新；应用更新检查会依次尝试 Gitee Raw（`main` / `master`）、GitHub Raw、jsDelivr 与 GitHub Releases API，若所有源均不可达自动检查会静默失败并保留手动重试。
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
│       └── test/                27 个 JVM 单测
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
- 设计方法：**unslop by @heydamir**（[Damir Sokolovsky](https://x.com/heydamir)，[heydamir.design/unslop](https://heydamir.design/unslop)），CC BY 4.0。
- 产品范围参考市面上多数课表产品。
- 教务协议参考柳州职业技术大学的教务系统。
- TodayCourse 的代码、界面、图标和文案均为原创编写，未复制参考应用的代码或资源。
