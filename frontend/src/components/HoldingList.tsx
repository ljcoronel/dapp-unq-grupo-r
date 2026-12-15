import type { components } from '../api/schema'
import type { Player } from '../services/playerService'

interface HoldingListProps {
  holdings: components['schemas']['HoldingPortfolioResponse'][]
  valorActual?: number
  players: Player[]
}

const formatCredits = (amount: number | null | undefined) =>
  amount == null ? '—' : `${amount.toLocaleString('es-AR', { minimumFractionDigits: 2, maximumFractionDigits: 2 })} créditos`

const HoldingList = ({ holdings, valorActual, players }: HoldingListProps) => (
  <section className="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">
    <div className="border-b border-slate-200 px-4 py-4 sm:px-5">
      <h2 className="font-semibold text-slate-900">Tenencias</h2>
    </div>
      <div className="hidden overflow-x-auto md:block">
        <table className="min-w-[900px] w-full text-left text-sm">
          <thead className="bg-slate-50 text-xs uppercase text-slate-500">
            <tr>
              <th className="px-4 py-3">Jugador</th>
              <th className="px-4 py-3">Cantidad</th>
              <th className="px-4 py-3">Valor unitario</th>
              <th className="px-4 py-3">Precio promedio de compra</th>
              <th className="px-4 py-3">Ganancia / pérdida</th>
              <th className="px-4 py-3">Valor actual</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {holdings.map(({ holding, precioPromedioCompra, gananciaPerdida }, index) => (
              <tr key={holding?.id ?? `${holding?.jugadorId}-${index}`}>
                <td className="px-4 py-3 font-medium text-slate-900">
                  {players.find((player) => player.id === holding?.jugadorId)?.name
                    ?? `Jugador ${holding?.jugadorId ?? ''}`}
                </td>
                <td className="px-4 py-3">{holding?.tokens?.toLocaleString('es-AR') ?? '—'}</td>
                <td className="px-4 py-3">{formatCredits(holding?.valorUnitario)}</td>
                <td className="px-4 py-3">{formatCredits(precioPromedioCompra)}</td>
                <td className="px-4 py-3">{formatCredits(gananciaPerdida)}</td>
                <td className="px-4 py-3 font-medium">{formatCredits(holding?.valorTotal)}</td>
              </tr>
            ))}
          </tbody>
          <tfoot className="border-t border-slate-200 bg-slate-50 font-semibold text-slate-900">
            <tr>
              <td className="px-4 py-3" colSpan={5}>Valor total del portfolio</td>
              <td className="px-4 py-3">{formatCredits(valorActual)}</td>
            </tr>
          </tfoot>
        </table>
      </div>
      <div className="grid gap-3 p-3 md:hidden">
        {holdings.map(({ holding, precioPromedioCompra, gananciaPerdida }, index) => {
          const playerName = players.find((player) => player.id === holding?.jugadorId)?.name
          return (
            <article key={holding?.id ?? `holding-${index}`} className="rounded-lg border border-slate-200 p-4">
              <p className="font-semibold text-slate-900">{playerName?.trim() || `Jugador ${holding?.jugadorId ?? 'no disponible'}`}</p>
              <dl className="mt-3 grid grid-cols-2 gap-2 text-sm">
                <div><dt className="text-slate-500">Cantidad</dt><dd className="tabular-nums">{holding?.tokens?.toLocaleString('es-AR') ?? 'No disponible'}</dd></div>
                <div><dt className="text-slate-500">Valor unitario</dt><dd className="tabular-nums">{formatCredits(holding?.valorUnitario)}</dd></div>
                <div><dt className="text-slate-500">Precio promedio de compra</dt><dd className="tabular-nums">{formatCredits(precioPromedioCompra)}</dd></div>
                <div><dt className="text-slate-500">Ganancia / pérdida</dt><dd className="tabular-nums">{formatCredits(gananciaPerdida)}</dd></div>
                <div className="col-span-2"><dt className="text-slate-500">Valor actual</dt><dd className="font-semibold tabular-nums">{formatCredits(holding?.valorTotal)}</dd></div>
              </dl>
            </article>
          )
        })}
        <div className="rounded-lg bg-slate-50 p-4 font-semibold text-slate-900">
          <p>Valor total del portfolio</p>
          <p className="mt-1 tabular-nums">{formatCredits(valorActual)}</p>
        </div>
      </div>
  </section>
)

export default HoldingList
