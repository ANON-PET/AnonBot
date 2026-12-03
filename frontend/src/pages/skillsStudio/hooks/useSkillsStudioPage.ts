import { useState, type FormEvent } from 'react'
import { GetBotDetailMessage } from '@/apis/bots/GetBotDetailMessage'
import { AddBotSkillMessage } from '@/apis/skills/AddBotSkillMessage'
import { SetBotSkillEnabledMessage } from '@/apis/skills/SetBotSkillEnabledMessage'
import type { SkillType } from '@/apis/skills/objects'
import { useAsyncResource } from '@/shared/hooks/useAsyncResource'
import { useBotRouteId } from '@/shared/hooks/useBotRouteId'

export function useSkillsStudioPage() {
  const botId = useBotRouteId()
  const resource = useAsyncResource(
    () => botId === null
      ? Promise.reject(new Error('地址中的 Bot ID 不是合法正整数'))
      : new GetBotDetailMessage(botId).send(),
    [botId],
  )
  const [name, setName] = useState('')
  const [skillType, setSkillType] = useState<SkillType>('question_answer')
  const [instructions, setInstructions] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)
  const [changingSkillId, setChangingSkillId] = useState<number | null>(null)

  async function add(event: FormEvent<HTMLFormElement>): Promise<void> {
    event.preventDefault()
    if (botId === null) {
      setError('地址中的 Bot ID 不是合法正整数')
      return
    }
    setSubmitting(true)
    setError(null)
    try {
      await new AddBotSkillMessage(
        botId,
        name.trim(),
        skillType,
        instructions.trim(),
      ).send()
      setName('')
      setInstructions('')
      resource.reload()
    } catch (problem) {
      setError(problem instanceof Error ? problem.message : '添加失败')
    } finally {
      setSubmitting(false)
    }
  }

  async function toggle(skillId: number, enabled: boolean): Promise<void> {
    setChangingSkillId(skillId)
    setError(null)
    try {
      await new SetBotSkillEnabledMessage(skillId, enabled).send()
      resource.reload()
    } catch (problem) {
      setError(problem instanceof Error ? problem.message : '操作失败')
    } finally {
      setChangingSkillId(null)
    }
  }

  return {
    resource,
    form: { name, skillType, instructions },
    status: { error, submitting, changingSkillId },
    actions: { setName, setSkillType, setInstructions, add, toggle },
  }
}
