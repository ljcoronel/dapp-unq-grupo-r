import { Link, useLocation, useNavigate } from 'react-router'
import type { MouseEvent } from 'react'

import AuthForm from '../components/AuthForm'
import type { AuthFormData } from '../components/AuthForm'
import { useAuth } from '../context/AuthContext'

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
    <div className="flex min-h-screen items-center justify-center bg-slate-100 px-4 py-12">
      <div className="w-full max-w-md">
        <AuthForm
          title="Iniciar sesión"
          subtitle="Ingresa tus credenciales para acceder a tu cuenta."
          submitLabel="iniciar sesión"
          isLoading={isLoading}
          error={error}
          showCredentialRequirements={false}
          showValidationErrors={false}
          onSubmit={handleSubmit}
        />

        <p className="mt-4 text-center text-sm text-slate-600">
          ¿Todavía no tienes una cuenta?{' '}
          <Link
            to="/register"
            onClick={handleRegisterNavigation}
            aria-disabled={isLoading}
            className="font-medium text-sky-600 hover:text-sky-700"
          >
            Crear cuenta
          </Link>
        </p>
      </div>
    </div>
  )
}

export default LoginPage
