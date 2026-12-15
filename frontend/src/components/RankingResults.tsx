import type { RankingPlayer } from '../api/ranking'
import BadgePosicion from './ui/BadgePosicion'
import CotizacionCredito from './ui/CotizacionCredito'

interface RankingResultsProps {
  players: RankingPlayer[]
  page: number
  limit: number
  showPodium?: boolean
}

const unavailableText = 'No disponible'

const RankingResults = ({ players, page, limit, showPodium = false }: RankingResultsProps) => (
  <>
    {showPodium && players.length > 0 && (
      <section className="grid gap-3 sm:grid-cols-3" aria-label="Podio del ranking">
        {players.slice(0, 3).map((player, index) => (
          <article
            key={player.playerId}
            className={`rounded-xl border p-4 ${
              index === 0
                ? 'border-amber-300 bg-amber-50'
                : 'border-stadium-200 bg-white'
            }`}
          >
            <p className="text-xs font-bold uppercase tracking-wide text-amber-800">Puesto #{index + 1}</p>
            <h2 className="mt-1 truncate font-black text-stadium-950" title={player.name}>{player.name || unavailableText}</h2>
            <div className="mt-3 flex flex-wrap items-center gap-2">
              <BadgePosicion position={player.positionInField} />
              <span className="text-xs text-stadium-600">{player.team || unavailableText} · {player.league || unavailableText}</span>
            </div>
            <div className="mt-3">
              <CotizacionCredito value={player.representativeValue} origin={player.origin} />
            </div>
          </article>
        ))}
      </section>
    )}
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
                  className={showPodium && ordinal <= 3 ? 'bg-amber-50/50 font-medium' : 'hover:bg-slate-50'}
                >
                  <td className="px-4 py-3">
                    <span className={showPodium && ordinal <= 3 ? 'inline-flex h-8 w-8 items-center justify-center rounded-full bg-amber-100 text-amber-900' : 'font-semibold tabular-nums'}>
                      #{ordinal}
                    </span>
                  </td>
                  <td className="px-4 py-3 font-semibold text-slate-900">{player.name || unavailableText}</td>
                  <td className="px-4 py-3">{player.league || unavailableText}</td>
                  <td className="px-4 py-3">{player.team || unavailableText}</td>
                  <td className="px-4 py-3"><BadgePosicion position={player.positionInField} /></td>
                  <td className="whitespace-nowrap px-4 py-3">
                    <CotizacionCredito value={player.representativeValue} origin={player.origin} compact />
                  </td>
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
            className={`rounded-xl border p-4 shadow-sm ${showPodium && ordinal <= 3 ? 'border-amber-200 bg-amber-50/50' : 'border-slate-200 bg-white'}`}
          >
            <div className="flex items-start justify-between gap-3">
              <p className="font-bold text-slate-900">#{ordinal} · {player.name || unavailableText}</p>
              <CotizacionCredito value={player.representativeValue} origin={player.origin} compact />
            </div>
            <dl className="mt-3 grid grid-cols-2 gap-x-3 gap-y-2 text-sm">
              <div>
                <dt className="text-slate-500">Liga</dt>
                <dd className="break-words">{player.league || unavailableText}</dd>
              </div>
              <div>
                <dt className="text-slate-500">Equipo</dt>
                <dd className="break-words">{player.team || unavailableText}</dd>
              </div>
              <div className="col-span-2">
                <dt className="text-slate-500">Posición</dt>
                <dd><BadgePosicion position={player.positionInField} /></dd>
              </div>
            </dl>
          </article>
        )
      })}
    </div>
  </>
)

export default RankingResults
