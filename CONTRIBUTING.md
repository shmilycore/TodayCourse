# 参与贡献

感谢你愿意改进 TodayCourse。请在提交 Issue 或 Pull Request 前阅读本指南。

## 基本规则

- 参与贡献即表示你同意将贡献按 [MIT License](LICENSE) 授权。
- 不要提交从其他项目复制的代码或资源，除非其许可证与 MIT 兼容并在 PR 中明确说明。
- 不要提交任何真实凭据、签名密钥、学号、密码或教务 Cookie。测试数据必须是明显的假数据。
- 保持功能边界：TodayCourse 只做课表、考试、成绩与必要的登录/设置；新功能请先开 Issue 讨论。
- 移动端界面控件与外观使用 Miuix，设计遵循 [docs/DESIGN.md](docs/DESIGN.md) 中的 unslop 方向。

## 开发环境

- JDK 21
- Android SDK：Platform `android-37.2`、Build-Tools `37.0.0`、Platform-Tools
- Android NDK `29.0.14206865`
- Rust stable：`rustup target add aarch64-linux-android armv7-linux-androideabi x86_64-linux-android`（target 名称以 rustup 实际支持为准）
- 系统需可运行 `bash`（Windows 上可使用 Git Bash 或 WSL 执行脚本）

克隆后先在项目根创建 `local.properties`：

```properties
sdk.dir=/absolute/path/to/android-sdk
```

或在环境中设置 `ANDROID_HOME`。签名配置复制 `keystore.properties.example` 为 `keystore.properties`（已被 Git 忽略），或使用 `TODAYCOURSE_KEYSTORE_FILE`、`TODAYCOURSE_KEYSTORE_PASSWORD`、`TODAYCOURSE_KEY_ALIAS`、`TODAYCOURSE_KEY_PASSWORD` 环境变量。

## 本地开发与检查

```bash
# 1. 构建 Rust Android 动态库（输出到 app/src/main/jniLibs，已被 Git 忽略）
scripts/build-rust.sh

# 2. 运行与 CI 一致的全部检查
scripts/ci.sh
```

`scripts/ci.sh` 依次执行：`cargo fmt --check`、`cargo clippy --all-targets --locked -- -D warnings`、`cargo test --locked`、Rust Android 交叉编译、`:app:testDebugUnitTest`、`:app:lintDebug`、`:app:assembleDebug`。

可选的提交前检查（阻止密钥、APK、本地库被误加入暂存区）：

```bash
git config core.hooksPath .githooks
```

## 分支与提交

- 主分支为 `main`，请从 `main` 切出短分支开发，例如 `feat/manual-course-edit`、`fix/grade-rounding`、`docs/sync-notes`。
- 提交信息使用 [Conventional Commits](https://www.conventionalcommits.org/zh-hans/v1.0.0/)：`feat:`、`fix:`、`docs:`、`test:`、`refactor:`、`chore:`。例如：

  ```text
  feat(schedule): allow tapping an empty slot to add a course
  fix(security): clear keystore alias when the remember switch is turned off
  ```

- 一个 PR 只做一件事，标题清晰，正文按 PR 模板填写改动与验证方式。
- 修改 Rust 逻辑时同步补充或更新 `rust-core` 单元测试；修改 Kotlin 纯逻辑时补充 `app/src/test` 测试。
- 修改界面时保留浅色/深色两套纸面色板，不使用渐变、发光、emoji 图标或新字体。
- 涉及权限、网络白名单、凭据存储或备份规则的改动，请同时更新 `docs/SECURITY.md` 与 `docs/SYNC.md`。

## 推送前检查清单

- [ ] `scripts/ci.sh` 全绿（或本地环境无法运行 Android 部分时，至少 Rust 全部通过并在 PR 中说明）
- [ ] 未提交 `keystore.properties`、`*.jks`、`local.properties`、APK、`app/build`、`rust-core/target`、`jniLibs/*.so`
- [ ] `git status` 干净，提交历史没有真实密码或密钥
- [ ] 面向用户的行为变化已更新 `CHANGELOG.md` 的 `Unreleased` 段落
- [ ] 涉及版本号时同步更新 `app/build.gradle.kts`、`CHANGELOG.md` 与 README 验证记录

## 发布流程（维护者）

1. 更新 `versionCode` / `versionName`、`CHANGELOG.md` 与 `docs/VERIFICATION.md`。
2. 在干净工作区运行 `scripts/ci.sh`，并以签名配置构建 release APK。
3. 校验 `apksigner verify` 与 `zipalign -c -P 16 4`。
4. 打 `vX.Y.Z` 标签并推送，在 GitHub Releases 附上 APK 与 SHA-256，不要把 APK 提交进仓库。

## 安全问题

发现漏洞时请不要公开提交 Issue 细节，按 [SECURITY.md](SECURITY.md) 私下报告。