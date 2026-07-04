import { useNavigate } from 'react-router-dom'
import { useStore } from '../store/useStore'
import { Building2, Truck, Shield, MapPin, ArrowRight } from 'lucide-react'

export default function WelcomePage() {
  const { user, role } = useStore()
  const navigate = useNavigate()

  const roleLinks = [
    { label: 'Explore Properties', desc: 'Find hotels & guest houses near you', path: '/hostel', icon: Building2, color: 'indigo', roles: ['enduser', 'driver', 'admin'] },
    { label: 'Driver Tracking', desc: 'View live driver locations', path: '/driver', icon: Truck, color: 'purple', roles: ['driver', 'admin'] },
    { label: 'Admin Dashboard', desc: 'Metrics, bookings & system control', path: '/admin', icon: Shield, color: 'orange', roles: ['admin'] },
  ]

  const available = roleLinks.filter((l) => l.roles.includes(role))

  return (
    <div className="bg-white/95 backdrop-blur-sm rounded-2xl shadow-xl border border-gray-200 p-6">
      <div className="text-center mb-6">
        <div className="w-16 h-16 bg-indigo-100 rounded-full flex items-center justify-center mx-auto mb-3">
          <MapPin className="w-7 h-7 text-indigo-600" />
        </div>
        <h1 className="text-xl font-bold text-gray-900">
          Welcome, {user?.firstName || 'User'}!
        </h1>
        <p className="text-sm text-gray-500 mt-1 capitalize">{role} dashboard</p>
      </div>

      <div className="space-y-2.5">
        {available.map((l) => (
          <button key={l.path} onClick={() => navigate(l.path)}
            className="w-full flex items-center gap-4 p-4 rounded-xl border border-gray-200 hover:border-indigo-200 hover:bg-indigo-50 transition group text-left">
            <div className={`p-2.5 rounded-xl bg-${l.color}-100 text-${l.color}-600`}>
              <l.icon className="w-5 h-5" />
            </div>
            <div className="flex-1 min-w-0">
              <p className="font-semibold text-gray-900 text-sm">{l.label}</p>
              <p className="text-xs text-gray-500">{l.desc}</p>
            </div>
            <ArrowRight className="w-4 h-4 text-gray-300 group-hover:text-indigo-500 transition" />
          </button>
        ))}
      </div>
    </div>
  )
}
