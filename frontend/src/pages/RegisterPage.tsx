import { Link, useNavigate } from 'react-router'
import type { MouseEvent } from 'react'

import AuthForm from '../components/AuthForm'
import type { AuthFormData } from '../components/AuthForm'
import { useAuth } from '../context/AuthContext'
import PublicLayout from '../components/PublicLayout'

const RegisterPage = () => {
  const navigate = useNavigate()
  const { registration, isLoading, error, setError } = useAuth()

  const handleLoginNavigation = (event: MouseEvent<HTMLAnchorElement>) => {
    if (isLoading) {
      event.preventDefault()
      return
    }

    setError('')
  }

  const handleSubmit = async ({ nombre, email, password }: AuthFormData) => {
    setError('')

    try {
      await registration(nombre, email, password)
      navigate('/login', { replace: true })
    } catch {
      // The AuthContext already stores the user-facing error message.
    }
  }

  return (
    <PublicLayout auth>
      <div className="mx-auto flex w-full max-w-md flex-col justify-center">
        <AuthForm
          title="Crear cuenta"
          subtitle="Registra tu nombre de usuario, correo electrónico y contraseña para participar en el mercado."
          submitLabel="Crear cuenta"
          isLoading={isLoading}
          error={error}
          showEmailField
          onSubmit={handleSubmit}
        />

        <p className="mt-4 text-center text-sm text-stadium-800">
          ¿Ya tienes una cuenta?{' '}
          <Link
            to="/login"
            onClick={handleLoginNavigation}
            aria-disabled={isLoading}
            className="font-medium text-emerald-300 hover:text-emerald-200"
          >
            Inicia sesión
          </Link>
        </p>
      </div>
    </PublicLayout>
  )
}

export default RegisterPage
