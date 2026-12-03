export type APIErrorCode =
  | 'validation'
  | 'unauthorized'
  | 'forbidden'
  | 'not_found'
  | 'unknown_api'
  | 'conflict'
  | 'internal'

export class APIError extends Error {
  constructor(
    readonly code: APIErrorCode,
    message: string,
    readonly status: number,
  ) {
    super(message)
    this.name = 'APIError'
  }
}
