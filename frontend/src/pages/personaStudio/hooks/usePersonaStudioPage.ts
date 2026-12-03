import { useEffect, useMemo, useState, type FormEvent } from 'react'
import { GetBotDetailMessage } from '@/apis/bots/GetBotDetailMessage'
import { UpdateBotPersonaMessage } from '@/apis/bots/UpdateBotPersonaMessage'
import { GenerateBotPersonaMessage } from '@/apis/bots/GenerateBotPersonaMessage'
import type { BotPersona } from '@/apis/bots/objects'
import { buildPersonaChecks } from '@/pages/personaStudio/functions/buildPersonaChecks'
import { useAsyncResource } from '@/shared/hooks/useAsyncResource'
import { useBotRouteId } from '@/shared/hooks/useBotRouteId'
import type { MutationState } from '@/shared/types/MutationState'

const emptyPersona: BotPersona = { background: '', personality: '', speakingStyle: '', groupRole: '', systemPrompt: '' }

export function usePersonaStudioPage() {
  const botId = useBotRouteId()
  const resource = useAsyncResource(
    () => botId === null
      ? Promise.reject(new Error('地址中的 Bot ID 不是合法正整数'))
      : new GetBotDetailMessage(botId).send(),
    [botId],
  )
  const [persona, setPersona] = useState<BotPersona>(emptyPersona)
  const [saveState, setSaveState] = useState<MutationState>({ status: 'idle' })
  const [generationBrief, setGenerationBrief] = useState('')
  const [generationState, setGenerationState] = useState<MutationState>({ status: 'idle' })

  useEffect(() => {
    if (resource.state.status === 'ready') setPersona(resource.state.value.bot.persona)
  }, [resource.state])

  const checks = useMemo(() => buildPersonaChecks(persona), [persona])

  function update<Key extends keyof BotPersona>(key: Key, value: BotPersona[Key]): void {
    setPersona((current) => ({ ...current, [key]: value }))
    setSaveState({ status: 'idle' })
  }

  async function save(event: FormEvent<HTMLFormElement>): Promise<void> {
    event.preventDefault()
    if (botId === null) {
      setSaveState({ status: 'error', message: '地址中的 Bot ID 不是合法正整数' })
      return
    }
    setSaveState({ status: 'submitting' })
    try {
      await new UpdateBotPersonaMessage(botId, persona).send()
      setSaveState({
        status: 'success',
        message: '人设已保存，成员状态已更新为“已就绪”。',
      })
      resource.reload()
    } catch (problem) {
      setSaveState({
        status: 'error',
        message: problem instanceof Error ? problem.message : '保存失败',
      })
    }
  }

  async function generateDraft(): Promise<void> {
    if (botId === null || generationBrief.trim().length === 0) {
      setGenerationState({ status: 'error', message: '先用一句话描述你想要的群成员。' })
      return
    }
    setGenerationState({ status: 'submitting' })
    try {
      const response = await new GenerateBotPersonaMessage(botId, generationBrief).send()
      setPersona(response.persona)
      setSaveState({ status: 'idle' })
      setGenerationState({ status: 'success', message: '草案已填入表单。请检查并点击“保存人设”，AI 不会自动覆盖数据库。' })
    } catch (problem) {
      setGenerationState({ status: 'error', message: problem instanceof Error ? problem.message : '生成人设失败' })
    }
  }

  return {
    resource,
    persona,
    checks,
    saveState,
    generationBrief,
    generationState,
    update,
    setGenerationBrief,
    generateDraft,
    save,
  }
}
