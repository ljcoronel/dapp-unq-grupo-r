import { Link, useLocation, useNavigate } from 'react-router'
import type { MouseEvent } from 'react'

import AuthForm from '../components/AuthForm'
import type { AuthFormData } from '../components/AuthForm'
import { useAuth } from '../context/AuthContext'
import PublicLayout from '../components/PublicLayout'

interface RedirectLocation {
  pathname: string
  search?: string
  hash?: string
}

interface LoginLocationState {
  from?: RedirectLocation | string
}

const DEFAULT_AFTER_LOGIN_PATH = '/app/catalogo'

const getPostLoginTarget = (state: unknown): RedirectLocation | string => {
  if (!state || typeof state !== 'object') {
    return DEFAULT_AFTER_LOGIN_PATH
  }

  const { from } = state as LoginLocationState

  if (typeof from === 'string') {
    return from.startsWith('/') && !from.startsWith('//')
      ? from
      : DEFAULT_AFTER_LOGIN_PATH
  }

  if (
    from &&
    typeof from === 'object' &&
    typeof from.pathname === 'string' &&
    from.pathname.startsWith('/') &&
    !from.pathname.startsWith('//')
  ) {
    return {
      pathname: from.pathname,
      ...(typeof from.search === 'string' && from.search ? { search: from.search } : {}),
      ...(typeof from.hash === 'string' && from.hash ? { hash: from.hash } : {}),
    }
  }

  return DEFAULT_AFTER_LOGIN_PATH
}

const LoginPage = () => {
  const location = useLocation()
  const navigate = useNavigate()
  const { login, isLoading, error, setError } = useAuth()
  const redirectTo = getPostLoginTarget(location.state)

  const handleRegisterNavigation = (event: MouseEvent<HTMLAnchorElement>) => {
    if (isLoading) {
      event.preventDefault()
      return
    }

    setError('')
  }

  const handleSubmit = async ({ nombre, password }: AuthFormData) => {
    setError('')

    try {
      await login(nombre, password)
      navigate(redirectTo, { replace: true })
    } catch {
      // The AuthContext already stores the user-facing error message.
    }
  }

  return (
    <PublicLayout auth>
      <div className="mx-auto flex w-full max-w-md flex-col justify-center">
        <AuthForm
          title="Iniciar sesión"
          subtitle="Ingresa tus credenciales para acceder al mercado de jugadores."
          submitLabel="iniciar sesión"
          isLoading={isLoading}
          error={error}
          showCredentialRequirements={false}
          showValidationErrors={false}
          onSubmit={handleSubmit}
        />

        <p className="mt-4 text-center text-sm text-stadium-800">
          ¿Todavía no tienes una cuenta?{' '}
          <Link
            to="/register"
            onClick={handleRegisterNavigation}
            aria-disabled={isLoading}
            className="font-medium text-emerald-300 hover:text-emerald-200"
          >
            Crear cuenta
          </Link>
        </p>
      </div>
    </PublicLayout>
  )
}

export default LoginPage
