import { Outlet } from 'react-router'

import ProfileMenu from './ProfileMenu'
import Sidebar from './Sidebar'

const AppLayout = () => (
  <div className="dark-site min-h-screen bg-stadium-50 md:flex">
    <Sidebar />
    <div className="min-w-0 flex-1">
      <header className="flex h-16 items-center justify-between border-b border-stadium-200 bg-stadium-100 px-4 sm:px-6 lg:px-8">
        <p className="text-sm font-bold text-stadium-700">Fútbol Market</p>
        <ProfileMenu />
      </header>
      <main className="mx-auto w-full max-w-7xl px-4 py-6 sm:px-6 lg:px-8 lg:py-8">
        <Outlet />
      </main>
    </div>
  </div>
)

export default AppLayout
