export type ChatPlatform = 'qq_official_bot' | 'onebot_v11' | 'web_sandbox'
export type DeploymentStatus = 'pending' | 'starting' | 'running' | 'stopped' | 'failed'

export interface BotDeployment {
  id: number
  botId: number
  platform: ChatPlatform
  externalBotId: string | null
  authorizedRequesterId: number | null
  status: DeploymentStatus
  lastError: string | null
  lastConnectedAt: string | null
  lastDisconnectedAt: string | null
  lastEventAt: string | null
  connectionAttempts: number
  createdAt: string
  updatedAt: string
}

export interface OneBotDeploymentSetup {
  deploymentId: number
  webSocketUrl: string
  accessToken: string
  privateMessagesEnabled: boolean
  groupMessagesEnabled: boolean
}

export interface CreateDeploymentResponse {
  deployment: BotDeployment
  oneBotSetup: OneBotDeploymentSetup | null
}

export interface DeleteDeploymentResponse { deletedDeploymentId: number }

export interface RegenerateOneBotSetupResponse {
  deployment: BotDeployment
  oneBotSetup: OneBotDeploymentSetup
}

export interface ApplySnowLumaConfigResponse { configured: boolean }
