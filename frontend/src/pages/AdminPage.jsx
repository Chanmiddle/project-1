import { useStore } from '../store/useStore'
import { Building2, Truck, Monitor, CircleDollarSign, Clock } from 'lucide-react'

export default function AdminPage() {
  const { accommodations, drivers, devices, bookings, metrics } = useStore()

  const summaryCards = [
    { label: 'Properties', value: metrics.totalHotels || accommodations.length, icon: Building2, color: 'blue' },
    { label: 'Drivers', value: metrics.totalDrivers || drivers.length, icon: Truck, color: 'purple' },
    { label: 'Devices', value: metrics.totalDevices || devices.length, icon: Monitor, color: 'orange' },
    { label: 'Revenue (TZS)', value: (metrics.totalRevenue || 0).toLocaleString(), icon: CircleDollarSign, color: 'green' },
  ]

  return (
    <>
      <div className="grid grid-cols-2 gap-2 mb-3">
        {summaryCards.map((c) => (
          <div key={c.label} className="bg-white/95 backdrop-blur-sm rounded-xl shadow-lg border border-gray-200 p-3">
            <div className="flex items-center justify-between mb-0.5">
              <span className="text-[10px] font-bold uppercase tracking-wider text-gray-400">{c.label}</span>
              <c.icon className={`w-3.5 h-3.5 text-${c.color}-500`} />
            </div>
            <p className="text-lg font-bold text-gray-900">{c.value}</p>
          </div>
        ))}
      </div>

      <div className="bg-white/95 backdrop-blur-sm rounded-2xl shadow-xl border border-gray-200 p-4 max-h-[50vh] overflow-y-auto">
        <div className="flex items-center justify-between mb-3">
          <h3 className="text-sm font-bold text-gray-900 flex items-center gap-1.5">
            <Clock className="w-4 h-4 text-indigo-600" />
            Recent Bookings
          </h3>
          <span className="text-[10px] font-semibold text-gray-400 bg-gray-100 px-2 py-0.5 rounded-full">
            {bookings.length}
          </span>
        </div>
        {bookings.length === 0 ? (
          <p className="text-gray-400 text-xs text-center py-6">No bookings yet.</p>
        ) : (
          <div className="space-y-1.5">
            {bookings.map((b, i) => (
              <div key={b.bookingId || i} className="flex items-center justify-between p-2 rounded-lg hover:bg-gray-50 border border-transparent hover:border-gray-200">
                <div className="min-w-0 flex-1">
                  <p className="text-xs font-semibold text-gray-900 truncate">{b.customerName || 'Guest'}</p>
                  <p className="text-[10px] text-gray-400 truncate">{b.accommodationName || 'Property'} · {b.roomName || 'Room'}</p>
                </div>
                <span className={`text-[10px] font-bold px-1.5 py-0.5 rounded-full ml-2 ${
                  b.bookingStatus === 'CONFIRMED' ? 'bg-green-100 text-green-700' :
                  b.bookingStatus === 'PENDING' ? 'bg-yellow-100 text-yellow-700' :
                  b.bookingStatus === 'COMPLETED' ? 'bg-blue-100 text-blue-700' :
                  b.bookingStatus === 'CANCELLED' ? 'bg-red-100 text-red-700' :
                  'bg-gray-100 text-gray-600'
                }`}>{b.bookingStatus || 'UNKNOWN'}</span>
              </div>
            ))}
          </div>
        )}
      </div>
    </>
  )
}
