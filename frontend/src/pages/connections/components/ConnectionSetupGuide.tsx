import { Link } from 'react-router-dom'
import { Card } from '@/components/ui/Card'

const steps = [
  { title: '1. 启动数据库与前后端', text: '首次安装 PostgreSQL 后，用 pgAdmin 创建 qqbot 角色和同名数据库。此后在项目根目录双击 Start-AnonBot.cmd；脚本检查依赖并隐藏输入数据库密码。', to: '/dashboard', action: '返回工作台' },
  { title: '2. 配置两种模型 Key', text: '在本页“模型与密钥”分别保存 Bot 聊天 Key 和平台辅助 Key，随后点击测试连接。平台保存的 Key 优先于启动脚本中的环境变量，保存后新请求立即生效。', to: '/connections', action: '查看模型与密钥' },
  { title: '3. 连接 QQ 私聊', text: '先保持 SnowLuma 停止，在 Bot 部署页创建连接并检查 OneBot 配置是否自动写入；再启动 SnowLuma，由你在 Windows 本机完成 QQ 登录和 hook。刷新部署页查看连接和事件状态。', to: '/dashboard', action: '选择 Bot 部署' },
  { title: '4. 测试资料发现与空间发布', text: 'RSSHub 不通时可在下次启动时输入可用镜像或本机地址。QQ 空间发布需要在启动时配置 SnowLuma 本机 HTTP 地址与登录 QQ，修改后重启后端；“已配置”不保证实际发帖成功。', to: '/research', action: '打开资料侦察站' },
  { title: '5. 配置 QQ 空间评论', text: '在发布台添加可评论的 QQ 白名单，选择说说与评论，逐条核对草稿并设置时间。回复自己说说下的评论不受白名单限制；发送前会再次核对目标。SnowLuma 动作需在 Windows 实测。', to: '/publishing', action: '打开发布台' },
  { title: '6. 配置公开 @ 评论', text: '在资料侦察站填入你在 B站／小黑盒的公开 ID 与名称。另备 Bot 专属账号，由你在 Edge 网页登录，再配置 OpenCLI 与 xiaoheihe-cli。逐条确认草稿后才尝试发评论；首次须用被 @ 账号检查通知。', to: '/research', action: '审核候选评论' },
] as const

export function ConnectionSetupGuide() {
  return <section className="grid gap-4"><div><h2 className="text-lg font-semibold text-white">从零到可用</h2><p className="mt-1 text-sm text-slate-400">按顺序操作。所有账号登录和密钥输入都在你自己的 Windows 电脑上完成。</p></div><div className="grid gap-4 md:grid-cols-2">{steps.map((step) => <Card key={step.title} className="flex flex-col gap-3 p-5"><h3 className="font-semibold text-white">{step.title}</h3><p className="flex-1 text-sm leading-6 text-slate-400">{step.text}</p><Link className="text-sm text-cyan-200" to={step.to}>{step.action} →</Link></Card>)}</div></section>
}
