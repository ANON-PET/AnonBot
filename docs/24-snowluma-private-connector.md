# SnowLuma 私聊连接说明

## 创建配置

1. 启动 PostgreSQL、Scala 后端和 React 前端。
2. 在 Bot 部署页选择 `SnowLuma · OneBot v11`。
3. 输入 SnowLuma 实际登录的测试 QQ 号。
4. 输入允许执行资料命令的操作 QQ 号。它和 SnowLuma 登录 QQ 是两个身份。
5. 保持 SnowLuma 停止，创建部署。平台会尝试将一次性连接配置写入 `QQBOT_SNOWLUMA_HOME/config/onebot_<登录QQ号>.json`，只替换名为 `anon-bot-platform` 的反向 WebSocket 客户端；已有文件会先备份。
6. 页面显示“已写入”后启动 SnowLuma；如果显示失败，先按错误提示处理并点击“重试写入”。页面下方还提供手动备用片段，合并进已有 `wsClients`，不要整文件覆盖。

资料命令使用四段格式：

```text
/research
https://平台链接
标题
需要整理的可见正文
```

只有部署时绑定的操作 QQ 可以执行该命令。普通私聊仍进入 Bot 对话；群消息继续在入库和模型调用前忽略。

授权操作 QQ 也可以请求平台搜索入口：

```text
/search bilibili 关键词
/search douyin 关键词
/search heybox 关键词
```

B站和抖音返回平台搜索页；小黑盒返回客户端搜索提示。该命令不会声称后端已经抓取搜索结果。

生成配置中的关键字段应为：

| 字段 | 值/含义 |
| --- | --- |
| `networks.wsClients[].url` | `ws://127.0.0.1:8080/connectors/onebot/v11/ws` |
| `role` | `Universal` |
| `accessToken` | 部署页只显示一次的连接令牌，不要发送到聊天或截图中 |
| `messageFormat` | `array` |
| `reportSelfMessage` | `false`，避免机器人回复自身消息 |
| `reconnectIntervalMs` | `5000` |
| `mode` | 新建账号配置时使用 `overlay`，保留全局设置；已有配置保持其原有模式 |

部署状态含义：`pending` 表示尚未观察到连接；`running` 表示反向 WebSocket 已认证；`stopped` 表示曾连接后正常断开。部署页同时显示连接次数、最近连接、最近事件、最近断开和脱敏错误。它们反映连接器边界，不等于 QQ 平台长期稳定或无风控风险。

连接令牌丢失后不能从数据库恢复，因为数据库只存哈希。部署页提供“重新生成连接配置”：它会生成新令牌、让旧令牌立即失效，并将部署状态恢复为 `pending`，随后尝试自动更新 SnowLuma 文件。若 SnowLuma 正运行，须先停止并点击“重试写入”。部署也可以由创建者删除；删除后旧连接不能再处理消息。

## 当前行为

- 私聊：保存消息、调用模型、保存回答并回发。
- 群聊：识别后忽略。
- 自身消息：配置为不上报，防止机器人回复自己形成循环。
- 重复消息：使用稳定请求 ID 返回已有生成结果。
- 模型失败：保存失败状态，不发送伪造成功回复。
- 令牌轮换：每次处理事件前重新确认当前令牌，旧 WebSocket 不会因尚未物理断开而继续工作。

## Windows 联调时只需记录

如果连接失败，只需要保留下面三类脱敏信息：

- Scala 后端报错文字。
- SnowLuma 的连接状态和错误文字。
- 出错事件 JSON 的字段名称；删除 QQ 号、消息正文、token、Cookie 和公网地址。

不要发送完整 SnowLuma 登录目录、账号数据库、Cookie、二维码或真实连接令牌。
