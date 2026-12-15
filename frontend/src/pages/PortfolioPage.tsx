import { lazy, Suspense, useCallback, useEffect, useState } from 'react'

import { getUserFacingError } from '../api/client'
import FeedbackState from '../components/FeedbackState'
import HoldingList from '../components/HoldingList'
import TransactionHistory from '../components/TransactionHistory'
import { useAuth } from '../context/AuthContext'
import { getPortfolio, type Portfolio } from '../services/portfolioService'
import { getAllPlayers, type Player } from '../services/playerService'

const PortfolioPieChart = lazy(() => import('../components/PortfolioPieChart'))

const PortfolioPage = () => {
  const { userId } = useAuth()
  const [portfolio, setPortfolio] = useState<Portfolio | null>(null)
  const [players, setPlayers] = useState<Player[]>([])
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')

  const requestPortfolioData = useCallback(
    (signal?: AbortSignal) => userId === null
      ? Promise.resolve(null)
      : Promise.all([getPortfolio(userId, signal), getAllPlayers(signal)]),
    [userId],
  )

  const retryPortfolio = useCallback(() => {
    setIsLoading(true)
    setError('')
    void requestPortfolioData()
      .then((data) => {
        if (data) {
          setPortfolio(data[0])
          setPlayers(data[1])
        }
      })
      .catch((requestError: unknown) => {
        setError(getUserFacingError(requestError, 'No se pudo cargar el portfolio.'))
      })
      .finally(() => setIsLoading(false))
  }, [requestPortfolioData])

  useEffect(() => {
    if (userId === null) {
      return
    }
    const controller = new AbortController()
    void requestPortfolioData(controller.signal)
      .then((data) => {
        if (data) {
          setPortfolio(data[0])
          setPlayers(data[1])
        }
      })
      .catch((requestError: unknown) => {
        if (!controller.signal.aborted) {
          setError(getUserFacingError(requestError, 'No se pudo cargar el portfolio.'))
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setIsLoading(false)
        }
      })

    return () => {
      controller.abort()
    }
  }, [requestPortfolioData, userId])

  if (userId === null) {
    return <FeedbackState variant="error" message="No se pudo identificar al usuario en la sesión. Inicie sesión nuevamente." />
  }
  if (isLoading) {
    return <FeedbackState variant="loading" message="Cargando el portfolio..." />
  }
  if (error) {
    return <FeedbackState variant="error" message={error} action={{ label: 'Reintentar', onClick: retryPortfolio }} />
  }

  const portfolioHoldings = portfolio?.tenencias ?? []
  const holdings = portfolioHoldings.flatMap(({ holding }) => holding ? [holding] : [])
  const transactions = (portfolio?.historialOperaciones ?? []).map((order) => ({
    orderId: order.orderId,
    operation: order.operation,
    playerId: order.playerId,
    quantity: order.quantity,
    settledPrice: order.settledPrice,
    issuedAt: order.issuedAt,
    executedAt: order.executedAt,
  }))

  return (
    <section className="space-y-6">
      <header>
        <p className="text-sm font-semibold uppercase tracking-wide text-sky-700">Inversiones</p>
        <h1 className="mt-1 text-2xl font-bold tracking-tight text-slate-900">Portfolio</h1>
        <p className="mt-1 text-sm text-slate-600">Consulte sus tenencias, valuación actual e historial de operaciones.</p>
      </header>
      {holdings.length === 0 && (
        <FeedbackState
          variant="empty"
          title="Portfolio vacío"
          message="Cuando concrete compras de tokens, sus tenencias aparecerán aquí."
          action={{ label: 'Ir al catálogo', onClick: () => window.location.assign('/app/catalogo') }}
        />
      )}
      <HoldingList
        holdings={portfolioHoldings}
        valorActual={portfolio?.valorActual}
        players={players}
      />
      <TransactionHistory transactions={transactions} players={players} />
      {holdings.length > 0 && (
        <Suspense fallback={<FeedbackState variant="loading" message="Preparando el gráfico del portfolio..." />}>
          <PortfolioPieChart holdings={holdings} players={players} />
        </Suspense>
      )}
    </section>
  )
}

export default PortfolioPage
