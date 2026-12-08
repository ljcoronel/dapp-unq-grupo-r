import type { Transaction } from '../services/orderService'
import type { Player } from '../types/market'
import { isBuyOperation } from '../utils/orderValidation'

interface TransactionHistoryProps {
  transactions: Transaction[]
  players: Player[]
}

const TransactionHistory = ({ transactions, players }: TransactionHistoryProps) => (
  <section className="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">
    <div className="border-b border-slate-200 px-4 py-4 sm:px-5">
      <h2 className="font-semibold text-slate-900">Historial de transacciones</h2>
    </div>
    {transactions.length === 0 ? (
      <p className="p-5 text-sm text-slate-500">Todavía no hay transacciones concretadas.</p>
    ) : (
      <>
      <div className="hidden overflow-x-auto md:block">
        <table className="min-w-[700px] w-full text-left text-sm">
          <thead className="bg-slate-50 text-xs uppercase text-slate-500">
            <tr>
              <th className="px-4 py-3">Operación</th>
              <th className="px-4 py-3">Jugador</th>
              <th className="px-4 py-3">Cantidad</th>
              <th className="px-4 py-3">Total concretado</th>
              <th className="px-4 py-3">Fecha</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {transactions.map((transaction, index) => {
              const isBuy = isBuyOperation(transaction.operation)
              const total = transaction.settledPrice !== null && transaction.settledPrice !== undefined
                ? (transaction.quantity ?? 0) * transaction.settledPrice
                : null
              return (
                <tr key={transaction.orderId ?? index}>
                  <td className={`px-4 py-3 font-semibold ${isBuy ? 'text-emerald-700' : 'text-rose-700'}`}>
                    {isBuy ? 'Compra' : 'Venta'}
                  </td>
                  <td className="px-4 py-3">
                    {players.find((player) => player.id === transaction.playerId)?.name
                      ?? `Jugador ${transaction.playerId ?? ''}`}
                  </td>
                  <td className="px-4 py-3">{transaction.quantity?.toLocaleString('es-AR') ?? '—'}</td>
                  <td className="px-4 py-3">
                    {total === null
                      ? '—'
                      : `${total.toLocaleString('es-AR', { minimumFractionDigits: 2, maximumFractionDigits: 2 })} créditos`}
                  </td>
                  <td className="px-4 py-3">
                    {transaction.executedAt
                      ? new Date(transaction.executedAt).toLocaleString('es-AR')
                      : transaction.issuedAt
                        ? new Date(transaction.issuedAt).toLocaleString('es-AR')
                        : '—'}
                  </td>
                </tr>
              )
            })}
          </tbody>
        </table>
      </div>
      <div className="grid gap-3 p-3 md:hidden">
        {transactions.map((transaction, index) => {
          const isBuy = isBuyOperation(transaction.operation)
          const total = transaction.settledPrice !== null && transaction.settledPrice !== undefined
            ? (transaction.quantity ?? 0) * transaction.settledPrice
            : null
          return (
            <article key={transaction.orderId ?? index} className="rounded-lg border border-slate-200 p-4">
              <div className="flex items-center justify-between gap-2">
                <p className={`font-semibold ${isBuy ? 'text-emerald-700' : 'text-rose-700'}`}>{isBuy ? 'Compra' : 'Venta'}</p>
                <p className="text-sm font-semibold tabular-nums">{total === null ? 'Total no disponible' : `${total.toLocaleString('es-AR', { minimumFractionDigits: 2, maximumFractionDigits: 2 })} créditos`}</p>
              </div>
              <p className="mt-2 text-sm text-slate-700">{players.find((player) => player.id === transaction.playerId)?.name ?? `Jugador ${transaction.playerId ?? 'no disponible'}`}</p>
              <p className="mt-1 text-xs text-slate-500">Cantidad: <span className="tabular-nums">{transaction.quantity?.toLocaleString('es-AR') ?? 'No disponible'}</span></p>
            </article>
          )
        })}
      </div>
      </>
    )}
  </section>
)

export default TransactionHistory
