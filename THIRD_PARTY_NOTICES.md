# 第三方组件与署名

TodayCourse 自身源码采用 [MIT 许可证](LICENSE) 授权。Android 应用使用或参考了以下第三方成果：

| 组件 | 用途 | 许可证 |
| --- | --- | --- |
| [Miuix](https://github.com/compose-miuix-ui/miuix)（`top.yukonga.miuix.kmp:miuix-ui-android`、`miuix-icons-symbol-android`、`miuix-glass-android`、`miuix-blur-android` 0.9.5-rc06） | 界面组件、图标、玻璃底栏/顶栏、背景模糊与主题基础 | Apache License 2.0 |
| [AndroidX / Jetpack Compose](https://developer.android.com/jetpack/androidx)（`activity-compose` 1.13.1 及其传递依赖） | Activity 集成、Compose 运行时与界面、生命周期、图形 | Apache License 2.0 |
| [Kotlin 与 kotlinx.coroutines](https://kotlinlang.org/)（2.5.0 / 1.10.2） | 编程语言、编译器插件与协程 | Apache License 2.0 |
| [OkHttp](https://square.github.io/okhttp/) 4.12.0 | 教务统一认证、登录与查询所用的 HTTP 客户端 | Apache License 2.0 |
| [Rust 依赖库](rust-core/Cargo.toml)（`serde`、`serde_json`、`jni`、`regex`、`chrono` 以及 `rust-core/Cargo.lock` 锁定的传递依赖） | JSON、JNI 桥接、解析与日期处理 | MIT / Apache-2.0（按各依赖库自身许可，详见 `Cargo.lock` 与 crates.io 元数据） |
| [unslop](https://heydamir.design/unslop)，作者 Damir Sokolovsky（[@heydamir](https://x.com/heydamir)） | 设计方法与设计变量参考；不包含其代码 | CC BY 4.0 |

## 署名说明

- Miuix 与 AndroidX、OkHttp、Kotlin 的许可证文本会在其构建产物提供时并入 APK 的许可证资源；项目同时在应用内“关于”页注明 Miuix。
- 按许可证要求，unslop 署名（“unslop by @heydamir”，CC BY 4.0）保留在 README、`docs/DESIGN.md` 与应用内“关于”页中。
- 参考应用“今天上什么 3.0.0”与用户提供的逆向工程报告仅用于了解产品范围、学校作息与正方教务协议；本仓库不包含它们的代码、图片或其他资源。