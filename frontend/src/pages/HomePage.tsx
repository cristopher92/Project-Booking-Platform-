import { Link } from 'react-router-dom'

import { LogOut } from 'lucide-react'

import Logo from '../components/shared/Logo'

import { Button } from '../components/ui'

import { useAuth } from '../features/auth/hooks/useAuth'

export default function HomePage() {
  const {
    user,
    isAuthenticated,
    isAdmin,
    logout,
  } = useAuth()

  return (
    <main className="flex min-h-dvh items-center justify-center bg-background px-6 py-12">
      <div className="w-full max-w-md text-center">
        <div className="mb-8 flex justify-center">
          <Logo />
        </div>

        {isAuthenticated && user ? (
          <div className="space-y-6">
            <div>
              <h1 className="text-3xl font-bold text-heading">
                Ciao, {user.firstName}!
              </h1>

              <p className="mt-3 text-body">
                Bentornato su Booking Platform.
              </p>
            </div>

            <div className="card space-y-4 text-left">
              <div>
                <p className="text-sm text-muted">
                  Nome completo
                </p>

                <p className="font-semibold text-heading">
                  {user.firstName} {user.lastName}
                </p>
              </div>

              <div>
                <p className="text-sm text-muted">
                  Email
                </p>

                <p className="break-all font-semibold text-heading">
                  {user.email}
                </p>
              </div>

              <div>
                <p className="text-sm text-muted">
                  Ruoli
                </p>

                <div className="mt-2 flex flex-wrap gap-2">
                  {user.roles.map((role) => (
                    <span
                      key={role}
                      className="rounded-full bg-primary/10 px-3 py-1 text-xs font-semibold text-primary"
                    >
                      {role}
                    </span>
                  ))}
                </div>
              </div>

              {isAdmin && (
                <p className="text-sm font-medium text-success">
                  Accesso amministratore
                </p>
              )}
            </div>

            <Button
              type="button"
              variant="outline"
              fullWidth
              leftIcon={<LogOut size={18} />}
              onClick={logout}
            >
              Esci
            </Button>
          </div>
        ) : (
          <div className="space-y-8">
            <div>
              <h1 className="text-3xl font-bold text-heading">
                Il tuo prossimo viaggio inizia qui.
              </h1>

              <p className="mt-3 text-body">
                Accedi o crea un account per iniziare.
              </p>
            </div>

            <div className="flex flex-col gap-4">
              <Link
                to="/login"
                className="btn btn-primary btn-lg w-full"
              >
                Accedi
              </Link>

              <Link
                to="/register"
                className="btn btn-outline btn-lg w-full"
              >
                Registrati
              </Link>
            </div>
          </div>
        )}
      </div>
    </main>
  )
}