import type { OneBotDeploymentSetup } from '@/apis/deployments/objects'

export function buildSnowLumaConfig(setup: OneBotDeploymentSetup): string {
  return JSON.stringify({
    mode: 'overlay',
    networks: {
      wsClients: [{
        name: 'anon-bot-platform',
        enabled: true,
        url: setup.webSocketUrl,
        role: 'Universal',
        accessToken: setup.accessToken,
        messageFormat: 'array',
        reportSelfMessage: false,
        reconnectIntervalMs: 5000,
      }],
    },
  }, null, 2)
}
