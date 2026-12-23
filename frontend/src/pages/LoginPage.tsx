import AuthLayout from '../components/layout/AuthLayout'
import LoginForm from '../features/auth/components/LoginForm'

import positanoImage from '../assets/images/positano.png'

export default function LoginPage() {
  return (
    <AuthLayout
      backgroundImage={positanoImage}
      title="Il viaggio continua."
      location="Positano, Italia"
    >
      <LoginForm />
    </AuthLayout>
  )
}