import { useState } from 'react'
import { useStore } from '../store/useStore'
import { Building2, Phone, MapPin } from 'lucide-react'
import RoomsModal from '../components/RoomsModal'

export default function HostelPage() {
  const accommodations = useStore((s) => s.accommodations)
  const [selected, setSelected] = useState(null)

  const list = accommodations.filter(
    (a) => a.accommodation_type === 'HOTEL' || a.accommodation_type === 'GUEST_HOUSE'
  )

  return (
    <>
      <div className="bg-white/95 backdrop-blur-sm rounded-2xl shadow-xl border border-gray-200 p-5 max-h-[70vh] overflow-y-auto">
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-lg font-bold text-gray-900 flex items-center gap-2">
            <Building2 className="w-5 h-5 text-indigo-600" />
            Nearby Properties
          </h2>
          <span className="text-xs font-semibold text-gray-400 bg-gray-100 px-2.5 py-1 rounded-full">
            {list.length}
          </span>
        </div>
        {list.length === 0 ? (
          <p className="text-gray-400 text-sm text-center py-8">No properties loaded yet.</p>
        ) : (
          <div className="space-y-2">
            {list.map((a) => (
              <div
                key={a.accommodation_id}
                onClick={() => setSelected(a)}
                className="flex items-start gap-3 p-3 rounded-xl hover:bg-indigo-50 transition cursor-pointer border border-transparent hover:border-indigo-100"
              >
                <div
                  className={`w-2 h-full min-h-[3rem] rounded-full mt-0.5 ${a.accommodation_type === 'HOTEL' ? 'bg-blue-500' : 'bg-green-500'}`}
                />
                <div className="flex-1 min-w-0">
                  <p className="font-semibold text-gray-900 text-sm truncate">{a.accommodation_name}</p>
                  <p className="text-xs text-gray-500 flex items-center gap-1 mt-0.5">
                    <MapPin className="w-3 h-3" />
                    {a.street_address || a.district || a.region || 'Map location'}
                  </p>
                  <p className="text-xs text-gray-400 mt-0.5">{a.accommodation_type?.replace('_', ' ')}</p>
                </div>
                {a.contact_phone && (
                  <a
                    href={`tel:${a.contact_phone}`}
                    onClick={(e) => e.stopPropagation()}
                    className="flex-shrink-0 p-2 bg-indigo-100 text-indigo-600 rounded-lg hover:bg-indigo-200 transition"
                  >
                    <Phone className="w-3.5 h-3.5" />
                  </a>
                )}
              </div>
            ))}
          </div>
        )}
      </div>
      {selected && (
        <RoomsModal
          accommodation={selected}
          onClose={() => setSelected(null)}
        />
      )}
    </>
  )
}
