import { useEffect } from 'react'

import { Alert } from '../../../components/ui'

import { useAuth } from '../hooks/useAuth'

export default function AuthNotification() {
  const {
    notification,
    clearNotification,
  } = useAuth()

  useEffect(() => {
    if (!notification) {
      return
    }

    const timeoutId = window.setTimeout(
      clearNotification,
      6000,
    )

    return () => {
      window.clearTimeout(timeoutId)
    }
  }, [notification, clearNotification])

  if (!notification) {
    return null
  }

  const isSessionExpired =
    notification === 'session-expired'

  const message = isSessionExpired
    ? 'La tua sessione è scaduta. Effettua nuovamente il login.'
    : 'Non disponi dei permessi necessari per questa operazione.'

  return (
    <div
      className="
        fixed
        top-5
        right-5
        left-5
        z-50
        mx-auto
        max-w-md
        rounded-xl
        bg-white
        shadow-lg
        sm:left-auto
        sm:mx-0
        sm:w-full
      "
    >
      <Alert
        type={isSessionExpired ? 'warning' : 'error'}
        onClose={clearNotification}
      >
        {message}
      </Alert>
    </div>
  )
}