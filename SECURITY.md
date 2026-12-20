# 安全政策

## 支持的版本

| 版本 | 支持状态 |
| --- | --- |
| `1.0.0.0` 及后续修订版本 | 支持 |
| 预发布版本与本地自行构建版本 | 尽力支持 |

## 报告漏洞

请通过 GitHub 的[私下报告安全漏洞](https://docs.github.com/zh/code-security/security-advisories/guidance-on-reporting-and-writing-information-about-vulnerabilities/privately-reporting-a-security-vulnerability)功能向本仓库提交安全公告（仓库页面依次进入“安全”→“安全公告”→“报告漏洞”）。如果无法使用私下报告，请只提交一个不包含漏洞细节的简短 Issue，说明希望改用私下渠道联系。

报告中请**不要**包含真实学号、密码、教务系统会话 Cookie 或任何来自学校系统的个人数据，请使用虚构示例。

我们争取在 7 天内确认收到报告，并在 30 天内给出修复计划或说明。本项目由志愿者维护，以上时间仅为尽力而为的目标。

## 报告范围

- `app/` 下的 Android 应用代码与 `rust-core/` 下的 Rust 核心代码
- Android Keystore 凭据加密、本地状态持久化与数据删除流程
- 网络域名白名单、重定向处理与明文流量配置
- 可能泄露签名材料或用户数据的构建与发布配置

## 不在报告范围

- 学校统一身份认证或正方教务服务器自身的漏洞，请直接向学校反馈
- 需要 Root 设备、解锁 Bootloader，或需要实际接触已解锁手机的物理攻击
- 构建文档中提到的本地开发签名密钥；它不属于仓库内容，也不是发布签名配置

## 隐私与安全设计

架构、权限、本地存储与删除行为记录在 [docs/SECURITY.md](docs/SECURITY.md) 中；凭据与教务同步的工作方式见 [docs/SYNC.md](docs/SYNC.md)。