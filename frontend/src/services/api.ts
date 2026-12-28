import axios from 'axios'

import type { AxiosInstance } from 'axios'

import {
  registerAuthInterceptors,
} from './apiInterceptors'

const apiConfig = {
  baseURL: import.meta.env.VITE_API_URL || '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
}

export const publicApi = axios.create(apiConfig)

interface AuthenticatedApiOptions {
  accessToken: string
  onUnauthorized: () => void
  onForbidden: () => void
}

export interface AuthenticatedApi {
  client: AxiosInstance
  dispose: () => void
}

export function createAuthenticatedApi(
  options: AuthenticatedApiOptions,
): AuthenticatedApi {
  const client = axios.create(apiConfig)

  const dispose = registerAuthInterceptors(
    client,
    options,
  )

  return {
    client,
    dispose,
  }
}

export default publicApi