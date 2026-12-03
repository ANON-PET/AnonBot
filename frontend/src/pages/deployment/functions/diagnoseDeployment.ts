import type { BotDeployment } from '@/apis/deployments/objects'

export interface DeploymentDiagnosis {
  title: string
  nextSteps: string[]
}

export function diagnoseDeployment(deployment: BotDeployment): DeploymentDiagnosis {
  if (deployment.status === 'running') return {
    title: '连接已建立',
    nextSteps: deployment.lastEventAt === null
      ? ['从另一 QQ 账号给机器人发送一条私聊，确认收到事件与回复。群聊当前不会回复。']
      : ['已收到事件；若没有回复，请查看后端终端中的模型调用错误。'],
  }
  if (deployment.status === 'failed') return {
    title: '最近一次连接失败',
    nextSteps: ['先阅读上方最近错误；核对 SnowLuma 反向 WebSocket 地址、令牌与后端窗口，再重新连接。'],
  }
  if (deployment.lastConnectedAt !== null && deployment.lastDisconnectedAt !== null) return {
    title: '曾连接，随后断开',
    nextSteps: ['检查 SnowLuma 与 QQNT 是否仍在运行，并查看 SnowLuma 控制台的断开原因。', '若重新生成过配置，旧令牌已失效，需要把新配置重新填入 SnowLuma。'],
  }
  return {
    title: '尚未观察到 SnowLuma 连接',
    nextSteps: ['确认后端正在运行，再把一次性反向 WebSocket 地址和令牌填入 SnowLuma。', '在 SnowLuma 中完成 QQ 登录并启用事件上报，然后刷新本页。'],
  }
}
