import { useCallback, useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router'

import { getUserFacingError } from '../api/client'
import PlayerFilters from '../components/PlayerFilters'
import PlayerTable from '../components/PlayerTable'
import { getPlayers } from '../services/playerService'
import type { Player, PlayerFilters as Filters, PlayerSort } from '../types/market'

const initialFilters: Filters = { league: '', team: '', nationality: '' }
const initialSort: PlayerSort = { column: null, direction: 'asc' }
const PAGE_SIZE = 20

const CatalogoPage = () => {
  const [players, setPlayers] = useState<Player[]>([])
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')
  const [filters, setFilters] = useState(initialFilters)
  const [sort, setSort] = useState(initialSort)
  const [page, setPage] = useState(1)

  const loadPlayers = useCallback(async () => {
    setIsLoading(true)
    setError('')
    try {
      setPlayers(await getPlayers())
    } catch (requestError) {
      setError(getUserFacingError(requestError, 'No se pudo cargar el catálogo. Intente nuevamente.'))
    } finally {
      setIsLoading(false)
    }
  }, [])

  useEffect(() => {
    const controller = new AbortController()
    void getPlayers(controller.signal)
      .then((response) => {
        if (!controller.signal.aborted) {
          setPlayers(response)
        }
      })
      .catch((requestError: unknown) => {
        if (!controller.signal.aborted) {
          setError(getUserFacingError(requestError, 'No se pudo cargar el catálogo. Intente nuevamente.'))
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setIsLoading(false)
        }
      })
    return () => controller.abort()
  }, [])

  const options = useMemo(() => ({
    leagues: [...new Set(players.map((player) => player.league?.nombre).filter((value): value is string => Boolean(value)))].sort(),
    teams: [...new Set(players.map((player) => player.team?.name).filter((value): value is string => Boolean(value)))].sort(),
    nationalities: [...new Set(players.map((player) => player.league?.pais).filter((value): value is string => Boolean(value)))].sort(),
  }), [players])

  const visiblePlayers = useMemo(() => {
    const filtered = players.filter((player) =>
      (!filters.league || player.league?.nombre === filters.league)
      && (!filters.team || player.team?.name === filters.team)
      && (!filters.nationality || player.league?.pais === filters.nationality),
    )

    const sortColumn = sort.column
    if (!sortColumn) {
      return filtered
    }

    return [...filtered].sort((left, right) => {
      const leftValue = sortColumn === 'team'
        ? left.team?.name ?? ''
        : sortColumn === 'league'
          ? left.league?.nombre ?? ''
          : left[sortColumn] ?? ''
      const rightValue = sortColumn === 'team'
        ? right.team?.name ?? ''
        : sortColumn === 'league'
          ? right.league?.nombre ?? ''
          : right[sortColumn] ?? ''
      const comparison = typeof leftValue === 'number' && typeof rightValue === 'number'
        ? leftValue - rightValue
        : String(leftValue).localeCompare(String(rightValue), 'es', { sensitivity: 'base' })

      return sort.direction === 'asc' ? comparison : -comparison
    })
  }, [players, filters, sort])

  const totalPages = Math.max(1, Math.ceil(visiblePlayers.length / PAGE_SIZE))
  const currentPage = Math.min(page, totalPages)

  const paginatedPlayers = useMemo(() => {
    const start = (currentPage - 1) * PAGE_SIZE
    return visiblePlayers.slice(start, start + PAGE_SIZE)
  }, [visiblePlayers, currentPage])

  const handleFiltersChange = (nextFilters: Filters) => {
    setFilters(nextFilters)
    setPage(1)
  }

  const handleSortChange = (nextSort: PlayerSort) => {
    setSort(nextSort)
    setPage(1)
  }

  return (
    <section className="space-y-6">
      <header className="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <p className="text-sm font-semibold uppercase tracking-wide text-sky-700">Mercado</p>
          <h1 className="mt-1 text-2xl font-bold tracking-tight text-slate-900">Catálogo de jugadores</h1>
          <p className="mt-1 text-sm text-slate-600">
            Compare identidad futbolística, contexto de liga y estado del mercado.
          </p>
        </div>
        <Link
          to="/app/ranking"
          className="inline-flex shrink-0 items-center justify-center rounded-lg bg-sky-700 px-4 py-2 text-sm font-semibold text-white transition hover:bg-sky-800"
        >
          Ver ranking
        </Link>
      </header>
      <PlayerFilters filters={filters} options={options} onChange={handleFiltersChange} />
      <PlayerTable
        players={paginatedPlayers}
        sort={sort}
        onSortChange={handleSortChange}
        isLoading={isLoading}
        error={error}
        onRetry={() => void loadPlayers()}
        onClearFilters={() => handleFiltersChange(initialFilters)}
      />
      {!isLoading && !error && visiblePlayers.length > 0 && (
        <nav
          className="flex flex-col gap-3 rounded-xl border border-slate-200 bg-white px-4 py-3 sm:flex-row sm:items-center sm:justify-between"
          aria-label="Paginación del catálogo"
        >
          <p className="text-sm text-slate-600" aria-live="polite">
            Página {currentPage} de {totalPages} · {visiblePlayers.length} jugadores
          </p>
          <div className="flex gap-2">
            <button
              type="button"
              disabled={currentPage <= 1}
              onClick={() => setPage(currentPage - 1)}
              className="flex-1 rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50 sm:flex-none"
            >
              Anterior
            </button>
            <button
              type="button"
              disabled={currentPage >= totalPages}
              onClick={() => setPage(currentPage + 1)}
              className="flex-1 rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50 sm:flex-none"
            >
              Siguiente
            </button>
          </div>
        </nav>
      )}
    </section>
  )
}

export default CatalogoPage
