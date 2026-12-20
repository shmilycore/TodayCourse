# 隐私与安全说明

TodayCourse 的数据边界很简单：**所有学习数据与凭据只存在这台手机上；应用只在用户点击同步时访问学校教务的两个域名。**

漏洞报告与安全披露流程见仓库根目录的 [SECURITY.md](../SECURITY.md)。

## 权限与系统行为

| 项目 | 配置 | 说明 |
| --- | --- | --- |
| 权限 | 仅 `android.permission.INTERNET` | 没有存储、通讯录、定位、相机、通知等权限 |
| AndroidX 内部权限 | `com.todaycourse.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` | 依赖库自动生成的签名级权限，不会向用户弹窗，也不对外暴露组件 |
| 导出组件 | 仅 `MainActivity`（launcher） | 没有 Service、Receiver、Provider 或 Deep Link |
| 备份 | `allowBackup=false`、`fullBackupContent=false` | 禁止 Android 自动云备份与 adb backup |
| 数据迁移 | `dataExtractionRules` 排除全部 cloud-backup / device-transfer | root、file、database、sharedpref、external 均不参与系统迁移 |
| 明文流量 | `usesCleartextTraffic=false`，网络安全配置仅对两个学校域名放行 HTTP | 其他域名强制 HTTPS 且不在白名单内无法访问 |

## 本地数据位置

| 数据 | 位置 | 保护 |
| --- | --- | --- |
| 课表、考试、成绩、学期、主题、最近同步结果 | `files/todaycourse-state.json`（应用私有） | 普通 JSON，文件权限由 Android 应用沙箱隔离；无外部存储副本 |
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

允许的主机只有：

- `authserver.lzzy.net`：统一身份认证（CAS）登录页与登录表单提交
- `zfjw.lzzy.net`：正方教务课表、考试、成绩接口

约束实现：

- `JwcClient` 自己维护内存 Cookie，按主机存储；关闭 OkHttp 自动重定向（`followRedirects(false)`、`followSslRedirects(false)`），手动跟随最多 8 跳，每一跳先用白名单校验目标 URL，再决定是否继续。
- 只允许 `http` 与 `https` 方案；协议、主机不在列表内直接拒绝。重定向到其他域名会立刻停止。
- 所有请求由 `NetworkSecurityConfig` 二次兜底：平台只对这两个域名允许明文流量。
- 请求不带任何第三方 SDK、广告 ID、设备指纹或分析参数；除学校表单字段外只发送常规请求头。
- 同步失败时返回中文错误信息，不包含服务器原始 HTML 或堆栈。

### 明文 HTTP 的现实风险

学校现有统一认证与教务入口是 HTTP（与用户提供的报告一致），这意味着学号与密码在校园网链路上以明文形式传输，且可能被中间人读取或篡改。TodayCourse 能做的是把明文范围锁死在这两个学校域名、不向其他任何地址发送数据；**应用无法为学校服务器端启用 HTTPS**。建议只在可信校园网络内登录；如学校后续提供 HTTPS 入口，应更新 `JwcClient` 的常量与网络安全配置并移除明文放行。

## 删除与最小化

设置页“数据与隐私”提供：

- **删除课表**：清空全部课程（含手动添加的课程），保留考试与成绩。
- **删除考试**：清空考试记录。
- **删除成绩**：清空成绩记录。
- **删除登录信息**：删除加密凭据与 Keystore 密钥，关闭“记住学号密码”状态，清除预填学号。
- **删除全部本地数据**：删除状态文件、临时文件、损坏备份、凭据偏好文件（`clear()`）及 Keystore 密钥，再写入一份只含默认学期与系统主题的空白状态；同时把内存状态重置为刚安装时的样子。

删除操作前均有确认对话框；删除完成后界面立即更新，没有“仅隐藏”或延迟清理逻辑。若用户在删除前已经通过其他应用或 root 权限复制了私有目录文件，TodayCourse 无法召回，但密文凭据在没有同一设备 Keystore 私钥时无法解密。

## 已知边界

- 同步响应在内存中解析，不落地缓存；因此断网时只能看到上次成功同步后保存的本地状态。
- 应用不提供应用锁、生物识别或截图禁用；需要此类保护时可依赖系统锁屏与 Android 私有工作资料。
- 仓库不包含任何签名密钥或密码：`keystore.properties`、`*.jks`、`local.properties` 与构建产物均由 `.gitignore` 排除，并有 `.githooks/pre-commit` 兜底拦截。`1.0.0.0` 的本地开发密钥仅用于本地构建的 APK，不随 Git 仓库或 GitHub Releases 发布；正式发布请通过 GitHub Actions Secrets 注入自己的 `TODAYCOURSE_*` 签名变量，避免他人用同一密钥签出“可覆盖安装”的恶意更新。
- 应用不接入任何第三方崩溃或统计服务，因此开发者不会自动收到线上崩溃；排障依赖用户描述与本地 logcat。