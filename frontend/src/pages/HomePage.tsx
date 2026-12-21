import { Link } from 'react-router-dom'
import { Compass } from 'lucide-react'

function HomePage() {
  return (
    <main className="flex min-h-screen items-center justify-center bg-slate-50 px-6">
      <div className="w-full max-w-md text-center">

        <div className="mb-6 flex justify-center">
          <Compass size={64} className="text-teal-800" />
        </div>

        <h1 className="text-4xl font-bold text-slate-900">
          Booking Platform
        </h1>

        <p className="mt-4 text-lg text-slate-500">
          Il tuo prossimo viaggio inizia qui.
        </p>

        <div className="mt-10 flex flex-col gap-4">
          <Link
            to="/login"
            className="rounded-xl bg-teal-800 px-6 py-3 font-semibold text-white transition-colors hover:bg-teal-900"
          >
            Accedi
          </Link>

          <Link
            to="/register"
            className="rounded-xl border-2 border-teal-800 px-6 py-3 font-semibold text-teal-800 transition-colors hover:bg-teal-50"
          >
            Registrati
          </Link>
        </div>

      </div>
    </main>
  )
}

export default HomePage