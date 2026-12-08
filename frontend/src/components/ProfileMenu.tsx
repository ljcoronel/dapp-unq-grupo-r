import { useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router'

import { useAuth } from '../context/AuthContext'

const ProfileMenu = () => {
  const [isOpen, setIsOpen] = useState(false)
  const buttonRef = useRef<HTMLButtonElement>(null)
  const menuRef = useRef<HTMLDivElement>(null)
  const { logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = () => {
    setIsOpen(false)
    logout()
  }

  useEffect(() => {
    if (!isOpen) return

    menuRef.current?.querySelector<HTMLButtonElement>('[role="menuitem"]')?.focus()

    const handleKeyDown = (event: KeyboardEvent) => {
      if (event.key === 'Escape') {
        setIsOpen(false)
        buttonRef.current?.focus()
      }
    }

    document.addEventListener('keydown', handleKeyDown)
    return () => document.removeEventListener('keydown', handleKeyDown)
  }, [isOpen])

  return (
    <div className="relative">
      <button
        ref={buttonRef}
        type="button"
        className="inline-flex h-10 w-10 items-center justify-center rounded-full bg-stadium-100 text-stadium-800 transition hover:bg-stadium-200"
        aria-label="Abrir menú de perfil"
        aria-expanded={isOpen}
        aria-haspopup="menu"
        onClick={() => setIsOpen((open) => !open)}
      >
        <svg
          aria-hidden="true"
          className="h-5 w-5"
          fill="none"
          stroke="currentColor"
          strokeWidth="1.8"
          viewBox="0 0 24 24"
        >
          <path d="M20 21a8 8 0 0 0-16 0" strokeLinecap="round" />
          <circle cx="12" cy="7" r="4" />
        </svg>
      </button>

      {isOpen && (
        <div
          ref={menuRef}
          className="absolute right-0 z-10 mt-2 w-44 rounded-lg border border-slate-200 bg-white py-1 shadow-lg"
          role="menu"
        >
          <button
            type="button"
            className="block w-full px-4 py-2 text-left text-sm text-slate-700 hover:bg-slate-100"
            role="menuitem"
            onClick={() => {
              setIsOpen(false)
              navigate('/app/perfil')
            }}
          >
            Ir a mi Perfil
          </button>
          <button
            type="button"
            className="block w-full px-4 py-2 text-left text-sm text-slate-700 hover:bg-slate-100"
            role="menuitem"
            onClick={handleLogout}
          >
            Cerrar sesión
          </button>
        </div>
      )}
    </div>
  )
}

export default ProfileMenu
