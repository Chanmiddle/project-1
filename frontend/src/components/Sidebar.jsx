import { useLocation } from 'react-router-dom'
import { useStore } from '../store/useStore'
import { Building2, Truck, Shield, Bed, CircleDollarSign, Users } from 'lucide-react'
import { useEffect, useState } from 'react'
import { fetchMetrics } from '../services/api'

export default function Sidebar() {
  const location = useLocation()
  const { role, accommodations, drivers, devices, metrics, setMetrics } = useStore()
  const [show, setShow] = useState(true)

  useEffect(() => {
    if (role === 'admin') {
      fetchMetrics().then(setMetrics).catch(() => {})
    }
  }, [location.pathname])

  const page = location.pathname.replace('/', '') || 'hostel'

  const statCards = {
    hostel: [
      { label: 'Hotels', value: accommodations.filter((a) => a.accommodation_type === 'HOTEL').length, icon: Building2, color: 'blue' },
      { label: 'Guest Houses', value: accommodations.filter((a) => a.accommodation_type === 'GUEST_HOUSE').length, icon: Bed, color: 'green' },
      { label: 'Total Properties', value: accommodations.length, icon: Building2, color: 'indigo' },
    ],
    driver: [
      { label: 'Available', value: drivers.filter((d) => (d.availability_status || '').toLowerCase() === 'available').length, icon: Truck, color: 'purple' },
      { label: 'Assigned', value: drivers.filter((d) => (d.availability_status || '').toLowerCase() === 'assigned').length, icon: Truck, color: 'yellow' },
      { label: 'Total Drivers', value: drivers.length, icon: Users, color: 'indigo' },
    ],
    admin: [
      { label: 'Properties', value: metrics.totalHotels || accommodations.length, icon: Building2, color: 'blue' },
      { label: 'Drivers', value: metrics.totalDrivers || drivers.length, icon: Truck, color: 'purple' },
      { label: 'Devices', value: metrics.totalDevices || devices.length, icon: Shield, color: 'orange' },
      { label: 'Revenue (TZS)', value: (metrics.totalRevenue || 0).toLocaleString(), icon: CircleDollarSign, color: 'green' },
    ],
  }

  const cards = statCards[page] || statCards.hostel

  return (
    <>
      <button
        onClick={() => setShow(!show)}
        className="md:hidden fixed bottom-4 left-4 z-50 bg-indigo-900 text-white px-3 py-2 rounded-full shadow-lg text-xs"
      >
        {show ? 'Hide' : 'Stats'}
      </button>
      <aside
        className={`${show ? 'translate-x-0' : '-translate-x-full'} md:translate-x-0 fixed md:static inset-y-0 left-0 z-40 w-64 bg-white shadow-lg border-r border-gray-200 flex flex-col transition-transform duration-300 pt-16 md:pt-4`}
      >
        <div className="px-4 py-3 border-b border-gray-100">
          <h2 className="text-xs font-bold uppercase tracking-wider text-gray-400">
            {page === 'hostel' ? 'Properties' : page === 'driver' ? 'Drivers' : 'Overview'}
          </h2>
        </div>
        <div className="flex-1 overflow-y-auto p-4 space-y-3">
          {cards.map((c) => (
            <div key={c.label} className="bg-gray-50 rounded-xl p-4 border border-gray-100">
              <div className="flex items-center justify-between mb-1">
                <span className="text-xs font-semibold text-gray-500 uppercase tracking-wide">{c.label}</span>
                <c.icon className={`w-4 h-4 text-${c.color}-500`} />
              </div>
              <p className="text-2xl font-bold text-gray-900">{c.value}</p>
            </div>
          ))}

          <div className="pt-3 border-t border-gray-100 mt-4">
            <h3 className="text-xs font-bold uppercase tracking-wider text-gray-400 mb-2">Legend</h3>
            <div className="space-y-1.5 text-xs">
              <div className="flex items-center gap-2">
                <span className="w-3 h-3 rounded-full bg-blue-600" />
                <span className="text-gray-600">Hotel</span>
              </div>
              <div className="flex items-center gap-2">
                <span className="w-3 h-3 rounded-full bg-green-600" />
                <span className="text-gray-600">Guest House</span>
              </div>
              <div className="flex items-center gap-2">
                <span className="w-3 h-3 rounded-full bg-purple-600" />
                <span className="text-gray-600">Driver (Available)</span>
              </div>
              <div className="flex items-center gap-2">
                <span className="w-3 h-3 rounded-full bg-yellow-500" />
                <span className="text-gray-600">Driver (Assigned)</span>
              </div>
              <div className="flex items-center gap-2">
                <span className="w-3 h-3 rounded-full bg-emerald-500" />
                <span className="text-gray-600">Device (Online)</span>
              </div>
              <div className="flex items-center gap-2">
                <span className="w-3 h-3 rounded-full bg-gray-500" />
                <span className="text-gray-600">Offline</span>
              </div>
            </div>
          </div>
        </div>
      </aside>
    </>
  )
}
