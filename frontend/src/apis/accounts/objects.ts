export type UserRole = 'creator' | 'admin'

export interface UserAccount {
  id: number
  username: string
  displayName: string
  role: UserRole
  createdAt: string
}

export interface RegisterUserResponse {
  user: UserAccount
  token: string
}

export interface LoginUserResponse {
  user: UserAccount
  token: string
}

export interface GetCurrentUserResponse {
  user: UserAccount
}
