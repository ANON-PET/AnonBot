import { useMemo, useState, type FormEvent } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import { CreateBotMessage } from '@/apis/bots/CreateBotMessage'
import { ListBotTemplatesMessage } from '@/apis/templates/ListBotTemplatesMessage'
import { parsePositiveInteger } from '@/shared/functions/parsePositiveInteger'
import { useAsyncResource } from '@/shared/hooks/useAsyncResource'

export function useCreateBotPage() {
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const initialTemplateId = parsePositiveInteger(searchParams.get('templateId'))
  const [templateId, setTemplateId] = useState<number | null>(initialTemplateId)
  const [name, setName] = useState('')
  const [avatarUrl, setAvatarUrl] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)
  const resource = useAsyncResource(() => new ListBotTemplatesMessage().send(), [])
  const selectedTemplate = useMemo(
    () => resource.state.status === 'ready'
      ? resource.state.value.templates.find((template) => template.id === templateId)
      : undefined,
    [resource.state, templateId],
  )

  async function submit(event: FormEvent<HTMLFormElement>): Promise<void> {
    event.preventDefault()
    setSubmitting(true)
    setError(null)
    try {
      const response = await new CreateBotMessage(
        templateId,
        name.trim(),
        avatarUrl.trim() || null,
      ).send()
      navigate(`/bots/${response.bot.id}/persona`)
    } catch (problem) {
      setError(problem instanceof Error ? problem.message : '创建失败')
    } finally {
      setSubmitting(false)
    }
  }

  return {
    resource,
    selectedTemplate,
    form: { templateId, name, avatarUrl },
    status: { submitting, error },
    actions: { setTemplateId, setName, setAvatarUrl, submit },
  }
}
