import { Link } from 'react-router-dom'

import Logo from '../components/shared/Logo'

function HomePage() {
  return (
    <main className="flex-center min-h-svh bg-background px-6">
      <div className="w-full max-w-md text-center">

        <div className="flex-center mb-6">
          <Logo
            size={64}
            showText={false}
          />
        </div>

        <h1 className="text-heading">
          Booking Platform
        </h1>

        <p className="mt-4 text-lg text-muted">
          Il tuo prossimo viaggio inizia qui.
        </p>

        <div className="mt-10 flex flex-col gap-4">
          <Link
            to="/login"
            className="btn btn-primary"
          >
            Accedi
          </Link>

          <Link
            to="/register"
            className="btn btn-outline"
          >
            Registrati
          </Link>
        </div>

      </div>
    </main>
  )
}

export default HomePage