# 页面与 API 对应表

这份页面表同时描述当前已经实现的 React 页面和后端边界。

| 页面 | 核心操作 | 使用的 Message |
| --- | --- | --- |
| 1. 欢迎与账户入口 | 注册或使用密码登录，并保存 token | `RegisterUserMessage`、`LoginUserMessage` |
| 2. 我的工作台 | 获取身份、查看自己的 Bot | `GetCurrentUserMessage`、`ListMyBotsMessage` |
| 3. 模板图鉴 | 浏览 Bot 模板 | `ListBotTemplatesMessage` |
| 4. 创建 Bot | 从模板创建 Bot | `ListBotTemplatesMessage`、`CreateBotMessage` |
| 5. Bot 总览 | 聚合查看资料、技能和部署 | `GetBotDetailMessage` |
| 6. 人设工作室 | 更新五个人设字段 | `GetBotDetailMessage`、`UpdateBotPersonaMessage` |
| 7. 技能工作室 | 添加技能、启用或停用技能 | `GetBotDetailMessage`、`AddBotSkillMessage`、`SetBotSkillEnabledMessage` |
| 8. 对话沙盒 | 真实发送、保存消息、查看失败、幂等重试和读取历史 | `SendSandboxMessageMessage`、`ListConversationMessagesMessage` |
| 9. 部署中心 | 创建 Pending 部署配置 | `GetBotDetailMessage`、`CreateDeploymentMessage` |
| 10. 统计中心 | 查看会话、消息和活跃部署统计 | `GetBotStatisticsMessage` |

## 三分钟演示主线

```text
浏览模板
  -> 创建 Bot
  -> 修改人设
  -> 添加群聊技能
  -> 检查沙盒记录边界
  -> 创建 Pending 部署配置
  -> 查看统计
```

页面数量符合“约十个页面”的要求，同时所有页面都服务于同一个完整流程。
