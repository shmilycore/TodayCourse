# 构建与验证记录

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