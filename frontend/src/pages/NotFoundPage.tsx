import { Link } from 'react-router-dom'

function NotFoundPage() {
  return (
    <main className="flex min-h-screen flex-col items-center justify-center gap-6">
      <h1 className="text-7xl font-bold text-teal-800">
        404
      </h1>

      <p className="text-xl text-slate-600">
        Pagina non trovata
      </p>

      <Link to="/" className="text-teal-800 underline">
        Torna alla homepage
      </Link>
    </main>
  )
}

export default NotFoundPage