# 用户体验改进与 QQ 能力检查点

更新日期：2026-11-07

## 本轮范围与依据

- 依据：桌面源码、`前后端系统设计知识要点与AI实现规范.md`、`rules.txt`，以及用户确认的行为。问题清单是参考资料；它描述的另一份版本有网页密钥保存，但本桌面源码没有，因此本轮采用启动时安全输入与站内引导。
- 已确认的发现策略：B站和小黑盒每天检查一次；关键词必须命中，偏好词用于文本相关性排序。匹配分只代表标题和简介的命中数，不表示内容真实质量。
- 已确认的发布策略：B站和小黑盒的公开 @ 评论逐条确认后才发布；QQ 空间评论目标按 QQ 号白名单，逐条确认后定时发送。上述评论发布能力属于下一阶段，当前尚无账号授权与评论接口。

## 已实现

1. Windows 启动入口检测 JDK、sbt、Node/npm、PostgreSQL 和端口；提示安装及建库。启动时可输入数据库密码、DeepSeek Key、RSSHub 地址、SnowLuma HTTP 地址和 token，不写入源码或提交包。SnowLuma 登录仍需用户本人完成；这不是安装器或开机自启服务。
2. 连接与设置页汇总模型配置、RSSHub 实测入口、所选 Bot 的 OneBot 连接记录、QQ 空间发布配置及对应操作入口。配置存在与真实连通分开展示。
3. B站 RSSHub 的已知 HTTP 视频链接规范化为 HTTPS；搜索可同时检查 B站/小黑盒，且单个平台失败不掩盖另一个平台结果。新每日关注写入 `research_watches`，候选写入 `research_candidates`，按来源 URL 去重。后台只在运行时按日检查，失败一小时后重试；候选按标题/简介匹配词数排序。
4. 工作台可选择 Bot；8 步路径按选中 Bot 的人设、技能、沙盒会话和部署数据计算完成状态。沙盒列出现有会话并自动选择 Web 沙盒；QQ 私聊记录只读，不再要求手填 Conversation ID。
5. 部署页根据连接状态、最近连接时间和错误给出排查方向。页面视觉修复了沙盒底部助手与输入区重叠。
6. 每日发现的候选写入与成功标记在同一数据库事务中。服务仍按既有 `Message.plan(connection)`、公开 Table 方法、强类型 ID/枚举与前后端同名 API 类组织。

## 仍未实现或未验证

- 每日候选只出现在平台内；B站/小黑盒公开 @ 评论需要平台账号、评论目标标识、逐条审核、发送回执与失败状态。不能把候选列表误称为已通知用户。
- QQ 空间目前只有**纯文字说说**的草稿、审核、计划时间与 SnowLuma 发送结构。没有评论读取、回复自己说说下的评论、评论他人说说、QQ 号白名单或评论定时队列。
- 当前连接页不能修改已经启动的后端环境变量，也不能无副作用地证明 DeepSeek、Ollama 或 SnowLuma 的实际业务可用。测试须在对应功能页操作。
- 没有 Windows 安装器、自动建库、开机自启、密码找回。Windows 启动脚本、PostgreSQL 迁移、RSSHub 实网、SnowLuma/QQ 实际行为以及视觉效果仍需在目标机器上验证。

## 下一阶段的最小 QQ 空间设计

1. **读取**：通过 SnowLuma 读取自己的说说与评论、白名单用户的说说及其评论。保存远端 `tid`、评论 ID、说说所属 QQ 号和评论作者 QQ 号为不同值类型；读权限失败单独展示。
2. **草稿与审核**：将“回复我说说下的评论”“在白名单用户说说下评论”“回复其评论”建模为不同目标类型。每条草稿包含目标、内容、计划时间、审核人、状态和来源；用户逐条确认。
3. **发送**：仅到期且已确认、目标仍在白名单的草稿可调用 SnowLuma。校验当前登录 QQ、`retcode` 与返回评论 ID；超时或结果不明时标记待核对，不自动重试，以免重复评论。登录、权限与风控结果需要 Windows 真机验证。
4. **已有发帖**：保留当前纯文字说说审核及定时发布；若需要手动立即发布，可由用户确认草稿并把计划时间设为当前或新增明确的“立即发送”动作。不要绕过逐条审核。

SnowLuma 当前公开 API 列出 `get_qzone_msg_detail` 和 `comment_qzone`，其中回复指定评论须同时提供一级父评论 ID 与作者 QQ 号；这说明接口设计有可行起点，不能替代目标 Windows 版本实测。B站/小黑盒公开 @ 评论是否可稳定发送，须先确认账号授权和接口，再实现。

## 验证结果

- `node scripts/verify-static.mjs`：通过。35 个公开后端路由与 35 个前端 API class 名称一致；14 个表初始化器；源码形态的敏感信息扫描未发现候选；Scala 17 个测试通过，TypeScript 类型检查和 Vite 构建通过。
- 上述静态检查只验证类名对齐、编译与既有协议测试。没有执行本轮 PostgreSQL 集成、Windows 启动或真实外部平台测试。

## Code Review 建议入口

1. `backend/src/main/scala/qqbot/microservices/research/objects/`、`api/` 和两个新 Table 文件夹：看类型、输入边界、去重和事务。
2. `backend/src/main/scala/qqbot/infrastructure/research/ResearchDiscoveryWorker.scala`：看每天检查与失败重试。
3. `frontend/src/pages/dashboard/`、`frontend/src/pages/sandbox/`、`frontend/src/pages/research/`、`frontend/src/pages/connections/`：看状态来源与页面行为。
4. `scripts/Start-AnonBot.ps1` 与 `docs/33-windows-start-guide.md`：在 Windows 上逐项实测启动引导。
