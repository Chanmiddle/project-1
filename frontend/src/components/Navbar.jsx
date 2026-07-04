import { NavLink, useNavigate } from 'react-router-dom'
import { useStore } from '../store/useStore'
import { LogOut, Map, Shield, Truck, Building2, Home } from 'lucide-react'

export default function Navbar() {
  const { user, role, logout } = useStore()
  const navigate = useNavigate()

  const handleLogout = async () => {
    await fetch('/logout', { method: 'POST', credentials: 'same-origin' }).catch(() => {})
    logout()
    navigate('/')
  }

  const links = [
    { to: '/hostel', label: 'Hostels', icon: Building2, roles: ['admin', 'enduser', 'driver'] },
    { to: '/driver', label: 'Drivers', icon: Truck, roles: ['admin', 'driver'] },
    { to: '/admin', label: 'Admin', icon: Shield, roles: ['admin'] },
  ]

  return (
    <nav className="bg-indigo-900 text-white shadow-lg z-50">
      <div className="max-w-7xl mx-auto px-4 h-14 flex items-center justify-between">
        <div className="flex items-center gap-6">
          <NavLink to="/" className="flex items-center gap-2 font-bold text-lg">
            <Map className="w-5 h-5 text-yellow-400" />
            <span>NAVCOM</span>
          </NavLink>
          <div className="flex gap-1">
            <NavLink to="/welcome"
              className={({ isActive }) =>
                `flex items-center gap-1.5 px-3 py-1.5 rounded text-sm font-medium transition ${isActive ? 'bg-white/20' : 'hover:bg-white/10'}`
              }>
              <Home className="w-4 h-4" />
              Home
            </NavLink>
            {links
              .filter((l) => l.roles.includes(role))
              .map((l) => (
                <NavLink
                  key={l.to}
                  to={l.to}
                  className={({ isActive }) =>
                    `flex items-center gap-1.5 px-3 py-1.5 rounded text-sm font-medium transition ${isActive ? 'bg-white/20' : 'hover:bg-white/10'}`
                  }
                >
                  <l.icon className="w-4 h-4" />
                  {l.label}
                </NavLink>
              ))}
          </div>
        </div>
        <div className="flex items-center gap-3">
          <span className="text-sm text-indigo-200">{user?.firstName || 'User'}</span>
          <button
            onClick={handleLogout}
            className="flex items-center gap-1.5 text-xs px-3 py-1.5 rounded border border-red-400 text-red-300 hover:bg-red-500 hover:text-white transition"
          >
            <LogOut className="w-3.5 h-3.5" />
            Logout
          </button>
        </div>
      </div>
    </nav>
  )
}
