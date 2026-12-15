import FeedbackState from './FeedbackState'
import PlayerMarketIdentity from '../features/players/PlayerMarketIdentity'
import type { Player, PlayerSort, PlayerSortColumn } from '../types/market'

interface PlayerTableProps {
  players: Player[]
  sort: PlayerSort
  onSortChange: (sort: PlayerSort) => void
  isLoading: boolean
  error: string
  onRetry: () => void
  onClearFilters?: () => void
}

const columns: { key: PlayerSortColumn; label: string }[] = [
  { key: 'name', label: 'Jugador' },
  { key: 'appearances', label: 'Apariciones' },
  { key: 'minutesPlayed', label: 'Minutos jugados' },
  { key: 'goals', label: 'Goles' },
  { key: 'assists', label: 'Asistencias' },
  { key: 'passSuccessPercentage', label: '% pases exitosos' },
  { key: 'aerialsWon', label: 'Duelos aéreos ganados' },
  { key: 'timesManOfTheMatch', label: 'Jugador del partido' },
]

const formatNumber = (value: number | undefined, suffix = '') =>
  value === undefined ? '—' : `${value.toLocaleString('es-AR')}${suffix}`

const PlayerTable = ({
  players,
  sort,
  onSortChange,
  isLoading,
  error,
  onRetry,
  onClearFilters,
}: PlayerTableProps) => {
  if (isLoading) {
    return (
      <div role="status" aria-live="polite" aria-label="Cargando el catálogo de jugadores">
        <span className="sr-only">Cargando el catálogo de jugadores...</span>
        <div className="grid gap-3 md:grid-cols-2 xl:grid-cols-3">
          {[0, 1, 2, 3, 4, 5].map((item) => (
            <div key={item} className="h-36 animate-pulse rounded-xl border border-slate-200 bg-slate-100" />
          ))}
        </div>
      </div>
    )
  }

  if (error) {
    return (
      <FeedbackState
        variant="error"
        message={error}
        action={{ label: 'Reintentar', onClick: onRetry }}
      />
    )
  }

  if (players.length === 0) {
    return (
      <FeedbackState
        variant="empty"
        title="Sin jugadores"
        message="No hay jugadores que coincidan con los filtros seleccionados."
        action={onClearFilters ? { label: 'Limpiar filtros', onClick: onClearFilters } : undefined}
      />
    )
  }

  const handleSort = (column: PlayerSortColumn) => {
    onSortChange({
      column,
      direction: sort.column === column && sort.direction === 'asc' ? 'desc' : 'asc',
    })
  }

  return (
    <>
      <div className="hidden overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm md:block">
      <div className="overflow-x-auto">
        <table className="w-full min-w-[780px] divide-y divide-slate-200 text-left text-sm">
          <thead className="bg-slate-50 text-xs font-semibold uppercase tracking-wide text-slate-600">
            <tr>
              {columns.map(({ key, label }) => (
                <th
                  key={key}
                  scope="col"
                  aria-sort={sort.column === key ? (sort.direction === 'asc' ? 'ascending' : 'descending') : 'none'}
                  className="whitespace-nowrap px-4 py-3"
                >
                  <button
                    type="button"
                    onClick={() => handleSort(key)}
                    className="inline-flex items-center gap-1 text-left hover:text-sky-800"
                  >
                    {label}
                    <span aria-hidden="true">
                      {sort.column === key ? (sort.direction === 'asc' ? '↑' : '↓') : '↕'}
                    </span>
                  </button>
                </th>
              ))}
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {players.map((player, index) => (
              <tr key={player.id ?? `${player.name ?? 'player'}-${index}`} className="hover:bg-slate-50">
                <td className="min-w-[220px] px-4 py-3"><PlayerMarketIdentity player={player} /></td>
                <td className="whitespace-nowrap px-4 py-3">{formatNumber(player.appearances)}</td>
                <td className="whitespace-nowrap px-4 py-3">{formatNumber(player.minutesPlayed)}</td>
                <td className="whitespace-nowrap px-4 py-3">{formatNumber(player.goals)}</td>
                <td className="whitespace-nowrap px-4 py-3">{formatNumber(player.assists)}</td>
                <td className="whitespace-nowrap px-4 py-3">
                  {formatNumber(player.passSuccessPercentage, '%')}
                </td>
                <td className="whitespace-nowrap px-4 py-3">{formatNumber(player.aerialsWon)}</td>
                <td className="whitespace-nowrap px-4 py-3">{formatNumber(player.timesManOfTheMatch)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <p className="border-t border-slate-200 px-4 py-3 text-xs text-slate-500">
        {players.length} {players.length === 1 ? 'jugador' : 'jugadores'}
      </p>
      </div>
      <div className="grid gap-3 md:hidden">
        {players.map((player, index) => (
          <article key={player.id ?? `mobile-${index}`} className="rounded-xl border border-slate-200 bg-white p-4 shadow-sm">
            <PlayerMarketIdentity player={player} />
            <dl className="mt-4 grid grid-cols-2 gap-3 text-sm">
              <div><dt className="text-slate-500">Apariciones</dt><dd className="font-semibold tabular-nums">{formatNumber(player.appearances)}</dd></div>
              <div><dt className="text-slate-500">Minutos</dt><dd className="font-semibold tabular-nums">{formatNumber(player.minutesPlayed)}</dd></div>
              <div><dt className="text-slate-500">Goles</dt><dd className="font-semibold tabular-nums">{formatNumber(player.goals)}</dd></div>
              <div><dt className="text-slate-500">Asistencias</dt><dd className="font-semibold tabular-nums">{formatNumber(player.assists)}</dd></div>
            </dl>
          </article>
        ))}
      </div>
    </>
  )
}

export default PlayerTable
