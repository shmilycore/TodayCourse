# Changelog

本文件记录 TodayCourse 的重要变更，格式参考 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.0/)，版本号遵循 [语义化版本](https://semver.org/lang/zh-CN/)。

## [Unreleased]

### Added

- 暂无

### Changed

- 暂无

### Fixed

- 暂无

## [1.0.0] - 2026-12-20

### Added

- 首次发布：面向柳州职业技术大学的正方教务课表、考试与成绩应用。
- 课表：7×12 周视图、周次切换、今日列与“现在线”、下一节/正在上提示、空白格快速添加、课程编辑与删除、六色课程调色板。
- 考试：未考/已考分页、首场考试倒计时卡片、日期排序与详情展示。
- 成绩：学分加权平均分、平均绩点、总学分/已通过学分、五档分布条与课程成绩列表。
- 教务同步：CAS 统一身份认证、正方课表/考试/成绩接口、学期自动推荐与手动调整、部分失败保留旧数据。
- 设置：浅色/深色/跟随系统、学期与第 1 周周一调整、逐项删除与“删除全部本地数据”。
- 架构：Rust `todaycourse_core`（周次、课表快照、CAS/正方解析、成绩统计、JNI）+ Kotlin/Compose/Miuix 界面。
- 安全与隐私：仅 `INTERNET` 权限，仅允许 `authserver.lzzy.net` 与 `zfjw.lzzy.net`，Android Keystore AES-256-GCM 保存可选凭据，关闭系统备份与设备迁移。
- 兼容 Android 11–17（minSdk 30 / targetSdk 37），支持 `arm64-v8a`、`armeabi-v7a`、`x86_64`，原生库 16 KB 页对齐。
- 界面使用 Miuix `0.9.5-rc06`，设计遵循 unslop by @heydamir（CC BY 4.0）。
- 17 个 Rust 单元测试、14 个 Kotlin JVM 单元测试、Gradle lint 与 GitHub Actions CI。

### Known limitations

- 未在真机或模拟器上完成端到端运行验证；真实教务登录依赖校园网，遇到验证码时暂不支持应用内处理。
- 只适配报告中的两处学校域名与正方接口，学校升级后可能需要更新解析器。
- 发布包使用本地自签开发密钥，仓库不包含签名密钥。

[Unreleased]: ../../compare/v1.0.0...HEAD
[1.0.0]: ../../releases/tag/v1.0.0