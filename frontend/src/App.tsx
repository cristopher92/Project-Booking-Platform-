import AppRoutes from './routes/AppRoutes'

import AuthNotification from './features/auth/components/AuthNotification'

export default function App() {
  return (
    <>
      <AuthNotification />

      <AppRoutes />
    </>
  )
}