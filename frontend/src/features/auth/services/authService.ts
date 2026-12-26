import api from '../../../services/api'

import type {
  LoginRequest,
  LoginResponse,
  UserRegistrationRequest,
} from '../types/auth.types'

import type { UserResponse } from '../../users/types/user.types'

export const registerUser = async (
  userData: UserRegistrationRequest,
): Promise<UserResponse> => {
  const { data } = await api.post<UserResponse>(
    '/users',
    userData,
  )

  return data
}

export const loginUser = async (
  credentials: LoginRequest,
): Promise<LoginResponse> => {
  const { data } = await api.post<LoginResponse>(
    '/auth/login',
    credentials,
  )

  return data
}

export const getCurrentUser = async (
  accessToken: string,
): Promise<UserResponse> => {
  const { data } = await api.get<UserResponse>(
    '/auth/me',
    {
      headers: {
        Authorization: `Bearer ${accessToken}`,
      },
    },
  )

  return data
}