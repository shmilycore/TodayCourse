# TodayCourse

[![许可证：MIT](https://img.shields.io/badge/%E8%AE%B8%E5%8F%AF%E8%AF%81-MIT-yellow.svg)](LICENSE)
[![Android 11 至 17](https://img.shields.io/badge/Android-11%E8%87%B317-3DDC84?logo=android&logoColor=white)](docs/VERIFICATION.md)
[![Rust 与 Kotlin](https://img.shields.io/badge/Rust%20%2B%20Kotlin-JNI-orange)](#技术架构)

面向柳州职业技术大学学生的本地优先课表、考试与成绩应用。用 Rust 承担领域逻辑与教务数据解析，用 Kotlin 与 Jetpack Compose 构建界面，全部外观与控件来自 [Miuix](https://github.com/compose-miuix-ui/miuix)，设计方法遵循 [unslop](https://heydamir.design/unslop)。

应用只实现三件事：**课表、考试、成绩**，外加登录、设置与本地数据管理。没有云端账号、统计埋点或用户数据上传；唯一的非教务网络访问是读取公开的版本清单与更新安装包。

- 包名：`com.todaycourse.app`
- 版本：`1.0.1.0`（版本代码 `10100`）
- 支持系统：Android 11（API 30）至 Android 17（API 37）
- 原生架构：`arm64-v8a`、`armeabi-v7a`、`x86_64`
- 代码仓库：GitHub `shmilycore/TodayCourse`；Gitee 镜像 `starrycore/today-course`（应用更新优先从 Gitee 读取）
- 已发布标签：`v1.0.0.0`、`v1.0.1.0`（`1.0.0.2.Beta` 至 `1.0.0.7.Beta` 为未发布的本地开发版本）

## 功能

### 课表

- 7 天 × 12 节周课表显示在一页内：移除右下角悬浮添加按钮后，把底部空间还给网格，节距随屏幕可用高度自适应；所有节次仍可一屏看完。
- 左侧节次栏不再显示节号，改为每节课的开始时间与结束时间（上午、下午、晚间仍保留分段标记）；表头标出日期与星期，今日列有浅色底。
- 周次切换按钮位于右上角：左上角为周标题、学期与日期范围（非本周时出现“回到本周”），右上角为上一周 / 下一周箭头；课程添加按钮已移除。
- 课程块文字完整显示：课程名、教师与教室不再用省略号截断，按块高和可用宽度自动选择能容纳全部文字的字号并完整换行。
- 课程配色整体翻新为六组纸感色：海蓝、薄荷、杏橙、玫瑰、稻金、鸢尾；每组含浅色底、深色文字与 3dp 色条，深色模式有对应压暗版本。
- 左右切换周数带切换动画：拖动时课表轻微跟手，越过 56dp 阈值给出触感提示，松手后整页横向滑入滑出并淡入淡出；顶部前后周按钮与“回到本周”同步触发。
- 教师与教室默认关闭：第一次打开应用会弹出提示询问是否开启，之后可在“设置 → 外观”里随时调整；开启后课程块与“下一节 / 正在上”提示会显示任课教师和上课教室。
- 顶部“下一节 / 正在上”提示条；课表内有一条贯穿今日列的“现在线”与圆点（08:20–21:40 之间显示），这是整个产品的标志性细节。
- 课程只读：点击课程块弹出 Miuix 半屏详情（`OverlayBottomSheet`），课程名、教师、教室、星期、节次、时间、周次与备注逐项单行显示；课表空白格不可点击，已移除添加、编辑与单门删除课程功能，课表数据来自教务同步。
- 节次时间采用学校作息：`08:20–09:00 / 09:05–09:45 / 10:05–10:45 / 10:50–11:30 / 11:35–12:15 / 14:30–15:10 / 15:15–15:55 / 16:15–16:55 / 17:00–17:40 / 19:30–20:10 / 20:15–20:55 / 21:00–21:40`。

### 考试

- 分为“未考 / 已考”两页：顶部 Miuix 分段切换带指示器滑动动画与触感反馈，切换后列表淡入上移。
- 未考按日期升序，首场考试用大日期与倒计时卡片呈现；已考按日期倒序。
- 显示考试名称、时间、地点、座位、考核方式；未提供日期或时间的条目会安静地排在后面。

### 成绩

- 加权平均分（有数字成绩的课程按学分加权）、平均绩点（按学分加权，缺少学分时退化为简单平均）、已通过学分与总学分。
- 已通过、未通过与百分制课程数量；五档分布条（90 分以上、80–89 分、70–79 分、60–69 分、60 分以下）。
- 成绩列表显示分数、学分、绩点、考核方式与学期；百分制低于 60 分的分数使用语义红色。

### 同步、学期与设置

- 教务登录：使用学号和密码，可选“记住学号密码”（Android Keystore 的 AES-256-GCM 加密保存在本机）。
- 一次同步拉取当前学期的课表、考试与成绩；三部分互不阻塞，部分失败会保留旧数据并说明哪一项失败。
- 自动同步课表：默认开启；保存学号与密码后，在打开应用或回到前台且距上次同步超过 30 分钟时静默更新课表、考试与成绩（最多每 30 分钟一次），可在“设置 → 教务账户”关闭。
- 学期与周次：自动按日期推荐学年与学期，可手动切换秋季或春季、年份，设置第 1 周周一，前后移动一周或恢复默认。
- 外观：蓝色主题与蓝白启动图标，浅色背景 `#FAFAFA`，强调色 `#2563EB`；支持跟随系统、浅色、深色；外观二级页展示新课程色预览。
- 设置页翻新：主页面改为“教务账户、学期与周次、外观、交互与触感、数据与隐私、关于”六个模块卡片，模块卡片与开关行带按压高亮状态；每个模块进入独立二级页，二级页使用独立的 Miuix `GlassTopAppBar`、返回按钮与滚动渐进模糊（打开时隐藏根级 `TodayCourse` 顶栏的视觉但保留其布局高度，避免与一级列表滚动状态互相影响，也避免返回一级设置页时列表上下跳动），顶部返回与系统预测性返回手势均可关闭二级页。
- 交互与触感：全局马达震动默认关闭，可在“设置 → 交互与触感”开启；开启后栏目切换、周次箭头与滑动阈值、打开课程详情、考试栏目切换、开关与选项、确认和删除弹窗、预测性返回结束等操作提供轻微触感，并提供“试一下触感”按钮。
- 动效：底部四个栏目切换使用横向滑动 + 淡入淡出；登录页与设置二级页采用同一套层叠一镜到底转场（底层轻微缩小、上层缩放滑入）；课程详情使用 Miuix 底部半屏弹层；Android 13 及以上支持预测性返回手势，拖动时页面跟手缩小右移，取消则回弹，松手继续完成关闭动画。
- 界面：悬浮玻璃质感底栏（Miuix `GlassNavigationBar`，无分割线，选中项为蓝色胶囊）；主页面与设置二级页各自使用独立的 Miuix `GlassTopAppBar`，随所在列表滚动出现渐变模糊与淡出层。Android 13 及以上使用真实背景模糊，Android 11–12 自动降级为渐变遮罩与半透明表面。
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

从 GitHub 发布页（或本地 `dist/` 目录）取得 `TodayCourse-1.0.1.0.apk`，传到 Android 手机后安装，或使用 adb：

```bash
adb install -r dist/TodayCourse-1.0.1.0.apk
```

首次打开进入课表。到“设置 → 教务账户”或空态页的“从教务同步”，输入学号和密码即可拉取当前学期数据；应用不提供手动添加或编辑课程。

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
- 单元测试：`app/src/test` 共 22 个 JVM 测试（周次、日期、学期与触感默认值 6 个，格式与校验 9 个，自动同步策略 2 个，更新版本比较、24 小时节流与清单源顺序 5 个）。
- 静态检查：`lintDebug` 为 0 个错误、7 个警告（5 条为 `SecureStore` 刻意使用同步 `commit()` 保证删除或保存立即落盘所触发，另 2 条为依赖新版本提示）；警告基线与上一轮一致。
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

| 项目                                               | 结果                                                                                                                                                                                                                                                        |
| ------------------------------------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Rust 单元测试                                        | 17 项通过                                                                                                                                                                                                                                                    |
| Kotlin JVM 单元测试                                  | 22 项通过（6 + 9 + 2 + 5）                                                                                                                                                                                                                                     |
| `cargo fmt --check` 与 `cargo clippy -D warnings` | 通过                                                                                                                                                                                                                                                        |
| `lintDebug`                                      | 0 个错误、7 个警告（5 条 `SecureStore` 同步写入 + 2 条依赖更新提示，与上一轮基线一致）                                                                                                                                                                                                  |
| `assembleDebug` / `assembleRelease`              | 均成功；当前工作区 release APK 为 30,714,792 字节，SHA-256 `006bf8d1ce63c74f27ad6c40f000e0cc268025b936c2efe8ebe61041192597ae`                                                                                                                                          |
| APK 签名校验                                         | `apksigner verify` 通过（v2 方案），证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407`                                                                                                                                                |
| 原生库对齐                                            | 三个 ABI 的 `libtodaycourse_core.so` 加载段对齐均为 `0x4000`，APK `zipalign -c -P 16 4` 通过                                                                                                                                                                           |
| 清单与权限                                            | 包名 `com.todaycourse.app`，版本 `1.0.1.0`（版本代码 `10100`），minSdk 30，targetSdk 37，`INTERNET` + `REQUEST_INSTALL_PACKAGES`（及 AndroidX 内部权限），`FileProvider` `exported=false`、authority `com.todaycourse.app.fileprovider`，已声明 `enableOnBackInvokedCallback="true"` |
| 代码来源                                             | `app/src` 与 `rust-core/src` 中无参考应用包名或代码引用；未复用参考 APK 的代码与资源                                                                                                                                                                                                |

> 上表记录 `1.0.1.0` 正式发布版本的构建结果；该版本汇总 `v1.0.0.0` 之后的全部改动，包括课表只读半屏详情、周次按钮右上角回归、考试切换动效、设置按压态、设置二级页独立顶栏与返回稳定性修复、应用内更新、触感与动效。完整验证记录见 [docs/VERIFICATION.md](docs/VERIFICATION.md)。

### 已知限制与未验证项

- **未在真机或模拟器上运行**：本次构建环境没有硬件虚拟化、系统镜像或连接设备，因此未进行真机界面走查，也没有用真实学号登录教务做端到端验证。编译、单测、静态检查、APK 签名、资源与原生库检查均通过，但真实设备上的排版像素、输入法行为与教务返回结果仍需安装后确认。
- **验证码**：若教务统一身份认证页面出现验证码，应用会提示“教务本次要求验证码，请稍后再试”，目前没有内置网页视图手动验证码流程。
- **单一教务入口**：仅适配报告中的柳州职业技术大学统一认证与正方教务接口（`authserver.lzzy.net`、`zfjw.lzzy.net`）；学校升级系统或更换域名时需要更新。
- **明文 HTTP**：学校入口为 HTTP，应用将明文放行限制在这两个域名；在不可信网络上使用存在链路被窃听的风险，建议在校园网内登录。
- **玻璃与模糊的版本差异**：Android 13 及以上才启用真实背景模糊；Android 11–12 使用渐变遮罩与半透明表面回退。本轮未在真机验证玻璃层在低端机上的滚动性能与像素观感。
- **触感与动效需真机确认**：马达震动的具体强弱取决于手机马达与系统触感设置；预测性返回跟手动画仅在支持手势导航的 Android 13+ / 15+ 设备上完整呈现，Android 11–12 为普通返回；本轮未做真机手势与性能走查。
- **课表文字自适应**：课程块会在固定块高内自动缩小字号以完整显示全部文字，极端密集的 1 节课程（长课名 + 教师 + 教室）字号会接近下限；建议安装后在 360dp 窄屏与系统大字体下确认观感。
- **更新流程与新交互未在真机验证**：当前构建环境没有 Android 设备或模拟器，下载进度、未知来源授权页跳转、FileProvider 调起系统安装器与签名校验失败提示只经过编译、单元测试与代码审查；半屏课程详情、设置按压态、二级页独立顶栏与模糊、考试切换动画和触感、设置二级页返回稳定性同样需要在真机验证。`v1.0.0.0` 与 `v1.0.1.0` 已同步发布到 Gitee 与 GitHub，`update.json` 已随 `v1.0.1.0` 更新；应用更新检查会依次尝试 Gitee Raw（`main` / `master`）、GitHub Raw、jsDelivr 与 GitHub Releases API，若所有源均不可达自动检查会静默失败并保留手动重试。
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
│       └── test/                22 个 JVM 单测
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
- 产品范围参考了市面上大多数课表产品，经作者参考规划后形成本课表产品的功能边界。
- 教务协议参考了柳州职业技术大学教务系统的网站，通过模拟、抓取的方式输出课表。
- TodayCourse 的代码、界面、图标和文案均为原创编写，未复制其他应用的代码或资源。
