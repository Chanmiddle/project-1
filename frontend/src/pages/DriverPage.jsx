import { useState } from 'react'
import { useStore } from '../store/useStore'
import { Truck, Phone, MapPin, Circle, Building2 } from 'lucide-react'
import RoomsModal from '../components/RoomsModal'

export default function DriverPage() {
  const { accommodations, drivers } = useStore()
  const [selectedAcc, setSelectedAcc] = useState(null)
  const [tab, setTab] = useState('drivers')

  const accList = accommodations.filter(
    (a) => a.accommodation_type === 'HOTEL' || a.accommodation_type === 'GUEST_HOUSE'
  )

  return (
    <>
      <div className="bg-white/95 backdrop-blur-sm rounded-2xl shadow-xl border border-gray-200 p-5 max-h-[70vh] overflow-y-auto">
        <div className="flex gap-2 mb-4">
          <button
            onClick={() => setTab('drivers')}
            className={`flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-bold transition ${tab === 'drivers' ? 'bg-purple-100 text-purple-700' : 'bg-gray-100 text-gray-500 hover:bg-gray-200'}`}
          >
            <Truck className="w-3.5 h-3.5" />
            Drivers ({drivers.length})
          </button>
          <button
            onClick={() => setTab('accommodations')}
            className={`flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs font-bold transition ${tab === 'accommodations' ? 'bg-indigo-100 text-indigo-700' : 'bg-gray-100 text-gray-500 hover:bg-gray-200'}`}
          >
            <Building2 className="w-3.5 h-3.5" />
            Find Stay ({accList.length})
          </button>
        </div>

        {tab === 'drivers' ? (
          drivers.length === 0 ? (
            <p className="text-gray-400 text-sm text-center py-8">No drivers available.</p>
          ) : (
            <div className="space-y-2">
              {drivers.map((d) => {
                const status = (d.availability_status || '').toLowerCase()
                const statusColor =
                  status === 'available' ? 'text-green-500' : status === 'assigned' ? 'text-yellow-500' : 'text-gray-400'
                return (
                  <div key={d.driver_id} className="flex items-start gap-3 p-3 rounded-xl hover:bg-purple-50 transition cursor-pointer border border-transparent hover:border-purple-100">
                    <div className="p-2 bg-purple-100 text-purple-600 rounded-lg">
                      <Truck className="w-4 h-4" />
                    </div>
                    <div className="flex-1 min-w-0">
                      <p className="font-semibold text-gray-900 text-sm">{d.first_name} {d.last_name}</p>
                      <p className="text-xs text-gray-500 flex items-center gap-1 mt-0.5">
                        <MapPin className="w-3 h-3" />
                        {d.vehicle_type || 'Vehicle'} · {d.vehicle_registration_number || 'N/A'}
                      </p>
                      <p className="text-xs text-gray-400 mt-0.5">{d.phone_number || ''}</p>
                    </div>
                    <div className="flex flex-col items-end gap-1">
                      <span className={`flex items-center gap-1 text-xs font-semibold ${statusColor}`}>
                        <Circle className={`w-2 h-2 fill-current ${statusColor}`} />
                        {d.availability_status || 'Unknown'}
                      </span>
                    </div>
                  </div>
                )
              })}
            </div>
          )
        ) : accList.length === 0 ? (
          <p className="text-gray-400 text-sm text-center py-8">No properties found nearby.</p>
        ) : (
          <div className="space-y-2">
            {accList.map((a) => (
              <div key={a.accommodation_id} onClick={() => setSelectedAcc(a)}
                className="flex items-start gap-3 p-3 rounded-xl hover:bg-indigo-50 transition cursor-pointer border border-transparent hover:border-indigo-100"
              >
                <div className={`w-2 h-full min-h-[3rem] rounded-full mt-0.5 ${a.accommodation_type === 'HOTEL' ? 'bg-blue-500' : 'bg-green-500'}`} />
                <div className="flex-1 min-w-0">
                  <p className="font-semibold text-gray-900 text-sm truncate">{a.accommodation_name}</p>
                  <p className="text-xs text-gray-500 flex items-center gap-1 mt-0.5">
                    <MapPin className="w-3 h-3" />
                    {a.street_address || a.district || a.region || 'Map location'}
                  </p>
                  <p className="text-xs text-gray-400 mt-0.5">{a.accommodation_type?.replace('_', ' ')}</p>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
      {selectedAcc && <RoomsModal accommodation={selectedAcc} onClose={() => setSelectedAcc(null)} />}
    </>
  )
}
