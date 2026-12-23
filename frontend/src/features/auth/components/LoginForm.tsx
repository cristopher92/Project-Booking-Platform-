import { useState } from 'react'
import { Link } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { isAxiosError } from 'axios'

import {
  Alert,
  Button,
  Input,
  PasswordInput,
} from '../../../components/ui'

import {
  loginSchema,
  type LoginFormData,
} from '../schemas/loginSchema'

import type { LoginRequest } from '../types/auth.types'

interface LoginFormProps {
  onLogin?: (credentials: LoginRequest) => Promise<void>
}

export default function LoginForm({ onLogin }: LoginFormProps) {
  const [serverError, setServerError] = useState<string | null>(null)

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<LoginFormData>({
    resolver: zodResolver(loginSchema),
    mode: 'onTouched',
    defaultValues: {
      email: '',
      password: '',
    },
  })

  const onSubmit = async (data: LoginFormData) => {
    setServerError(null)

    const credentials: LoginRequest = {
      email: data.email,
      password: data.password,
    }

    if (!onLogin) {
      return
    }

    try {
      await onLogin(credentials)
    } catch (error) {
      if (isAxiosError(error)) {
        switch (error.response?.status) {
          case 400:
            setServerError('Controlla i dati inseriti.')
            break

          case 401:
            setServerError('Email o password non corretti.')
            break

          case 403:
            setServerError('Accesso non consentito.')
            break

          case 429:
            setServerError(
              'Troppi tentativi di accesso. Riprova più tardi.',
            )
            break

          default:
            setServerError(
              'Impossibile effettuare il login. Riprova più tardi.',
            )
        }

        return
      }

      setServerError('Si è verificato un errore imprevisto.')
    }
  }

  return (
    <div className="w-full">
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-white sm:text-title">
          Bentornato!
        </h1>

        <p className="mt-3 text-base text-white/75">
          Accedi al tuo account per continuare il tuo viaggio.
        </p>
      </div>

      <form
        onSubmit={handleSubmit(onSubmit)}
        className="space-y-5"
        noValidate
      >
        {!onLogin && (
          <Alert type="info" variant="dark">
            Il servizio di accesso è in fase di configurazione.
          </Alert>
        )}

        {serverError && (
          <Alert
            type="error"
            variant="dark"
            onClose={() => setServerError(null)}
          >
            {serverError}
          </Alert>
        )}

        <Input
          label="Email"
          type="email"
          variant="dark"
          autoComplete="email"
          placeholder="nome@esempio.com"
          error={errors.email?.message}
          {...register('email')}
        />

        <PasswordInput
          label="Password"
          variant="dark"
          autoComplete="current-password"
          placeholder="Inserisci la tua password"
          error={errors.password?.message}
          {...register('password')}
        />

        <div className="pt-3">
          <Button
            type="submit"
            variant="secondary"
            size="lg"
            fullWidth
            disabled={!onLogin}
            loading={isSubmitting}
            loadingText="Accesso in corso..."
          >
            Accedi
          </Button>
        </div>

        <p className="text-center text-sm text-white/80 sm:text-base">
          Non hai ancora un account?{' '}
          <Link to="/register" className="link-dark">
            Registrati
          </Link>
        </p>
      </form>
    </div>
  )
}