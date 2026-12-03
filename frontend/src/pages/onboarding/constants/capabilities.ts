import { Bot, MessagesSquare, WandSparkles, type LucideIcon } from 'lucide-react'

export interface CapabilityItem { icon: LucideIcon; title: string; text: string }

export const capabilities: CapabilityItem[] = [
  { icon: Bot, title: '从此诞生', text: '选择模板、名字与人设，认真定义它是谁。' },
  { icon: WandSparkles, title: '学习成长', text: '组合技能，在沙盒中检查它应该如何回应。' },
  { icon: MessagesSquare, title: '走进群聊', text: 'QQ 接入完成后部署，持续观察状态与对话记录。' },
]
