import type { AxiosInstance } from 'axios'

import { publicApi } from '../../../services/api'

import type {
  LoginRequest,
  LoginResponse,
  UserRegistrationRequest,
} from '../types/auth.types'

import type {
  UserResponse,
} from '../../users/types/user.types'

export const registerUser = async (
  userData: UserRegistrationRequest,
): Promise<UserResponse> => {
  const { data } = await publicApi.post<UserResponse>(
    '/users',
    userData,
  )

  return data
}

export const loginUser = async (
  credentials: LoginRequest,
): Promise<LoginResponse> => {
  const { data } = await publicApi.post<LoginResponse>(
    '/auth/login',
    credentials,
  )

  return data
}

export const getCurrentUser = async (
  api: AxiosInstance,
): Promise<UserResponse> => {
  const { data } = await api.get<UserResponse>(
    '/auth/me',
  )

  return data
}