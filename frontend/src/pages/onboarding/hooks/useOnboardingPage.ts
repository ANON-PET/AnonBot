import { useState, type FormEvent } from 'react'
import { useNavigate } from 'react-router-dom'
import { RegisterUserMessage } from '@/apis/accounts/RegisterUserMessage'
import { LoginUserMessage } from '@/apis/accounts/LoginUserMessage'
import type { AccountAccessMode } from '@/pages/onboarding/objects/AccountAccessMode'
import { setSession, useSessionToken } from '@/stores/sessionStore'

const knownAccountKey = 'qqbot-workshop-known-account'

export function useOnboardingPage() {
  const navigate = useNavigate()
  const token = useSessionToken()
  const [mode, setModeState] = useState<AccountAccessMode>(
    () => localStorage.getItem(knownAccountKey) === 'true' ? 'login' : 'register',
  )
  const [username, setUsername] = useState('')
  const [displayName, setDisplayName] = useState('')
  const [password, setPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState<string | null>(null)

  async function submit(event: FormEvent<HTMLFormElement>): Promise<void> {
    event.preventDefault()
    setSubmitting(true)
    setError(null)
    try {
      if (mode === 'register' && password !== confirmPassword) {
        setError('两次输入的密码不一致')
        return
      }

      const response = mode === 'register'
        ? await new RegisterUserMessage(
          username.trim(),
          displayName.trim(),
          password,
        ).send()
        : await new LoginUserMessage(username.trim(), password).send()

      localStorage.setItem(knownAccountKey, 'true')
      setSession(response.token, response.user)
      navigate('/dashboard')
    } catch (problem) {
      setError(problem instanceof Error ? problem.message : '认证失败')
    } finally {
      setSubmitting(false)
    }
  }

  function setMode(nextMode: AccountAccessMode): void {
    setModeState(nextMode)
    setError(null)
  }

  return {
    token,
    form: { mode, username, displayName, password, confirmPassword },
    status: { submitting, error },
    actions: {
      setMode,
      setUsername,
      setDisplayName,
      setPassword,
      setConfirmPassword,
      submit,
    },
  }
}
