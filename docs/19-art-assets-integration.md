# 用户美术资源整合说明

更新日期：2026-11-01

## 1. 使用原则

本轮只使用用户提供的 `dsh-art-assets.zip`，没有调用图像生成工具，也没有下载其他素材。资源只承担视觉表达，不进入 Bot、部署或会话等业务状态。

## 2. 已接入资源

| 原资源 | 前端用途 |
| --- | --- |
| `dsh-video-skin/assets/background.mp4` | 欢迎页和登录后页面的全屏循环视频背景 |
| `dsh-video-skin/assets/boot.mp4` | 每个浏览器会话首次进入时的可跳过启动动画 |
| `maid-atelier-maid-left-v5.webp` | 欢迎页工坊引导员完整立绘 |
| `maid-atelier-maid-right-v7.webp` | 工作台无 Bot 时的清单角色 |
| `maid-atelier-palace-night-v4.webp` | 视频加载前及减少动态效果模式的静态海报 |
| `plugin-icon.png` | 侧栏品牌图标和启动动画品牌标识 |
| `maid-workspace-ribbon-v2.webp` | 工作台交付范围缎带 |
| `maid-settings-frame-v1.webp` | 各页面标题下方装饰边框 |
| `maid-sidebar-corner-v1.webp` | 侧栏和卡片金色角花 |
| `maid-bottom-crest-v1.webp` | 侧栏底部徽记 |
| `maid-composer-frame-v4.webp` | 沙盒边界卡片装饰 |
| 三种透明表情 | 页面助手、模板卡片和沙盒等待状态 |

## 3. 没有强行使用的资源

- `orca-link` 黑白角色与当前蓝色女仆工坊视觉语言冲突，因此没有混入同一页面。
- 插件预览截图是上游产品界面截图，不适合作为本项目的业务图片。
- `boot-error` 素材只适合真正的全屏启动失败场景；目前前端已有结构化错误卡片，不伪造启动故障。
- 日间宫殿图暂不使用，因为当前页面只实现深色主题。

## 4. 当前缺少的资源

如果继续完善，最有价值的是由用户补充以下素材：

1. QQ Official Bot 或 OneBot 平台标识，最好是透明 SVG/PNG，并确认允许在作业中使用。
2. 每个 Bot 模板各自的方形头像，例如“社团学姐”“游戏主持人”，建议至少 512×512。
3. 如果要做浅色主题，需要一套与当前角色一致的浅色卡片纹理和视频/静态背景。

在拿到这些素材前，项目会继续使用 Lucide 图标和现有角色表情，不自行生成替代图片。

## 5. 许可

- 视频皮肤资源：MIT，见 `frontend/public/assets/video-skin/LICENSE.txt`。
- 女仆工坊美术：CC BY-NC-SA 4.0，见 `frontend/public/assets/maid-atelier/` 与 `frontend/public/assets/companion/` 中的许可和署名文件。
- 女仆美术仅限当前课程项目的非商业展示；商业化前应替换资源或另行取得授权。
