# 公开内容发现与 QQ 空间定时发布检查点

更新日期：2026-11-06

## 本轮实际完成

1. 修复资料侦察站页眉装饰图越界：改为页眉下方的细线，不再让大图压住说明文字。
2. `DiscoverResearchSourcesMessage` 通过 RSSHub 读取 B站关键词搜索流和小黑盒游戏资讯流；标题与简介按关键词和偏好词初筛，最多返回 12 条。小黑盒目前从资讯流中筛选，不是全站帖子搜索。
3. 前端展示发现候选、命中的词、原文链接，并可把标题/简介填进现有资料卡表单。用户仍需打开原文核对；系统没有观看视频。
4. 授权操作 QQ 可发 `/find bilibili 关键词 | 偏好词` 或 `/find heybox 关键词 | 偏好词`，最多收到三条候选链接。原 `/search` 交接命令保留。
5. 新增一个 `qzone_posts` 表、四个公开 Message、四个对应前端 API class，以及一个内部定时发布 Message。发布台可创建纯文字草稿、设定可见范围和计划时间、逐条核对并确认、删除未发送草稿、查看状态。
6. 后端仅在配置 SnowLuma HTTP 根地址和预期 QQ 后启动发布轮询。每 30 秒认领到期且已确认的草稿，先调用 `get_login_info` 核对账号，再调用 `send_qzone_msg`。只有 `retcode=0` 且取得帖子 `tid` 才标记 `published`。

## 类型与状态

- `ResearchPlatform`：仅 B站、小黑盒参与发现；抖音仍为手动可见内容路线。
- `ResearchSearchQuery` / `ResearchPreference`：关键词与偏好词边界。当前是文字匹配，不是模型对“有趣/高质量”的判断。
- `DiscoveredResearchSource`：平台资料对象加命中词；未写数据库，用户确认后才复用资料卡流程。
- `QzonePostId`、`QzonePostContent`、`QzoneRemotePostId`：区分本地主键、正文和 SnowLuma 返回的帖子 ID。
- `QzoneVisibility`：`everyone/friends/only_me`，明确映射到 SnowLuma 的 `ugc_right` 1/4/64。
- `QzonePostStatus`：`draft → approved → sending → published/failed`。发送结果不明时停在 `failed`，不会自动重试。

## 前后端链路

```text
PublishingPage → Create/ApproveQzonePostMessage.ts → 认证路由 →
Scala Message.plan(connection) → QzonePostTable → PostgreSQL

到期且已确认 → PublishDueQzonePostsMessage.plan(connection) →
QzonePostTable.claimDue → SnowLuma get_login_info → send_qzone_msg →
检查 retcode/tid → QzonePostTable.markPublished 或 markFailed
```

`ownerId` 由 token 在路由边界解析；用户请求不包含可信身份。账号校验通过进程环境的 `QQBOT_SNOWLUMA_HTTP_EXPECTED_QQ` 完成；客户端只允许连接本机 HTTP。SnowLuma 登录、凭证输入和真实 QQ 测试由用户在 Windows 上进行。服务端只保存草稿、状态和远端帖子 ID，不保存 SnowLuma token。

## 启用条件与限制

- 资料发现默认请求 `https://rsshub.app`。可设置 `QQBOT_RSSHUB_BASE_URL` 指向自己运行的 RSSHub；RSSHub 或平台限流时会明确报错。未下载或分发 RSSHub / SnowLuma 源码与二进制。使用的 RSSHub 路由是 `/bilibili/vsearch/:kw` 与 `/xiaoheihe/news`。
- QQ 空间发布需要在 **Windows 后端进程** 设置 `QQBOT_SNOWLUMA_HTTP_URL=http://127.0.0.1:3000` 和 `QQBOT_SNOWLUMA_HTTP_EXPECTED_QQ=<目标 QQ 号>`；若 SnowLuma HTTP 开了鉴权，另设 `QQBOT_SNOWLUMA_HTTP_TOKEN`。未设置 URL 时仍可保存和确认草稿，后台不会发送。设置环境变量后须重启后端。
- 后端与 SnowLuma 必须在同一 Windows 主机；定时任务只在后端运行时工作。到期时间已过的已确认草稿会在下次轮询时处理。
- 若 SnowLuma 接受发布但后续数据库更新失败，状态可能暂时停在 `sending`；五分钟后后台将其转成 `failed` 并提示到 QQ 空间核对。不会自动重试，避免重复发帖。
- B站/小黑盒评论发布尚未接入。它们需要分别确定账号授权、目标帖子 ID、发布接口和回执；不能把资料链接当成可发布目标。当前发现流程是只读的。

## 本次验证

- `sbt compile`：通过。
- `npm run build`：通过。
- PostgreSQL 在回滚事务中验证建表、审核状态更新及 `LIMIT 5 FOR UPDATE SKIP LOCKED` 认领语句：通过，没有保存测试数据。
- SnowLuma 本机模拟 HTTP 测试：登录 QQ 不符时没有发帖调用；HTTP 200 但业务 `retcode` 失败时不会认作成功。两项通过。
- RSSHub 实际可用性、SnowLuma Windows 登录、QQ 空间真实发布、浏览器视觉截图：尚未验证。当前环境访问 `rsshub.app` 超时，不能把静态编译当作平台集成成功。

## Code Review 顺序

1. `research/api/DiscoverResearchSourcesMessage.scala` 与 `research/utils/ResearchSourceMatcher.scala`。
2. `publishing/objects/` 的 ID、枚举、状态和值类型。
3. `publishing/tables/QzonePostTable/` 的建表约束、认领和状态更新。
4. `publishing/api/` 四个公开消息与一个内部发布消息。
5. `infrastructure/publishing/SnowLumaQzoneClient.scala` 的账号校验及返回码处理。
6. `frontend/src/pages/research/` 与 `frontend/src/pages/publishing/` 的输入、确认和状态展示。
