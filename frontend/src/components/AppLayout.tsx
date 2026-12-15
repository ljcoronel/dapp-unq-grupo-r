import { useEffect, useState } from 'react'
import { Outlet } from 'react-router'

import { useAuth } from '../context/AuthContext'
import { getUserSaldo, type UserSaldo } from '../services/userService'
import ProfileMenu from './ProfileMenu'
import Sidebar from './Sidebar'

const formatCredits = (amount: number) =>
  `${amount.toLocaleString('es-AR', { minimumFractionDigits: 2, maximumFractionDigits: 2 })} créditos`

const AppLayout = () => {
  const { userId } = useAuth()
  const [saldoState, setSaldoState] = useState<{ userId: number; data: UserSaldo | null } | null>(null)
  const [saldoRefreshKey, setSaldoRefreshKey] = useState(0)

  useEffect(() => {
    if (userId === null) {
      return
    }

    let active = true

    void getUserSaldo(userId)
      .then((data) => {
        if (active) {
          setSaldoState({ userId, data })
        }
      })
      .catch(() => {
        if (active) {
          setSaldoState({ userId, data: null })
        }
      })

    return () => {
      active = false
    }
  }, [userId, saldoRefreshKey])

  const saldo = userId !== null && saldoState?.userId === userId ? saldoState.data : null
  const refreshSaldo = () => setSaldoRefreshKey((key) => key + 1)

  return (
    <div className="min-h-screen bg-stadium-50 md:flex">
      <Sidebar />
      <div className="min-w-0 flex-1">
        <header className="flex h-16 items-center justify-between border-b border-stadium-200 bg-white px-4 sm:px-6 lg:px-8">
          <p className="text-sm font-bold text-stadium-700">Fútbol Market</p>
          <div className="flex items-center gap-3">
            {saldo !== null && (
              <div
                className="rounded-full border border-stadium-200 bg-stadium-50 px-3 py-1 text-xs font-semibold text-stadium-800 tabular-nums"
                title={`Bloqueados: ${formatCredits(saldo.bloqueados)}`}
              >
                Saldo: {formatCredits(saldo.disponibles)}
              </div>
            )}
            <ProfileMenu />
          </div>
        </header>
        <main className="mx-auto w-full max-w-7xl px-4 py-6 sm:px-6 lg:px-8 lg:py-8">
          <Outlet context={{ refreshSaldo }} />
        </main>
      </div>
    </div>
  )
}

export default AppLayout
