import { useEffect, useRef, useState } from 'react'
import type { FormEvent } from 'react'
import { Link } from 'react-router'

import { getUserFacingError } from '../api/client'
import FeedbackState from '../components/FeedbackState'
import { useAuth } from '../context/AuthContext'
import {
  getClosestValuation,
  getCurrentValuation,
  getPlayerValuations,
} from '../services/playerService'
import { getStrategy } from '../services/strategyService'
import type { Player } from '../types/market'
import type { Valuation } from '../services/playerService'
import {getAllPlayers} from "../api/players.ts";

type ValuationView = 'current' | 'closest' | 'history'

const formatCredits = (amount: number | undefined) =>
  amount === undefined
    ? 'No disponible'
    : `${amount.toLocaleString('es-AR', { minimumFractionDigits: 2, maximumFractionDigits: 2 })} créditos`

const formatDate = (date?: string) => {
  if (!date) {
    return '—'
  }

  const parsedDate = new Date(date)
  return Number.isNaN(parsedDate.getTime()) ? '—' : parsedDate.toLocaleString('es-AR')
}

const ValuationDetails = ({ valuation }: { valuation: Valuation }) => (
  <div className="rounded-xl border border-sky-100 bg-sky-50 p-5">
    <p className="text-sm font-medium text-sky-800">Valor unitario</p>
    <p className="mt-1 text-2xl font-bold text-slate-900">
      {formatCredits(valuation.valorUnitario)}
    </p>
    <dl className="mt-4 grid gap-3 text-sm sm:grid-cols-2">
      <div>
        <dt className="text-slate-500">Fecha de valuación</dt>
        <dd className="font-medium text-slate-800">{formatDate(valuation.ejecutadoEn)}</dd>
      </div>
      <div>
        <dt className="text-slate-500">Estrategia</dt>
        <dd className="font-medium text-slate-800">{valuation.tipoEstrategia ?? '—'}</dd>
      </div>
    </dl>
  </div>
)

const CotizacionesPage = () => {
  const { userId } = useAuth()
  const [strategyStatus, setStrategyStatus] = useState<'loading' | 'configured' | 'missing' | 'error'>('loading')
  const [strategyError, setStrategyError] = useState('')
  const [players, setPlayers] = useState<Player[]>([])
  const [isLoadingPlayers, setIsLoadingPlayers] = useState(false)
  const [playersError, setPlayersError] = useState('')
  const [playerId, setPlayerId] = useState('')
  const [view, setView] = useState<ValuationView>('current')
  const [currentState, setCurrentState] = useState<{
    playerId: string
    valuation: Valuation | null
    error: string
  } | null>(null)
  const [currentRequestAttempt, setCurrentRequestAttempt] = useState(0)
  const [closestDate, setClosestDate] = useState('')
  const [closestValuation, setClosestValuation] = useState<Valuation | null>(null)
  const [isLoadingClosest, setIsLoadingClosest] = useState(false)
  const [closestError, setClosestError] = useState('')
  const [historicalValuations, setHistoricalValuations] = useState<Valuation[]>([])
  const [isLoadingHistory, setIsLoadingHistory] = useState(false)
  const [historyError, setHistoryError] = useState('')
  const valuationRequestVersion = useRef(0)

  useEffect(() => {
    if (userId === null) {
      return
    }

    let active = true
    const loadStrategyAndPlayers = async () => {
      try {
        const strategy = await getStrategy(userId)
        if (!active) {
          return
        }

        if (!strategy.estrategia) {
          setStrategyStatus('missing')
          setPlayers([])
          setPlayerId('')
          return
        }

        setStrategyStatus('configured')
        setIsLoadingPlayers(true)
        try {
          const loadedPlayers = await getAllPlayers()
          if (active) {
            setPlayers(loadedPlayers)
          }
        } catch (requestError) {
          if (active) {
            setPlayersError(getUserFacingError(requestError, 'No se pudo cargar el catálogo de jugadores.'))
          }
        } finally {
          if (active) {
            setIsLoadingPlayers(false)
          }
        }
      } catch (requestError) {
        if (active) {
          setStrategyStatus('error')
          setStrategyError(getUserFacingError(requestError, 'No se pudo verificar si tiene una estrategia configurada.'))
        }
      }
    }

    void loadStrategyAndPlayers()
    return () => {
      active = false
    }
  }, [userId])

  useEffect(() => {
    if (!playerId || userId === null || strategyStatus !== 'configured') {
      return
    }

    let active = true
    void getCurrentValuation(Number(playerId), userId)
      .then((valuation) => {
        if (active) {
          setCurrentState({ playerId, valuation, error: '' })
        }
      })
      .catch((requestError: unknown) => {
        if (active) {
          setCurrentState({
            playerId,
            valuation: null,
            error: getUserFacingError(requestError, 'No se pudo cargar la cotización actual.'),
          })
        }
      })

    return () => {
      active = false
    }
  }, [playerId, userId, strategyStatus, currentRequestAttempt])

  const selectedPlayer = players.find((player) => String(player.id) === playerId)
  const isLoadingCurrent = Boolean(playerId) && currentState?.playerId !== playerId

  const selectPlayer = (nextPlayerId: string) => {
    if (strategyStatus !== 'configured') {
      return
    }
    valuationRequestVersion.current += 1
    setPlayerId(nextPlayerId)
    setCurrentState(null)
    setView('current')
    setClosestDate('')
    setClosestValuation(null)
    setClosestError('')
    setIsLoadingClosest(false)
    setHistoricalValuations([])
    setHistoryError('')
    setIsLoadingHistory(false)
  }

  const showClosestValuation = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    if (!playerId || userId === null || strategyStatus !== 'configured') {
      return
    }

    const requestedDate = new Date(closestDate)
    if (!closestDate || Number.isNaN(requestedDate.getTime())) {
      setClosestError('Seleccione una fecha y hora válidas.')
      return
    }

    setView('closest')
    setClosestValuation(null)
    setClosestError('')
    setIsLoadingClosest(true)
    const requestVersion = ++valuationRequestVersion.current
    try {
      const valuation = await getClosestValuation(
        Number(playerId),
        userId,
        requestedDate.toISOString(),
      )
      if (requestVersion === valuationRequestVersion.current) {
        setClosestValuation(valuation)
      }
    } catch (requestError) {
      if (requestVersion === valuationRequestVersion.current) {
        setClosestError(getUserFacingError(requestError, 'No se pudo obtener la cotización solicitada.'))
      }
    } finally {
      if (requestVersion === valuationRequestVersion.current) {
        setIsLoadingClosest(false)
      }
    }
  }

  const showHistory = async () => {
    if (!playerId || userId === null || strategyStatus !== 'configured') {
      return
    }

    setView('history')
    setHistoryError('')
    setIsLoadingHistory(true)
    setHistoricalValuations([])
    const requestVersion = ++valuationRequestVersion.current
    try {
      const valuations = await getPlayerValuations(Number(playerId), userId)
      if (requestVersion === valuationRequestVersion.current) {
        setHistoricalValuations(valuations)
      }
    } catch (requestError) {
      if (requestVersion === valuationRequestVersion.current) {
        setHistoryError(getUserFacingError(requestError, 'No se pudieron obtener las cotizaciones históricas.'))
      }
    } finally {
      if (requestVersion === valuationRequestVersion.current) {
        setIsLoadingHistory(false)
      }
    }
  }

  const retryPlayers = async () => {
    setIsLoadingPlayers(true)
    setPlayersError('')
    try {
      setPlayers(await getAllPlayers())
    } catch (requestError) {
      setPlayersError(getUserFacingError(requestError, 'No se pudo cargar el catálogo de jugadores.'))
    } finally {
      setIsLoadingPlayers(false)
    }
  }

  const retryStrategy = async () => {
    if (userId === null) {
      return
    }

    setStrategyStatus('loading')
    setStrategyError('')
    setPlayersError('')
    setPlayerId('')
    setPlayers([])
    try {
      const strategy = await getStrategy(userId)
      if (!strategy.estrategia) {
        setStrategyStatus('missing')
        return
      }

      setStrategyStatus('configured')
      setIsLoadingPlayers(true)
      try {
        setPlayers(await getAllPlayers())
      } catch (requestError) {
        setPlayersError(getUserFacingError(requestError, 'No se pudo cargar el catálogo de jugadores.'))
      } finally {
        setIsLoadingPlayers(false)
      }
    } catch (requestError) {
      setStrategyStatus('error')
      setStrategyError(getUserFacingError(requestError, 'No se pudo verificar si tiene una estrategia configurada.'))
    }
  }

  const retryCurrentValuation = () => {
    setCurrentState(null)
    setCurrentRequestAttempt((attempt) => attempt + 1)
  }

  if (userId === null) {
    return (
      <FeedbackState
        variant="error"
        message="No se pudo identificar al usuario en la sesión. Inicie sesión nuevamente."
      />
    )
  }

  return (
    <section className="space-y-6">
      <header>
        <p className="text-sm font-semibold uppercase tracking-wide text-sky-700">Cotizaciones</p>
        <h1 className="mt-1 text-2xl font-bold tracking-tight text-slate-900">Valuación de jugador</h1>
        <p className="mt-1 text-sm text-slate-600">
          Consulte el valor actual, la cotización más cercana a una fecha o el historial completo.
        </p>
      </header>

      <div className="rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
        {strategyStatus === 'loading' ? (
          <FeedbackState variant="loading" message="Verificando si tiene una estrategia configurada..." />
        ) : strategyStatus === 'error' ? (
          <FeedbackState
            variant="error"
            message={strategyError}
            action={{ label: 'Reintentar', onClick: () => void retryStrategy() }}
          />
        ) : strategyStatus === 'missing' ? (
          <div className="space-y-3 rounded-xl border border-sky-100 bg-sky-50 p-5 text-center">
            <h2 className="font-semibold text-sky-900">Configure una estrategia para continuar</h2>
            <p className="text-sm text-sky-800">
              Para consultar cotizaciones, primero debe configurar su estrategia de valuación.
            </p>
            <Link
              to="/app/estrategia"
              className="inline-flex rounded-lg bg-sky-700 px-4 py-2 text-sm font-semibold text-white hover:bg-sky-800"
            >
              Configurar estrategia
            </Link>
          </div>
        ) : isLoadingPlayers ? (
          <FeedbackState variant="loading" message="Cargando jugadores..." />
        ) : playersError ? (
          <FeedbackState
            variant="error"
            message={playersError}
            action={{ label: 'Reintentar', onClick: () => void retryPlayers() }}
          />
        ) : (
          <label className="block max-w-xl text-sm font-medium text-slate-700">
            Jugador
            <select
              value={playerId}
              onChange={(event) => selectPlayer(event.target.value)}
              className="mt-1.5 w-full rounded-lg border border-slate-300 bg-white px-3 py-2"
            >
              <option value="">Seleccione un jugador</option>
              {players.filter((player) => player.id !== undefined).map((player) => (
                <option key={player.id} value={player.id}>
                  {player.name ?? 'Jugador sin nombre'}
                </option>
              ))}
            </select>
          </label>
        )}
      </div>

      {strategyStatus === 'configured' && players.length === 0 && !isLoadingPlayers && !playersError && (
        <FeedbackState variant="empty" message="No hay jugadores disponibles para consultar." />
      )}

      {strategyStatus === 'configured' && selectedPlayer && (
        <section className="space-y-4 rounded-xl border border-slate-200 bg-white p-4 shadow-sm sm:p-6">
          <div>
            <h2 className="text-lg font-semibold text-slate-900">{selectedPlayer.name}</h2>
            <p className="text-sm text-slate-500">
              {[selectedPlayer.team?.name, selectedPlayer.league?.nombre].filter(Boolean).join(' · ') || 'Sin equipo ni liga'}
            </p>
          </div>

          <div className="flex flex-wrap gap-2 border-b border-slate-200 pb-4">
            <button
              type="button"
              aria-pressed={view === 'current'}
              onClick={() => setView('current')}
              className={`rounded-lg px-3 py-2 text-sm font-semibold ${
                view === 'current' ? 'bg-sky-100 text-sky-800' : 'text-slate-600 hover:bg-slate-100'
              }`}
            >
              Valor actual
            </button>
            <button
              type="button"
              aria-pressed={view === 'closest'}
              onClick={() => setView('closest')}
              className={`rounded-lg px-3 py-2 text-sm font-semibold ${
                view === 'closest' ? 'bg-sky-100 text-sky-800' : 'text-slate-600 hover:bg-slate-100'
              }`}
            >
              Cotización por fecha
            </button>
            <button
              type="button"
              aria-pressed={view === 'history'}
              onClick={() => void showHistory()}
              className={`rounded-lg px-3 py-2 text-sm font-semibold ${
                view === 'history' ? 'bg-sky-100 text-sky-800' : 'text-slate-600 hover:bg-slate-100'
              }`}
            >
              Historial
            </button>
          </div>

          {view === 'current' && (
            <section aria-label="Valor actual del jugador" className="space-y-3">
              <h3 className="font-semibold text-slate-900">Valor actual</h3>
              {isLoadingCurrent ? (
                <FeedbackState variant="loading" message="Cargando el valor actual..." />
              ) : currentState?.playerId === playerId && currentState.error ? (
                <FeedbackState
                  variant="error"
                  message={currentState.error}
                  action={{ label: 'Reintentar', onClick: retryCurrentValuation }}
                />
              ) : currentState?.playerId === playerId && currentState.valuation ? (
                <ValuationDetails valuation={currentState.valuation} />
              ) : (
                currentState?.playerId === playerId
                  ? <FeedbackState variant="empty" message="No hay un valor actual disponible para este jugador." />
                  : <FeedbackState variant="loading" message="Cargando el valor actual..." />
              )}
            </section>
          )}

          {view === 'closest' && (
            <section aria-label="Cotización más cercana a una fecha" className="space-y-4">
              <h3 className="font-semibold text-slate-900">Cotización más cercana a una fecha</h3>
              <form className="flex flex-col gap-3 sm:flex-row sm:items-end" onSubmit={(event) => void showClosestValuation(event)}>
                <label className="block flex-1 text-sm font-medium text-slate-700">
                  Fecha y hora
                  <input
                    type="datetime-local"
                    required
                    value={closestDate}
                    onChange={(event) => setClosestDate(event.target.value)}
                    className="mt-1.5 w-full rounded-lg border border-slate-300 px-3 py-2"
                  />
                </label>
                <button
                  type="submit"
                  disabled={isLoadingClosest}
                  className="rounded-lg bg-sky-700 px-4 py-2 text-sm font-semibold text-white hover:bg-sky-800 disabled:cursor-not-allowed disabled:bg-slate-300"
                >
                  {isLoadingClosest ? 'Buscando...' : 'Buscar cotización'}
                </button>
              </form>
              {closestError && <FeedbackState variant="error" message={closestError} />}
              {isLoadingClosest && <FeedbackState variant="loading" message="Buscando la cotización más cercana..." />}
              {closestValuation && <ValuationDetails valuation={closestValuation} />}
            </section>
          )}

          {view === 'history' && (
            <section aria-label="Historial de cotizaciones" className="space-y-3">
              <h3 className="font-semibold text-slate-900">Historial de cotizaciones</h3>
              {isLoadingHistory ? (
                <FeedbackState variant="loading" message="Cargando el historial..." />
              ) : historyError ? (
                <FeedbackState
                  variant="error"
                  message={historyError}
                  action={{ label: 'Reintentar', onClick: () => void showHistory() }}
                />
              ) : historicalValuations.length === 0 ? (
                <FeedbackState variant="empty" message="No hay cotizaciones históricas para este jugador." />
              ) : (
                <div className="overflow-x-auto rounded-lg border border-slate-200">
                  <table className="min-w-full divide-y divide-slate-200 text-left text-sm">
                    <thead className="bg-slate-50 text-xs font-semibold uppercase tracking-wide text-slate-600">
                      <tr>
                        <th scope="col" className="whitespace-nowrap px-4 py-3">Fecha</th>
                        <th scope="col" className="whitespace-nowrap px-4 py-3">Valor unitario</th>
                        <th scope="col" className="whitespace-nowrap px-4 py-3">Estrategia</th>
                        <th scope="col" className="whitespace-nowrap px-4 py-3">Tipo</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-100">
                      {historicalValuations.map((valuation, index) => (
                        <tr key={`${valuation.ejecutadoEn ?? 'valuation'}-${index}`}>
                          <td className="whitespace-nowrap px-4 py-3">{formatDate(valuation.ejecutadoEn)}</td>
                          <td className="whitespace-nowrap px-4 py-3 font-medium">
                            {formatCredits(valuation.valorUnitario)}
                          </td>
                          <td className="whitespace-nowrap px-4 py-3">{valuation.tipoEstrategia ?? '—'}</td>
                          <td className="whitespace-nowrap px-4 py-3">{valuation.tipoEjecucion ?? '—'}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </section>
          )}
        </section>
      )}
    </section>
  )
}

export default CotizacionesPage
