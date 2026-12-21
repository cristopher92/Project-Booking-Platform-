import { Link } from 'react-router-dom'

function RegisterPage() {
  return (
    <main className="flex min-h-screen flex-col items-center justify-center gap-6">
      <h1 className="text-4xl font-bold text-teal-800">
        Crea il tuo account
      </h1>

      <p>Pagina di registrazione</p>

      <Link to="/" className="text-teal-800 underline">
        Torna alla homepage
      </Link>
    </main>
  )
}

export default RegisterPage