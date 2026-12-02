import type { RankingPlayer } from '../api/ranking'

interface RankingResultsProps {
  players: RankingPlayer[]
  page: number
  limit: number
}

const formatValue = (value: number) =>
  value.toLocaleString('es-AR', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })

const RankingResults = ({ players, page, limit }: RankingResultsProps) => (
  <>
    <div className="hidden overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm md:block">
      <div className="overflow-x-auto">
        <table className="w-full divide-y divide-slate-200 text-left text-sm">
          <thead className="bg-slate-50 text-xs font-semibold uppercase tracking-wide text-slate-600">
            <tr>
              <th className="px-4 py-3">Puesto</th>
              <th className="px-4 py-3">Jugador</th>
              <th className="px-4 py-3">Liga</th>
              <th className="px-4 py-3">Equipo</th>
              <th className="px-4 py-3">Posición</th>
              <th className="px-4 py-3">Cotización</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {players.map((player, index) => {
              const ordinal = ((page - 1) * limit) + index + 1
              return (
                <tr
                  key={player.playerId}
                  className={ordinal <= 3 ? 'bg-amber-50/50 font-medium' : 'hover:bg-slate-50'}
                >
                  <td className="px-4 py-3">
                    <span className={ordinal <= 3 ? 'inline-flex h-8 w-8 items-center justify-center rounded-full bg-amber-100 text-amber-900' : ''}>
                      #{ordinal}
                    </span>
                  </td>
                  <td className="px-4 py-3 font-semibold text-slate-900">{player.name}</td>
                  <td className="px-4 py-3">{player.league}</td>
                  <td className="px-4 py-3">{player.team}</td>
                  <td className="px-4 py-3">{player.positionInField}</td>
                  <td className="whitespace-nowrap px-4 py-3">{formatValue(player.representativeValue)}</td>
                </tr>
              )
            })}
          </tbody>
        </table>
      </div>
    </div>
    <div className="grid gap-3 md:hidden">
      {players.map((player, index) => {
        const ordinal = ((page - 1) * limit) + index + 1
        return (
          <article
            key={player.playerId}
            className={`rounded-xl border p-4 shadow-sm ${ordinal <= 3 ? 'border-amber-200 bg-amber-50/50' : 'border-slate-200 bg-white'}`}
          >
            <div className="flex items-start justify-between gap-3">
              <p className="font-bold text-slate-900">#{ordinal} · {player.name}</p>
              <p className="shrink-0 font-semibold text-slate-900">{formatValue(player.representativeValue)}</p>
            </div>
            <dl className="mt-3 grid grid-cols-2 gap-x-3 gap-y-2 text-sm">
              <div>
                <dt className="text-slate-500">Liga</dt>
                <dd className="break-words">{player.league}</dd>
              </div>
              <div>
                <dt className="text-slate-500">Equipo</dt>
                <dd className="break-words">{player.team}</dd>
              </div>
              <div className="col-span-2">
                <dt className="text-slate-500">Posición</dt>
                <dd>{player.positionInField}</dd>
              </div>
            </dl>
          </article>
        )
      })}
    </div>
  </>
)

export default RankingResults
