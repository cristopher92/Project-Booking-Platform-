export type UserStatus = 'ACTIVE' | 'SUSPENDED'

export type HostStatus =
  | 'PENDING'
  | 'APPROVED'
  | 'REJECTED'
  | 'SUSPENDED'

export type UserRole = 'ADMIN' | 'HOST' | 'USER'

export interface UserResponse {
  id: number
  firstName: string
  lastName: string
  email: string
  phone: string | null
  userStatus: UserStatus
  hostStatus: HostStatus | null
  createdAt: string
}