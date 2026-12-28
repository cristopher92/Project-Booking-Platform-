import { useState } from 'react'
import { Link } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { CircleCheck } from 'lucide-react'
import axios from 'axios'

import {
  Button,
  Input,
  PasswordInput,
  Alert,
} from '../../../components/ui'

import {
  registerSchema,
  type RegisterFormData,
} from '../schemas/registerSchema'

import { registerUser } from '../services/authService'

import type {
  UserRegistrationRequest,
} from '../types/auth.types'

function RegisterForm() {
  const [isSuccess, setIsSuccess] = useState(false)

  const [serverError, setServerError] =
    useState<string | null>(null)

  // Form configuration

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<RegisterFormData>({
    resolver: zodResolver(registerSchema),
    mode: 'onTouched',
  })

  // Registration request

  const onSubmit = async (data: RegisterFormData) => {
    setServerError(null)

    const userData: UserRegistrationRequest = {
      firstName: data.firstName,
      lastName: data.lastName,
      email: data.email,
      password: data.password,
      ...(data.phone && { phone: data.phone }),
    }

    try {
      await registerUser(userData)

      reset()
      setIsSuccess(true)
    } catch (error) {
      if (axios.isAxiosError(error)) {
        switch (error.response?.status) {
          case 400:
            setServerError(
              'I dati inseriti non sono validi.'
            )
            break

          case 409:
            setServerError(
              'Email o numero di telefono già registrati.'
            )
            break

          case 401:
          case 403:
            setServerError(
              'Registrazione non autorizzata.'
            )
            break

          case 500:
            setServerError(
              'Errore interno del server.'
            )
            break

          default:
            setServerError(
              'Impossibile confermare la registrazione. Verifica la connessione.'
            )
        }
      } else {
        setServerError(
          'Si è verificato un errore imprevisto.'
        )
      }
    }
  }

  // Registration success

  if (isSuccess) {
    return (
      <div
        role="status"
        className="space-y-6 py-10 text-center text-white"
      >
        <div className="flex-center">
          <CircleCheck
            size={64}
            className="text-secondary"
          />
        </div>

        <h2>Account creato!</h2>

        <p className="text-slate-200">
          La registrazione è avvenuta con successo.
        </p>

        <Link
          to="/login"
          className="btn btn-secondary w-full"
        >
          Vai al login
        </Link>
      </div>
    )
  }

  return (
    <form
      onSubmit={handleSubmit(onSubmit)}
      className="space-y-5 text-white"
      noValidate
    >
      <h1 className="mb-8">
        Crea il tuo account
      </h1>

      {/* Personal information */}

      <div className="grid grid-cols-1 gap-5 sm:grid-cols-2">

        <Input
          label="Nome"
          variant="dark"
          autoComplete="given-name"
          maxLength={100}
          required
          error={errors.firstName?.message}
          {...register('firstName')}
        />

        <Input
          label="Cognome"
          variant="dark"
          autoComplete="family-name"
          maxLength={100}
          required
          error={errors.lastName?.message}
          {...register('lastName')}
        />

      </div>

      {/* Email */}

      <Input
        label="Email"
        type="email"
        variant="dark"
        autoComplete="email"
        maxLength={255}
        required
        error={errors.email?.message}
        {...register('email')}
      />

      {/* Phone */}

      <Input
        label="Telefono (facoltativo)"
        type="tel"
        variant="dark"
        autoComplete="tel"
        maxLength={30}
        error={errors.phone?.message}
        {...register('phone')}
      />

      {/* Password */}

      <PasswordInput
        label="Password"
        variant="dark"
        autoComplete="new-password"
        maxLength={255}
        required
        error={errors.password?.message}
        {...register('password')}
      />

      {/* Confirm password */}

      <PasswordInput
        label="Conferma password"
        variant="dark"
        autoComplete="new-password"
        maxLength={255}
        required
        error={errors.confirmPassword?.message}
        {...register('confirmPassword')}
      />

      {/* Server error */}

      {serverError && (
        <Alert
          type="error"
          variant="dark"
          onClose={() => setServerError(null)}
        >
          {serverError}
        </Alert>
      )}

      {/* Submit */}

      <Button
        type="submit"
        variant="secondary"
        size="lg"
        fullWidth
        loading={isSubmitting}
        loadingText="Registrazione in corso..."
        className="mt-4"
      >
        Crea account
      </Button>

      {/* Login link */}

      <p className="text-center">
        Hai già un account?{' '}

        <Link
          to="/login"
          className="link link-dark"
        >
          Accedi
        </Link>
      </p>
    </form>
  )
}

export default RegisterForm
