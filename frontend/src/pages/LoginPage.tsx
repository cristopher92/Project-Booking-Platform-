import { Navigate } from 'react-router-dom'

import AuthLayout from '../components/layout/AuthLayout'

import LoginForm from '../features/auth/components/LoginForm'

import { useAuth } from '../features/auth/hooks/useAuth'

import positanoImage from '../assets/images/positano.png'

export default function LoginPage() {
  const { login, isAuthenticated } = useAuth()

  if (isAuthenticated) {
    return <Navigate to="/" replace />
  }

  return (
    <AuthLayout
      backgroundImage={positanoImage}
      title="Il viaggio continua."
      location="Positano, Italia"
    >
      <LoginForm onLogin={login} />
    </AuthLayout>
  )
}