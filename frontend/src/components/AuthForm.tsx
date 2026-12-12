import { useState } from 'react'
import type { ChangeEvent, FormEvent } from 'react'

import { validateEmail, validateNombre, validatePassword } from '../utils/validation'

export interface AuthFormData {
  nombre: string
  email: string
  password: string
}

interface AuthFormProps {
  title: string
  subtitle: string
  submitLabel: string
  isLoading?: boolean
  error?: string
  showEmailField?: boolean
  showCredentialRequirements?: boolean
  showValidationErrors?: boolean
  onSubmit: (formData: AuthFormData) => void | Promise<void>
}

const AuthForm = ({
  title,
  subtitle,
  submitLabel,
  isLoading = false,
  error = '',
  showEmailField = false,
  showCredentialRequirements = true,
  showValidationErrors = true,
  onSubmit,
}: AuthFormProps) => {
  const [formData, setFormData] = useState<AuthFormData>({ nombre: '', email: '', password: '' })

  const nombreError = validateNombre(formData.nombre)
  const emailError = showEmailField ? validateEmail(formData.email) : ''
  const passwordError = validatePassword(formData.password)
  const isDisabled = isLoading || !!nombreError || !!emailError || !!passwordError
    || !formData.nombre || (showEmailField && !formData.email) || !formData.password

  const handleChange = (event: ChangeEvent<HTMLInputElement>) => {
    const { name, value } = event.target
    setFormData((current) => ({
      ...current,
      [name]: value,
    }))
  }

  const handleSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()

    if (isDisabled) {
      return
    }

    onSubmit(formData)
  }

  const getAssociatedError = (fieldError: string, fieldId: string) =>
    fieldError ? `${fieldId}-error` : undefined

  return (
    <div className="mx-auto w-full max-w-md rounded-2xl border border-stadium-300 bg-stadium-50/90 p-5 shadow-2xl backdrop-blur-md sm:p-8">
      <div className="mb-6">
        {title ? <h1 className="text-2xl font-bold text-stadium-950">{title}</h1> : null}
        {subtitle ? <p className="mt-2 text-sm text-stadium-600">{subtitle}</p> : null}
      </div>

      <form className="space-y-5" onSubmit={handleSubmit} noValidate>
        <div>
          <label htmlFor="nombre" className="mb-2 block text-sm font-medium text-stadium-700">
            Nombre de usuario
          </label>
          <input
            id="nombre"
            name="nombre"
            type="text"
            value={formData.nombre}
            onChange={handleChange}
            aria-invalid={showValidationErrors && Boolean(nombreError)}
            aria-describedby={getAssociatedError(showValidationErrors ? nombreError : '', 'nombre')}
            className="w-full min-w-0 rounded-lg border border-stadium-300 bg-stadium-100 px-3 py-2.5 text-sm text-stadium-900 outline-none transition focus:border-emerald-400 focus:ring-2 focus:ring-emerald-900"
            placeholder="Ingrese su nombre"
            autoComplete="username"
          />
          {showValidationErrors && nombreError ? (
            <p id="nombre-error" role="alert" className="mt-2 text-sm text-red-600">{nombreError}</p>
          ) : null}
        </div>

        {showEmailField ? (
          <div>
            <label htmlFor="email" className="mb-2 block text-sm font-medium text-stadium-700">
              Correo electrónico
            </label>
            <input
              id="email"
              name="email"
              type="email"
              value={formData.email}
              onChange={handleChange}
              aria-invalid={showValidationErrors && Boolean(emailError)}
              aria-describedby={getAssociatedError(showValidationErrors ? emailError : '', 'email')}
              className="w-full min-w-0 rounded-lg border border-stadium-300 bg-stadium-100 px-3 py-2.5 text-sm text-stadium-900 outline-none transition focus:border-emerald-400 focus:ring-2 focus:ring-emerald-900"
              placeholder="Ingrese su correo electrónico"
              autoComplete="email"
            />
            {showValidationErrors && emailError ? (
              <p id="email-error" role="alert" className="mt-2 text-sm text-red-600">{emailError}</p>
            ) : null}
          </div>
        ) : null}

        <div>
          <label htmlFor="password" className="mb-2 block text-sm font-medium text-stadium-700">
            Contraseña
          </label>
          <input
            id="password"
            name="password"
            type="password"
            value={formData.password}
            onChange={handleChange}
            aria-invalid={showValidationErrors && Boolean(passwordError)}
            aria-describedby={getAssociatedError(showValidationErrors ? passwordError : '', 'password')}
            className="w-full min-w-0 rounded-lg border border-stadium-300 bg-stadium-100 px-3 py-2.5 text-sm text-stadium-900 outline-none transition focus:border-emerald-400 focus:ring-2 focus:ring-emerald-900"
            placeholder="Ingrese su contraseña"
            autoComplete="current-password"
          />
          {showValidationErrors && passwordError ? (
            <p id="password-error" role="alert" className="mt-2 text-sm text-red-600">{passwordError}</p>
          ) : null}
        </div>

        {showCredentialRequirements ? (
          <ul className="space-y-1 text-sm text-stadium-600">
            <li>• El nombre debe tener entre 4 y 16 caracteres.</li>
            <li>• El nombre no puede contener espacios.</li>
            {showEmailField ? <li>• El correo electrónico debe tener un formato válido.</li> : null}
            <li>• La contraseña debe tener entre 4 y 16 caracteres.</li>
          </ul>
        ) : null}

        {error ? (
          <div role="alert" aria-live="assertive" className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700">
            {error}
          </div>
        ) : null}

        <button
          type="submit"
          disabled={isDisabled}
          className="w-full rounded-lg bg-emerald-700 px-4 py-2.5 font-medium text-white transition hover:bg-emerald-600 disabled:cursor-not-allowed disabled:bg-stadium-300"
        >
          {isLoading ? 'Cargando...' : submitLabel}
        </button>
      </form>
    </div>
  )
}

export default AuthForm
