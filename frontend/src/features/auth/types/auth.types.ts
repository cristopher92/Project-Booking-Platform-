export interface UserRegistrationRequest {
  firstName: string
  lastName: string
  email: string
  password: string
  phone?: string
}

export interface UserResponse {
  id: number
  firstName: string
  lastName: string
  email: string
  phone?: string | null
  userStatus: string
  hostStatus?: string | null
  createdAt: string
}

export interface LoginRequest {
  email: string
  password: string
}