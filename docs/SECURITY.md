# 隐私与安全说明

TodayCourse 的数据边界很简单：**所有学习数据与凭据只存在这台手机上。** 应用访问网络只有两类场景：一是主动登录同步、手动同步，或开启自动同步且已保存凭据时打开应用 / 回到前台（距上次同步满 30 分钟）时访问学校教务的两个域名；二是开启自动更新检查时（默认开启，最多每 24 小时一次）或用户手动点击“检查更新”时，读取公开的版本清单，并在用户确认后下载更新 APK。更新请求不携带任何用户数据。

漏洞报告与安全披露流程见仓库根目录的 [SECURITY.md](../SECURITY.md)。

## 权限与系统行为

| 项目 | 配置 | 说明 |
| --- | --- | --- |
| 权限 | `android.permission.INTERNET`、`android.permission.REQUEST_INSTALL_PACKAGES` | 后者仅在用户确认更新后调起系统安装器时使用；没有存储、通讯录、定位、相机、通知等权限 |
| AndroidX 内部权限 | `com.todaycourse.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` | 依赖库自动生成的签名级权限，不会向用户弹窗，也不对外暴露组件 |
| 导出组件 | 仅 `MainActivity`（launcher） | `FileProvider` 为 `exported=false`、`grantUriPermissions=true`，authority `com.todaycourse.app.fileprovider`，只暴露更新 APK 所需的 `external-files-path/Download/`（及内部 `files/updates/` 回退目录），安装时临时授予读取权限 |
| 备份 | `allowBackup=false`、`fullBackupContent=false` | 禁止 Android 自动云备份与 adb backup |
| 数据迁移 | `dataExtractionRules` 排除全部 cloud-backup / device-transfer | root、file、database、sharedpref、external 均不参与系统迁移 |
| 明文流量 | `usesCleartextTraffic=false`，网络安全配置仅对两个学校域名放行 HTTP | 其他域名强制 HTTPS 且不在白名单内无法访问 |

## 本地数据位置

| 数据 | 位置 | 保护 |
| --- | --- | --- |
| 课表、考试、成绩、学期、主题、最近同步结果、自动同步、教师教室显示与更新检查偏好 | `files/todaycourse-state.json`（应用私有） | 普通 JSON，文件权限由 Android 应用沙箱隔离；无外部存储副本 |
| 已下载的更新包 | `getExternalFilesDir(DIRECTORY_DOWNLOADS)/TodayCourse-<版本名>.apk`（应用专属外部目录 `Android/data/com.todaycourse.app/files/Download/`） | 由系统 `DownloadManager` 写入，仅本应用可读；安装时经 FileProvider 临时授权给系统安装器；取消下载、校验失败或“删除全部本地数据”时清理 |
| 原子写入临时文件 | 同目录 `todaycourse-state.json.tmp` | 写入完成后重命名替换；异常时清理 |
| 损坏文件备份 | 同目录 `todaycourse-state.unreadable.json` | 只在原状态文件无法解析时保留，用于人工恢复；删除全部数据时一并删除 |
| 已保存的学号与密码 | `SharedPreferences` 文件 `todaycourse_secure` 中的 `credentials` 密文 | AES-256-GCM 加密，密钥保存在 Android Keystore，别名 `todaycourse.credentials.v1`；不存明文 |
| “记住”开关状态、上次学号（仅用于输入框预填） | 状态 JSON | 学号属于个人标识，设置页与登录框可见；不发送给第三方 |

没有数据库、没有缓存目录中的响应正文、没有日志输出。OkHttp 没有接入日志拦截器，应用代码中没有 `Log.*` 或 `println`。

## 凭据处理

1. 用户输入学号和密码后，仅当开启“记住学号密码”且登录成功时，才将二者序列化为 JSON，用 Keystore 中不可导出的 AES-256-GCM 密钥加密后写入私有 SharedPreferences。
2. 加密使用随机 IV（GCM 推荐值 12 字节），认证标签随密文一起保存；每次保存先判断是否已有密钥，没有才生成。
3. 关闭“记住”开关会立即删除密文与 Keystore 别名；下次同步若仍不开启，成功后也会再次清除已存凭据。
4. 解密失败（密钥被清除、密文损坏）时抛出 `SecureStoreException` 并删除密文与别名，**不回退明文**，也不会把损坏内容当成密码提交。
5. 同步时的密码只在内存中活到请求结束，不进入状态 JSON、不写日志、不进入崩溃报告（应用没有崩溃上报 SDK）。
6. 密码输入框默认遮挡，可点右侧图标临时显示；输入法设置为密码类型，不把内容泄露给普通键盘建议。

## 网络访问边界

允许的主机与用途：

- `authserver.lzzy.net`：统一身份认证（CAS）登录页与登录表单提交
- `zfjw.lzzy.net`：正方教务课表、考试、成绩接口
- `gitee.com`（主源，`starrycore/today-course` 的 `main` / `master` 分支）：读取公开的 `update.json`
- `raw.githubusercontent.com` 与 `cdn.jsdelivr.net`（备用）：读取仓库根目录公开的 `update.json`
- `api.github.com`：此前清单源都不可用时读取 `repos/shmilycore/TodayCourse/releases` 公开接口兜底
- 更新清单/Release 中的 APK 下载地址：只接受 `https://`，由系统 `DownloadManager` 下载；优先尝试 Gitee Release 附件（`gitee.com`），再尝试 GitHub Release 附件（`github.com`，会重定向到 GitHub 的 HTTPS 对象存储）

教务与更新客户端的约束分别实现：

- `JwcClient` 自己维护内存 Cookie，按主机存储；关闭 OkHttp 自动重定向（`followRedirects(false)`、`followSslRedirects(false)`），手动跟随最多 8 跳，每一跳先用白名单校验目标 URL，再决定是否继续；只允许 `http` 与 `https` 方案，协议、主机不在列表内直接拒绝。
- `UpdateClient` 只请求代码中硬编码的 HTTPS 清单/API 地址（Gitee 主源与 master 兼容地址、GitHub Raw、jsDelivr、GitHub API）；`UpdateManifestParser` 拒绝非 `https://` 的 APK 地址，并校验版本代码为正整数、版本名非空。
- 系统 `NetworkSecurityConfig` 二次兜底：只对两个学校域名允许明文流量，其他域名强制 HTTPS。
- 请求不带任何第三方 SDK、广告 ID、设备指纹或分析参数；更新请求不携带学号、密码、安装 ID 或任何自定义标识，只发送常规请求头。
- 自动同步默认开启，但只在已保存凭据、且距上次同步满 30 分钟时由打开应用或回到前台触发；它静默执行，不弹出登录对话框，不读取未保存的输入框内容，也不会绕过“记住学号密码”的加密存储。关闭自动同步或删除登录信息后不会再有后台触发。
- 自动更新检查默认开启，最多每 24 小时静默一次，失败不打扰用户；关闭开关后仅在手动点击“检查更新”时联网。
- 更新包安装前 `UpdateInstaller` 校验：可选 SHA-256 与文件大小、包名等于 `com.todaycourse.app`、`longVersionCode` 等于清单版本代码、下载 APK 的签名证书摘要集合与当前已安装应用完全一致且非空；任一不满足都拒绝调起安装器。系统安装器仍会独立校验签名并覆盖升级，应用不会静默安装。
- 同步失败时返回中文错误信息，不包含服务器原始 HTML 或堆栈。

### 明文 HTTP 的现实风险

校外网络的统一认证登录页可走 HTTPS，但校园网内网认证入口（如 `10.88.83.60`）与正方教务入口目前仍只提供 HTTP，这意味着在校园网下登录时学号与密码会以明文形式传输，且可能被中间人读取或篡改。TodayCourse 会优先在公网使用 HTTPS，只在解析到校内私有地址时切换到学校内网 HTTP 登录页，并把明文范围锁死在这两个学校域名、不向其他任何地址发送数据；**应用无法为学校服务器端启用 HTTPS**。建议只在可信校园网络内登录；如学校后续为内网入口提供 HTTPS，应更新 `JwcClient` 的常量与网络安全配置并移除明文放行。

## 删除与最小化

设置页“数据与隐私”提供：

- **删除课表**：清空全部课程，保留考试与成绩。
- **删除考试**：清空考试记录。
- **删除成绩**：清空成绩记录。
- **删除登录信息**：删除加密凭据与 Keystore 密钥，关闭“记住学号密码”状态，清除预填学号。
- **删除全部本地数据**：删除状态文件、临时文件、损坏备份、凭据偏好文件（`clear()`）、Keystore 密钥与已下载的更新包，取消进行中的下载，再写入一份只含默认学期与系统主题的空白状态；同时把内存状态重置为刚安装时的样子。

删除操作前均有确认对话框；删除完成后界面立即更新，没有“仅隐藏”或延迟清理逻辑。若用户在删除前已经通过其他应用或 root 权限复制了私有目录文件，TodayCourse 无法召回，但密文凭据在没有同一设备 Keystore 私钥时无法解密。

## 已知边界

- 同步响应在内存中解析，不落地缓存；因此断网时只能看到上次成功同步后保存的本地状态。
- 应用不提供应用锁、生物识别或截图禁用；需要此类保护时可依赖系统锁屏与 Android 私有工作资料。
- 仓库不包含任何签名密钥或密码：`keystore.properties`、`*.jks`、`local.properties` 与构建产物均由 `.gitignore` 排除，并有 `.githooks/pre-commit` 兜底拦截。`1.0.0.0`、`1.0.1.0` 与未发布的 `1.0.0.2.Beta` 至 `1.0.0.7.Beta` 使用的本地开发密钥仅用于本地构建的 APK，不随 Git 仓库或 GitHub Releases 发布；正式发布请通过 GitHub Actions Secrets 注入自己的 `TODAYCOURSE_*` 签名变量，避免他人用同一密钥签出“可覆盖安装”的恶意更新。
- 应用不接入任何第三方崩溃或统计服务，因此开发者不会自动收到线上崩溃；排障依赖用户描述与本地 logcat。
- 应用内更新没有自建服务器，也没有独立的后端签名；安全性依赖 Gitee、GitHub 与 jsDelivr 的 HTTPS、静态清单中的 SHA-256、包名/版本代码/当前签名证书一致性校验，以及 Android 系统安装器对 APK 签名的最终校验。Gitee 镜像与 GitHub 必须发布同一份清单和同一签名 APK；同步到任一侧的 `update.json` 时都不得省略校验字段或降低上述校验。