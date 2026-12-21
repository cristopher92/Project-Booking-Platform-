import { Link } from 'react-router-dom'

function LoginPage() {
  return (
    <main className="flex min-h-screen flex-col items-center justify-center gap-6">
      <h1 className="text-4xl font-bold text-teal-800">
        Accedi
      </h1>

      <p>Pagina di login</p>

      <Link to="/" className="text-teal-800 underline">
        Torna alla homepage
      </Link>
    </main>
  )
}

export default LoginPage