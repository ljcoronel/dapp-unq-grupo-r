import { useEffect, useRef, useState } from 'react'
import { NavLink } from 'react-router'

const links = [
  { to: '/app/catalogo', label: 'Catálogo', icon: '⚽' },
  { to: '/app/ranking', label: 'Ranking', icon: '★' },
  { to: '/app/comerciar', label: 'Comerciar', icon: '↔' },
  { to: '/app/portfolio', label: 'Portfolio', icon: '▤' },
  { to: '/app/estrategia', label: 'Estrategia', icon: '◈' },
  { to: '/app/cotizaciones', label: 'Cotizaciones', icon: '$' },
  { to: '/app/referidos', label: 'Referidos', icon: '✉' },
]

const Sidebar = () => {
  const [isOpen, setIsOpen] = useState(false)
  const menuButtonRef = useRef<HTMLButtonElement>(null)
  const firstLinkRef = useRef<HTMLAnchorElement>(null)

  useEffect(() => {
    if (isOpen) {
      firstLinkRef.current?.focus()
    }
  }, [isOpen])

  return (
    <aside className="w-full shrink-0 border-b border-stadium-200 bg-stadium-100 md:min-h-screen md:w-60 md:border-b-0 md:border-r md:border-stadium-200">
      <div className="flex items-center justify-between px-4 py-4 md:block md:px-5 md:py-7">
        <NavLink
          to="/app/catalogo"
          className="text-lg font-black tracking-tight text-stadium-950"
          onClick={() => setIsOpen(false)}
        >
          Fútbol Market
        </NavLink>
        <button
          ref={menuButtonRef}
          type="button"
          className="rounded-lg border border-stadium-300 px-3 py-2 text-sm font-semibold text-stadium-800 md:hidden"
          aria-expanded={isOpen}
          aria-controls="app-navigation"
          onClick={() => setIsOpen((open) => !open)}
        >
          {isOpen ? 'Cerrar' : 'Menú'}
        </button>
      </div>
      <nav
        id="app-navigation"
        aria-label="Navegación principal"
        className={`${isOpen ? 'block' : 'hidden'} space-y-1 px-3 pb-4 md:block md:px-3 md:pb-6`}
      >
        {links.map(({ to, label, icon }, index) => (
          <NavLink
            key={to}
            ref={index === 0 ? firstLinkRef : undefined}
            to={to}
            onClick={() => setIsOpen(false)}
            className={({ isActive }) =>
              `flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium transition ${
                isActive
                  ? 'border-l-4 border-emerald-500 bg-emerald-50 pl-2 text-emerald-900'
                  : 'text-stadium-700 hover:bg-stadium-100 hover:text-stadium-950'
              }`
            }
          >
            <span aria-hidden="true" className="w-5 text-center text-base">{icon}</span>
            {label}
          </NavLink>
        ))}
      </nav>
    </aside>
  )
}

export default Sidebar
