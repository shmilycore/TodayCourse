## 改动摘要

<!-- 一两句话说明这个 PR 做了什么、为什么需要。关联 Issue 可写 Fixes #123。 -->

## 主要改动

- 

## 验证方式

<!-- 列出实际运行过的命令、设备或手动检查；未运行的部分请说明原因。 -->

- [ ] `scripts/ci.sh` 全绿（或附上未运行 Android 部分的原因）
- [ ] 手动检查（如有界面改动，请写明设备与步骤）

## 检查清单

- [ ] 改动聚焦单一目的，提交信息符合 Conventional Commits
- [ ] 没有提交 `keystore.properties`、`*.jks`、`local.properties`、APK、构建目录或生成的 `.so`
- [ ] 没有包含真实学号、密码、Cookie 或成绩等个人数据
- [ ] 修改 Rust 逻辑时已补充或更新 `rust-core` 单元测试
- [ ] 修改 Kotlin 纯逻辑时已补充 `app/src/test` 测试
- [ ] 涉及用户可见行为的变化已更新 `CHANGELOG.md` 的 `Unreleased` 段落
- [ ] 涉及权限、网络白名单、凭据存储或备份规则时已同步更新 `docs/SECURITY.md` / `docs/SYNC.md`
- [ ] 界面改动保持 Miuix 组件与 unslop 方向（浅/深纸面色板、无渐变或 emoji 图标）