import type {
  UserResponse,
  UserRole,
} from '../../users/types/user.types'

export interface UserRegistrationRequest {
  firstName: string
  lastName: string
  email: string
  password: string
  phone?: string
}

export interface LoginRequest {
  email: string
  password: string
}

export interface LoginResponse {
  accessToken: string
  tokenType: string
  expiresIn: number
  user: UserResponse
}

export interface JwtPayload {
  iss: string
  sub: string
  exp: number
  iat: number
  jti: string
  authorities: UserRole[]
}

export interface AuthenticatedUser extends UserResponse {
  roles: UserRole[]
}

export interface AuthSession {
  accessToken: string
  expiresAt: number
  user: AuthenticatedUser
}

export interface AuthContextValue {
  user: AuthenticatedUser | null
  isAuthenticated: boolean
  isAdmin: boolean
  isHost: boolean
  isUser: boolean
  login: (credentials: LoginRequest) => Promise<void>
  logout: () => void
  hasRole: (role: UserRole) => boolean
}

export type { UserResponse, UserRole }