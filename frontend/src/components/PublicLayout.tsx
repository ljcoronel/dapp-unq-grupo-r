import type { ReactNode } from 'react'
import { Link, NavLink } from 'react-router'

interface PublicLayoutProps {
  children: ReactNode
  title?: string
  subtitle?: string
}

const PublicLayout = ({ children, title, subtitle }: PublicLayoutProps) => (
  <div className="min-h-screen bg-stadium-50 text-stadium-900">
    <header className="border-b border-stadium-200 bg-white">
      <div className="mx-auto flex max-w-7xl items-center justify-between gap-3 px-4 py-3 sm:px-6">
        <Link
          to="/ranking"
          className="text-base font-black tracking-tight text-stadium-950 sm:text-lg"
          aria-label="Ir al ranking público"
        >
          Fútbol Market
        </Link>
        <nav className="flex items-center gap-2" aria-label="Navegación pública">
          <NavLink
            to="/ranking"
            className={({ isActive }) =>
              `rounded-lg px-3 py-2 text-sm font-semibold ${
                isActive ? 'bg-emerald-100 text-emerald-900' : 'text-stadium-700 hover:bg-stadium-100'
              }`
            }
          >
            Ranking
          </NavLink>
          <Link
            to="/login"
            className="rounded-lg border border-stadium-300 px-3 py-2 text-sm font-semibold text-stadium-800 hover:bg-stadium-100"
          >
            Ingresar
          </Link>
        </nav>
      </div>
    </header>
    <main className="mx-auto max-w-7xl px-4 py-6 sm:px-6 sm:py-8">
      {(title || subtitle) && (
        <div className="mb-6">
          {title && <h1 className="text-2xl font-black tracking-tight text-stadium-950 sm:text-3xl">{title}</h1>}
          {subtitle && <p className="mt-2 max-w-2xl text-sm text-stadium-600 sm:text-base">{subtitle}</p>}
        </div>
      )}
      {children}
    </main>
  </div>
)

export default PublicLayout
