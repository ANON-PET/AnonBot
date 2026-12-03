import type { ChatPlatform } from '@/apis/deployments/objects'

export const platformNames: Record<ChatPlatform, string> = {
  web_sandbox: 'Web 沙盒',
  qq_official_bot: 'QQ 官方 Bot（后续）',
  onebot_v11: 'SnowLuma · OneBot v11',
}
