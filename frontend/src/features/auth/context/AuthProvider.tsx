import {
  useCallback,
  useEffect,
  useMemo,
  useRef,
  useState,
} from 'react'

import type { ReactNode } from 'react'

import { useNavigate } from 'react-router-dom'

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
  AuthSession,
  LoginRequest,
  UserRole,
} from '../types/auth.types'

interface AuthProviderProps {
  children: ReactNode
}

export default function AuthProvider({
  children,
}: AuthProviderProps) {
  const navigate = useNavigate()

  const [session, setSession] = useState<AuthSession | null>(
    null,
  )

  const loginAttempt = useRef(0)

  const user = session?.user ?? null

  const isAuthenticated = session !== null

  const hasRole = useCallback(
    (role: UserRole): boolean => {
      return user?.roles.includes(role) ?? false
    },
    [user],
  )

  const isAdmin = hasRole('ADMIN')
  const isHost = hasRole('HOST')
  const isUser = hasRole('USER')

  const login = useCallback(
    async (credentials: LoginRequest): Promise<void> => {
      const currentAttempt = ++loginAttempt.current

      const loginResponse = await loginUser(credentials)

      const newSession = createAuthSession(loginResponse)

      const currentUser = await getCurrentUser(
        newSession.accessToken,
      )

      if (currentAttempt !== loginAttempt.current) {
        return
      }

      if (currentUser.id !== newSession.user.id) {
        throw new Error('Authenticated user mismatch')
      }

      if (Date.now() >= newSession.expiresAt) {
        throw new Error('Authentication session expired')
      }

      setSession({
        ...newSession,
        user: {
          ...currentUser,
          roles: newSession.user.roles,
        },
      })
    },
    [],
  )

  const logout = useCallback(() => {
    loginAttempt.current += 1

    setSession(null)

    navigate('/login', {
      replace: true,
    })
  }, [navigate])

  useEffect(() => {
    if (!session) {
      return
    }

    const remainingTime = session.expiresAt - Date.now()

    const timeoutId = window.setTimeout(
      logout,
      Math.max(remainingTime, 0),
    )

    const checkExpiration = () => {
      if (Date.now() >= session.expiresAt) {
        logout()
      }
    }

    window.addEventListener('focus', checkExpiration)

    document.addEventListener(
      'visibilitychange',
      checkExpiration,
    )

    return () => {
      window.clearTimeout(timeoutId)

      window.removeEventListener('focus', checkExpiration)

      document.removeEventListener(
        'visibilitychange',
        checkExpiration,
      )
    }
  }, [session, logout])

  const value = useMemo<AuthContextValue>(
    () => ({
      user,
      isAuthenticated,
      isAdmin,
      isHost,
      isUser,
      login,
      logout,
      hasRole,
    }),
    [
      user,
      isAuthenticated,
      isAdmin,
      isHost,
      isUser,
      login,
      logout,
      hasRole,
    ],
  )

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  )
}