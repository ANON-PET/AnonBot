# 只读资料能力 Code Review 检查点

更新日期：2026-11-05

## 本轮停在哪里

本轮完成“平台只读能力 1A”，形成可以运行和讲解的最小闭环：

1. 用户粘贴 B站、小黑盒或抖音的 HTTPS 链接。
2. 用户提供自己在页面中看到的标题、简介、字幕或帖子正文。
3. 后端根据强类型 URL 识别平台。
4. DeepSeek/Ollama 主模型只根据这些输入生成摘要。
5. 摘要与原始链接保存到 PostgreSQL。
6. 用户可以查看资料卡、打开原链接或删除资料卡。

没有实现平台搜索、自动抓取、浏览器控制、点赞、关注、评论和发布。抖音官方关键词搜索需要应用及特殊权限；B站与小黑盒也没有适合本课程项目直接匿名调用的通用资讯搜索接口。当前实现不会用非官方爬虫冒充稳定 API。

## 类型如何体现

- `ResearchItemId`：资料卡主键，只接受正数。
- `ResearchPlatform`：只允许 `Bilibili / Heybox / Douyin`。
- `ResearchSourceUrl`：只接受 HTTPS 和三个受支持平台的域名，并从域名得到平台。
- `ResearchTitle`：1—200 字符。
- `ResearchSourceText`：1—6000 字符，只在生成摘要时使用，不持久化。
- `ResearchSummary`：1—4000 字符。
- `ResearchItem`：把所有值类型组合成不可变领域对象。

因此 URL、标题、正文和摘要虽然底层都是字符串，但在业务层不能互相误传。

## 前后端闭环

```text
ResearchForm
  → CreateResearchDigestMessage.ts
  → POST /api/createresearchdigest
  → ResearchRoutes 将 token 转为可信 UserId
  → CreateResearchDigestMessage.plan(connection)
  → 主模型生成摘要
  → ResearchItemTable.insertOrUpdate
  → CreateResearchDigestResponse
  → useResearchPage reload
  → ResearchList 自动重绘
```

同一个用户重复提交同一链接时更新原资料卡，不创建重复记录。数据库只保存 URL、标题、摘要和所有者，不保存用户粘贴的整段原文。

## 数量变化

- 公开 API：21 → 24，新增创建摘要、列出资料、删除资料三个操作。
- 后端业务 Message：24 → 27，内部 Message 仍为三个。
- 数据库表：10 → 11，只增加 `research_items`。
- 前端路由页面：11 → 12，增加 `/research`。

这三个 API 和一张表共同形成完整功能，不存在只转发的 Service 层或空占位接口。

## 下一检查点

下一阶段应从以下两条路线二选一，不应同时铺开：

1. 获得某个平台正式开放接口和权限后，实现该平台真实搜索与元数据读取。
2. 做用户本机浏览器扩展，把当前可见页面的结构化内容明确发送到本系统。

然后再让 QQ 私聊命令创建同一种 `ResearchItem`，复用本轮 API/Table，而不是复制一套平台业务逻辑。
