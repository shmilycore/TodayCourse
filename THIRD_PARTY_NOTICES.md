# Third-party notices

TodayCourse's own source code is licensed under the [MIT License](LICENSE). The Android application uses or follows the following third-party works:

| Component | Use | License |
| --- | --- | --- |
| [Miuix](https://github.com/compose-miuix-ui/miuix) (`top.yukonga.miuix.kmp:miuix-ui-android`, `miuix-icons-symbol-android` 0.9.5-rc06) | UI components, icons and theme primitives | Apache License 2.0 |
| [AndroidX / Jetpack Compose](https://developer.android.com/jetpack/androidx) (`activity-compose` 1.13.1 and transitive artifacts) | Activity integration, Compose runtime/UI, lifecycle, graphics | Apache License 2.0 |
| [Kotlin & kotlinx.coroutines](https://kotlinlang.org/) (2.5.0 / 1.10.2) | Language, compiler plugin and coroutines | Apache License 2.0 |
| [OkHttp](https://square.github.io/okhttp/) 4.12.0 | HTTP client for JWXT CAS/login and queries | Apache License 2.0 |
| [Rust crates](rust-core/Cargo.toml) (`serde`, `serde_json`, `jni`, `regex`, `chrono` and transitive crates pinned in `rust-core/Cargo.lock`) | JSON, JNI bridge, parsing and date helpers | MIT / Apache-2.0 (per crate; see `Cargo.lock` and crates.io metadata) |
| [unslop](https://heydamir.design/unslop) by Damir Sokolovsky ([@heydamir](https://x.com/heydamir)) | Design method and token references; no code bundled | CC BY 4.0 |

## Attribution notes

- Miuix and AndroidX/OkHttp/Kotlin license texts are included in the APK's merged license assets where their artifacts provide them; the project also credits Miuix in the in-app About page.
- The unslop credit ("unslop by @heydamir", CC BY 4.0) is kept in the README, `docs/DESIGN.md`, and the in-app About page as required by the license.
- The reference APK "今天上什么 3.0.0" and the user-provided reverse-engineering report were used only to understand the product scope, school schedule and JWXT protocol. None of their code, images, or other assets are included in this repository.