import { create } from 'zustand'
import type { UserAccount } from '@/apis/accounts/objects'

const tokenKey = 'qqbot-workshop-token'

interface SessionState {
  token: string | null
  user: UserAccount | null
}

const usePrivateSessionStore = create<SessionState>(() => ({
  token: localStorage.getItem(tokenKey),
  user: null,
}))

export function useSessionToken(): string | null {
  return usePrivateSessionStore((state) => state.token)
}

export function useCurrentUser(): UserAccount | null {
  return usePrivateSessionStore((state) => state.user)
}

export function getSessionTokenSnap(): string | null {
  return usePrivateSessionStore.getState().token
}

export function setSession(token: string, user: UserAccount): void {
  localStorage.setItem(tokenKey, token)
  usePrivateSessionStore.setState({ token, user })
}

export function setCurrentUser(user: UserAccount): void {
  usePrivateSessionStore.setState({ user })
}

export function clearSession(): void {
  localStorage.removeItem(tokenKey)
  usePrivateSessionStore.setState({ token: null, user: null })
}
