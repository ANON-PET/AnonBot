import { APIError, type APIErrorCode } from '@/apis/shared/APIError'
import type { APIMessage } from '@/apis/shared/APIMessage'
import { apiNameOf } from '@/apis/shared/apiNameOf'
import { clearSession, getSessionTokenSnap } from '@/stores/sessionStore'

interface ErrorBody {
  code?: APIErrorCode
  message?: string
}

async function request(message: APIMessage<unknown>, token: string | null): Promise<Response> {
  try {
    return await fetch(`/api/${apiNameOf(message)}`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
      body: JSON.stringify(message),
    })
  } catch {
    throw new APIError('internal', '无法连接后端服务，请确认服务已经启动', 0)
  }
}

async function decodeBody(response: Response): Promise<unknown> {
  const rawBody = await response.text()
  if (!rawBody.trim()) {
    throw new APIError('internal', '后端返回了空响应', response.status)
  }

  try {
    return JSON.parse(rawBody) as unknown
  } catch {
    throw new APIError('internal', '后端返回了无法解析的数据', response.status)
  }
}

export async function sendAPI<Response>(
  message: APIMessage<Response>,
  requiresAuthentication: boolean,
): Promise<Response> {
  const token = getSessionTokenSnap()
  if (requiresAuthentication && !token) {
    throw new APIError('unauthorized', '当前会话已经失效，请重新进入工作区', 401)
  }

  const response = await request(
    message,
    requiresAuthentication ? token : null,
  )

  if (requiresAuthentication && response.status === 401) clearSession()

  const body = await decodeBody(response)
  if (!response.ok) {
    const error = typeof body === 'object' && body !== null
      ? body as ErrorBody
      : {}
    throw new APIError(
      error.code ?? 'internal',
      error.message ?? '请求失败，请稍后重试',
      response.status,
    )
  }

  return body as Response
}
