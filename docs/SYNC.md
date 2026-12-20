# 教务同步说明

TodayCourse 的教务协议依据用户提供的《逆向工程报告.md》和参考应用“今天上什么 3.0.0”所公开的协议信息重新实现；没有复制参考应用的 Java 代码、资源或 DEX。所有 HTTP 交互在 Kotlin `JwcClient`，表单/JSON 解析与统计在 Rust `todaycourse_core`。

## 适用入口

- 学校：柳州职业技术大学
- 统一身份认证：`http://authserver.lzzy.net/authserver/login?service=http%3A%2F%2Fzfjw.lzzy.net%2Fsso%2Fjziotlogin`
- 教务服务：`http://zfjw.lzzy.net`
- 登录后会话确认：`http://zfjw.lzzy.net/xtgl/index_initMenu.html`

仅这两个主机在白名单内；它们也是应用唯一会发起网络请求的地址。

## 登录流程

1. GET 统一身份认证登录页，解析隐藏字段 `lt`、`execution`、`dllt`、`rmShown` 等（Rust `parse_cas_form`）。
2. 若页面含验证码区域（`cpatchaDiv` 等），客户端返回“教务本次要求验证码，请稍后再试”，不会提交登录表单。
3. 表单以 `application/x-www-form-urlencoded` POST：
   - 保留页面隐藏字段
   - `username`、`password`
   - `_eventId=submit`
   - `rememberMe=on`
4. 手动跟随重定向，把 Cookie 按主机保存在内存；最终访问 `http://zfjw.lzzy.net/xtgl/index_initMenu.html` 确认已进入教务首页。
5. 通过 Rust `classify_login_response` 判断登录结果：出现明确失败文案时返回“学号或密码不正确，请核对后重试”等中文提示；未通过会话确认时返回登录失败提示。

没有 WebView，也不执行页面脚本；因此不支持图形验证码、滑块或学校额外启用的二次认证。

## 学期代码规则

应用以“学年的秋季年份 + 秋/春”保存当前学期，提交给教务时换算为正方 `xnm` / `xqm`：

| 当前月份 | 默认学年 | 默认学期 | `xnm` | `xqm` |
| --- | --- | --- | --- | --- |
| 1 月 | 上一年 | 秋季 | 年份 − 1 | `3` |
| 2–7 月 | 上一年 | 春季 | 年份 − 1 | `12` |
| 8–12 月 | 当年 | 秋季 | 年份 | `3` |

用户可在设置中手动切换年份与秋/春，并设置第 1 周周一的日期。每周课表与“当前周”计算以此日期为起点，最多显示 60 周；学期开始前的日期夹到第 1 周。

## 接口与字段

三个部分分别请求、分别判定成功/失败；某一部分失败不会丢弃其他部分的成功结果，也不删除该部分上一次的本地数据。

### 课表

- 路径候选依次尝试：
  1. `/jwglxt/kbcx/xskbcx_cxXsKb.html?gnmkdm=N2151`
  2. `/kbcx/xskbcx_cxXsKb.html?gnmkdm=N2151`
  3. `/jwglxt/kbcx/xskbcxZccx_cxXsKb.html?gnmkdm=N2154`
- 表单：`xnm`、`xqm`、`kzlx=ck`、`kbmc=`
- 解析：正方 `kbList` 中的课程条目（课程名、教师、教室、星期、节次、周次等），周次字符串由 Rust `weeks::parse_weeks` 解析，支持 `1-16周(单)`、`1-8周、10-16周` 与中文全角标点归一化。
- 合并：同步得到的课程带 `source="sync"`，手动课程带 `source="manual"`；同步成功只替换 `sync` 来源的课程，手动课程保留，并按星期与节次排序。

### 考试

- 路径候选：
  1. `/jwglxt/kwgl/kscx_cxXsksxxIndex.html?doType=query&gnmkdm=N358105`
  2. `/kwgl/kscx_cxXsksxxIndex.html?doType=query&gnmkdm=N358105`
- 表单：`xnm`、`xqm`、`kcmc=`、`_search=false`、`nd=<当前毫秒时间戳>`、`queryModel.showCount=100`、`queryModel.currentPage=1`、`queryModel.sortName=`、`queryModel.sortOrder=asc`、`time=1`
- 解析：考试名称、日期、开始/结束时间、地点、座位、考核方式等；缺失字段保持为空，界面按“日期未知排后”的规则展示。

### 成绩

- 路径候选：
  1. `/jwglxt/cjcx/cjcx_cxDgXscj.html?doType=query&gnmkdm=N305005`
  2. `/cjcx/cjcx_cxDgXscj.html?doType=query&gnmkdm=N305005`
- 表单与考试接口相同，唯一区别 `queryModel.showCount=200`。
- 解析：课程名、成绩（数字或等级）、学分、绩点、考核方式、学期等。
- 统计由 Rust `grade_insights` 完成（全部在本地）：
  - **加权平均分**：对可解析为数字的成绩按学分加权；学分合计为 0 时显示为空。
  - **平均绩点**：有学分时按学分加权，否则退化为所有绩点的简单平均。
  - **总学分 / 已通过学分**：总学分累加全部学分；已通过只统计通过状态（通过等级或数字 ≥ 60）。
  - **已通过 / 未通过计数**：按成绩文本与数字判定。
  - **分布**：仅统计数字成绩，分为 90+、80–89、70–79、60–69、<60。

## 错误处理与合并策略

- 单接口返回“未登录/会话失效”样式代码（如 901）或登录重定向时，该部分报“登录状态已失效，请重新登录”，其他部分仍可成功。
- 网络异常映射为中文说明：超时、无法连接、DNS 失败、TLS 失败、服务返回非 2xx 等。
- 解析失败保留旧数据；上次同步状态写入本地状态（成功 / 部分成功 / 失败及说明），在课表页和设置页展示。
- 同步成功后“最近同步”记录时间；失败不清空已有课表、考试或成绩，也不改变凭据，除非用户显式关闭“记住”。

## 已知边界

- 学校升级正方版本后，接口路径、字段名或登录页结构可能变化，需要按新页面重新核对解析器与单元测试。
- 客户端没有实现验证码登录回退，也无法在应用内展示教务公告或选课功能。
- 同步只覆盖当前选中学期；切换学期后需再次同步才能看到该学期数据。
- 当前真实登录流程未在本构建环境实测（没有可用设备与有效账号），仅依据报告协议与静态代码检查；首次真机同步若遇到页面结构差异，错误信息会保存在“最近同步”卡片中，可据此调整解析器。