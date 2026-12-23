import api from '../../../services/api'

import type {
  UserRegistrationRequest,
  UserResponse,
} from '../types/auth.types'

export async function registerUser(
  userData: UserRegistrationRequest
): Promise<UserResponse> {
  const response = await api.post<UserResponse>(
    '/users',
    userData
  )

  if (response.status !== 201) {
    throw new Error('Registrazione non confermata')
  }

  return response.data
}