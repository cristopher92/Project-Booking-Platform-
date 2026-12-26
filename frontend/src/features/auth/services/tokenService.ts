import { jwtDecode } from 'jwt-decode'
import { z } from 'zod'

import type {
  AuthSession,
  JwtPayload,
  LoginResponse,
} from '../types/auth.types'

const jwtPayloadSchema = z.object({
  iss: z.string(),
  sub: z.string(),
  exp: z.number().positive(),
  iat: z.number(),
  jti: z.string(),
  authorities: z.array(
    z.enum(['ADMIN', 'HOST', 'USER']),
  ),
})

export const decodeToken = (token: string): JwtPayload => {
  const decodedToken = jwtDecode<unknown>(token)

  return jwtPayloadSchema.parse(decodedToken)
}

export const getTokenExpiration = (
  token: string,
): number => {
  const payload = decodeToken(token)

  return payload.exp * 1000
}

export const isTokenExpired = (
  token: string,
): boolean => {
  try {
    return Date.now() >= getTokenExpiration(token)
  } catch {
    return true
  }
}

export const getTokenRoles = (token: string) => {
  const payload = decodeToken(token)

  return payload.authorities
}

export const createAuthSession = (
  loginResponse: LoginResponse,
): AuthSession => {
  const payload = decodeToken(loginResponse.accessToken)

  const expiresAt = payload.exp * 1000

  if (Date.now() >= expiresAt) {
    throw new Error('Il token è scaduto.')
  }

  return {
    accessToken: loginResponse.accessToken,
    expiresAt,
    user: {
      ...loginResponse.user,
      roles: payload.authorities,
    },
  }
}