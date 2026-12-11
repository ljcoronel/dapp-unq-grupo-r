import createClient from 'openapi-fetch'
import type { paths } from './schema'

export const apiClient = createClient<paths>({
  baseUrl: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
})

apiClient.use({
  onRequest({ request }) {
    const token = window.localStorage.getItem('authToken')

    if (token) {
      request.headers.set('Authorization', `Bearer ${token}`)
    }

    return request
  },
})

export class ApiRequestError extends Error {
  constructor(message: string, public readonly status?: number) {
    super(message)
    this.name = 'ApiRequestError'
  }
}

const getApiErrorMessage = (error: unknown): string | undefined => {
  if (!error || typeof error !== 'object') {
    return undefined
  }

  const errorBody = error as Record<string, unknown>
  const message = errorBody.mensaje ?? errorBody.message
  return typeof message === 'string' && message.trim() ? message : undefined
}

export const requireApiData = <T>(
  data: T | undefined,
  error: unknown,
  response: Response,
  fallbackMessage: string,
): T => {
  if (!response.ok || error) {
    throw new ApiRequestError(
      getApiErrorMessage(error) ?? fallbackMessage,
      response.status,
    )
  }

  if (data === undefined || data === null) {
    throw new ApiRequestError(fallbackMessage, response.status)
  }

  return data
}

export const getUserFacingError = (error: unknown, fallbackMessage: string): string => {
  if (error instanceof ApiRequestError) {
    if (error.status === 400) return 'Los datos enviados no son válidos. Revise los campos e intente nuevamente.'
    if (error.status === 401) return 'Su sesión venció. Inicie sesión nuevamente.'
    if (error.status === 403) return 'No tiene permisos para realizar esta acción.'
    if (error.status === 404) return 'El recurso solicitado no está disponible.'
    if (error.status && error.status >= 500) return 'El servidor no pudo completar la solicitud. Intente nuevamente.'
    return error.message
  }

  if (error instanceof TypeError) {
    return 'No se pudo conectar con el servidor. Intente nuevamente.'
  }

  return fallbackMessage
}
