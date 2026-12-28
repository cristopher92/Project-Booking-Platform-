import {
  useCallback,
  useEffect,
  useMemo,
  useRef,
  useState,
} from 'react'

import type { ReactNode } from 'react'

import { useNavigate } from 'react-router-dom'

import {
  createAuthenticatedApi,
} from '../../../services/api'

import type {
  AuthenticatedApi,
} from '../../../services/api'

import { AuthContext } from './AuthContext'

import {
  loginUser,
  getCurrentUser,
} from '../services/authService'

import {
  createAuthSession,
} from '../services/tokenService'

import type {
  AuthContextValue,
  AuthNotificationType,
  AuthSession,
  LoginRequest,
  UserRole,
} from '../types/auth.types'

interface AuthProviderProps {
  children: ReactNode
}

interface ActiveSession {
  session: AuthSession
  authenticatedApi: AuthenticatedApi
}

export default function AuthProvider({
  children,
}: AuthProviderProps) {
  const navigate = useNavigate()

  const [activeSession, setActiveSession] =
    useState<ActiveSession | null>(null)

  const [notification, setNotification] =
    useState<AuthNotificationType | null>(null)

  const activeSessionRef = useRef<ActiveSession | null>(
    null,
  )

  const loginAttempt = useRef(0)

  const user = activeSession?.session.user ?? null

  const api =
    activeSession?.authenticatedApi.client ?? null

  const isAuthenticated = activeSession !== null

  const hasRole = useCallback(
    (role: UserRole): boolean => {
      return user?.roles.includes(role) ?? false
    },
    [user],
  )

  const isAdmin = hasRole('ADMIN')
  const isHost = hasRole('HOST')
  const isUser = hasRole('USER')

  const clearNotification = useCallback(() => {
    setNotification(null)
  }, [])

  const endSession = useCallback(
    (reason: AuthNotificationType | null = null) => {
      loginAttempt.current += 1

      activeSessionRef.current?.authenticatedApi.dispose()

      activeSessionRef.current = null

      setActiveSession(null)
      setNotification(reason)

      navigate('/login', {
        replace: true,
      })
    },
    [navigate],
  )

  const logout = useCallback(() => {
    endSession()
  }, [endSession])

  const login = useCallback(
    async (credentials: LoginRequest): Promise<void> => {
      const currentAttempt = ++loginAttempt.current

      setNotification(null)

      const loginResponse = await loginUser(credentials)

      if (currentAttempt !== loginAttempt.current) {
        return
      }

      const session = createAuthSession(loginResponse)

      const authenticatedApi = createAuthenticatedApi({
        accessToken: session.accessToken,

        onUnauthorized: () => {
          if (
            activeSessionRef.current?.authenticatedApi !==
            authenticatedApi
          ) {
            return
          }

          endSession('session-expired')
        },

        onForbidden: () => {
          if (
            activeSessionRef.current?.authenticatedApi !==
            authenticatedApi
          ) {
            return
          }

          setNotification('forbidden')
        },
      })

      try {
        const currentUser = await getCurrentUser(
          authenticatedApi.client,
        )

        if (currentAttempt !== loginAttempt.current) {
          authenticatedApi.dispose()
          return
        }

        if (currentUser.id !== session.user.id) {
          throw new Error('Authenticated user mismatch')
        }

        if (Date.now() >= session.expiresAt) {
          throw new Error('Authentication session expired')
        }

        const newActiveSession: ActiveSession = {
          session: {
            ...session,
            user: {
              ...currentUser,
              roles: session.user.roles,
            },
          },
          authenticatedApi,
        }

        activeSessionRef.current?.authenticatedApi.dispose()

        activeSessionRef.current = newActiveSession

        setActiveSession(newActiveSession)
      } catch {
        authenticatedApi.dispose()

        throw new Error(
          'Unable to initialize the authenticated session',
        )
      }
    },
    [endSession],
  )

  useEffect(() => {
    if (!activeSession) {
      return
    }

    const expiresAt = activeSession.session.expiresAt

    const expireSession = () => {
      if (activeSessionRef.current !== activeSession) {
        return
      }

      endSession('session-expired')
    }

    const remainingTime = expiresAt - Date.now()

    const timeoutId = window.setTimeout(
      expireSession,
      Math.max(remainingTime, 0),
    )

    const checkExpiration = () => {
      if (Date.now() >= expiresAt) {
        expireSession()
      }
    }

    window.addEventListener('focus', checkExpiration)

    document.addEventListener(
      'visibilitychange',
      checkExpiration,
    )

    return () => {
      window.clearTimeout(timeoutId)

      window.removeEventListener(
        'focus',
        checkExpiration,
      )

      document.removeEventListener(
        'visibilitychange',
        checkExpiration,
      )
    }
  }, [activeSession, endSession])

  useEffect(() => {
    return () => {
      loginAttempt.current += 1

      activeSessionRef.current?.authenticatedApi.dispose()

      activeSessionRef.current = null
    }
  }, [])

  const value = useMemo<AuthContextValue>(
    () => ({
      user,
      api,
      isAuthenticated,
      isAdmin,
      isHost,
      isUser,
      notification,
      login,
      logout,
      hasRole,
      clearNotification,
    }),
    [
      user,
      api,
      isAuthenticated,
      isAdmin,
      isHost,
      isUser,
      notification,
      login,
      logout,
      hasRole,
      clearNotification,
    ],
  )

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  )
}