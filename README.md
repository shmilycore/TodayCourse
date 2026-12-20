# TodayCourse

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Android 11–17](https://img.shields.io/badge/Android-11%E2%80%9317-3DDC84?logo=android&logoColor=white)](docs/VERIFICATION.md)
[![Rust + Kotlin](https://img.shields.io/badge/Rust%20%2B%20Kotlin-JNI-orange)](#技术架构)

面向柳州职业技术大学学生的本地优先课表、考试与成绩应用。用 Rust 承担领域逻辑与教务数据解析，用 Kotlin + Jetpack Compose 构建界面，全部外观与控件来自 [Miuix](https://github.com/compose-miuix-ui/miuix)，设计方法遵循 [unslop](https://heydamir.design/unslop)。

应用只实现三件事：**课表、考试、成绩**，外加登录、设置与本地数据管理。没有校园墙、好友、VIP、天气、地图、小组件等无关功能，也没有云端账号、统计埋点或远程配置。

- 包名：`com.todaycourse.app`
- 版本：`1.0.0`（versionCode 1）
- 支持系统：Android 11（API 30）至 Android 17（API 37）
- 原生架构：`arm64-v8a`、`armeabi-v7a`、`x86_64`

## 功能

### 课表

- 7 天 × 12 节周课表，左侧节次栏标出上午、下午、晚间，表头标出日期与星期，今日列有浅色底。
- 周次切换（最多 60 周）、回到本周；左下角课程块可点开编辑或删除，空白格可点开在该星期与节次快速添加课程。
- 顶部“下一节 / 正在上”提示条；课表内有一条贯穿今日列的“现在线”与圆点（08:20–21:40 之间显示），这是整个产品的标志性细节。
- 手动添加和编辑课程：课程名、教室、教师、周次（如 `1-16周(单)`、`1-8周、10-16周`）、星期、开始/结束节次、备注与颜色。编辑同步课程不会覆盖手动课程。
- 节次时间采用学校作息：`08:20–09:00 / 09:05–09:45 / 10:05–10:45 / 10:50–11:30 / 11:35–12:15 / 14:30–15:10 / 15:15–15:55 / 16:15–16:55 / 17:00–17:40 / 19:30–20:10 / 20:15–20:55 / 21:00–21:40`。

### 考试

- 分为“未考 / 已考”两页。
- 未考按日期升序，首场考试用大日期 + 倒计时卡片呈现；已考按日期倒序。
- 显示考试名称、时间、地点、座位、考核方式；未提供日期或时间的条目会安静地排在后面。

### 成绩

- 加权平均分（有数字成绩的课程按学分加权）、平均绩点（按学分加权，缺少学分时退化为简单平均）、已通过学分 / 总学分。
- 已通过、未通过与百分制课程数量；五档分布条（90+、80–89、70–79、60–69、<60）。
- 成绩列表显示分数、学分、绩点、考核方式与学期；百分制低于 60 分的分数使用语义红色。

### 同步、学期与设置

- 教务登录：使用学号和密码，可选“记住学号密码”（Android Keystore AES-256-GCM 加密保存在本机）。
- 一次同步拉取当前学期的课表、考试与成绩；三部分互不阻塞，部分失败会保留旧数据并说明哪一项失败。
- 学期与周次：自动按日期推荐学年/学期，可手动切换秋季/春季、年份，设置第 1 周周一，前后移动一周或恢复默认。
- 外观：跟随系统 / 浅色 / 深色。
- 本地数据管理：可分别删除课表、考试、成绩、登录信息，或一次清空全部本地数据。
- 关于页列出 Miuix、unslop 署名与教务入口说明。

## 隐私与安全

- **仅本地存储**：课表、考试、成绩、学期设置写在应用私有目录 `files/todaycourse-state.json`（原子写入，损坏时保留备份并回退）。学号与密码仅在用户主动开启“记住”时保存，使用 Android Keystore 中的 AES-256-GCM 密钥加密，密文在私有 SharedPreferences 中。关闭“记住”或删除登录信息会立即删除密文与 Keystore 密钥。
- **不上传云端**：没有自建服务器、统计 SDK、崩溃上报或广告 SDK。应用内网络请求只用于登录学校教务系统并读取课表、考试与成绩。
- **域名白名单**：仅允许访问 `authserver.lzzy.net` 与 `zfjw.lzzy.net`。系统级关闭明文流量，只对这两个学校域名放行 HTTP（学校现有入口为 HTTP）；重定向逐跳校验主机，最多 8 跳，不自动跳转到白名单外地址。
- **系统备份关闭**：`allowBackup=false`、`fullBackupContent=false`、`dataExtractionRules` 将云备份与设备迁移全部排除，避免本地数据被系统上传到云端备份。
- **最小权限**：只声明 `INTERNET`；合并清单中的 `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` 是 AndroidX 自动生成的签名级内部权限，不向用户申请。
- **用户可删**：设置页提供逐项删除和“删除全部本地数据”，后者会清空状态文件、临时文件、损坏备份、凭据偏好文件与 Keystore 密钥。

详见 [docs/SECURITY.md](docs/SECURITY.md)；如何私下报告漏洞见 [SECURITY.md](SECURITY.md)。

## 技术架构

```text
┌──────────────────────────────────────────────┐
│ Kotlin · Jetpack Compose · Miuix             │
│ Schedule / Exams / Grades / Settings / Login │
└───────────────┬──────────────────────────────┘
                │ AppController（单例状态与操作）
    ┌───────────┼───────────────────┬───────────────────┐
    ▼           ▼                   ▼                   ▼
AppStateStore  SecureStore       JwcClient          NativeCore (JNI)
明文 JSON 状态  Keystore 密文      OkHttp + CAS/正方    │
    │                               │                 ▼
    │                               │        ┌─────────────────────┐
    │                               └───────▶│ Rust todaycourse_core│
    │                                        │ weeks · schedule     │
    │                                        │ cas · jwc · insights │
    │                                        │ JNI 边界             │
    └────────────────────────────────────────┴──────────────────────┘
```

- **Rust (`rust-core`)**：`weeks` 解析周次字符串、计算当前周与课程活跃；`schedule` 生成指定周的课程快照、下一节课与考试列表；`cas` 解析统一身份认证表单并归类登录结果；`jwc` 解析正方课表、考试、成绩 JSON 与生成成绩统计；`jni_bridge` 暴露 8 个 JNI 入口。纯逻辑部分有 17 个单元测试。
- **Kotlin (`app`)**：
  - `core/`：JNI 声明、带错误兜底的 `CoreJson`、数据模型。
  - `data/`：状态编解码与持久化、凭据加密、教务 HTTP 客户端、应用控制器。
  - `ui/`：Miuix 组件、主题、课表自绘 Canvas、编辑器、考试、成绩、设置、登录与根导航。
- **JNI 失败不崩溃**：Kotlin 侧所有 JNI 调用经 `SafeNative` 包裹，动态库缺失或解析异常时返回中文错误对象而不是让进程退出。
- **构建**：Gradle 9.9.4 / AGP 9.5.3 / Kotlin 2.5.0，Miuix `0.9.5-rc06`，Compose Multiplatform 1.13.0，JDK 21（字节码目标 Java 17）。

更多设计见 [docs/DESIGN.md](docs/DESIGN.md)，教务接口与同步规则见 [docs/SYNC.md](docs/SYNC.md)。

## 安装

从 GitHub Releases（或本地 `dist/` 目录）取得 `TodayCourse-1.0.0.apk`，传到 Android 手机后安装，或使用 adb：

```bash
adb install -r dist/TodayCourse-1.0.0.apk
```

首次打开进入课表。到“设置 → 教务账户”或任意空态页的“登录并同步”，输入学号和密码即可拉取当前学期数据；不登录也可以手动添加课程。

> 仓库不包含签名密钥：`keystore.properties`、`*.jks`、`local.properties`、APK、构建目录和生成的 `.so` 都已写入 `.gitignore`。公开的二进制包应通过 GitHub Releases 发布，并在 Release 说明中附上 SHA-256。

## 从源码构建

### 环境

- JDK 21
- Android SDK：platform `android-37.2`、build-tools `37.0.0`、platform-tools
- Android NDK `29.0.14206865`
- Rust 工具链与目标：`rustup target add aarch64-linux-android armv7-linux-androideabi x86_64-linux-android`

在项目根创建 `local.properties`（已被 Git 忽略）指向本机 SDK，或设置 `ANDROID_HOME`；`JAVA_HOME` 指向 JDK 21。Windows 上可直接运行 `gradlew.bat`，脚本可通过 Git Bash 或 WSL 执行。

```properties
# local.properties
sdk.dir=/absolute/path/to/android-sdk
```

### 1. 构建 Rust 核心

```bash
ANDROID_HOME=/path/to/android-sdk scripts/build-rust.sh
```

脚本使用 NDK API 30 交叉编译三个目标，并以 `-Wl,-z,max-page-size=16384` 链接，使所有 LOAD 段按 16 KB 对齐（适配 Android 15+ 的 16 KB 页设备）；产物复制到 `app/src/main/jniLibs/<abi>/libtodaycourse_core.so`。

```bash
cd rust-core
cargo fmt --all -- --check
cargo clippy --all-targets --locked -- -D warnings
cargo test --locked                 # 17 passed
```

### 2. 构建 Android 应用

```bash
# 先清除可能干扰 Gradle/OkHttp 的代理环境变量
export JAVA_HOME=/path/to/jdk21
export ANDROID_HOME=/path/to/android-sdk

./gradlew :app:testDebugUnitTest :app:assembleDebug
./gradlew :app:assembleRelease
```

- `debug` APK：`app/build/outputs/apk/debug/app-debug.apk`（未签名或使用调试签名，仅用于开发）。
- `release` APK：`app/build/outputs/apk/release/app-release.apk`。签名配置来自环境变量 `TODAYCOURSE_KEYSTORE_FILE`、`TODAYCOURSE_KEYSTORE_PASSWORD`、`TODAYCOURSE_KEY_ALIAS`、`TODAYCOURSE_KEY_PASSWORD`，或复制 `keystore.properties.example` 为 `keystore.properties` 后填写；两者都没有时产出未签名包。
- 单元测试：`app/src/test` 共 14 个 JVM 测试（周次/日期/学期逻辑 5 个，格式与校验 9 个）。
- 静态检查：`lintRelease` 为 0 error、5 warning（均为 `SecureStore` 刻意使用同步 `commit()` 保证删除/保存立即落盘所触发）；`lintDebug` 额外有 2 条依赖新版本提示。
- 一键本地 CI：`scripts/ci.sh`（与 GitHub Actions 相同的检查顺序；只跑 Rust 可加 `--rust-only`）。

### 3. 生成签名密钥（可选，自行发布时）

```bash
mkdir -p release
keytool -genkeypair -v -keystore release/todaycourse-release.jks \
  -alias todaycourse -keyalg RSA -keysize 4096 -validity 10000 \
  -dname "CN=TodayCourse, OU=Personal, O=TodayCourse, L=Liuzhou, ST=Guangxi, C=CN"
```

把输出路径、别名与密码写入 `keystore.properties`（可从 `keystore.properties.example` 复制），或在本地/CI 设置上面四个 `TODAYCOURSE_*` 环境变量。`keystore.properties` 与 `*.jks` 已被 `.gitignore` 和 `.githooks/pre-commit` 拦截，**永远不要提交**；本地用于 1.0.0 构建的开发密钥也不会随仓库发布。

## 验证情况

| 项目 | 结果 |
| --- | --- |
| Rust 单元测试 | 17 passed |
| Kotlin JVM 单元测试 | 14 passed（5 + 9） |
| `cargo fmt --check` / `cargo clippy -D warnings` | 通过 |
| `lintRelease` | 0 errors，5 warnings；`lintDebug` 7 warnings（另 2 条依赖更新提示） |
| `scripts/ci.sh` | 全部通过（Rust + Android 单测、Lint、Debug 构建） |
| `assembleRelease` | 成功，APK 约 28 MB，SHA-256 `e0b17df8f5907106bbb0fdf5ce928cf6362cf65d3a8aaaf944199df20f26d192` |
| APK 签名校验 | `apksigner verify` 通过（v2），证书 SHA-256 `7de988a82480c45c438c2812bedd4762151eba7c3e0fffaec2d0cf6edf83e407` |
| 原生库对齐 | 三个 ABI 的 `libtodaycourse_core.so` LOAD 均为 `0x4000`，APK `zipalign -c -P 16 4` 通过 |
| 清单与权限 | package `com.todaycourse.app`，minSdk 30，targetSdk 37，仅 `INTERNET`（及 AndroidX 内部权限） |
| 代码来源 | `app/src` 与 `rust-core/src` 中无参考应用包名或代码引用；未复用参考 APK 的代码与资源 |

完整验证记录见 [docs/VERIFICATION.md](docs/VERIFICATION.md)。

### 已知限制与未验证项

- **未在真机或模拟器上运行**：本次构建环境没有 KVM、系统镜像或连接设备，因此未进行真机 UI 走查，也没有用真实学号登录教务做端到端验证。编译、单测、Lint、APK 签名、资源与原生库检查均通过，但真实设备上的排版像素、输入法行为与教务返回结果仍需安装后确认。
- **验证码**：若教务统一身份认证页面出现验证码，应用会提示“教务本次要求验证码，请稍后再试”，目前没有内置 WebView 手动验证码流程。
- **单一教务入口**：仅适配报告中的柳州职业技术大学统一认证与正方教务接口（`authserver.lzzy.net`、`zfjw.lzzy.net`）；学校升级系统或更换域名时需要更新。
- **明文 HTTP**：学校入口为 HTTP，应用将明文放行限制在这两个域名；在不可信网络上使用存在链路被窃听的风险，建议在校园网内登录。
- **功能范围**：按需求只含课表、考试、成绩；没有提醒通知、桌面小组件、导入/导出或跨设备同步。

## 目录结构

```text
TodayCourse/
├── .github/
│   ├── workflows/ci.yml         GitHub Actions：Rust + Android 测试、Lint、Debug 构建
│   ├── ISSUE_TEMPLATE/          Issue 表单
│   ├── pull_request_template.md
│   └── dependabot.yml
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
│       │   │   ├── data/        AppStateStore · SecureStore · JwcClient · AppController
│       │   │   └── ui/          TodayCourseApp · Schedule/Exams/Grades/Settings/Login/...
│       │   ├── jniLibs/         本地构建生成的 .so（Git 忽略）
│       │   └── res/             主题、图标、网络安全与备份规则
│       └── test/                14 个 JVM 单测
├── rust-core/                   Rust 领域核心与 JNI（含 Cargo.lock 与单测）
├── scripts/
│   ├── build-rust.sh            NDK 交叉编译脚本（API 30，16 KB 对齐）
│   └── ci.sh                    本地 CI 镜像脚本
├── docs/                        DESIGN · SECURITY · SYNC · VERIFICATION
├── keystore.properties.example  签名配置示例（真实配置被 Git 忽略）
├── CHANGELOG.md                 Keep a Changelog
├── CONTRIBUTING.md / CODE_OF_CONDUCT.md / SECURITY.md
├── THIRD_PARTY_NOTICES.md       第三方组件与署名
├── LICENSE                      MIT
└── README.md
```

## 参与贡献与安全

- 贡献流程、分支与提交规范、本地检查命令见 [CONTRIBUTING.md](CONTRIBUTING.md)。
- 漏洞报告请按 [SECURITY.md](SECURITY.md) 私下提交，不要在公开 Issue 中粘贴真实凭据或漏洞细节。
- 变更记录见 [CHANGELOG.md](CHANGELOG.md)。
- 仓库采用 MIT License；第三方组件与署名见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。

## 设计与署名

- 界面组件：[Miuix](https://github.com/compose-miuix-ui/miuix) `0.9.5-rc06`，Apache License 2.0。
- 设计方法：**unslop by @heydamir**（[Damir Sokolovsky](https://x.com/heydamir)，[heydamir.design/unslop](https://heydamir.design/unslop)），CC BY 4.0。
- 产品范围与教务协议参考了用户提供的《逆向工程报告.md》和参考应用“今天上什么 3.0.0”所体现的功能边界；TodayCourse 的代码、界面、图标和文案均为重新编写，未复制参考应用的代码或资源。