import { useCallback, useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router'

import { getUserFacingError } from '../api/client'
import PlayerFilters, { type FilterOption } from '../components/PlayerFilters'
import PlayerTable from '../components/PlayerTable'
import { getPlayersPage, type PlayersQuery } from '../services/playerService'
import type { Player, PlayerFilters as Filters, PlayerSort } from '../types/market'

const initialFilters: Filters = { league: '', team: '', position: '' }
const initialSort: PlayerSort = { column: null, direction: 'asc' }
const PAGE_SIZE = 20

const mergeOptions = (current: FilterOption[], incoming: FilterOption[]): FilterOption[] => {
  const byValue = new Map(current.map((item) => [item.value, item]))
  for (const item of incoming) {
    byValue.set(item.value, item)
  }
  return [...byValue.values()].sort((a, b) => a.label.localeCompare(b.label, 'es', { sensitivity: 'base' }))
}

const mergePositions = (current: string[], incoming: string[]): string[] => {
  return [...new Set([...current, ...incoming])].sort((a, b) => a.localeCompare(b, 'es', { sensitivity: 'base' }))
}

const CatalogoPage = () => {
  const [players, setPlayers] = useState<Player[]>([])
  const [totalElements, setTotalElements] = useState(0)
  const [totalPages, setTotalPages] = useState(1)
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')
  const [filters, setFilters] = useState(initialFilters)
  const [sort, setSort] = useState(initialSort)
  const [page, setPage] = useState(1)
  const [options, setOptions] = useState<{
    leagues: FilterOption[]
    teams: FilterOption[]
    positions: string[]
  }>({ leagues: [], teams: [], positions: [] })

  const buildQuery = useCallback((): PlayersQuery => {
    const query: PlayersQuery = { page, limit: PAGE_SIZE }
    if (filters.league) {
      query.league = Number(filters.league)
    }
    if (filters.team) {
      query.team = Number(filters.team)
    }
    if (filters.position) {
      query.position = filters.position
    }
    return query
  }, [page, filters])

  const updateFilterOptions = useCallback((items: Player[]) => {
    const incomingLeagues: FilterOption[] = items
      .filter((player) => Boolean(player.league?.codigo) && Boolean(player.league?.nombre))
      .map((player) => ({
        value: String(player.league!.codigo),
        label: player.league!.nombre!,
      }))
    const incomingTeams: FilterOption[] = items
      .filter((player) => player.team?.externalId != null && Boolean(player.team?.name))
      .map((player) => ({
        value: String(player.team!.externalId),
        label: player.team!.name!,
      }))
    const incomingPositions = items
      .map((player) => player.position)
      .filter((value): value is string => Boolean(value))

    setOptions((prev) => ({
      leagues: mergeOptions(prev.leagues, incomingLeagues),
      teams: mergeOptions(prev.teams, incomingTeams),
      positions: mergePositions(prev.positions, incomingPositions),
    }))
  }, [])

  const loadPlayers = useCallback(async () => {
    setIsLoading(true)
    setError('')
    try {
      const response = await getPlayersPage(buildQuery())
      setPlayers(response.items)
      setTotalElements(response.totalElements)
      setTotalPages(Math.max(1, response.totalPages))
      updateFilterOptions(response.items)
    } catch (requestError) {
      setError(getUserFacingError(requestError, 'No se pudo cargar el catálogo. Intente nuevamente.'))
    } finally {
      setIsLoading(false)
    }
  }, [buildQuery, updateFilterOptions])

  useEffect(() => {
    const controller = new AbortController()

    void getPlayersPage(buildQuery(), controller.signal)
      .then((response) => {
        if (!controller.signal.aborted) {
          setError('')
          setPlayers(response.items)
          setTotalElements(response.totalElements)
          setTotalPages(Math.max(1, response.totalPages))
          updateFilterOptions(response.items)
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
  }, [buildQuery, updateFilterOptions])

  const visiblePlayers = useMemo(() => {
    const sortColumn = sort.column
    if (!sortColumn) {
      return players
    }

    return [...players].sort((left, right) => {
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
  }, [players, sort])

  const currentPage = Math.min(page, totalPages)

  const handleFiltersChange = (nextFilters: Filters) => {
    setIsLoading(true)
    setError('')
    setFilters(nextFilters)
    setPage(1)
  }

  const handlePageChange = (nextPage: number) => {
    setIsLoading(true)
    setError('')
    setPage(nextPage)
  }

  const handleSortChange = (nextSort: PlayerSort) => {
    setSort(nextSort)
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
        players={visiblePlayers}
        sort={sort}
        onSortChange={handleSortChange}
        isLoading={isLoading}
        error={error}
        onRetry={() => void loadPlayers()}
        onClearFilters={() => handleFiltersChange(initialFilters)}
      />
      {!isLoading && !error && totalElements > 0 && (
        <nav
          className="flex flex-col gap-3 rounded-xl border border-slate-200 bg-white px-4 py-3 sm:flex-row sm:items-center sm:justify-between"
          aria-label="Paginación del catálogo"
        >
          <p className="text-sm text-slate-600" aria-live="polite">
            Página {currentPage} de {totalPages} · {totalElements} jugadores
          </p>
          <div className="flex gap-2">
            <button
              type="button"
              disabled={currentPage <= 1}
              onClick={() => handlePageChange(currentPage - 1)}
              className="flex-1 rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50 sm:flex-none"
            >
              Anterior
            </button>
            <button
              type="button"
              disabled={currentPage >= totalPages}
              onClick={() => handlePageChange(currentPage + 1)}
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
