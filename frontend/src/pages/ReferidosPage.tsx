import { useCallback, useEffect, useRef, useState } from 'react'
import type { FormEvent } from 'react'

import { getUserFacingError } from '../api/client'
import FeedbackState from '../components/FeedbackState'
import { useAuth } from '../context/AuthContext'
import {
  getInvitations,
  inviteUserByEmail,
  type SentInvitation,
} from '../services/invitationService'
import { getTransactions } from '../services/orderService'

interface InvitationResult {
  variant: 'success' | 'error'
  message: string
}

const isValidEmail = (email: string): boolean =>
  /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)

const invitationStatuses: Record<SentInvitation['estado'], string> = {
  PENDIENTE_ENVIO: 'Pendiente de envío',
  ENVIADA: 'Enviada',
  FALLIDA: 'Fallida',
  ACEPTADA: 'Aceptada',
}

const ReferidosPage = () => {
  const { userId } = useAuth()
  const [canInvite, setCanInvite] = useState(false)
  const [isCheckingEligibility, setIsCheckingEligibility] = useState(userId !== null)
  const [eligibilityError, setEligibilityError] = useState('')
  const [email, setEmail] = useState('')
  const [emailError, setEmailError] = useState('')
  const [isSending, setIsSending] = useState(false)
  const [result, setResult] = useState<InvitationResult | null>(null)
  const [invitations, setInvitations] = useState<SentInvitation[]>([])
  const [isLoadingInvitations, setIsLoadingInvitations] = useState(true)
  const [invitationsError, setInvitationsError] = useState('')
  const invitationsRequestId = useRef(0)

  const checkEligibility = useCallback(async () => {
    if (userId === null) {
      return
    }

    setIsCheckingEligibility(true)
    setEligibilityError('')
    try {
      const transactions = await getTransactions(userId)
      setCanInvite(transactions.length > 0)
    } catch (requestError) {
      setEligibilityError(
        getUserFacingError(requestError, 'No se pudo verificar si puede enviar invitaciones.'),
      )
    } finally {
      setIsCheckingEligibility(false)
    }
  }, [userId])

  useEffect(() => {
    let active = true
    if (userId === null) {
      return
    }

    void getTransactions(userId)
      .then((transactions) => {
        if (active) {
          setCanInvite(transactions.length > 0)
        }
      })
      .catch((requestError: unknown) => {
        if (active) {
          setEligibilityError(
            getUserFacingError(requestError, 'No se pudo verificar si puede enviar invitaciones.'),
          )
        }
      })
      .finally(() => {
        if (active) {
          setIsCheckingEligibility(false)
        }
      })

    return () => {
      active = false
    }
  }, [userId])

  useEffect(() => {
    let active = true
    if (userId === null) {
      return
    }
    const requestId = ++invitationsRequestId.current

    void getInvitations(userId)
      .then((loadedInvitations) => {
        if (active && requestId === invitationsRequestId.current) {
          setInvitations(loadedInvitations)
        }
      })
      .catch((requestError: unknown) => {
        if (active && requestId === invitationsRequestId.current) {
          setInvitationsError(
            getUserFacingError(requestError, 'No se pudieron obtener las invitaciones.'),
          )
        }
      })
      .finally(() => {
        if (active && requestId === invitationsRequestId.current) {
          setIsLoadingInvitations(false)
        }
      })

    return () => {
      active = false
    }
  }, [userId])

  const refreshInvitations = async () => {
    if (userId === null) {
      return
    }

    const requestId = ++invitationsRequestId.current
    setIsLoadingInvitations(true)
    setInvitationsError('')
    try {
      const loadedInvitations = await getInvitations(userId)
      if (requestId === invitationsRequestId.current) {
        setInvitations(loadedInvitations)
      }
    } catch (requestError) {
      if (requestId === invitationsRequestId.current) {
        setInvitationsError(
          getUserFacingError(requestError, 'No se pudieron obtener las invitaciones.'),
        )
      }
    } finally {
      if (requestId === invitationsRequestId.current) {
        setIsLoadingInvitations(false)
      }
    }
  }

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    const normalizedEmail = email.trim()

    if (!isValidEmail(normalizedEmail)) {
      setEmailError('Ingrese una dirección de correo electrónico válida.')
      setResult(null)
      return
    }
    if (userId === null) {
      setResult({
        variant: 'error',
        message: 'No se pudo identificar al usuario en la sesión. Inicie sesión nuevamente.',
      })
      return
    }

    setEmailError('')
    setResult(null)
    setIsSending(true)
    try {
      const response = await inviteUserByEmail(userId, normalizedEmail)
      setEmail('')
      setResult({
        variant: 'success',
        message: response.message || 'La invitación se envió correctamente.',
      })
      await refreshInvitations()
    } catch (requestError) {
      setResult({
        variant: 'error',
        message: getUserFacingError(requestError, 'No se pudo enviar la invitación.'),
      })
    } finally {
      setIsSending(false)
    }
  }

  if (userId === null) {
    return (
      <FeedbackState
        variant="error"
        message="No se pudo identificar al usuario en la sesión. Inicie sesión nuevamente."
      />
    )
  }
  if (isCheckingEligibility) {
    return <FeedbackState variant="loading" message="Verificando si puede enviar invitaciones..." />
  }
  if (eligibilityError) {
    return (
      <FeedbackState
        variant="error"
        message={eligibilityError}
        action={{ label: 'Reintentar', onClick: () => void checkEligibility() }}
      />
    )
  }

  return (
    <section className="mx-auto max-w-2xl space-y-6">
      <header>
        <p className="text-sm font-semibold uppercase tracking-wide text-sky-700">Invitaciones</p>
        <h1 className="mt-1 text-2xl font-bold tracking-tight text-slate-900">Referidos</h1>
        <p className="mt-1 text-sm text-slate-600">
          Invite a otra persona a unirse a Mercado de Tokens.
        </p>
      </header>

      {!canInvite ? (
        <FeedbackState
          variant="info"
          title="Aún no puede enviar invitaciones"
          message="Para invitar a otra persona, primero debe realizar al menos una compra en la plataforma."
        />
      ) : (
        <form
          onSubmit={(event) => void handleSubmit(event)}
          className="space-y-4 rounded-xl border border-slate-200 bg-white p-5 shadow-sm sm:p-6"
        >
          <div>
            <label htmlFor="referral-email" className="block text-sm font-medium text-slate-700">
              Correo electrónico
            </label>
            <input
              id="referral-email"
              name="email"
              type="email"
              autoComplete="email"
              required
              value={email}
              onChange={(event) => {
                setEmail(event.target.value)
                setEmailError('')
                setResult(null)
              }}
              aria-invalid={Boolean(emailError)}
              aria-describedby={emailError ? 'referral-email-error' : undefined}
              className="mt-1 block w-full rounded-lg border border-slate-300 px-3 py-2.5 text-sm shadow-sm focus:border-sky-600 focus:outline-none"
              placeholder="persona@ejemplo.com"
            />
            {emailError && (
              <p id="referral-email-error" role="alert" className="mt-1 text-sm text-red-700">
                {emailError}
              </p>
            )}
          </div>

          <button
            type="submit"
            disabled={isSending}
            className="inline-flex items-center gap-2 rounded-lg bg-sky-700 px-4 py-2.5 text-sm font-semibold text-white hover:bg-sky-800 disabled:cursor-not-allowed disabled:opacity-60"
          >
            {isSending && (
              <span
                aria-hidden="true"
                className="h-4 w-4 animate-spin rounded-full border-2 border-sky-200 border-t-white"
              />
            )}
            {isSending ? 'Enviando invitación...' : 'Enviar invitación'}
          </button>

          {isSending && (
            <p role="status" className="text-sm text-slate-600">
              Estamos enviando la invitación. Esto puede tardar unos segundos.
            </p>
          )}
          {result && (
            <p
              role={result.variant === 'error' ? 'alert' : 'status'}
              className={`rounded-lg border p-3 text-sm ${
                result.variant === 'success'
                  ? 'border-emerald-200 bg-emerald-50 text-emerald-800'
                  : 'border-red-200 bg-red-50 text-red-800'
              }`}
            >
              <span aria-hidden="true" className="mr-2 font-bold">
                {result.variant === 'success' ? '✓' : '!'}
              </span>
              {result.message}
            </p>
          )}
          {isLoadingInvitations && invitations.length === 0 && (
            <p role="status" className="text-sm text-slate-600">
              Cargando invitaciones...
            </p>
          )}
          {invitationsError && (
            <div
              role="alert"
              className="flex flex-col gap-3 rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-800 sm:flex-row sm:items-center sm:justify-between"
            >
              <p>{invitationsError}</p>
              <button
                type="button"
                onClick={() => void refreshInvitations()}
                disabled={isLoadingInvitations}
                className="self-start font-semibold underline disabled:opacity-60 sm:self-auto"
              >
                Reintentar
              </button>
            </div>
          )}
        </form>
        )}
        {invitations.length > 0 && (
          <section className="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">
            <div className="border-b border-slate-200 px-4 py-4 sm:px-5">
              <h2 className="font-semibold text-slate-900">Invitaciones enviadas</h2>
            </div>
            <div className="overflow-x-auto">
              <table className="w-full min-w-[560px] text-left text-sm">
                <thead className="bg-slate-50 text-xs uppercase text-slate-500">
                  <tr>
                    <th scope="col" className="px-4 py-3">Correo electrónico</th>
                    <th scope="col" className="px-4 py-3">Estado</th>
                    <th scope="col" className="px-4 py-3">Fecha de envío</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100">
                  {invitations.map((invitation) => (
                    <tr key={`${invitation.email}-${invitation.fechaEnvio ?? invitation.estado}`}>
                      <td className="px-4 py-3">{invitation.email}</td>
                      <td className="px-4 py-3">{invitationStatuses[invitation.estado]}</td>
                      <td className="px-4 py-3">
                        {invitation.fechaEnvio
                          ? new Date(invitation.fechaEnvio).toLocaleString('es-AR')
                          : '—'}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </section>
        )}
    </section>
  )
}

export default ReferidosPage
