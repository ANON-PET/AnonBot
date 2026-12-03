import type { GetBotDetailResponse } from '@/apis/bots/objects'

export type JourneyStepStatus = 'complete' | 'next' | 'available' | 'optional'

export interface JourneyStep {
  label: string
  detail: string
  path: string
  status: JourneyStepStatus
}

export function buildJourneySteps(detail: GetBotDetailResponse): JourneyStep[] {
  const { bot, skills, deployments, sandboxConversationId } = detail
  const qqDeployments = deployments.filter((deployment) => deployment.platform === 'onebot_v11')
  const personaComplete = [bot.persona.background, bot.persona.personality, bot.persona.speakingStyle, bot.persona.groupRole]
    .every((value) => value.trim().length > 0)
  const hasRecordedConversation = sandboxConversationId !== null || qqDeployments.some((deployment) => deployment.lastEventAt !== null)

  return [
    { label: '选择模板', detail: bot.templateId === null ? '自定义创建，模板可选' : '已选择角色原型', path: '/templates', status: bot.templateId === null ? 'optional' : 'complete' },
    { label: '创建 Bot', detail: '成员已创建', path: `/bots/${bot.id}`, status: 'complete' },
    { label: '编辑人设', detail: personaComplete ? '四项人设已填写' : '背景、性格、说话方式和职责尚未填全', path: `/bots/${bot.id}/persona`, status: personaComplete ? 'complete' : 'next' },
    { label: '添加技能', detail: skills.some((skill) => skill.enabled) ? '至少一项技能已启用' : '还没有启用技能', path: `/bots/${bot.id}/skills`, status: skills.some((skill) => skill.enabled) ? 'complete' : 'next' },
    { label: '沙盒试聊', detail: sandboxConversationId === null ? '还没有 Web 试聊会话' : '已有 Web 试聊会话', path: `/bots/${bot.id}/sandbox`, status: sandboxConversationId === null ? 'next' : 'complete' },
    { label: '创建部署', detail: qqDeployments.length === 0 ? '还没有 QQ 私聊部署' : 'QQ 私聊部署已创建', path: `/bots/${bot.id}/deploy`, status: qqDeployments.length === 0 ? 'next' : 'complete' },
    { label: '查看状态', detail: qqDeployments.some((deployment) => deployment.status === 'running') ? '至少一个 QQ 连接正在运行' : 'QQ 连接尚未显示运行中', path: `/bots/${bot.id}/deploy`, status: qqDeployments.some((deployment) => deployment.status === 'running') ? 'complete' : 'next' },
    { label: '对话记录', detail: hasRecordedConversation ? '已有可查看的记录' : '产生对话后可查看', path: `/bots/${bot.id}/sandbox`, status: hasRecordedConversation ? 'available' : 'next' },
  ]
}
