# 公开页面元数据读取 Code Review 检查点

更新日期：2026-11-05

## 本轮完成

资料侦察站增加 `InspectResearchSourceMessage`：

- B站与小黑盒链接：后端尝试读取公开 HTML 中的标题、简介和作者/UP主字段。
- 抖音链接：明确拒绝服务端读取，提示用户在本机已登录浏览器中复制可见内容。
- 成功读取后只填充前端表单，用户确认并点击“生成摘要并保存”后才调用模型和写数据库。

这仍然不是平台搜索 API，也不会读取登录 Cookie、账号收藏或私有内容。

## 安全边界

`ResearchSourceUrl` 先限制为三个平台的 HTTPS 域名。每次网络请求还会：

1. 解析目标 DNS，拒绝本机、局域网、链路本地、组播和 IPv6 私有地址。
2. 禁止自动重定向；最多手动跟随三次。
3. 每次重定向重新做强类型 URL 与网络地址验证。
4. 禁止跨平台重定向。
5. 只接受 HTML/XHTML。
6. 连接超时 5 秒、请求超时 10 秒。
7. 最多读取 512 KB 响应。

因此这个 API 不是任意 URL 代理，也不会把网页 HTML 返回给前端。

## 类型和职责

- `ResearchDescription`：1—2000 字符。
- `ResearchAuthorName`：1—200 字符。
- `InspectedResearchSource`：组合最终 URL、平台、标题、可选简介和可选作者。
- `ResearchMetadataParser`：纯解析 HTML，不执行网络请求。
- `InspectResearchSourceMessage.plan`：承担受控网络副作用。
- `InspectResearchSourceResponse`：只返回前端需要的结构化字段。

HTML 使用 jsoup 1.24.1 解析，不在业务代码中用正则表达式操作 HTML。

## 数量变化

- 公开 API：24 → 25。
- 后端业务 Message：27 → 28。
- 表：仍为 11 张。
- 页面：仍为 12 个。

## 尚未实现

- 平台内真实搜索结果列表。
- B站字幕或视频音频转写。
- 小黑盒完整帖子正文抓取。
- 抖音浏览器扩展自动提取。
- 任何点赞、关注、收藏、评论或发布。

以上能力需要正式开放接口、明确授权或单独的本机浏览器扩展，不能把公开 HTML 元数据读取描述成已经实现了完整平台接入。
